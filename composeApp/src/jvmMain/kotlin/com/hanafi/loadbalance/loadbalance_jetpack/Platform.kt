package com.hanafi.loadbalance.loadbalance_jetpack

class JVMPlatform {
    val name: String = "Java ${System.getProperty("java.version")}"
}

fun getPlatform() = JVMPlatform()