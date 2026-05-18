package com.example.loadbalancing.domain.algorithms

import com.example.loadbalancing.domain.model.CloudletConfig
import com.example.loadbalancing.domain.model.SimulationConfig
import com.example.loadbalancing.domain.model.VmConfig
import kotlin.math.max

class WeightedResourceAllocationAlgorithm : AcademicMetricSupport() {
    override val name: String = "Weighted Resource Allocation"

    override fun selectVmForCloudlet(
        cloudlet: CloudletConfig,
        vmStates: List<VmLoadState>,
        config: SimulationConfig
    ): VmConfig {
        decisions++
        val viableStates = vmStates.filter { it.vm.pes >= cloudlet.pes }.ifEmpty { vmStates }
        val strongestVmMips = viableStates.maxOfOrNull { it.vm.totalMips } ?: 1.0

        return viableStates.minBy { state ->
            val candidate = estimateCandidateState(state, cloudlet)
            val totalWeight = max(0.01, config.cpuWeight + config.ramWeight + config.bandwidthWeight)
            val loadScore = (
                candidate.cpuLoad * config.cpuWeight +
                    candidate.ramLoad * config.ramWeight +
                    candidate.bandwidthLoad * config.bandwidthWeight
                ) / totalWeight
            val durationScore = cloudlet.length / max(1.0, state.vm.totalMips)
            val capacityBonus = state.vm.totalMips / strongestVmMips

            loadScore + durationScore * 0.08 - capacityBonus * 0.12
        }.vm
    }
}
