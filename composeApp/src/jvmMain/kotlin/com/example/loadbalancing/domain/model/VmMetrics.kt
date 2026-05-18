package com.example.loadbalancing.domain.model

data class VmMetrics(
    val vmId: Long,
    val hostId: Long,
    val assignedCloudlets: Int,
    val estimatedCpuLoad: Double,
    val estimatedRamLoad: Double
)
