package com.hanafi.loadbalance.loadbalance_jetpack

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "loadbalance_jetpack",
    ) {
        App()
    }
}