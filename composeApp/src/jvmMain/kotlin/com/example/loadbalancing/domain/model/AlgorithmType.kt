package com.example.loadbalancing.domain.model

enum class AlgorithmType(val displayName: String) {
    THRESHOLD_BASED("Threshold-Based Dynamic Algorithm"),
    WEIGHTED_RESOURCE_ALLOCATION("Weighted Resource Allocation"),
    COMPARE_BOTH("Compare Both")
}
