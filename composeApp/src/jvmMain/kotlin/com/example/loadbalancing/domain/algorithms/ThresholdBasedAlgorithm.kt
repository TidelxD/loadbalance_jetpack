package com.example.loadbalancing.domain.algorithms

import com.example.loadbalancing.domain.model.CloudletConfig
import com.example.loadbalancing.domain.model.SimulationConfig
import com.example.loadbalancing.domain.model.VmConfig

class ThresholdBasedAlgorithm : AcademicMetricSupport() {
    override val name: String = "Threshold-Based Dynamic Algorithm"

    override fun selectVmForCloudlet(
        cloudlet: CloudletConfig,
        vmStates: List<VmLoadState>,
        config: SimulationConfig
    ): VmConfig {
        val viableStates = vmStates.filter { it.vm.pes >= cloudlet.pes }.ifEmpty { vmStates }
        val candidates = viableStates.map { estimateCandidateState(it, cloudlet) }
        val safeCandidates = candidates.filter {
            it.cpuLoad <= config.cpuUpperThreshold &&
                it.ramLoad <= config.ramUpperThreshold
        }

        if (safeCandidates.size != candidates.size) {
            decisions++
        }


        return (safeCandidates.ifEmpty { candidates })
            .minWith(
                compareBy<VmLoadState> { maxOf(it.cpuLoad, it.ramLoad) }
                    .thenBy { it.assignedCloudlets.size }
                    .thenBy { it.vm.name }
            )
            .vm
    }
}
