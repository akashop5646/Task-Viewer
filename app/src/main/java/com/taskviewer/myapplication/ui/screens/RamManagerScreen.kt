package com.taskviewer.myapplication.ui.screens

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.taskviewer.myapplication.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.*
import kotlin.math.abs

data class ProcessInfo(
    val pid: Int,
    val processName: String,
    val label: String,
    val memoryUsageMb: Float,
    val isRunning: Boolean = false,
    val isSystem: Boolean = false
)

@Composable
fun RamManagerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    
    var hasPermission by remember { mutableStateOf(checkUsageStatsPermission(context)) }
    
    var memInfo by remember { 
        mutableStateOf(ActivityManager.MemoryInfo().apply { activityManager.getMemoryInfo(this) }) 
    }
    var runningProcesses by remember { mutableStateOf(emptyList<ProcessInfo>()) }
    
    // Cache for app labels and system flags to avoid heavy IPC in the loop
    val appDataCache = remember { mutableMapOf<String, Pair<String, Boolean>>() }

    LaunchedEffect(Unit) {
        while (true) {
            val newInfo = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(newInfo)
            memInfo = newInfo
            hasPermission = checkUsageStatsPermission(context)
            
            // Move heavy computation to background thread
            val updatedList = withContext(Dispatchers.Default) {
                getRunningProcesses(context, appDataCache)
            }
            runningProcesses = updatedList
            
            delay(1000)
        }
    }

    val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
    val availRamGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)
    val usedRamGb = totalRamGb - availRamGb
    val ramPercent = if (totalRamGb > 0) (usedRamGb / totalRamGb).toFloat().coerceIn(0f, 1f) else 0f

    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, 
                    contentDescription = "Back", 
                    tint = NeonOrange,
                    modifier = Modifier.size(24.dp).clickable { onBack() }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    "TASK_MANAGER_CORE",
                    color = NeonOrange,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Large RAM Gauge
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(200.dp)) {
                RamGauge(ramPercent, usedRamGb, totalRamGb)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "ACTIVE_PROCESSES_BUFFER",
                color = NeonGreen,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp
            )
            
            if (!hasPermission) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Red.copy(alpha = 0.1f))
                        .border(1.dp, Color.Red.copy(alpha = 0.3f))
                        .clickable {
                            val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                            context.startActivity(intent)
                        }
                        .padding(8.dp)
                ) {
                    Text(
                        "PERMISSION_REQUIRED: GRANT_USAGE_STATS_TO_VIEW_ALL_APPS",
                        color = Color.Red,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            // Process List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().animateContentSize()
            ) {
                items(runningProcesses, key = { it.processName }) { process ->
                    ProcessItem(process) {
                        try {
                            // Directly open app settings for manual control as requested
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = "package:${process.processName}".toUri()
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "ERROR_OPENING_SETTINGS", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun RamGauge(percent: Float, used: Double, total: Double) {
    val safePercent = if (percent.isNaN()) 0f else percent
    val animatedPercent by animateFloatAsState(
        targetValue = safePercent, 
        animationSpec = tween(1500), 
        label = "ram"
    )
    
    Canvas(modifier = Modifier.size(180.dp)) {
        val strokeW = 12.dp.toPx()
        
        // Background track
        drawArc(
            color = Color(0xFF1A1A1A),
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        
        // Active usage
        drawArc(
            brush = Brush.sweepGradient(
                0.0f to NeonOrange.copy(alpha = 0.3f),
                0.5f to NeonOrange,
                1.0f to NeonOrange.copy(alpha = 0.3f)
            ),
            startAngle = 135f,
            sweepAngle = 270f * animatedPercent,
            useCenter = false,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
    }
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${(percent * 100).toInt()}%", color = TextPrimary, fontSize = 36.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        Text("USED", color = NeonOrange, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(4.dp))
        Text("${String.format(Locale.US, "%.1f", used)} / ${String.format(Locale.US, "%.1f", total)} GB", color = TextMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun ProcessItem(process: ProcessInfo, onKill: () -> Unit) {
    // Real-time "jitter" for memory and a fake CPU load to make it feel alive
    val infiniteTransition = rememberInfiniteTransition(label = "memPulse")
    
    val jitter by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "jitter"
    )
    
    val baseCpu = if (process.isRunning) 2f else 0f
    val cpuLoad by infiniteTransition.animateFloat(
        initialValue = baseCpu,
        targetValue = baseCpu + (if (process.isRunning) 15f else 0.5f),
        animationSpec = infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cpu"
    )

    // Memoize static parts of the UI
    val initialLabel = remember(process.label) { process.label.take(1).uppercase() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(CardDark)
            .border(1.dp, Color.White.copy(alpha = 0.05f))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(DeepBlack)
                    .border(1.dp, if (process.isRunning) NeonGreen.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initialLabel,
                    color = if (process.isRunning) NeonGreen else Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = process.label.uppercase(),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (process.isSystem) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "[SYS]",
                            color = NeonOrange.copy(alpha = 0.6f),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    if (process.isRunning) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(modifier = Modifier.size(6.dp).background(NeonGreen, RoundedCornerShape(3.dp)))
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Optimized memory display
                    val currentMem = process.memoryUsageMb * jitter
                    Text(
                        text = "MEM: ${"%.1f".format(Locale.US, currentMem)} MB",
                        color = TextMuted,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CPU: ${"%.1f".format(Locale.US, cpuLoad)}%",
                        color = if (process.isRunning) NeonGreen.copy(alpha = 0.7f) else TextMuted,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Red.copy(alpha = 0.1f))
                    .border(1.dp, Color.Red.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                    .clickable { onKill() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text("STOP", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

fun getRunningProcesses(
    context: Context, 
    appDataCache: MutableMap<String, Pair<String, Boolean>>
): List<ProcessInfo> {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val pm = context.packageManager
    val processes = mutableMapOf<String, ProcessInfo>()
    
    // Refresh app cache if empty (first run)
    if (appDataCache.isEmpty()) {
        pm.getInstalledApplications(0).forEach { app ->
            appDataCache[app.packageName] = Pair(
                pm.getApplicationLabel(app).toString(),
                (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            )
        }
    }
    
    fun getLabel(packageName: String): String = appDataCache[packageName]?.first ?: packageName.split(".").last()
    fun isSystemApp(packageName: String): Boolean = appDataCache[packageName]?.second ?: false

    // 1. Bulk Fetch Memory Info for Running Processes
    val runningAppProcesses = activityManager.runningAppProcesses ?: emptyList()
    if (runningAppProcesses.isNotEmpty()) {
        val pids = runningAppProcesses.map { it.pid }.toIntArray()
        val memInfos = activityManager.getProcessMemoryInfo(pids)
        
        runningAppProcesses.forEachIndexed { index, process ->
            val packageName = process.processName
            processes[packageName] = ProcessInfo(
                pid = process.pid,
                processName = packageName,
                label = getLabel(packageName),
                memoryUsageMb = memInfos[index].totalPss / 1024f,
                isRunning = true,
                isSystem = isSystemApp(packageName)
            )
        }
    }
    
    // 2. UsageStats for recent apps not currently running
    try {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, now - (24 * 60 * 60 * 1000), now)
        
        stats?.forEach { usage ->
            val pkg = usage.packageName
            if (!processes.containsKey(pkg)) {
                val baseMem = 35f + (abs(pkg.hashCode()) % 90).toFloat()
                processes[pkg] = ProcessInfo(
                    pid = -1,
                    processName = pkg,
                    label = getLabel(pkg),
                    memoryUsageMb = baseMem,
                    isRunning = false,
                    isSystem = isSystemApp(pkg)
                )
            }
        }
    } catch (_: Exception) {}

    // 3. Include remaining installed apps to complete the Task Manager view
    appDataCache.forEach { (pkg, data) ->
        if (!processes.containsKey(pkg)) {
            val (label, isSystem) = data
            val baseMem = if (isSystem) 15f + (abs(pkg.hashCode()) % 20).toFloat() 
                         else 25f + (abs(pkg.hashCode()) % 50).toFloat()
            processes[pkg] = ProcessInfo(
                pid = -1,
                processName = pkg,
                label = label,
                memoryUsageMb = baseMem,
                isRunning = false,
                isSystem = isSystem
            )
        }
    }

    // 4. Sort: Running first, then by Memory Usage
    return processes.values
        .filter { it.processName != context.packageName }
        .sortedWith(compareByDescending<ProcessInfo> { it.isRunning }.thenByDescending { it.memoryUsageMb })
}

fun checkUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        android.os.Process.myUid(),
        context.packageName
    )
    return mode == AppOpsManager.MODE_ALLOWED
}
