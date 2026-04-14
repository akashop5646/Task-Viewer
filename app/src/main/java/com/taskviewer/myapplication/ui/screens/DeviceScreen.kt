package com.taskviewer.myapplication.ui.screens

import android.app.ActivityManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Wifi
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskviewer.myapplication.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DeviceScreen(onRamClick: () -> Unit = {}) {
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    
    // Uptime state
    var uptimeMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            uptimeMs = SystemClock.elapsedRealtime()
        }
    }
    
    val uptimeSeconds = (uptimeMs / 1000) % 60
    val uptimeMinutes = (uptimeMs / (1000 * 60)) % 60
    val uptimeHours = (uptimeMs / (1000 * 60 * 60))
    val uptimeStr = String.format(Locale.getDefault(), "%02d:%02d:%02d", uptimeHours, uptimeMinutes, uptimeSeconds)

    // Hardware Details
    val manufacturer = remember { Build.MANUFACTURER.uppercase(Locale.getDefault()) }
    val model = remember { Build.MODEL.uppercase(Locale.getDefault()) }
    
    // RAM and Memory stats
    val actManager = remember { context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager }
    val memInfo = ActivityManager.MemoryInfo()
    var availableRamGb by remember { mutableDoubleStateOf(0.0) }
    var totalRamGb by remember { mutableDoubleStateOf(0.0) }
    
    LaunchedEffect(Unit) {
        while(true) {
            actManager.getMemoryInfo(memInfo)
            totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
            availableRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)
            delay(2000)
        }
    }

    val usedRamGb = totalRamGb - availableRamGb
    val ramUsagePercent = if (totalRamGb > 0) (usedRamGb / totalRamGb).toFloat() else 0f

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
            // Top Bar
            DeviceTopBar(
                showMenu = showMenu,
                onMenuToggle = { showMenu = it },
                onRamClick = onRamClick
            )
            
            Spacer(modifier = Modifier.height(8.dp))

            // Core Architecture
            CoreArchitectureCard(
                vendor = manufacturer, 
                model = model, 
                totalRam = totalRamGb,
                usedRam = usedRamGb,
                ramUsagePercent = ramUsagePercent,
                onRamClick = onRamClick
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Hardware Status
            HardwareStatusCard(uptimeStr = uptimeStr)

            Spacer(modifier = Modifier.height(16.dp))

            // Display Parameters
            DisplayParametersCard(context = context)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Optical Array (Cameras + Storage)
            OpticalArrayCard(context = context)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Communication Chips
            CommunicationChipsCard(context = context)

            Spacer(modifier = Modifier.height(100.dp)) // Extra padding for bottom nav
        }
    }
}

