package com.example.loadbalancing.app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.loadbalancing.presentation.ui.screens.SimulationScreen
import com.example.loadbalancing.presentation.ui.theme.AppTheme

object DesktopApp {
    fun launch() = application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Cloud Load Balancing Simulation"
        ) {
            AppTheme {
                SimulationScreen()
            }
        }
    }
}
