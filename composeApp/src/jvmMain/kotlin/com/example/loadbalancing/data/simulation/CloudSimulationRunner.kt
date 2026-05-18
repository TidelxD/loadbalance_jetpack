package com.example.loadbalancing.data.simulation

import com.example.loadbalancing.domain.algorithms.LoadBalancingAlgorithm
import com.example.loadbalancing.domain.algorithms.ThresholdBasedAlgorithm
import com.example.loadbalancing.domain.algorithms.WeightedResourceAllocationAlgorithm
import com.example.loadbalancing.domain.model.AlgorithmType
import com.example.loadbalancing.domain.model.CloudletConfig
import com.example.loadbalancing.domain.model.HostConfig
import com.example.loadbalancing.domain.model.HostMetrics
import com.example.loadbalancing.domain.model.SimulationConfig
import com.example.loadbalancing.domain.model.VmConfig
import org.cloudsimplus.allocationpolicies.VmAllocationPolicySimple
import org.cloudsimplus.brokers.DatacenterBrokerSimple
import org.cloudsimplus.cloudlets.Cloudlet
import org.cloudsimplus.cloudlets.CloudletSimple
import org.cloudsimplus.core.CloudSimPlus
import org.cloudsimplus.datacenters.DatacenterSimple
import org.cloudsimplus.hosts.Host
import org.cloudsimplus.hosts.HostSimple
import org.cloudsimplus.resources.Pe
import org.cloudsimplus.resources.PeSimple
import org.cloudsimplus.schedulers.cloudlet.CloudletSchedulerTimeShared
import org.cloudsimplus.schedulers.vm.VmSchedulerTimeShared
import org.cloudsimplus.utilizationmodels.UtilizationModelDynamic
import org.cloudsimplus.utilizationmodels.UtilizationModelFull
import org.cloudsimplus.vms.Vm
import org.cloudsimplus.vms.VmSimple
import java.util.Optional
import kotlin.collections.get
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

class CloudSimulationRunner {
    fun run(
        algorithmType: AlgorithmType,
        config: SimulationConfig,
        log: (String) -> Unit = {}
    ): List<SimulationResult> {
        require(config.isValid) { config.validationErrors().joinToString("; ") }

        val algorithms = when (algorithmType) {
            AlgorithmType.THRESHOLD_BASED -> listOf(ThresholdBasedAlgorithm())
            AlgorithmType.WEIGHTED_RESOURCE_ALLOCATION -> listOf(WeightedResourceAllocationAlgorithm())
            AlgorithmType.COMPARE_BOTH -> listOf(ThresholdBasedAlgorithm(), WeightedResourceAllocationAlgorithm())
        }

        return algorithms.map { algorithm ->
            runSingleAlgorithm(algorithm, config, log)
        }
    }

    fun runComparison(config: SimulationConfig = SimulationConfig(), log: (String) -> Unit = {}): List<SimulationResult> =
        run(AlgorithmType.COMPARE_BOTH, config, log)

    private fun runSingleAlgorithm(
        algorithm: LoadBalancingAlgorithm,
        config: SimulationConfig,
        log: (String) -> Unit
    ): SimulationResult {
        algorithm.reset()
        log("Running ${algorithm.name}...")

        val simulation = CloudSimPlus()
        val vmRuntime = createVmRuntime(config)

        log("Creating hosts...")
        val hosts = createHosts(config.hosts)
        val hostNameById = config.hosts.mapIndexed { index, host -> index.toLong() to host.name }.toMap()
        val hostByName = hosts.associateBy { hostNameById[it.id].orEmpty() }
        val targetHostByVmId = vmRuntime.associate { it.cloudSimId to it.hostName }

        log("Creating datacenter...")
        val allocationPolicy = VmAllocationPolicySimple { _, vm ->
            Optional.ofNullable(hostByName[targetHostByVmId[vm.id]])
        }
        val datacenter = DatacenterSimple(simulation, hosts, allocationPolicy)
        datacenter.setSchedulingInterval(1.0)

        log("Creating broker...")
        val broker = DatacenterBrokerSimple(simulation)

        log("Creating VMs...")
        val vms = createVms(vmRuntime)
        broker.submitVmList(vms)

        log("Creating cloudlets...")
        val cloudlets = createCloudlets(config.cloudlets)
        val vmByName = vms.associateBy { vmRuntime.first { runtime -> runtime.cloudSimId == it.id }.config.name }
        val assignmentByCloudletId = mutableMapOf<Long, VmRuntime>()

        config.cloudlets.forEach { cloudletConfig ->
            val selectedVmConfig = algorithm.selectVmForCloudlet(cloudletConfig, algorithm.vmStates(config), config)
            val selectedRuntime = vmRuntime.first { it.config.name == selectedVmConfig.name }
            val cloudlet = cloudlets.first { it.id == cloudletConfig.id }
            val vm = vmByName.getValue(selectedVmConfig.name)
            cloudlet.setVm(vm)
            broker.bindCloudletToVm(cloudlet, vm)
            algorithm.registerCloudletAssignment(selectedVmConfig, cloudletConfig)
            assignmentByCloudletId[cloudletConfig.id] = selectedRuntime
        }
        broker.submitCloudletList(cloudlets)

        log("Starting CloudSim Plus simulation...")
        simulation.start()

        val finishedCloudlets = broker.getCloudletFinishedList<Cloudlet>().sortedBy { it.id }
        val finalMetrics = algorithm.calculateHostMetrics(algorithm.vmStates(config), config)
        log("Simulation completed for ${algorithm.name}.")

        return buildResult(
            algorithm = algorithm,
            finishedCloudlets = finishedCloudlets,
            cloudletConfigs = config.cloudlets.associateBy { it.id },
            assignmentByCloudletId = assignmentByCloudletId,
            hostMetrics = finalMetrics
        )
    }

