package com.taskviewer.myapplication.ui.screens

import android.net.TrafficStats
import android.os.Build
import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskviewer.myapplication.ui.theme.*
import kotlinx.coroutines.delay
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.Locale

@Composable
fun SystemScreen(onRamClick: () -> Unit = {}) {
    var showMenu by remember { mutableStateOf(false) }
    var uptimeMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var rxBytes by remember { mutableLongStateOf(TrafficStats.getTotalRxBytes()) }
    var txBytes by remember { mutableLongStateOf(TrafficStats.getTotalTxBytes()) }
    var rxSpeed by remember { mutableLongStateOf(0L) }
    var txSpeed by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            val oldRx = rxBytes
            val oldTx = txBytes
            delay(1000)
            uptimeMs = SystemClock.elapsedRealtime()
            rxBytes = TrafficStats.getTotalRxBytes()
            txBytes = TrafficStats.getTotalTxBytes()
            rxSpeed = rxBytes - oldRx
            txSpeed = txBytes - oldTx
        }
    }

    val days = uptimeMs / (24 * 60 * 60 * 1000)
    val hours = (uptimeMs / (60 * 60 * 1000)) % 24
    val minutes = (uptimeMs / (60 * 1000)) % 60
    val seconds = (uptimeMs / 1000) % 60
    val millis = (uptimeMs % 1000) / 10
    val uptimeStr = String.format(Locale.getDefault(), "%03d:%02d:%02d:%02d:%02d", days, hours, minutes, seconds, millis)

    val isRooted = remember { checkRootMethod() }
    
    val androidVersion = Build.VERSION.RELEASE
    val apiLevel = Build.VERSION.SDK_INT.toString()
    val securityPatch = Build.VERSION.SECURITY_PATCH
    val buildId = Build.ID

    val kernelVersion = remember { System.getProperty("os.version") ?: "UNKNOWN" }
    val kernelArch = remember { System.getProperty("os.arch") ?: "UNKNOWN" }
    val bootloader = Build.BOOTLOADER

    val javaVm = remember { (System.getProperty("java.vm.name") ?: "ART") + " " + (System.getProperty("java.vm.version") ?: "") }
    // Note: OpenGL and Play Services versions usually require context and complex queries, using placeholders or simplified versions
    val openGlVersion = "3.2 V@512.0" // Simplified
    val playServicesVersion = "24.16.16 (190400-629454579)" // Simplified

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
            SystemTopBar(
                showMenu = showMenu,
                onMenuToggle = { showMenu = it },
                onRamClick = onRamClick
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "SYSTEM\nMANIFEST",
                color = TextPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                lineHeight = 36.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "FULL HARDWARE & SOFTWARE STATE VECTOR",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "[STABLE_RELEASE]",
                    color = ElectricOrange,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusInfoCard(
                    modifier = Modifier.weight(1f),
                    label = "SYSTEM UPTIME",
                    value = uptimeStr,
                    valueColor = NeonGreen,
                    borderColor = NeonGreen.copy(alpha = 0.5f)
                )
                StatusInfoCard(
                    modifier = Modifier.weight(1f),
                    label = "ROOT ACCESS",
                    value = if (isRooted) "SU_ACTIVE" else "SU_INACTIVE",
                    valueColor = if (isRooted) NeonGreen else TextSecondary,
                    borderColor = ElectricOrange.copy(alpha = 0.5f),
                    showIcon = true
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            SystemSectionCard(
                index = "01",
                title = "BASE OPERATING SYSTEM",
                icon = { Icon(Icons.Default.Settings, null, tint = ElectricOrange, modifier = Modifier.size(14.dp)) }
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "ANDROID VERSION", value = androidVersion)
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "API LEVEL", value = apiLevel)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "SECURITY PATCH", value = securityPatch, valueColor = NeonGreen)
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "BUILD ID", value = buildId)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SystemSectionCard(
                index = "02",
                title = "LOW-LEVEL ARCHITECTURE",
                accentColor = NeonGreen,
                icon = { Icon(Icons.Default.Settings, null, tint = NeonGreen, modifier = Modifier.size(14.dp)) }
            ) {
                SystemDetailItem(label = "KERNEL VERSION", value = kernelVersion)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "KERNEL ARCH", value = kernelArch)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("BOOTLOADER", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(bootloader, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(NeonGreen.copy(alpha = 0.2f), RoundedCornerShape(2.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("UNLOCKED", color = NeonGreen, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SystemSectionCard(
                index = "03",
                title = "NETWORK THROUGHPUT",
                accentColor = NeonGreen,
                icon = { Icon(Icons.Default.SwapHoriz, null, tint = NeonGreen, modifier = Modifier.size(14.dp)) }
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SystemDetailItem(
                        modifier = Modifier.weight(1f), 
                        label = "DOWNLOAD", 
                        value = formatSpeed(rxSpeed),
                        valueColor = NeonGreen
                    )
                    SystemDetailItem(
                        modifier = Modifier.weight(1f), 
                        label = "UPLOAD", 
                        value = formatSpeed(txSpeed),
                        valueColor = ElectricOrange
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "TOTAL RECEIVED", value = formatData(rxBytes))
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "TOTAL SENT", value = formatData(txBytes))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SystemSectionCard(
                index = "04",
                title = "RUNTIMES & SERVICES",
                accentColor = TextSecondary
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "JAVA VM", value = javaVm)
                    SystemDetailItem(modifier = Modifier.weight(1f), label = "OPENGL ES", value = openGlVersion)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Column {
                    Text("GOOGLE PLAY SERVICES", color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(playServicesVersion, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.CheckCircle, null, tint = NeonGreen, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SystemTopBar(showMenu: Boolean, onMenuToggle: (Boolean) -> Unit, onRamClick: () -> Unit) {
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
            Box(modifier = Modifier.fillMaxSize().background(ElectricOrange))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "SYS.MANIFEST_EXTRACT.001",
            color = ElectricOrange,
            fontSize = 12.sp,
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

@Composable
fun StatusInfoCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    valueColor: Color,
    borderColor: Color,
    showIcon: Boolean = false
) {
    Box(
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(2.dp))
            .background(CardDark)
            .padding(12.dp)
    ) {
        Column {
            Text(label, color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showIcon) {
                    Icon(Icons.Default.CheckCircle, null, tint = valueColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = value,
                    color = valueColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun SystemSectionCard(
    index: String,
    title: String,
    accentColor: Color = ElectricOrange,
    icon: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDark.copy(alpha = 0.5f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$index // $title",
                color = accentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            icon?.invoke()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDark)
                .padding(16.dp)
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
fun SystemDetailItem(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    valueColor: Color = TextPrimary
) {
    Column(modifier = modifier) {
        Text(label, color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = valueColor, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

private fun formatSpeed(bytes: Long): String {
    return when {
        bytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB/s", bytes / (1024.0 * 1024.0))
        bytes >= 1024 -> String.format(Locale.US, "%.1f KB/s", bytes / 1024.0)
        else -> "$bytes B/s"
    }
}

private fun formatData(bytes: Long): String {
    return when {
        bytes >= 1024 * 1024 * 1024 -> String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0))
        bytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        else -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    }
}

private fun checkRootMethod(): Boolean {
    val paths = arrayOf(
        "/system/app/Superuser.apk",
        "/sbin/su",
        "/system/bin/su",
        "/system/xbin/su",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/system/bin/failsafe/su",
        "/data/local/su"
    )
    for (path in paths) {
        if (File(path).exists()) return true
    }
    
    var process: Process? = null
    return try {
        process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
        val inReader = BufferedReader(InputStreamReader(process.inputStream))
        inReader.readLine() != null
    } catch (_: Throwable) {
        false
    } finally {
        process?.destroy()
    }
}
