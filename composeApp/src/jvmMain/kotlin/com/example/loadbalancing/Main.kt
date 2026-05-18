package com.example.loadbalancing

import com.example.loadbalancing.app.DesktopApp
import com.example.loadbalancing.data.simulation.CloudSimulationRunner
import com.example.loadbalancing.domain.model.SimulationConfig
import com.example.loadbalancing.data.simulation.SimulationResult
import com.example.loadbalancing.utils.FormatUtils
import ch.qos.logback.classic.Level
import org.cloudsimplus.util.Log

fun main(args: Array<String>) {
    Log.setLevel(Level.ERROR)

    val config = SimulationConfig()
    val runner = CloudSimulationRunner()

    println("========================================")
    println("Cloud Load Balancing Simulation")
    println("========================================")
    printConfiguration(config)

    val results = runner.runComparison(config) { message -> println(message) }
    results.forEach(::printResult)
    printComparison(results)

    if ("--console-only" !in args) {
        DesktopApp.launch()
    }
}

private fun printConfiguration(config: SimulationConfig) {
    println()
    println("Simulation configuration:")
    println("Hosts: ${config.hosts.size}")
    println("VMs: ${config.hosts.sumOf { it.vms.size }}")
    println("Cloudlets: ${config.cloudlets.size}")
    println("CPU Threshold: ${FormatUtils.percent(config.cpuUpperThreshold * 100)}")
    println("RAM Threshold: ${FormatUtils.percent(config.ramUpperThreshold * 100)}")
    println()
}

private fun printResult(result: SimulationResult) {
    println("========================================")
    println("Algorithm: ${result.algorithmName}")
    println("========================================")
    println("Results:")
    println("Average Response Time: ${FormatUtils.number(result.averageResponseTime)}")
    println("Makespan: ${FormatUtils.number(result.makespan)}")
    println("Average Execution Time: ${FormatUtils.number(result.averageExecutionTime)}")
    println("Average CPU Utilization: ${FormatUtils.percent(result.averageCpuUtilization)}")
    println("Average RAM Utilization: ${FormatUtils.percent(result.averageRamUtilization)}")
    println("Load Balance Index: ${FormatUtils.number(result.loadBalanceIndex)}")
    println("VM Migration/Reassignment Decisions: ${result.migrationDecisions}")
    println("Overloaded Hosts Detected: ${result.overloadedHosts}")
    println("Underloaded Hosts Detected: ${result.underloadedHosts}")
    println("Finished Cloudlets: ${result.cloudletsFinished}")
    println()
}

private fun printComparison(results: List<SimulationResult>) {
    println("Comparison table:")
    println(
        "%-38s %-16s %-12s %-18s %-18s %-14s".format(
            "Algorithm",
            "Response Time",
            "Makespan",
            "CPU Utilization",
            "RAM Utilization",
            "Load Balance"
        )
    )
    results.forEach { result ->
        println(
            "%-38s %-16s %-12s %-18s %-18s %-14s".format(
                result.algorithmName.take(37),
                FormatUtils.number(result.averageResponseTime),
                FormatUtils.number(result.makespan),
                FormatUtils.percent(result.averageCpuUtilization),
                FormatUtils.percent(result.averageRamUtilization),
                FormatUtils.number(result.loadBalanceIndex)
            )
        )
    }
    println()
}
