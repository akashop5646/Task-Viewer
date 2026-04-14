package com.taskviewer.myapplication

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.taskviewer.myapplication.ui.screens.*
import com.taskviewer.myapplication.ui.theme.*
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request high refresh rate for smooth animations (90Hz, 120Hz, etc)
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        }
        
        val modes = display?.supportedModes
        val highRefreshMode = modes?.maxByOrNull { it.refreshRate }
        
        val params = window.attributes
        params.preferredDisplayModeId = highRefreshMode?.modeId ?: 0
        window.attributes = params

        enableEdgeToEdge()
        // Ensure content respects the status bar and notch area
        WindowCompat.setDecorFitsSystemWindows(window, true)

        setContent {
            TaskViewerTheme {
                var selectedNav by remember { mutableIntStateOf(0) }

                Surface(
                    modifier = Modifier.fillMaxSize().statusBarsPadding(),
                    color = DeepBlack
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Main content area
                        Box(modifier = Modifier.weight(1f)) {
                            when (selectedNav) {
                                0 -> SocScreen(onRamClick = { selectedNav = 5 })
                                1 -> DeviceScreen(onRamClick = { selectedNav = 5 })
                                2 -> SystemScreen(onRamClick = { selectedNav = 5 })
                                3 -> BatteryScreen(onRamClick = { selectedNav = 5 })
                                4 -> ThermalScreen(onRamClick = { selectedNav = 5 })
                                5 -> RamManagerScreen(onBack = { selectedNav = 0 })
                                else -> SocScreen(onRamClick = { selectedNav = 5 })
                            }
                        }

                        // Bottom navigation
                        BottomNavBar(
                            selectedIndex = if (selectedNav < 5) selectedNav else -1,
                            onSelect = { selectedNav = it }
                        )

                        // Navigation bar spacer
                        Spacer(
                            modifier = Modifier
                                .windowInsetsBottomHeight(WindowInsets.navigationBars)
                        )
                    }
                }
            }
        }
    }
}