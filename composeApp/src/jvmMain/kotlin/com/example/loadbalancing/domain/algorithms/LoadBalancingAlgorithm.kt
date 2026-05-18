package com.example.loadbalancing.domain.algorithms

import com.example.loadbalancing.domain.model.HostMetrics
import com.example.loadbalancing.domain.model.CloudletConfig
import com.example.loadbalancing.domain.model.HostConfig
import com.example.loadbalancing.domain.model.SimulationConfig
import com.example.loadbalancing.domain.model.VmConfig

data class VmLoadState(
    val vm: VmConfig,
    val host: HostConfig,
    val assignedCloudlets: List<CloudletConfig>,
    val cpuLoad: Double,
    val ramLoad: Double,
    val bandwidthLoad: Double,
    val estimatedWorkTime: Double
)

interface LoadBalancingAlgorithm {
    val name: String

    fun reset()

    fun selectVmForCloudlet(
        cloudlet: CloudletConfig,
        vmStates: List<VmLoadState>,
        config: SimulationConfig
    ): VmConfig

    fun calculateHostMetrics(
        vmStates: List<VmLoadState>,
        config: SimulationConfig
    ): List<HostMetrics>

    fun registerCloudletAssignment(vm: VmConfig, cloudlet: CloudletConfig)

    fun vmStates(config: SimulationConfig): List<VmLoadState>

    fun decisionCount(): Int
}
