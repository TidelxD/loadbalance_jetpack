package com.example.loadbalancing.domain.model

import kotlin.random.Random

data class HostConfig(
    val name: String,
    val totalMips: Double,
    val pes: Int,
    val ram: Long,
    val bandwidth: Long,
    val storage: Long,
    val vms: List<VmConfig>
) {
    val usedMips: Double get() = vms.sumOf { it.totalMips }
    val usedPes: Int get() = vms.sumOf { it.pes }
    val usedRam: Long get() = vms.sumOf { it.ram }
    val usedBandwidth: Long get() = vms.sumOf { it.bandwidth }
    val usedStorage: Long get() = vms.sumOf { it.storage }

    val remainingMips: Double get() = totalMips - usedMips
    val remainingPes: Int get() = pes - usedPes
    val remainingRam: Long get() = ram - usedRam
    val remainingBandwidth: Long get() = bandwidth - usedBandwidth
    val remainingStorage: Long get() = storage - usedStorage

    fun validationErrors(): List<String> = buildList {
        if (usedMips > totalMips) add("VM CPU MIPS exceed host CPU capacity")
        if (usedPes > pes) add("VM PEs exceed host CPU cores")
        if (usedRam > ram) add("VM RAM exceeds host RAM")
        if (usedBandwidth > bandwidth) add("VM bandwidth exceeds host bandwidth")
        if (usedStorage > storage) add("VM storage exceeds host storage")
        if (vms.isEmpty()) add("Host must contain at least one VM")
    }
}

data class VmConfig(
    val name: String,
    val mips: Double,
    val pes: Int,
    val ram: Long,
    val bandwidth: Long,
    val storage: Long
) {
    val totalMips: Double get() = mips * pes
}

data class CloudletConfig(
    val id: Long,
    val length: Long,
    val pes: Int,
    val fileSize: Long,
    val outputSize: Long
)

data class SimulationConfig(
    val hosts: List<HostConfig> = defaultHosts(),
    val cloudlets: List<CloudletConfig> = defaultCloudlets(),
    val cpuUpperThreshold: Double = 0.80,
    val cpuLowerThreshold: Double = 0.30,
    val ramUpperThreshold: Double = 0.80,
    val ramLowerThreshold: Double = 0.30,
    val cpuWeight: Double = 0.50,
    val ramWeight: Double = 0.30,
    val bandwidthWeight: Double = 0.20
) {
    val isValid: Boolean get() = validationErrors().isEmpty()

    fun validationErrors(): List<String> = buildList {
        if (hosts.isEmpty()) add("At least one host is required")
        if (hosts.flatMap { it.vms }.isEmpty()) add("At least one VM is required")
        if (cloudlets.isEmpty()) add("At least one cloudlet is required")
        hosts.forEach { host ->
            host.validationErrors().forEach { add("${host.name}: $it") }
        }
    }
}

fun defaultHosts(): List<HostConfig> = listOf(
    HostConfig(
        name = "High performance host",
        totalMips = 64_000.0,
        pes = 16,
        ram = 65_536,
        bandwidth = 200_000,
        storage = 1_000_000,
        vms = listOf(
            VmConfig("HP-VM-1", 8_000.0, 4, 16_384, 50_000, 120_000),
            VmConfig("HP-VM-2", 6_000.0, 4, 12_288, 40_000, 100_000)
        )
    ),
    HostConfig(
        name = "Medium performance host",
        totalMips = 24_000.0,
        pes = 8,
        ram = 32_768,
        bandwidth = 120_000,
        storage = 700_000,
        vms = listOf(
            VmConfig("MP-VM-1", 4_000.0, 2, 8_192, 25_000, 80_000),
            VmConfig("MP-VM-2", 3_000.0, 2, 6_144, 20_000, 70_000)
        )
    ),
    HostConfig(
        name = "Low performance host",
        totalMips = 12_000.0,
        pes = 4,
        ram = 16_384,
        bandwidth = 60_000,
        storage = 400_000,
        vms = listOf(
            VmConfig("LP-VM-1", 2_000.0, 1, 4_096, 12_000, 50_000),
            VmConfig("LP-VM-2", 1_500.0, 1, 3_072, 10_000, 40_000)
        )
    )
)

fun defaultCloudlets(): List<CloudletConfig> =
    generateRandomWorkload(count = 36)

fun generateRandomInfrastructure(): List<HostConfig> {
    val random = Random(7)
    return listOf(
        HostConfig(
            name = "High performance host",
            totalMips = random.nextDouble(64_000.0, 80_001.0),
            pes = 16,
            ram = 65_536,
            bandwidth = 200_000,
            storage = 1_000_000,
            vms = listOf(
                VmConfig("HP-VM-1", random.nextDouble(7_000.0, 9_001.0), 4, 16_384, 50_000, 120_000),
                VmConfig("HP-VM-2", random.nextDouble(5_000.0, 6_501.0), 4, 12_288, 40_000, 100_000)
            )
        ),
        HostConfig(
            name = "Medium performance host",
            totalMips = random.nextDouble(24_000.0, 32_001.0),
            pes = 8,
            ram = 32_768,
            bandwidth = 120_000,
            storage = 700_000,
            vms = listOf(
                VmConfig("MP-VM-1", random.nextDouble(3_500.0, 5_001.0), 2, 8_192, 25_000, 80_000),
                VmConfig("MP-VM-2", random.nextDouble(2_500.0, 3_501.0), 2, 6_144, 20_000, 70_000)
            )
        ),
        HostConfig(
            name = "Low performance host",
            totalMips = random.nextDouble(10_000.0, 14_001.0),
            pes = 4,
            ram = 16_384,
            bandwidth = 60_000,
            storage = 400_000,
            vms = listOf(
                VmConfig("LP-VM-1", random.nextDouble(1_800.0, 2_501.0), 1, 4_096, 12_000, 50_000),
                VmConfig("LP-VM-2", random.nextDouble(1_200.0, 1_801.0), 1, 3_072, 10_000, 40_000)
            )
        )
    )
}

fun generateRandomWorkload(count: Int = 36): List<CloudletConfig> {
    val random = Random(42)
    return List(count) { index ->
        val length = when (index % 3) {
            0 -> random.nextLong(5_000, 20_001)
            1 -> random.nextLong(20_000, 60_001)
            else -> random.nextLong(60_000, 120_001)
        }
        CloudletConfig(
            id = index.toLong(),
            length = length,
            pes = if (length > 80_000) 2 else 1,
            fileSize = random.nextLong(300, 1_501),
            outputSize = random.nextLong(300, 1_501)
        )
    }
}
