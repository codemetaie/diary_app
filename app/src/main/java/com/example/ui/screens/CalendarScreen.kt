package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiaryEntry
import com.example.ui.DiaryViewModel
import com.example.ui.theme.PastelPrimary
import com.example.ui.theme.PastelPrimaryLight
import com.example.ui.theme.PastelSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: DiaryViewModel,
    entries: List<DiaryEntry>,
    modifier: Modifier = Modifier
) {
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }
    val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val entryDates = remember(entries) {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        entries.map { sdf.format(Date(it.timestamp)) }.toSet()
    }

    // Generate days of the active month
    val daysInMonth = remember(calendar) {
        val days = mutableListOf<String>()
        val tempCal = calendar.clone() as Calendar
        tempCal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK)
        val spacesCount = if (firstDayOfWeek == Calendar.SUNDAY) 6 else firstDayOfWeek - 2

        // Empty padding spaces for alignment
        for (i in 0 until spacesCount) {
            days.add("")
        }

        val totalDays = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (day in 1..totalDays) {
            days.add(day.toString())
        }
        days
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Glowing background ambient lavender/blue bubbles to showcase glassmorphism
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 60.dp, y = (-20).dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(PastelSecondary.copy(alpha = 0.15f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-80).dp, y = 100.dp)
                .size(260.dp)
                .clip(CircleShape)
                .background(PastelPrimary.copy(alpha = 0.12f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Screen Header
            Text(
                text = "History Logs",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFF1E1A34)
            )
            Text(
                text = "Browse memories through calendar grids",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = Color(0xFF6E688D)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Elegant Calendar Card Grid container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calendar_card"),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Calendar month header toggles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val newCal = calendar.clone() as Calendar
                                newCal.add(Calendar.MONTH, -1)
                                calendar = newCal
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Prev Month", tint = PastelPrimary)
                        }

                        Text(
                            text = monthYearFormat.format(calendar.time),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E1A34)
                        )

                        IconButton(
                            onClick = {
                                val newCal = calendar.clone() as Calendar
                                newCal.add(Calendar.MONTH, 1)
                                calendar = newCal
                            }
                        ) {
                            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next Month", tint = PastelPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Weekday Labels ROW
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val weekdays = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
                        weekdays.forEach { dayLabel ->
                            Text(
                                text = dayLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6E688D).copy(alpha = 0.6f),
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Days GRID
                    val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        userScrollEnabled = false
                    ) {
                        items(daysInMonth) { dayStr ->
                            if (dayStr.isEmpty()) {
                                Box(modifier = Modifier.size(36.dp))
                            } else {
                                val dayInt = dayStr.toInt()
                                val keyCal = calendar.clone() as Calendar
                                keyCal.set(Calendar.DAY_OF_MONTH, dayInt)
                                val ymdStr = sdf.format(keyCal.time)
                                val hasEntry = entryDates.contains(ymdStr)

                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (hasEntry) PastelPrimaryLight else Color.Transparent)
                                        .border(if (hasEntry) BorderStroke(1.dp, Color.White) else BorderStroke(0.dp, Color.Transparent), CircleShape)
                                        .clickable {
                                            if (hasEntry) {
                                                // Focus filter or go to that entry
                                                val matchingEntry = entries.firstOrNull {
                                                    sdf.format(Date(it.timestamp)) == ymdStr
                                                }
                                                if (matchingEntry != null) {
                                                    viewModel.startEditEntry(matchingEntry)
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayStr,
                                            fontSize = 13.sp,
                                            fontWeight = if (hasEntry) FontWeight.Bold else FontWeight.Medium,
                                            color = if (hasEntry) PastelPrimary else Color(0xFF1E1A34)
                                        )
                                        if (hasEntry) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(PastelPrimary)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Back action instructions
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💡",
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Days highlighted in warm lavender contain journal entries. Tap any highlight to view or edit immediately in the writing console.",
                        fontSize = 12.sp,
                        color = Color(0xFF4A4468),
                        lineHeight = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