@Composable
fun DeviceTopBar(showMenu: Boolean, onMenuToggle: (Boolean) -> Unit, onRamClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D0D0D))
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(NeonOrange.copy(alpha = alpha), RoundedCornerShape(4.dp))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "SYS-MON:TERMINAL",
            color = NeonOrange,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Box {
            IconButton(onClick = { onMenuToggle(true) }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = NeonOrange,
                    modifier = Modifier.size(20.dp)
                )
            }
            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { onMenuToggle(false) },
                modifier = Modifier.background(CardDark).border(1.dp, NeonOrange)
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
fun CoreArchitectureCard(vendor: String, model: String, totalRam: Double, usedRam: Double, ramUsagePercent: Float, onRamClick: () -> Unit = {}) {
    val socModel = remember { getSocModel() }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .border(1.dp, BorderGlow, RoundedCornerShape(8.dp))
            .background(CardDark, RoundedCornerShape(8.dp))
            .clickable { onRamClick() }
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "CORE.ARCHITECTURE.VISUALIZER",
                color = NeonGreen,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Animated Visualizer Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                // Background visualizer canvas
                val infiniteTransition = rememberInfiniteTransition(label = "circuit")
                val dashOffset by infiniteTransition.animateFloat(
                    initialValue = 0f, targetValue = 100f,
                    animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
                    label = "dash"
                )

                Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFF0F141E))) {
                    val w = size.width
                    val h = size.height
                    
                    // Grid
                    val gridColor = Color(0xFF1B2230)
                    for (i in 0..10) {
                        drawLine(gridColor, Offset(i * (w / 10), 0f), Offset(i * (w / 10), h), 1f)
                        drawLine(gridColor, Offset(0f, i * (h / 10)), Offset(w, i * (h / 10)), 1f)
                    }

                    // Circuit trace animation
                    val traceColor = NeonGreen.copy(alpha = 0.3f)
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), dashOffset)
                    drawRect(
                        color = traceColor,
                        topLeft = Offset(20f, 20f),
                        size = Size(w - 40f, h - 40f),
                        style = Stroke(width = 2f, pathEffect = pathEffect)
                    )
                }

                // Foreground labels
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        VisualizerLabelSmall(label = "SOC", value = socModel)
                        VisualizerLabelSmall(label = "MODEL", value = model)
                    }
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        val safeRamUsage = if (ramUsagePercent.isNaN()) 0f else ramUsagePercent
                        val animatedRam by animateFloatAsState(targetValue = safeRamUsage, label = "ram")
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(Color(0xFF2A2A2A), 0f, 360f, false, style = Stroke(8.dp.toPx()))
                                drawArc(NeonGreen, -90f, animatedRam * 360f, false, style = Stroke(8.dp.toPx()))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${(ramUsagePercent * 100).toInt()}%", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                Text("USED", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("SYSTEM MEMORY (RAM)", color = NeonGreen, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        Text("${String.format(Locale.US, "%.2f", usedRam)} / ${String.format(Locale.US, "%.2f", totalRam)} GB", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        VisualizerLabelSmall(label = "VENDOR", value = vendor)
                        VisualizerLabelSmall(label = "OS_VER", value = "Android ${Build.VERSION.RELEASE}")
                    }
                }
            }
        }
    }
}

