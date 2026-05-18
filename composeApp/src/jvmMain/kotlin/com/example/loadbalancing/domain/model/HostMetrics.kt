package com.example.loadbalancing.domain.model

data class HostMetrics(
    val hostId: Long,
    val hostName: String,
    val cpuUtilization: Double,
    val ramUtilization: Double,
    val bandwidthUtilization: Double,
    val loadIndex: Double,
    val vmCount: Int,
    val cloudletCount: Int,
    val overloaded: Boolean,
    val underloaded: Boolean
)
