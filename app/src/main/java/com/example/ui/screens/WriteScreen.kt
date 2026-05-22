package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DiaryViewModel
import com.example.ui.components.MediaPreviewContent
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WriteScreen(
    viewModel: DiaryViewModel,
    modifier: Modifier = Modifier
) {
    val draftTitle by viewModel.draftTitle.collectAsState()
    val draftContent by viewModel.draftContent.collectAsState()
    val draftMood by viewModel.draftMood.collectAsState()
    val draftLocation by viewModel.draftLocation.collectAsState()
    val draftTagline by viewModel.draftTagline.collectAsState()
    val draftMediaUris by viewModel.draftMediaUris.collectAsState()
    val selectedId by viewModel.selectedId.collectAsState()

    var showMediaPicker by remember { mutableStateOf(false) }

    val dateForm = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
    val timeForm = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val currentDateTime = Date()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Glowing background ambient bubbles to showcase glassmorphism
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-40).dp, y = (100).dp)
                .size(200.dp)
                .clip(CircleShape)
                .background(PastelSecondary.copy(alpha = 0.12f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 60.dp, y = (20).dp)
                .size(240.dp)
                .clip(CircleShape)
                .background(PastelPrimary.copy(alpha = 0.1f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Back and Save Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.selectTab("Home") },
                    modifier = Modifier
                        .background(
                            Color.White.copy(alpha = 0.8f),
                            CircleShape
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .size(40.dp)
                        .testTag("write_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Go back",
                        tint = Color(0xFF1E1A34)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dateForm.format(currentDateTime),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1A34)
                    )
                    Text(
                        text = timeForm.format(currentDateTime),
                        fontSize = 10.sp,
                        color = Color(0xFF6E688D).copy(alpha = 0.7f)
                    )
                }

                // Save Checkmark Icon
                IconButton(
                    onClick = { viewModel.saveDraft() },
                    modifier = Modifier
                        .background(
                            PastelPrimary,
                            CircleShape
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .size(40.dp)
                        .testTag("write_save_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Save diary entry",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Mood Rating Prompt
            Text(
                text = "How are you feeling?",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6E688D),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mood Selectors List
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val moodOptions = listOf("Great", "Good", "Okay", "Bad", "Awful")
                moodOptions.forEach { mood ->
                    val (emoji, bg) = getMoodAesthetics(mood)
                    val isSelected = draftMood == mood

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { viewModel.draftMood.value = mood }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) bg else Color.White.copy(alpha = 0.6f))
                                .border(
                                    1.dp,
                                    if (isSelected) Color.White else Color.White.copy(alpha = 0.4f),
                                    CircleShape
                                )
                                .testTag("select_mood_$mood"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = emoji,
                                fontSize = 22.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mood,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) PastelPrimary else Color(0xFF6E688D).copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title textfield input box (glass style)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                TextField(
                    value = draftTitle,
                    onValueChange = { viewModel.draftTitle.value = it },
                    placeholder = { Text("Title of the day...", color = Color(0xFF6E688D).copy(alpha = 0.5f)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("write_title_input"),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1A34)
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Content Area textbox input box (glass style)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                TextField(
                    value = draftContent,
                    onValueChange = { viewModel.draftContent.value = it },
                    placeholder = { Text("Write your feelings, details, stories here...", color = Color(0xFF6E688D).copy(alpha = 0.5f)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("write_content_input"),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFF1E1A34)),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }

            // Currently Attached Media List Displays
            if (draftMediaUris.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Attached Memories (${draftMediaUris.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6E688D).copy(alpha = 0.8f),
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    draftMediaUris.forEach { uri ->
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        ) {
                            MediaPreviewContent(uri = uri, modifier = Modifier.fillMaxSize())

                            // Delete Attachment Option Button
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .clickable {
                                        viewModel.draftMediaUris.value = draftMediaUris.filter { it != uri }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "×",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.offset(y = (-1).dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Rich-Text Simulation Toolbar row at the bottom
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Text Styles Simulation
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.FormatBold, contentDescription = "Bold", tint = Color(0xFF6E688D).copy(alpha = 0.6f))
                    }
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.FormatItalic, contentDescription = "Italic", tint = Color(0xFF6E688D).copy(alpha = 0.6f))
                    }
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.FormatUnderlined, contentDescription = "Underline", tint = Color(0xFF6E688D).copy(alpha = 0.6f))
                    }
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.FormatListBulleted, contentDescription = "Bullets", tint = Color(0xFF6E688D).copy(alpha = 0.6f))
                    }
                }

                // Quick Assets simulation
                IconButton(onClick = { showMediaPicker = true }) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Add Photo",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = Color.White.copy(alpha = 0.4f)
            )

            // Metadata Editor (Location & Tag fields)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Location block input
                OutlinedTextField(
                    value = draftLocation,
                    onValueChange = { viewModel.draftLocation.value = it },
                    label = { Text("Location", color = Color(0xFF6E688D)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF6E688D).copy(alpha = 0.7f)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("write_location_input"),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E1A34)),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PastelPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.4f),
                        focusedContainerColor = Color.White.copy(alpha = 0.6f)
                    ),
                    singleLine = true
                )

                // Tag/Category input layout
                OutlinedTextField(
                    value = draftTagline,
                    onValueChange = { viewModel.draftTagline.value = it },
                    label = { Text("Tag", color = Color(0xFF6E688D)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Tag,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF6E688D).copy(alpha = 0.7f)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("write_tag_input"),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF1E1A34)),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PastelPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.4f),
                        focusedContainerColor = Color.White.copy(alpha = 0.6f)
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Beautiful Media Picker Dialog with mock aesthetic assets, camera/gallery simulation
        if (showMediaPicker) {
            AlertDialog(
                onDismissRequest = { showMediaPicker = false },
                title = {
                    Text(
                        text = "Attach New Media",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "SELECT AN AESTHETIC PASTEL PRESET",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )

                        com.example.ui.components.PresetAestheticMedia.forEach { (url, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.5f))
                                    .border(1.dp, Color.White, RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (!draftMediaUris.contains(url)) {
                                            viewModel.draftMediaUris.value = draftMediaUris + url
                                        }
                                        showMediaPicker = false
                                    }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    MediaPreviewContent(url)
                                }
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val randomPhoto = com.example.ui.components.PresetAestheticMedia.filter { !it.second.contains("Video") }.random().first
                                    if (!draftMediaUris.contains(randomPhoto)) {
                                        viewModel.draftMediaUris.value = draftMediaUris + randomPhoto
                                    }
                                    showMediaPicker = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Gallery Mock", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            Button(
                                onClick = {
                                    val randomVideo = com.example.ui.components.PresetAestheticMedia.filter { it.second.contains("Video") }.random().first
                                    if (!draftMediaUris.contains(randomVideo)) {
                                        viewModel.draftMediaUris.value = draftMediaUris + randomVideo
                                    }
                                    showMediaPicker = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("Camera Mock", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showMediaPicker = false }) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.background
            )
        }
    }
}
