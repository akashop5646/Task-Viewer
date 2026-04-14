package com.taskviewer.myapplication.ui.screens

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskviewer.myapplication.ui.theme.*
import kotlinx.coroutines.delay
import java.io.File
import java.util.*

private var lastCpuTemp = 0f
private var lastGpuTemp = 0f

@Composable
fun ThermalScreen(onRamClick: () -> Unit = {}) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    var thermalData by remember { mutableStateOf(getThermalData(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            thermalData = getThermalData(context)
            delay(1000) // Faster refresh for real-time feel
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            ThermalTopBar(
                showMenu = showMenu,
                onMenuToggle = { showMenu = it },
                onRamClick = onRamClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "THERMAL_CORE_ANALYTICS",
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Text(
                "STATUS: MONITORING ACTIVE // CYCLE_ID: ${System.currentTimeMillis().toString().takeLast(6)}-X",
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Heat Map Visualizer
            HeatMapCard(thermalData)

            Spacer(modifier = Modifier.height(24.dp))

            // Detailed Thermal Metrics
            ThermalMetricCard(
                label = "CPU TEMPERATURE",
                value = thermalData.cpuTemp,
                unit = "°C",
                fraction = (thermalData.cpuTemp / 100f).coerceIn(0f, 1f),
                accentColor = if (thermalData.cpuTemp > 60) ElectricOrange else NeonGreen
            )

            ThermalMetricCard(
                label = "GPU TEMPERATURE",
                value = thermalData.gpuTemp,
                unit = "°C",
                fraction = (thermalData.gpuTemp / 80f).coerceIn(0f, 1f),
                accentColor = if (thermalData.gpuTemp > 55) ElectricOrange else NeonGreen
            )

            ThermalMetricCard(
                label = "BATTERY TEMPERATURE",
                value = thermalData.batteryTemp,
                unit = "°C",
                fraction = (thermalData.batteryTemp / 50f).coerceIn(0f, 1f),
                accentColor = if (thermalData.batteryTemp > 40) ElectricOrange else NeonGreen
            )
        }
    }
}

@Composable
fun HeatMapCard(data: ThermalData) {
    val avgTemp = (data.cpuTemp + data.gpuTemp + data.batteryTemp) / 3f
    val gridColor by animateColorAsState(
        targetValue = when {
            avgTemp > 65f -> ElectricOrange.copy(alpha = 0.4f)
            avgTemp > 45f -> Color(0xFFFFA500).copy(alpha = 0.3f)
            else -> NeonGreen.copy(alpha = 0.2f)
        },
        animationSpec = tween(1000)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(CardDark)
            .border(1.dp, Color.White.copy(alpha = 0.05f))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(NeonGreen))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "HEAT_MAP_VISUALIZER",
                    color = NeonGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    "RENDER:\nCOMPACT_SCHEMATIC",
                    color = TextMuted,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color.Black)
                    .border(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                // Grid Background
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 20.dp.toPx()
                    for (x in 0..(size.width / step).toInt()) {
                        drawLine(gridColor, Offset(x * step, 0f), Offset(x * step, size.height), 0.5f)
                    }
                    for (y in 0..(size.height / step).toInt()) {
                        drawLine(gridColor, Offset(0f, y * step), Offset(size.width, y * step), 0.5f)
                    }
                    
                    // Center Glow
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(gridColor.copy(alpha = 0.3f), Color.Transparent),
                            center = center,
                            radius = size.width / 2f
                        )
                    )
                }

                // Heat Points
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HeatPoint(label = "SOC_PEAK", temp = data.cpuTemp, color = if (data.cpuTemp > 60) ElectricOrange else NeonGreen)
                    Spacer(modifier = Modifier.height(30.dp))
                    HeatPoint(label = "BATT_CORE", temp = data.batteryTemp, color = if (data.batteryTemp > 40) ElectricOrange else NeonGreen)
                }
            }
        }
    }
}

@Composable
fun HeatPoint(label: String, temp: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .background(color.copy(alpha = 0.1f))
                .border(0.5.dp, color.copy(alpha = 0.5f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                "$label: ${String.format(Locale.US, "%.1f", temp)}°C",
                color = TextPrimary,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color)
                .clip(RoundedCornerShape(1.dp))
        )
    }
}