    private fun createHosts(hostConfigs: List<HostConfig>): List<Host> =
        hostConfigs.mapIndexed { index, config ->
            val peMips = config.totalMips / config.pes.coerceAtLeast(1)
            val peList: List<Pe> = List(config.pes) { PeSimple(peMips) }
            HostSimple(config.ram, config.bandwidth, config.storage, peList).apply {
                setId(index.toLong())
                setVmScheduler(VmSchedulerTimeShared())
            }
        }

    private fun createVmRuntime(config: SimulationConfig): List<VmRuntime> {
        var nextId = 0L
        return config.hosts.flatMap { host ->
            host.vms.map { vm ->
                VmRuntime(
                    cloudSimId = nextId++,
                    config = vm,
                    hostName = host.name
                )
            }
        }
    }

    private fun createVms(vmRuntime: List<VmRuntime>): List<Vm> =
        vmRuntime.map { runtime ->
            VmSimple(runtime.cloudSimId, runtime.config.mips, runtime.config.pes.toLong()).apply {
                setRam(runtime.config.ram)
                setBw(runtime.config.bandwidth)
                setSize(runtime.config.storage)
                setCloudletScheduler(CloudletSchedulerTimeShared())
            }
        }

    private fun createCloudlets(cloudletConfigs: List<CloudletConfig>): List<Cloudlet> =
        cloudletConfigs.map { config ->
            CloudletSimple(config.length, config.pes, UtilizationModelFull()).apply {
                setId(config.id)
                setFileSize(config.fileSize)
                setOutputSize(config.outputSize)
                setUtilizationModelRam(UtilizationModelDynamic(0.20))
                setUtilizationModelBw(UtilizationModelDynamic(0.20))
            }
        }

    private fun buildResult(
        algorithm: LoadBalancingAlgorithm,
        finishedCloudlets: List<Cloudlet>,
        cloudletConfigs: Map<Long, CloudletConfig>,
        assignmentByCloudletId: Map<Long, VmRuntime>,
        hostMetrics: List<HostMetrics>
    ): SimulationResult {
        val responseTimes = finishedCloudlets.map { it.finishTime - it.arrivalTime }
        val executionTimes = finishedCloudlets.map { it.actualCpuTime }
        val makespan = finishedCloudlets.maxOfOrNull { it.finishTime } ?: 0.0
        val cloudletResults = finishedCloudlets.map { cloudlet ->
            val assignment = assignmentByCloudletId.getValue(cloudlet.id)
            CloudletExecutionResult(
                cloudletId = cloudlet.id,
                assignedVm = assignment.config.name,
                hostName = assignment.hostName,
                algorithmName = algorithm.name,
                startTime = cloudlet.execStartTime,
                finishTime = cloudlet.finishTime,
                executionTime = cloudlet.actualCpuTime,
                cloudletLength = cloudletConfigs.getValue(cloudlet.id).length
            )
        }

        return SimulationResult(
            algorithmName = algorithm.name,
            averageResponseTime = responseTimes.averageOrZero(),
            makespan = makespan,
            averageExecutionTime = executionTimes.averageOrZero(),
            averageCpuUtilization = hostMetrics.averageOf { it.cpuUtilization } * 100.0,
            averageRamUtilization = hostMetrics.averageOf { it.ramUtilization } * 100.0,
            loadBalanceIndex = calculateLoadBalanceIndex(hostMetrics),
            migrationDecisions = algorithm.decisionCount(),
            overloadedHosts = hostMetrics.count { it.overloaded },
            underloadedHosts = hostMetrics.count { it.underloaded },
            cloudletsFinished = finishedCloudlets.size,
            cloudletResults = cloudletResults
        )
    }

    private fun calculateLoadBalanceIndex(metrics: List<HostMetrics>): Double {
        if (metrics.isEmpty()) return 0.0
        val loads = metrics.map { it.loadIndex }
        val mean = loads.average()
        if (mean <= 0.0) return 100.0
        val deviation = sqrt(loads.sumOf { (it - mean).pow(2) } / loads.size)
        return (100.0 * (1.0 - deviation / max(0.01, mean))).coerceIn(0.0, 100.0)
    }

    private fun List<Double>.averageOrZero(): Double =
        if (isEmpty()) 0.0 else average()

    private fun List<HostMetrics>.averageOf(selector: (HostMetrics) -> Double): Double =
        if (isEmpty()) 0.0 else map(selector).average()
}

private data class VmRuntime(
    val cloudSimId: Long,
    val config: VmConfig,
    val hostName: String
)
