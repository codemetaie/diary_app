package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiaryEntry
import com.example.ui.DiaryViewModel
import com.example.ui.components.MediaPreviewContent
import com.example.ui.theme.*
import androidx.compose.ui.draw.scale
import androidx.compose.material.icons.filled.Palette
import androidx.compose.ui.window.DialogProperties
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: DiaryViewModel,
    entries: List<DiaryEntry>,
    modifier: Modifier = Modifier
) {
    val selectedThemeName by viewModel.selectedThemeName.collectAsState()
    val selectedFontName by viewModel.selectedFontName.collectAsState()
    val isCustomAccentEnabled by viewModel.isCustomAccentEnabled.collectAsState()
    val customAccentColorHex by viewModel.customAccentColorHex.collectAsState()
    var showThemeSheet by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateFlowOf("") }
    var showSearchField by remember { mutableStateFlowOf(false) }

    val filteredEntries = remember(entries, searchQuery) {
        if (searchQuery.isBlank()) {
            entries
        } else {
            entries.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.content.contains(searchQuery, ignoreCase = true) ||
                        (it.tagline != null && it.tagline.contains(searchQuery, ignoreCase = true))
            }
        }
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
                .offset(x = 60.dp, y = (-40).dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(PastelSecondary.copy(alpha = 0.15f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = (-80).dp, y = 120.dp)
                .size(280.dp)
                .clip(CircleShape)
                .background(PastelPrimary.copy(alpha = 0.12f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Premium Design Header Area (simulating June 24 / Monday Morning in design spec)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Menu Badge / Back button mockup
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.6f))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search menu",
                            tint = PastelPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column {
                        val currentHeaderDayStr = remember { SimpleDateFormat("MMMM d", Locale.getDefault()).format(Date()) }
                        val currentHeaderDayOfWeekStr = remember {
                            val dayOfWeek = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date())
                            val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                            val greeting = when (hour) {
                                in 5..11 -> "Morning"
                                in 12..16 -> "Afternoon"
                                in 17..20 -> "Evening"
                                else -> "Night"
                            }
                            "$dayOfWeek $greeting"
                        }
                        Text(
                            text = currentHeaderDayStr,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF1E1A34)
                        )
                        Text(
                            text = currentHeaderDayOfWeekStr,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = Color(0xFF6E688D)
                        )
                    }
                }

                // Header profile avatar visual from Design HTML
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        )
                        .border(2.2.dp, Color.White, CircleShape)
                        .clickable { showThemeSheet = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar Toggle Indicator
            AnimatedVisibility(
                visible = showSearchField,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search your diary...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("search_field"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.8f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.5f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.6f),
                    ),
                    singleLine = true
                )
            }

            // Subtitle Section
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "My Journal",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E1A34)
                )
                if (!showSearchField) {
                    Text(
                        text = "Filter or Search",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = PastelPrimary,
                        modifier = Modifier.clickable { showSearchField = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // "+ New Entry" Beautiful Gradient CTA Button
            Button(
                onClick = { viewModel.startNewEntry() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("header_add_entry_btn"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                val buttonGradient = Brush.horizontalGradient(
                    colors = listOf(
                        PastelPrimary,
                        Color(0xFF8E71F3)
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(buttonGradient)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "New Entry",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Entries List
            if (filteredEntries.isEmpty()) {
                EmptyDiaryState()
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredEntries, key = { it.id }) { entry ->
                        DiaryEntryCard(
                            entry = entry,
                            onClick = { viewModel.startEditEntry(entry) },
                            onDelete = { viewModel.deleteEntry(entry) }
                        )
                    }
                }
            }
        }

        // Custom Aesthetic Tailoring / Theme Customizer Dialog panel
        if (showThemeSheet) {
            AlertDialog(
                onDismissRequest = { showThemeSheet = false },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Aesthetic Tailoring",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Color palette choices
                        Column {
                            Text(
                                text = "CHOOSE COLOR PALETTE PRESET",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val p1 = listOf(
                                "Sunset Violet" to Color(0xFF7C3AED),
                                "Emerald Sage" to Color(0xFF10B981)
                            )
                            val p2 = listOf(
                                "Rose Quartz" to Color(0xFFEC4899),
                                "Ocean Calm" to Color(0xFF0D9488),
                                "Honey Peach" to Color(0xFFF97316)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    p1.forEach { (name, color) ->
                                        val isSelected = selectedThemeName == name
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .background(if (isSelected) color.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.4f))
                                                .clickable { viewModel.selectedThemeName.value = name }
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(color)
                                                )
                                                Text(
                                                    text = name,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    p2.forEach { (name, color) ->
                                        val isSelected = selectedThemeName == name
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(12.dp)
                                                )
                                                .background(if (isSelected) color.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.4f))
                                                .clickable { viewModel.selectedThemeName.value = name }
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(CircleShape)
                                                        .background(color)
                                                )
                                                Text(
                                                    text = name,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onBackground
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Typography selections
                        Column {
                            Text(
                                text = "SELECT TYPOGRAPHY STYLE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val fontOptions = listOf("Sans-Serif", "Serif", "Monospace", "Cursive")

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                fontOptions.forEach { fontName ->
                                    val isSelected = selectedFontName == fontName
                                    val fontFamily = getFontFamilyForName(fontName)

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.4f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.3f))
                                            .clickable { viewModel.selectedFontName.value = fontName }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = fontName.substringBefore("-"),
                                            fontSize = 11.sp,
                                            fontFamily = fontFamily,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }

                        // Custom accent overrides
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CUSTOM COLOR ACCENT TINT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    letterSpacing = 0.5.sp
                                )
                                Switch(
                                    checked = isCustomAccentEnabled,
                                    onCheckedChange = { viewModel.isCustomAccentEnabled.value = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.scale(0.8f)
                                )
                            }

                            if (isCustomAccentEnabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                val accentChoices = listOf(
                                    "#7C3AED" to "Violet",
                                    "#10B981" to "Jade",
                                    "#EC4899" to "Rose",
                                    "#F97316" to "Sun",
                                    "#3B82F6" to "Ocean",
                                    "#EF4444" to "Cherry"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    accentChoices.forEach { (hex, name) ->
                                        val isSelected = customAccentColorHex.equals(hex, ignoreCase = true)
                                        val col = Color(android.graphics.Color.parseColor(hex))

                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(col)
                                                .border(
                                                    width = if (isSelected) 3.dp else 1.dp,
                                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                                                    shape = CircleShape
                                                )
                                                .clickable { viewModel.customAccentColorHex.value = hex }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showThemeSheet = false },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Dismiss")
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.background,
                properties = DialogProperties(usePlatformDefaultWidth = false),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            )
        }
    }
}

@Composable
fun DiaryEntryCard(
    entry: DiaryEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    // Formatting Timestamp into Day Number and Month Title
    val dayFormat = SimpleDateFormat("dd", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val date = Date(entry.timestamp)

    val dayStr = dayFormat.format(date)
    val monthStr = monthFormat.format(date)
    val timeStr = timeFormat.format(date)

    // Emoji/Background mappings based on mood selection
    val (emoji, bg) = getMoodAesthetics(entry.mood)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("diary_entry_card_${entry.id}"),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date Card (On Left)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PastelPrimaryLight)
                    .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = dayStr,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PastelPrimary
                )
                Text(
                    text = monthStr.uppercase(Locale.getDefault()),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PastelPrimary.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Entry Content Block (Middle)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = entry.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1A34),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = timeStr,
                        fontSize = 10.sp,
                        color = Color(0xFF6E688D).copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = entry.content,
                    fontSize = 13.sp,
                    color = Color(0xFF4A4468),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                // Attached Media Thumbnails
                if (!entry.mediaUris.isNullOrBlank()) {
                    val mediaList = entry.mediaUris.split(",").filter { it.isNotBlank() }
                    if (mediaList.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            mediaList.take(5).forEach { url ->
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                ) {
                                    MediaPreviewContent(uri = url)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Location or Tag capsules & indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tag label
                    if (!entry.tagline.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PastelSecondaryLight)
                                .border(1.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = entry.tagline,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PastelSecondary
                            )
                        }
                    }

                    // Location icon
                    if (!entry.location.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = Color(0xFF6E688D).copy(alpha = 0.6f),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = entry.location,
                                fontSize = 10.sp,
                                color = Color(0xFF6E688D).copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Mood Bubble + Options (Right Side)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Circle Mood Icon
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .testTag("mood_bubble_${entry.mood}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emoji,
                        fontSize = 16.sp
                    )
                }

                // Delete Icon
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete entry",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyDiaryState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(PastelPrimaryLight),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✍️",
                fontSize = 32.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No diary entries yet",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Tap '+ New Entry' to save your first memory.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}

fun getMoodAesthetics(mood: String): Pair<String, Color> {
    return when (mood) {
        "Great" -> Pair("👑", MoodGreatBg)
        "Good" -> Pair("💜", MoodGoodBg)
        "Okay" -> Pair("😐", MoodOkayBg)
        "Bad" -> Pair("😞", MoodBadBg)
        "Awful" -> Pair("😭", MoodAwfulBg)
        else -> Pair("🙂", MoodGoodBg)
    }
}

// Minimal state-flow helper simulation
private fun <T> mutableStateFlowOf(value: T) = mutableStateOf(value)
