package com.hanafi.loadbalance.loadbalance_jetpack

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return "Hello, ${platform.name}!"
    }
}