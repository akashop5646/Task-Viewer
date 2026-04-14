package com.taskviewer.myapplication.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taskviewer.myapplication.ui.theme.*

data class NavItem(
    val label: String,
    val icon: ImageVector
)

@Composable
fun BottomNavBar(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        NavItem("SOC", Icons.Default.Memory),
        NavItem("DEVICE", Icons.Default.DeveloperBoard),
        NavItem("SYSTEM", Icons.Default.Settings),
        NavItem("BATTERY", Icons.Default.BatteryFull),
        NavItem("THERMAL", Icons.Default.Thermostat)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D0D0D))
            .border(1.dp, BorderGlow, RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp))
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEachIndexed { index, item ->
            NavTab(
                item = item,
                isSelected = (index == selectedIndex),
                onClick = { onSelect(index) }
            )
        }
    }
}

@Composable
fun NavTab(item: NavItem, isSelected: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "navTab")
    val glow by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "navGlow"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            tint = if (isSelected) NeonOrange.copy(alpha = glow) else TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = item.label,
            color = if (isSelected) NeonOrange else TextMuted,
            fontSize = 8.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            letterSpacing = 1.sp
        )
        // Active indicator dot
        if (isSelected) {
            Spacer(Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(NeonOrange.copy(alpha = glow))
            )
        }
    }
}
