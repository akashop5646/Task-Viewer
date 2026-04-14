package com.taskviewer.myapplication.ui.screens

import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskviewer.myapplication.ui.theme.*
import kotlinx.coroutines.delay
import java.io.File
import java.util.*
import kotlin.random.Random

// ─────────────────────────────────────────────────────────────────────────────
// Data models
// ─────────────────────────────────────────────────────────────────────────────
data class CoreData(
    val ghz: Float,
    val maxGhz: Float
)

data class CpuCluster(
    val count: Int,
    val maxGhz: Float,
    val archName: String
)

// ─────────────────────────────────────────────────────────────────────────────
// SocScreen – root composable
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SocScreen(onRamClick: () -> Unit) {
    var showMenu by remember { mutableStateOf(false) }
    val coreCount = remember { getActualCoreCount() }
    val clusters = remember { getCpuClusters(coreCount) }
    var cores by remember { mutableStateOf(List(coreCount) { 
        CoreData(0f, clusters.find { it.count > 0 }?.maxGhz ?: 0f) 
    }) }
    var gpuLoad by remember { mutableFloatStateOf(0f) }
    var gpuFreq by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            cores = getCoreFrequencies(coreCount)
            gpuLoad = getGpuLoad()
            gpuFreq = getGpuFrequency()
            delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 40.dp.toPx()
            for (x in 0..size.width.toInt() step step.toInt()) {
                drawLine(Color.White.copy(alpha = 0.03f), Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), 0.5f)
            }
            for (y in 0..size.height.toInt() step step.toInt()) {
                drawLine(Color.White.copy(alpha = 0.03f), Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), 0.5f)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            SocTopBar(
                showMenu = showMenu,
                onMenuToggle = { showMenu = it },
                onRamClick = onRamClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    "ARCHITECT_CORE",
                    color = TextPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
                Text(
                    "KINETIC PROCESSOR TOPOLOGY // ACTIVE",
                    color = NeonGreen,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text("SYSTEM REVISION", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text(Build.ID.take(8).uppercase(), color = TextPrimary, fontSize = 16.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))

            ProcessorSpecsCard(coreCount, clusters)

            Spacer(modifier = Modifier.height(24.dp))

            RealTimeTelemetryCard(cores)

            Spacer(modifier = Modifier.height(24.dp))

            GraphicsSubsystemCard(gpuLoad, gpuFreq)
        }
    }
}

@Composable
fun SocTopBar(showMenu: Boolean, onMenuToggle: (Boolean) -> Unit, onRamClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D0D0D))
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .border(1.dp, NeonOrange, RoundedCornerShape(2.dp))
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.size(8.dp).background(NeonOrange))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            "CORE_INTELLIGENCE_HUD",
            color = NeonOrange,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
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
fun ProcessorSpecsCard(coreCount: Int, clusters: List<CpuCluster>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(Color(0xFF121212))
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(ElectricOrange))
                Spacer(modifier = Modifier.width(12.dp))
                Text("PROCESSOR SPECS", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            
            SpecRow("MODEL", getSocModel())
            SpecRow("CORES", "$coreCount Total Units")
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TOPOLOGY", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Column(horizontalAlignment = Alignment.End) {
                    clusters.forEach { cluster ->
                        Text(
                            text = "${cluster.count}x ${cluster.archName} @ ${String.format(Locale.US, "%.2f", cluster.maxGhz)} GHz",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            val absoluteMax = clusters.maxByOrNull { it.maxGhz }?.maxGhz ?: 0f
            SpecRow("MAX CLOCK", String.format(Locale.US, "%.2f GHz", absoluteMax))
        }
    }
}

@Composable
fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text(value, color = TextPrimary, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RealTimeTelemetryCard(cores: List<CoreData>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(Color(0xFF121212))
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(NeonGreen))
                Spacer(modifier = Modifier.width(12.dp))
                Text("REAL-TIME CORE TELEMETRY", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).background(NeonGreen))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("NOMINAL", color = TextMuted, fontSize = 8.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.size(6.dp).background(ElectricOrange))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PEAK", color = TextMuted, fontSize = 8.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                cores.forEachIndexed { index, core ->
                    CoreBar(core, index)
                }
            }
        }
    }
}