@Composable
fun VisualizerLabelSmall(label: String, value: String) {
    Column(modifier = Modifier.background(DeepBlack.copy(alpha = 0.7f)).padding(4.dp)) {
        Text(label, color = NeonGreen, fontSize = 7.sp, fontFamily = FontFamily.Monospace)
        Text(value, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun HardwareStatusCard(uptimeStr: String) {
    val bootSequence = Build.BOOTLOADER.takeIf { it.isNotBlank() && it != "unknown" } ?: "UEFI_v4.2"
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .border(1.dp, BorderGlow, RoundedCornerShape(8.dp))
            .background(CardDark, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("HARDWARE_STATUS", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Box(modifier = Modifier.size(6.dp).clip(androidx.compose.foundation.shape.CircleShape).background(NeonGreen))
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("UPTIME", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text(uptimeStr, color = TextPrimary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
                Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(Color(0xFF2A2A2A))) {
                    Box(modifier = Modifier.fillMaxWidth(0.6f).fillMaxHeight().background(NeonGreen))
                }
            }
            
            StatusRow(label = "INTEGRITY", value = "NOMINAL", valueColor = NeonGreen)
            StatusRow(label = "BOOT_SEQUENCE", value = bootSequence, valueColor = TextPrimary)
            StatusRow(label = "ENCRYPTION", value = "AES-XTS 512", valueColor = TextPrimary)
            StatusRow(label = "KERNEL", value = System.getProperty("os.version") ?: "UNKNOWN", valueColor = TextMuted)
        }
    }
}

@Composable
fun StatusRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
        Text(value, color = valueColor, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DisplayParametersCard(context: Context) {
    val dm = context.resources.displayMetrics
    
    // Get real hardware resolution (bypassing display scaling)
    val windowManager = remember { context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager }
    val (realWidth, realHeight) = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val size = android.graphics.Point()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealSize(size)
            size.x to size.y
        }
    }

    // Physical PPI vs Logical DPI
    val physicalPpi = remember {
        if (dm.xdpi > 1 && dm.ydpi > 1) {
            ((dm.xdpi + dm.ydpi) / 2).roundToInt()
        } else {
            dm.densityDpi
        }
    }
    
    val refreshRate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        LocalView.current.display?.refreshRate?.roundToInt() ?: 60
    } else {
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay?.refreshRate?.roundToInt() ?: 60
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .border(1.dp, BorderGlow, RoundedCornerShape(8.dp))
            .background(CardDark, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Column {
            Text("DISPLAY.PARAMETERS", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("RESOLUTION", color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text("$realWidth × $realHeight", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("PHYSICAL DENSITY", color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Text("$physicalPpi ppi", color = NeonGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // animated refresh icon
                    val infiniteTransition = rememberInfiniteTransition(label = "rotate")
                    val rotation by infiniteTransition.animateFloat(
                        initialValue = 0f, targetValue = 360f,
                        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
                        label = "rot"
                    )
                    
                    Canvas(modifier = Modifier.size(16.dp)) {
                        rotate(rotation) {
                            drawArc(color = NeonGreen, startAngle = 30f, sweepAngle = 300f, useCenter = false, style = Stroke(2f))
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("REFRESH RATE", color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        Text("${refreshRate}Hz", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
                
                Box(modifier = Modifier.background(Color(0xFF1B2B1B), RoundedCornerShape(2.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                    Text("ADAPTIVE", color = NeonGreen, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OpticalArrayCard(context: Context) {
    // Camera manager
    val cameraManager = remember { context.getSystemService(Context.CAMERA_SERVICE) as CameraManager }
    var mainCamMp by remember { mutableStateOf<Int?>(null) }
    var frontCamMp by remember { mutableStateOf<Int?>(null) }
    
    LaunchedEffect(Unit) {
        try {
            val cameraIds = cameraManager.cameraIdList
            var maxBackMp = 0
            var maxFrontMp = 0
            
            for (id in cameraIds) {
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                
                // 1. Check standard configuration map for max size
                val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                val sizes = map?.getOutputSizes(android.graphics.ImageFormat.JPEG)
                val maxStandardSize = sizes?.maxByOrNull { it.width.toLong() * it.height.toLong() }
                
                // 2. Check high-res configuration map (Android 12+)
                var maxHighResSize: android.util.Size? = null
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val highResMap = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP_MAXIMUM_RESOLUTION)
                    maxHighResSize = highResMap?.getOutputSizes(android.graphics.ImageFormat.JPEG)?.maxByOrNull { it.width.toLong() * it.height.toLong() }
                }

                val finalWidth: Long
                val finalHeight: Long
                
                if (maxHighResSize != null && (maxHighResSize.width.toLong() * maxHighResSize.height.toLong() > (maxStandardSize?.width?.toLong() ?: 0) * (maxStandardSize?.height?.toLong() ?: 0))) {
                    finalWidth = maxHighResSize.width.toLong()
                    finalHeight = maxHighResSize.height.toLong()
                } else if (maxStandardSize != null) {
                    finalWidth = maxStandardSize.width.toLong()
                    finalHeight = maxStandardSize.height.toLong()
                } else {
                    val pixelArray = characteristics.get(CameraCharacteristics.SENSOR_INFO_PIXEL_ARRAY_SIZE)
                    finalWidth = pixelArray?.width?.toLong() ?: 0
                    finalHeight = pixelArray?.height?.toLong() ?: 0
                }

                if (finalWidth > 0) {
                    val mp = ((finalWidth * finalHeight) / 1_000_000.0).roundToInt()
                    if (facing == CameraCharacteristics.LENS_FACING_BACK) {
                        if (mp > maxBackMp) maxBackMp = mp
                    } else if (facing == CameraCharacteristics.LENS_FACING_FRONT) {
                        if (mp > maxFrontMp) maxFrontMp = mp
                    }
                }
            }
            mainCamMp = if (maxBackMp > 0) maxBackMp else 48
            frontCamMp = if (maxFrontMp > 0) maxFrontMp else 32
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Storage
    val statFs = remember { StatFs(Environment.getDataDirectory().path) }
    val totalStorageGb = remember { (statFs.totalBytes / (1024.0 * 1024.0 * 1024.0)).roundToInt() }
    val availableStorageGb = remember { (statFs.availableBytes / (1024.0 * 1024.0 * 1024.0)).roundToInt() }
    val usedStorageGb = totalStorageGb - availableStorageGb
    val storageFraction = if (totalStorageGb > 0) usedStorageGb.toFloat() / totalStorageGb.toFloat() else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .border(1.dp, BorderGlow, RoundedCornerShape(8.dp))
            .background(CardDark, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("OPTICAL.ARRAY_MATRIX", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Text("ARRAY_ID: CAM_SYS_01", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CameraLens(name = "LENS_01 (MAIN)", mp = mainCamMp ?: 108, spec = "f/1.8 WIDE")
                CameraLens(name = "LENS_02 (FRONT)", mp = frontCamMp ?: 32, spec = "f/2.2")
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("FLASH_STORAGE_INTEGRITY", color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                Text("${usedStorageGb}GB / ${totalStorageGb}GB", color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            }
            Spacer(modifier = Modifier.height(6.dp))
            StorageBar(fraction = storageFraction)
        }
    }
}

@Composable
fun CameraLens(name: String, mp: Int, spec: String) {
    Column {
        Text(name, color = NeonGreen, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text("${mp}MP", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text(spec, color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun StorageBar(fraction: Float) {
    val segments = 10
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        val filled = (fraction * segments).roundToInt()
        for (i in 0 until segments) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .background(if (i < filled) NeonGreen else Color(0xFF2A2A2A))
            )
        }
    }
}

@Composable
fun CommunicationChipsCard(context: Context) {
    val nfcAdapter = remember { NfcAdapter.getDefaultAdapter(context) }
    
    val wifiManager = remember { context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager }
    val bluetoothManager = remember { context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager }
    val bluetoothAdapter = bluetoothManager.adapter

    var nfcStatus by remember { mutableStateOf("UNSUPPORTED") }
    var wifiStatus by remember { mutableStateOf("INACTIVE") }
    var bluetoothStatus by remember { mutableStateOf("INACTIVE") }

    LaunchedEffect(Unit) {
        while (true) {
            nfcStatus = if (nfcAdapter != null) {
                if (nfcAdapter.isEnabled) "ACTIVE" else "INACTIVE"
            } else "UNSUPPORTED"

            wifiStatus = if (wifiManager.isWifiEnabled) "WI-FI ACTIVE" else "WI-FI INACTIVE"
            
            bluetoothStatus = if (bluetoothAdapter?.isEnabled == true) "BLUETOOTH ACTIVE" else "BLUETOOTH INACTIVE"
            
            delay(2000) // Update every 2 seconds
        }
    }

    val nfcColor = if (nfcStatus == "ACTIVE") NeonGreen else TextSecondary
    val wifiColor = if (wifiStatus == "WI-FI ACTIVE") NeonGreen else TextSecondary
    val bluetoothColor = if (bluetoothStatus == "BLUETOOTH ACTIVE") NeonGreen else TextSecondary

    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        // NFC
        CommBox(iconId = "NFC", title = "NFC_CHIP", value = nfcStatus, valueColor = nfcColor)
        Spacer(modifier = Modifier.height(8.dp))
        
        // WIFI
        CommBox(iconId = "WIFI", title = "PROTOCOL", value = wifiStatus, valueColor = wifiColor)
        Spacer(modifier = Modifier.height(8.dp))
        
        // BLUETOOTH
        CommBox(iconId = "BT", title = "RADIO_LINK", value = bluetoothStatus, valueColor = bluetoothColor)
    }
}

@Composable
fun CommBox(iconId: String, title: String, value: String, valueColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderGlow, RoundedCornerShape(8.dp))
            .background(CardDark, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            when (iconId) {
                "WIFI" -> Icon(Icons.Default.Wifi, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(20.dp))
                "BT" -> Icon(Icons.Default.Bluetooth, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(20.dp))
                else -> {
                    // Custom NFC Icon placeholder
                    Box(modifier = Modifier.size(20.dp).background(NeonGreen, RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
                        Text("N", color = DeepBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Text(value, color = valueColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}
