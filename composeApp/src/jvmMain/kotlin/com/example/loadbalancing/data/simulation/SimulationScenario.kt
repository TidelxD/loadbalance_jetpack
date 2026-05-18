package com.example.loadbalancing.data.simulation

import com.example.loadbalancing.domain.model.AlgorithmType
import com.example.loadbalancing.domain.model.SimulationConfig

data class SimulationScenario(
    val algorithmType: AlgorithmType,
    val config: SimulationConfig = SimulationConfig()
)
