package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiaryEntry
import com.example.ui.DiaryViewModel
import com.example.ui.theme.*

@Composable
fun StatsScreen(
    viewModel: DiaryViewModel,
    entries: List<DiaryEntry>,
    modifier: Modifier = Modifier
) {
    val totalEntries = entries.size
    val currentStreak = viewModel.getMoodStreak(entries)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Glowing background ambient lavender/blue bubbles to showcase glassmorphism
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-60).dp, y = (40).dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(PastelSecondary.copy(alpha = 0.15f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 80.dp, y = (-120).dp)
                .size(280.dp)
                .clip(CircleShape)
                .background(PastelPrimary.copy(alpha = 0.12f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Screen Title
            Text(
                text = "Your Insights",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFF1E1A34)
            )
            Text(
                text = "Analytic journey of your thoughts",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = Color(0xFF6E688D)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Total Entries overview card (with beautiful glass overlay)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = "TOTAL JOURNALINGS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6E688D).copy(alpha = 0.7f),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$totalEntries",
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            color = PastelPrimary
                        )
                        Text(
                            text = "Memories captured",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF4A4468)
                        )
                    }

                    // Decorative Book/Heart Illustration
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(PastelPrimaryLight)
                            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "💖",
                            fontSize = 28.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Mood Trend Canvas Spline Chart
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .testTag("mood_chart_card"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mood Balance Spline",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1A34)
                        )
                        Text(
                            text = "Emotional Trend",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PastelPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Custom Line Chart Drawing Area
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        MoodSplineChart()
                    }

                    // Timeline X-Axis Labels
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("May 1", "May 10", "May 20", "May 31").forEach { label ->
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                color = Color(0xFF6E688D).copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Writing Streak card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("streak_card"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = "WRITING STREAK",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6E688D).copy(alpha = 0.7f),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$currentStreak Days",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1A34)
                        )
                        Text(
                            text = "Keep up your consecutive rhythm!",
                            fontSize = 11.sp,
                            color = Color(0xFF4A4468)
                        )
                    }

                    // Fire Indicator Icon (Glowing with golden-red border)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PastelTertiary.copy(alpha = 0.15f))
                            .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak Fire",
                            tint = PastelTertiary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
// End of StatsScreen Composable function

@Composable
fun MoodSplineChart() {
    val lineBrush = Brush.verticalGradient(
        colors = listOf(
            PastelPrimary,
            PastelSecondary
        )
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 12.dp, horizontal = 12.dp)
    ) {
        val width = size.width
        val height = size.height

        // Define Points matching curve in the presentation image
        // (y increases downwards in Canvas, so high mood = lower Y coordinate)
        val p1 = Offset(0f, height * 0.7f)
        val p2 = Offset(width * 0.3f, height * 0.4f)
        val p3 = Offset(width * 0.65f, height * 0.25f)
        val p4 = Offset(width, height * 0.35f)

        // Draw horizontal grid helper lines
        val gridY1 = height * 0.25f
        val gridY2 = height * 0.5f
        val gridY3 = height * 0.75f
        drawLine(Color(0x0A000000), Offset(0f, gridY1), Offset(width, gridY1), strokeWidth = 2f)
        drawLine(Color(0x0A000000), Offset(0f, gridY2), Offset(width, gridY2), strokeWidth = 2f)
        drawLine(Color(0x0A000000), Offset(0f, gridY3), Offset(width, gridY3), strokeWidth = 2f)

        // Drawing custom wave spline path (cubic Bezier curves)
        val path = Path().apply {
            moveTo(p1.x, p1.y)
            cubicTo(
                width * 0.15f, height * 0.55f,   // cp1
                width * 0.15f, height * 0.45f,   // cp2
                p2.x, p2.y                       // endpoint
            )
            cubicTo(
                width * 0.45f, height * 0.35f,
                width * 0.5f, height * 0.22f,
                p3.x, p3.y
            )
            cubicTo(
                width * 0.8f, height * 0.28f,
                width * 0.9f, height * 0.42f,
                p4.x, p4.y
            )
        }

        // Draw Spline Line path
        drawPath(
            path = path,
            brush = lineBrush,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )

        // Shade the gradient underneath the wave
        val areaPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        val areaBrush = Brush.verticalGradient(
            colors = listOf(
                PastelPrimary.copy(alpha = 0.2f),
                Color.Transparent
            )
        )
        drawPath(
            path = areaPath,
            brush = areaBrush
        )

        // Draw highlights nodes
        drawCircle(
            color = PastelPrimary,
            radius = 6.dp.toPx(),
            center = p3
        )
        drawCircle(
            color = Color.White,
            radius = 3.dp.toPx(),
            center = p3
        )
    }
}