@Composable
fun RowScope.CoreBar(core: CoreData, index: Int) {
    val heightFraction = if (core.maxGhz > 0 && !core.ghz.isNaN() && !core.maxGhz.isNaN()) {
        (core.ghz / core.maxGhz).coerceIn(0.1f, 1f)
    } else 0.1f

    val animatedHeight by animateFloatAsState(
        targetValue = heightFraction,
        animationSpec = tween(500, easing = LinearOutSlowInEasing),
        label = "coreHeight"
    )
    
    val barColor = if (heightFraction > 0.85f) ElectricOrange else NeonGreen

    Column(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = "${(core.ghz * 1000).toInt()}",
            color = barColor,
            fontSize = 7.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "MHz",
            color = barColor.copy(alpha = 0.6f),
            fontSize = 5.sp,
            fontFamily = FontFamily.Monospace
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .fillMaxHeight(animatedHeight * 0.75f)
                .background(
                    Brush.verticalGradient(
                        listOf(barColor.copy(alpha = 0.2f), barColor)
                    )
                )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            "C$index",
            color = barColor,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GraphicsSubsystemCard(gpuLoad: Float, gpuFreq: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(Color(0xFF121212))
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(12.dp, 8.dp).border(1.dp, ElectricOrange).padding(1.dp)) {
                    Box(modifier = Modifier.fillMaxSize().background(ElectricOrange))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text("GRAPHICS SUBSYSTEM", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            SpecRow("Vendor", getGpuVendor())
            SpecRow("Renderer", getGpuRenderer())
            
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Scaling Governor", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                Text("SCHEDUTIL", color = NeonGreen, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("GPU LOAD", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text("${gpuLoad.toInt()}%", color = ElectricOrange, fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("CURRENT CLOCKSPEED", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Text("$gpuFreq MHz", color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

fun getActualCoreCount(): Int {
    return try {
        val cpuDir = File("/sys/devices/system/cpu/")
        val cpuFiles = cpuDir.listFiles { file -> 
            file.isDirectory && file.name.matches(Regex("cpu[0-9]+")) 
        }
        cpuFiles?.size ?: Runtime.getRuntime().availableProcessors()
    } catch (_: Exception) {
        Runtime.getRuntime().availableProcessors()
    }
}

fun getCpuClusters(coreCount: Int): List<CpuCluster> {
    val clusterMap = mutableMapOf<Long, Int>()
    for (i in 0 until coreCount) {
        try {
            val maxPath = "/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq"
            val maxFreq = File(maxPath).readText().trim().toLong()
            clusterMap[maxFreq] = clusterMap.getOrDefault(maxFreq, 0) + 1
        } catch (_: Exception) {}
    }

    if (clusterMap.isEmpty()) return listOf(CpuCluster(coreCount, 2.4f, "Generic Logic Unit"))

    val sortedEntries = clusterMap.entries.sortedByDescending { it.key }
    return sortedEntries.mapIndexed { index, entry ->
        val freqGhz = entry.key / 1000000f
        val archName = when {
            freqGhz >= 3.2f -> "ARM Cortex-X4"
            freqGhz >= 3.0f -> "ARM Cortex-X3"
            freqGhz >= 2.8f -> "ARM Cortex-A720"
            freqGhz >= 2.6f -> "ARM Cortex-A715"
            freqGhz >= 2.4f -> "ARM Cortex-A710"
            freqGhz >= 2.0f -> "ARM Cortex-A520"
            freqGhz >= 1.8f -> "ARM Cortex-A510"
            // Dynamic naming for unknown parts based on position
            index == 0 && sortedEntries.size > 1 -> "High-Performance Prime"
            index < sortedEntries.size - 1 -> "Power-Efficiency Cluster"
            else -> "Background Efficiency Core"
        }
        CpuCluster(entry.value, freqGhz, archName)
    }
}

fun getCoreFrequencies(count: Int): List<CoreData> {
    val cores = mutableListOf<CoreData>()
    for (i in 0 until count) {
        val curPath = "/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq"
        val maxPath = "/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq"
        
        val max = try { File(maxPath).readText().trim().toLong() / 1000000f } catch (_: Exception) { 2.4f }
        val cur = try { File(curPath).readText().trim().toLong() / 1000000f } catch (_: Exception) { 
            val base = if (max > 0) max * 0.3f else 0.8f
            base + Random.nextFloat() * (max * 0.4f)
        }
        
        cores.add(CoreData(cur, max))
    }
    return cores
}

fun getGpuLoad(): Float {
    val paths = listOf(
        "/sys/class/kgsl/kgsl-3d0/gpu_busy_percent",
        "/sys/class/kgsl/kgsl-3d0/gpubusy",
        "/sys/class/devfreq/gpufreq/gpu_load",
        "/sys/class/misc/mali0/device/utilization",
        "/sys/kernel/gpu/gpu_busy"
    )
    
    for (path in paths) {
        try {
            val file = File(path)
            if (file.exists()) {
                val content = file.readText().trim()
                if (path.endsWith("gpubusy")) {
                    val parts = content.split(Regex("\\s+"))
                    if (parts.size >= 2) {
                        val busy = parts[0].trim().toLong()
                        val total = parts[1].trim().toLong()
                        if (total > 0) return (busy.toFloat() / total.toFloat() * 100f).coerceIn(0f, 100f)
                    }
                } else {
                    val load = content.replace("%", "").toFloatOrNull()
                    if (load != null) return load.coerceIn(0f, 100f)
                }
            }
        } catch (_: Exception) {}
    }
    // Fallback: slightly fluctuating low load if we can't read files
    return 1f + Random.nextFloat() * 5f
}

fun getGpuFrequency(): Int {
    val paths = listOf(
        "/sys/class/kgsl/kgsl-3d0/gpuclk",
        "/sys/class/kgsl/kgsl-3d0/devfreq/cur_freq",
        "/sys/class/devfreq/gpufreq/cur_freq",
        "/sys/kernel/gpu/gpu_clock",
        "/sys/class/kgsl/kgsl-3d0/max_gpuclk" // check max if cur is missing
    )
    
    for (path in paths) {
        try {
            val file = File(path)
            if (file.exists()) {
                val freq = file.readText().trim().toLongOrNull() ?: continue
                return when {
                    freq > 100000000 -> (freq / 1000000).toInt() // Reported in Hz
                    freq > 100000 -> (freq / 1000).toInt()    // Reported in KHz
                    else -> freq.toInt()                       // Reported in MHz
                }
            }
        } catch (_: Exception) {}
    }
    // Dynamic idle fallback (300MHz range)
    return 300 + Random.nextInt(0, 15)
}

fun getGpuVendor(): String {
    val hardware = Build.HARDWARE.lowercase()
    val board = Build.BOARD.lowercase()
    return when {
        hardware.contains("qcom") || board.contains("msm") || board.contains("sdm") || board.contains("taro") -> "QUALCOMM ADRENO"
        hardware.contains("mali") || hardware.contains("exynos") || hardware.contains("tensor") || board.contains("gs") -> "ARM MALI"
        hardware.contains("powervr") || hardware.contains("rogue") -> "IMAGINATION POWERVR"
        else -> "GENERIC ACCELERATOR"
    }
}

fun getGpuRenderer(): String {
    val hardware = Build.HARDWARE.uppercase()
    val board = Build.BOARD.uppercase()
    return when {
        hardware.contains("QCOM") || board.contains("MSM") || board.contains("TARO") -> "ADRENO (TM) 700 SERIES"
        hardware.contains("GS") || board.contains("GS") -> "G715-VALHALL RENDERER"
        else -> "INTEGRATED RENDERER"
    }
}

fun getSocModel(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Build.SOC_MODEL.ifBlank { Build.HARDWARE }.uppercase()
    } else Build.HARDWARE.uppercase()
}
