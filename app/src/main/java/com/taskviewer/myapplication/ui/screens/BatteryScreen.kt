package com.taskviewer.myapplication.ui.screens

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskviewer.myapplication.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BatteryScreen(onRamClick: () -> Unit = {}) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    var batteryInfo by remember { mutableStateOf(getBatteryInfo(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            batteryInfo = getBatteryInfo(context)
            delay(1000)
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
            BatteryTopBar(
                showMenu = showMenu,
                onMenuToggle = { showMenu = it },
                onRamClick = onRamClick
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Health and Source Cards
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BatteryStatusCard(
                    modifier = Modifier.weight(1f),
                    label = "BATTERY_HEALTH",
                    value = batteryInfo.health,
                    subLabel = "TECHNOLOGY",
                    subValue = batteryInfo.technology,
                    borderColor = NeonGreen.copy(alpha = 0.5f),
                    accentColor = NeonGreen
                )
                BatteryStatusCard(
                    modifier = Modifier.weight(1f),
                    label = "POWER_SOURCE",
                    value = batteryInfo.powerSource,
                    subLabel = "STATUS",
                    subValue = batteryInfo.status,
                    borderColor = ElectricOrange.copy(alpha = 0.5f),
                    accentColor = ElectricOrange
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Main Level Gauge
            BatteryLevelGauge(
                level = batteryInfo.level,
                voltage = batteryInfo.voltage,
                current = batteryInfo.current,
                status = batteryInfo.status
            )

            Spacer(modifier = Modifier.height(32.dp))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .border(1.dp, NeonGreen.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
                        .padding(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        "ENERGY_CORE_ACTIVE",
                        color = NeonGreen,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Bottom Info Cards
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InfoMiniCard(
                    modifier = Modifier.weight(1f),
                    label = "THERMAL_SENS",
                    value = "${batteryInfo.temperature}°C",
                    fraction = (batteryInfo.temperature / 60f).coerceIn(0f, 1f),
                    icon = { Icon(Icons.Default.FlashOn, null, tint = NeonGreen, modifier = Modifier.size(12.dp)) }
                )
                InfoMiniCard(
                    modifier = Modifier.weight(1f),
                    label = "CELL_SYNC",
                    value = "NOM",
                    subValue = "STABLE",
                    fraction = 0.8f,
                    icon = { Icon(Icons.Default.AcUnit, null, tint = ElectricOrange, modifier = Modifier.size(12.dp)) },
                    accentColor = ElectricOrange
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Log Stream
            LogStreamCard(batteryInfo.logs)
        }
    }
}

@Composable
fun BatteryTopBar(showMenu: Boolean, onMenuToggle: (Boolean) -> Unit, onRamClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D0D0D))
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp, 12.dp)
                .border(1.dp, ElectricOrange, RoundedCornerShape(2.dp))
                .padding(2.dp)
        ) {
            Text(">", color = ElectricOrange, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = "SYS-",
                color = ElectricOrange,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                lineHeight = 12.sp
            )
            Text(
                text = "MON:CORE_HUD",
                color = ElectricOrange,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                lineHeight = 12.sp
            )
        }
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

@Composable
fun BatteryStatusCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    subLabel: String,
    subValue: String,
    borderColor: Color,
    accentColor: Color
) {
    Box(
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(2.dp))
            .background(CardDark)
            .padding(12.dp)
    ) {
        Column {
            Text(label, color = accentColor, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(16.dp))
            Text(subLabel, color = accentColor, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subValue, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun BatteryLevelGauge(level: Int, voltage: Int, current: Int, status: String) {
    val animatedLevel by animateFloatAsState(targetValue = level.toFloat(), animationSpec = tween(1000), label = "level")
    
    val isCharging = (status == "CHARGING" || status == "CHARGING_FAST")
    val isFastCharging = status == "CHARGING_FAST"
    
    val infiniteTransition = rememberInfiniteTransition(label = "charging")
    
    // Dynamic speeds based on charging state
    val rotationDuration = if (isFastCharging) 1500 else 4000
    val flowDuration = if (isFastCharging) 600 else 1500
    val pulseDuration = if (isFastCharging) 500 else 1200

    val chargingRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(rotationDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val energyFlowRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(flowDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(pulseDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.size(240.dp)) {
            val strokeW = 12f
            val radius = size.width / 2f
            
            // Background track
            drawArc(
                color = Color(0xFF1A1A1A),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeW)
            )

            // Charging HUD Animations - ONLY IF isCharging is TRUE
            if (isCharging) {
                // Outer glow ring
                drawCircle(
                    color = if (isFastCharging) ElectricOrange.copy(alpha = 0.05f * pulseAlpha) else NeonGreen.copy(alpha = 0.05f),
                    radius = radius + 30f,
                    style = Stroke(width = 2f)
                )

                // Dual rotating orbital rings
                val ringColor = if (isFastCharging) ElectricOrange else NeonGreen
                drawArc(
                    color = ringColor.copy(alpha = 0.15f * pulseAlpha),
                    startAngle = chargingRotation,
                    sweepAngle = if (isFastCharging) 160f else 100f,
                    useCenter = false,
                    style = Stroke(width = strokeW + (if (isFastCharging) 14f else 8f), cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor.copy(alpha = 0.15f * pulseAlpha),
                    startAngle = chargingRotation + 180f,
                    sweepAngle = if (isFastCharging) 160f else 100f,
                    useCenter = false,
                    style = Stroke(width = strokeW + (if (isFastCharging) 14f else 8f), cap = StrokeCap.Round)
                )

                // Energy particles
                val particleCount = if (isFastCharging) 8 else 4
                for (i in 0 until particleCount) {
                    val angle = (energyFlowRotation + i * (360f / particleCount)) % 360f
                    val rad = Math.toRadians(angle.toDouble())
                    val dist = radius + (if (isFastCharging) 25f else 20f)
                    val p = center + Offset(cos(rad).toFloat() * dist, sin(rad).toFloat() * dist)
                    
                    val pColor = if (isFastCharging && i % 2 == 0) ElectricOrange else NeonGreen
                    drawCircle(pColor.copy(alpha = pulseAlpha), if (isFastCharging) 5f else 3f, p)
                    drawCircle(pColor.copy(alpha = 0.3f * pulseAlpha), if (isFastCharging) 12f else 8f, p)
                }

                // Fast Charging "Overdrive" arcs
                if (isFastCharging) {
                    for (i in 0 until 3) {
                        drawArc(
                            color = ElectricOrange.copy(alpha = 0.2f * pulseAlpha),
                            startAngle = (chargingRotation * 1.5f + i * 120f) % 360f,
                            sweepAngle = 20f,
                            useCenter = false,
                            style = Stroke(width = 2f)
                        )
                    }
                }
            }

            // Level arc
            val mainArcColor = if (isFastCharging) ElectricOrange else NeonGreen
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to mainArcColor.copy(alpha = 0.3f),
                    0.5f to mainArcColor.copy(alpha = if (isCharging) pulseAlpha else 1f),
                    1.0f to mainArcColor.copy(alpha = 0.3f)
                ),
                startAngle = -90f,
                sweepAngle = 360f * (animatedLevel / 100f),
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            // Energy Ticks
            for (i in 0 until 20) {
                val angle = i * (360f / 20f)
                val rad = Math.toRadians(angle.toDouble())
                val start = center + Offset(cos(rad).toFloat() * (radius - 28f), sin(rad).toFloat() * (radius - 28f))
                val end = center + Offset(cos(rad).toFloat() * (radius - 12f), sin(rad).toFloat() * (radius - 12f))
                
                val isHighlighted = isCharging && (if (isFastCharging) i % 2 == 0 else i % 4 == 0)
                val tickColor = if (isHighlighted) {
                    if (isFastCharging) ElectricOrange.copy(alpha = pulseAlpha) else NeonGreen.copy(alpha = pulseAlpha)
                } else {
                    ElectricOrange.copy(alpha = 0.3f)
                }
                drawLine(tickColor, start, end, if (isHighlighted) 4f else 2f)
            }
            
            // Critical indicator at top
            drawRoundRect(
                color = if (isCharging) (if (isFastCharging) ElectricOrange else NeonGreen).copy(alpha = pulseAlpha) else NeonGreen,
                topLeft = Offset(center.x - 12f, -4f),
                size = Size(24f, 8f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (isFastCharging) "OVERDRIVE_SYNC" else "CHARGE_LVL", 
                color = if (isFastCharging) ElectricOrange.copy(alpha = pulseAlpha) else NeonGreen.copy(alpha = if (isCharging) pulseAlpha else 1f), 
                fontSize = 10.sp, 
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(level.toString(), color = TextPrimary, fontSize = 64.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Text("%", color = NeonGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(bottom = 12.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VOLTAGE", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(String.format(Locale.getDefault(), "%,d mV", voltage), color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CURRENT", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text(String.format(Locale.getDefault(), "%,d mA", current), color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
fun InfoMiniCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    subValue: String? = null,
    fraction: Float,
    icon: @Composable () -> Unit,
    accentColor: Color = NeonGreen
) {
    Box(
        modifier = modifier
            .border(1.dp, CardDark, RoundedCornerShape(2.dp))
            .background(CardDark)
            .padding(12.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, color = accentColor, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                icon()
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                if (subValue != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(subValue, color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(5) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(if (i < (fraction * 5).toInt()) accentColor else Color(0xFF1A1A1A))
                    )
                }
            }
        }
    }
}

@Composable
fun LogStreamCard(logs: List<String>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .background(CardDark)
            .padding(16.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("LOG_STREAM_BAT", color = NeonGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Text("ID: BATT_01_A", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            }
            Spacer(modifier = Modifier.height(12.dp))
            logs.forEach { log ->
                Text(log, color = TextPrimary, fontSize = 9.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(vertical = 2.dp))
            }
        }
    }
}

data class BatteryData(
    val level: Int,
    val health: String,
    val powerSource: String,
    val status: String,
    val technology: String,
    val voltage: Int,
    val temperature: Float,
    val current: Int,
    val logs: List<String>
)

private val batteryLogs = mutableListOf<String>()

fun getBatteryInfo(context: Context): BatteryData {
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    val batteryStatus: Intent? = context.registerReceiver(null, filter)
    
    val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale.toFloat()).toInt() else 0

    val healthInt = batteryStatus?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
    val health = when (healthInt) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "GOOD"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "OVERHEAT"
        BatteryManager.BATTERY_HEALTH_DEAD -> "DEAD"
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "OVER_VOLTAGE"
        else -> "NOMINAL"
    }

    val plugged = batteryStatus?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: -1
    val powerSource = when (plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC_GRID"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB_INTERFACE"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "WIRELESS_LINK"
        else -> "INTERNAL_CELL"
    }

    val statusInt = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    
    // Fast charging detection (simplified, usually requires checking current/voltage)
    val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val currentNow = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) / 1000 // Convert to mA
    
    val status = when {
        // Android 16+ sticky broadcast fix: priority to physical connection
        plugged <= 0 -> "DISCHARGING"
        
        statusInt == BatteryManager.BATTERY_STATUS_CHARGING || 
        statusInt == BatteryManager.BATTERY_STATUS_FULL -> {
            // currentNow is positive when charging on most devices
            if (currentNow > 1500) "CHARGING_FAST" else "CHARGING"
        }
        else -> "DISCHARGING"
    }

    val technology = batteryStatus?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "LI-ION_NANO"
    val voltage = batteryStatus?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
    val temperature = (batteryStatus?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0f
    
    val time = SimpleDateFormat("[HH:mm:ss]", Locale.getDefault()).format(Date())
    val newLog = when(statusInt) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "$time AC_ADAPTER_IDENTIFIED: ${if (currentNow > 2000) "FAST" else "NORMAL"}"
        else -> "$time DISCHARGE_PROTOCOL_ACTIVE"
    }
    
    if (batteryLogs.isEmpty() || batteryLogs.last().substring(10) != newLog.substring(10)) {
        batteryLogs.add(newLog)
        if (batteryLogs.size > 4) batteryLogs.removeAt(0)
    }

    return BatteryData(
        level = batteryPct,
        health = health,
        powerSource = powerSource,
        status = status,
        technology = technology.uppercase().replace(" ", "_"),
        voltage = voltage,
        temperature = temperature,
        current = currentNow,
        logs = batteryLogs.reversed()
    )
}