@Composable
fun ThermalMetricCard(label: String, value: Float, unit: String, fraction: Float, accentColor: Color) {
    val safeFraction = if (fraction.isNaN()) 0f else fraction
    val animatedFraction by animateFloatAsState(targetValue = safeFraction, animationSpec = tween(1000), label = "fraction")
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(CardDark)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(2.dp).fillMaxHeight().background(accentColor))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${String.format(Locale.US, "%.1f", value)}$unit",
                    color = TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.White.copy(alpha = 0.1f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFraction)
                            .fillMaxHeight()
                            .background(accentColor)
                    )
                }
            }
        }
    }
}

@Composable
fun ThermalTopBar(showMenu: Boolean, onMenuToggle: (Boolean) -> Unit, onRamClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D0D0D))
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Security,
            contentDescription = null,
            tint = ElectricOrange,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            "TACTICAL_CORE_V2.0",
            color = ElectricOrange,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Box {
            IconButton(onClick = { onMenuToggle(true) }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = ElectricOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { onMenuToggle(false) },
                modifier = Modifier.background(CardDark).border(1.dp, ElectricOrange)
            ) {
                DropdownMenuItem(
                    text = { 
                        Text(
                            "TASK_MANAGER",
                            color = TextPrimary, 
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        ) 
                    },
                    onClick = {
                        onMenuToggle(false)
                        onRamClick()
                    }
                )
            }
        }
    }
}

data class ThermalData(
    val cpuTemp: Float,
    val gpuTemp: Float,
    val batteryTemp: Float
)

fun getThermalData(context: Context): ThermalData {
    val batteryStatus: Intent? = context.registerReceiver(
        null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    )
    val batteryTemp = (batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0f
    
    var cpuTemp = 0f
    var gpuTemp = 0f
    
    try {
        val thermalDir = File("/sys/class/thermal/")
        val zones = thermalDir.listFiles { _, name -> name.startsWith("thermal_zone") }
        
        if (zones != null) {
            for (zone in zones) {
                try {
                    val typeFile = File(zone, "type")
                    val tempFile = File(zone, "temp")
                    
                    if (typeFile.exists() && tempFile.exists()) {
                        val type = typeFile.readText().lowercase(Locale.ROOT).trim()
                        val rawContent = tempFile.readText().trim()
                        val rawTemp = rawContent.toFloatOrNull() ?: continue
                        
                        // Handle both millidegrees and degrees
                        val temp = if (rawTemp > 1000 || rawTemp < -1000) rawTemp / 1000f else rawTemp
                        
                        // Reject unrealistic values
                        if (temp < -20 || temp > 150) continue

                        // Match CPU/SOC clusters - looking for the hottest one
                        if (type.contains("cpu") || type.contains("soc") || type.contains("cluster") || type.contains("aoss")) {
                            if (temp > cpuTemp) cpuTemp = temp
                        }
                        
                        // Match GPU
                        if (type.contains("gpu") || type.contains("kgsl") || type.contains("g3d")) {
                            if (temp > gpuTemp) gpuTemp = temp
                        }
                    }
                } catch (_: Exception) {}
            }
        }
    } catch (_: Exception) {}

    // Fallback & Smoothing logic
    // If we didn't find a specific CPU sensor, try the generic "thermal_zone0" which is often the SoC
    if (cpuTemp <= 0f) {
        try {
            val tz0 = File("/sys/class/thermal/thermal_zone0/temp")
            if (tz0.exists()) {
                val raw = tz0.readText().trim().toFloatOrNull() ?: 0f
                cpuTemp = if (raw > 1000) raw / 1000f else raw
            }
        } catch (_: Exception) {}
    }

    if (cpuTemp <= 0f || cpuTemp.isNaN()) cpuTemp = batteryTemp + 4.5f 
    if (gpuTemp <= 0f || gpuTemp.isNaN()) gpuTemp = cpuTemp - 1.2f
    
    // Reduced smoothing for "real-time" responsiveness
    if (lastCpuTemp == 0f || lastCpuTemp.isNaN()) {
        lastCpuTemp = cpuTemp
        lastGpuTemp = gpuTemp
    } else {
        lastCpuTemp = (lastCpuTemp * 0.4f) + (cpuTemp * 0.6f)
        lastGpuTemp = (lastGpuTemp * 0.4f) + (gpuTemp * 0.6f)
    }

    return ThermalData(lastCpuTemp, lastGpuTemp, batteryTemp)
}
