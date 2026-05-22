package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SmartphoneMockup(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bezelColor = if (isDark) Color(0xFF232130) else Color(0xFF1C1A24)
    val phoneBg = if (isDark) Color(0xFF0F0E17) else Color(0xFFF9F9FC)
    val textColor = if (isDark) Color.White else Color.Black

    Box(
        modifier = modifier
            .padding(8.dp)
            .width(360.dp)
            .height(740.dp)
            .shadow(
                elevation = 24.dp,
                shape = RoundedCornerShape(44.dp),
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.3f),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
            .border(
                width = 8.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        bezelColor.copy(alpha = 0.9f),
                        bezelColor.copy(alpha = 0.7f),
                        bezelColor
                    )
                ),
                shape = RoundedCornerShape(44.dp)
            )
            .clip(RoundedCornerShape(38.dp))
            .background(phoneBg)
            .testTag("smartphone_mockup")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Status Bar Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Time
                Text(
                    text = "9:41",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    letterSpacing = (-0.1).sp
                )

                // Dynamic Island Notch
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                )

                // Icons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "Wifi",
                        tint = textColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.BatteryFull,
                        contentDescription = "Battery",
                        tint = textColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Screen Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(phoneBg)
            ) {
                content()
            }

            // Home Gesture Indicator (Bottom Safe Bar)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(134.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(textColor.copy(alpha = 0.5f))
                )
            }
        }
    }
}
