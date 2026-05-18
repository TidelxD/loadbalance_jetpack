package com.example.loadbalancing.domain.algorithms

import com.example.loadbalancing.domain.model.HostMetrics
import com.example.loadbalancing.domain.model.CloudletConfig
import com.example.loadbalancing.domain.model.HostConfig
import com.example.loadbalancing.domain.model.SimulationConfig
import com.example.loadbalancing.domain.model.VmConfig
import kotlin.math.max
import kotlin.math.min

abstract class AcademicMetricSupport : LoadBalancingAlgorithm {
    protected val assignedCloudletsByVm = mutableMapOf<String, MutableList<CloudletConfig>>()
    protected var decisions = 0

    override fun reset() {
        assignedCloudletsByVm.clear()
        decisions = 0
    }

    override fun registerCloudletAssignment(vm: VmConfig, cloudlet: CloudletConfig) {
        assignedCloudletsByVm.getOrPut(vm.name) { mutableListOf() }.add(cloudlet)
    }

    override fun decisionCount(): Int = decisions

    override fun vmStates(config: SimulationConfig): List<VmLoadState> =
        config.hosts.flatMap { host ->
            host.vms.map { vm ->
                val assigned = assignedCloudletsByVm[vm.name].orEmpty()
                buildVmState(vm, host, assigned)
            }
        }

    override fun calculateHostMetrics(
        vmStates: List<VmLoadState>,
        config: SimulationConfig
    ): List<HostMetrics> =
        config.hosts.mapIndexed { index, host ->
            val states = vmStates.filter { it.host.name == host.name }
            val cpu = states.weightedAverage { it.cpuLoad }
            val ram = states.weightedAverage { it.ramLoad }
            val bandwidth = states.weightedAverage { it.bandwidthLoad }
            val totalWeight = max(0.01, config.cpuWeight + config.ramWeight + config.bandwidthWeight)
            val loadIndex = (
                cpu * config.cpuWeight +
                    ram * config.ramWeight +
                    bandwidth * config.bandwidthWeight
                ) / totalWeight

            HostMetrics(
                hostId = index.toLong(),
                hostName = host.name,
                cpuUtilization = cpu,
                ramUtilization = ram,
                bandwidthUtilization = bandwidth,
                loadIndex = loadIndex.bounded(),
                vmCount = states.size,
                cloudletCount = states.sumOf { it.assignedCloudlets.size },
                overloaded = cpu > config.cpuUpperThreshold || ram > config.ramUpperThreshold,
                underloaded = cpu < config.cpuLowerThreshold && ram < config.ramLowerThreshold
            )
        }

    protected fun estimateCandidateState(vmState: VmLoadState, cloudlet: CloudletConfig): VmLoadState =
        buildVmState(vmState.vm, vmState.host, vmState.assignedCloudlets + cloudlet)

    protected fun buildVmState(
        vm: VmConfig,
        host: HostConfig,
        assignedCloudlets: List<CloudletConfig>
    ): VmLoadState {
        val work = assignedCloudlets.sumOf { it.length.toDouble() * it.pes }
        val totalVmMips = max(1.0, vm.totalMips)
        val estimatedWorkTime = work / totalVmMips


        val cpuLoad = (work / (totalVmMips * 45.0)).bounded()
        val ramPressure = assignedCloudlets.sumOf { it.fileSize + it.outputSize }.toDouble() / max(1.0, vm.ram.toDouble())
        val ramLoad = (ramPressure * 0.65 + assignedCloudlets.size * 0.025).bounded()
        val bwPressure = assignedCloudlets.sumOf { it.outputSize }.toDouble() / max(1.0, vm.bandwidth.toDouble())
        val bandwidthLoad = (bwPressure * 0.80 + assignedCloudlets.size * 0.018).bounded()

        return VmLoadState(
            vm = vm,
            host = host,
            assignedCloudlets = assignedCloudlets,
            cpuLoad = cpuLoad,
            ramLoad = ramLoad,
            bandwidthLoad = bandwidthLoad,
            estimatedWorkTime = estimatedWorkTime
        )
    }

    protected fun Double.bounded(): Double = min(1.0, max(0.0, this))

    private fun List<VmLoadState>.weightedAverage(selector: (VmLoadState) -> Double): Double {
        if (isEmpty()) return 0.0
        val totalCapacity = sumOf { it.vm.totalMips }.coerceAtLeast(1.0)
        return sumOf { selector(it) * it.vm.totalMips } / totalCapacity
    }
}
