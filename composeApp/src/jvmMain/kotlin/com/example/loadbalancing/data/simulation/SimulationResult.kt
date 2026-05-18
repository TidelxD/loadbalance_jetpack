package com.example.loadbalancing.data.simulation

data class SimulationResult(
    val algorithmName: String,
    val averageResponseTime: Double,
    val makespan: Double,
    val averageExecutionTime: Double,
    val averageCpuUtilization: Double,
    val averageRamUtilization: Double,
    val loadBalanceIndex: Double,
    val migrationDecisions: Int,
    val overloadedHosts: Int,
    val underloadedHosts: Int,
    val cloudletsFinished: Int,
    val cloudletResults: List<CloudletExecutionResult> = emptyList()
)

data class CloudletExecutionResult(
    val cloudletId: Long,
    val assignedVm: String,
    val hostName: String,
    val algorithmName: String,
    val startTime: Double,
    val finishTime: Double,
    val executionTime: Double,
    val cloudletLength: Long
)
