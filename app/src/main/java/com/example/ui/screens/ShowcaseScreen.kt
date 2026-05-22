package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.data.DiaryEntry
import com.example.ui.DiaryViewModel
import com.example.ui.components.SmartphoneMockup
import com.example.ui.theme.*

@Composable
fun ShowcaseScreen(
    viewModel: DiaryViewModel,
    entries: List<DiaryEntry>,
    modifier: Modifier = Modifier,
    onInteractiveAppView: @Composable (isDark: Boolean) -> Unit
) {
    val isSideBySide by viewModel.showcaseIsSideBySide.collectAsState()
    val selectedThemeName by viewModel.selectedThemeName.collectAsState()
    val selectedFontName by viewModel.selectedFontName.collectAsState()
    val isCustomAccentEnabled by viewModel.isCustomAccentEnabled.collectAsState()
    val customAccentColorHex by viewModel.customAccentColorHex.collectAsState()

    // 4K soft blue/white/lavender gradient backdrop
    val backdropBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFE3EDFF), // soft blue
            Color(0xFFF7ECFF), // soft lavender pink
            Color(0xFFFFFFFF)  // pure white crisp center
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backdropBrush)
            .verticalScroll(rememberScrollState())
            .testTag("showcase_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant showcase header and badge
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White)
                    .border(1.dp, PastelPrimary.copy(alpha = 0.2f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PastelPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "UI/UX DESIGN PORTFOLIO PRESENTATION",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PastelPrimary,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Diary",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFF1E1A34)
            )
            Text(
                text = "Your thoughts, your story.",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF6E688D)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Style and Switch control deck (Row)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Toggle side-by-side previews vs single focus preview
                Button(
                    onClick = { viewModel.setShowcaseSideBySide(!isSideBySide) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSideBySide) PastelPrimary else Color.White,
                        contentColor = if (isSideBySide) Color.White else PastelPrimary
                    ),
                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(16.dp)),
                    elevation = null
                ) {
                    Icon(
                        imageVector = Icons.Default.Style,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSideBySide) "Show Single Mockup" else "Show Side-by-Side Dual Previews",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Launch Full Interactive live layout
                Button(
                    onClick = { viewModel.setShowcaseMode(false) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF151221)
                    ),
                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(16.dp)),
                    elevation = null
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = PastelPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Run Interactive App (Live)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Realistic layout content mockups
            if (isSideBySide) {
                // Side-by-side Light & Dark mode preview
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.Center
                ) {
                    // LEFT smartphone mockup (Light Pastel Mode - Showing Home entries)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = "Light Pastel Palette Mockup",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF43405C)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SmartphoneMockup(isDark = false) {
                            MyApplicationTheme(
                                darkTheme = false,
                                themeName = selectedThemeName,
                                fontName = selectedFontName,
                                isAccentEnabled = isCustomAccentEnabled,
                                customAccentHex = customAccentColorHex
                            ) {
                                onInteractiveAppView(false)
                            }
                        }
                    }

                    // RIGHT smartphone mockup (Dark "Cosmic Purple" Mode - Showing Stats / Writing views)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = "Dark Cosmic Mode Mockup",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF43405C)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SmartphoneMockup(isDark = true) {
                            MyApplicationTheme(
                                darkTheme = true,
                                themeName = selectedThemeName,
                                fontName = selectedFontName,
                                isAccentEnabled = isCustomAccentEnabled,
                                customAccentHex = customAccentColorHex
                            ) {
                                onInteractiveAppView(true)
                            }
                        }
                    }
                }
            } else {
                // Single focused mockup
                SmartphoneMockup(isDark = false) {
                    MyApplicationTheme(
                        darkTheme = false,
                        themeName = selectedThemeName,
                        fontName = selectedFontName,
                        isAccentEnabled = isCustomAccentEnabled,
                        customAccentHex = customAccentColorHex
                    ) {
                        onInteractiveAppView(false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Floating Glassmorphism showcase spec cards
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .shadow(16.dp, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "DESIGN HIGHLIGHTS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PastelPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aesthetic Minimalist Journaling Experience",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E1A34)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val highlights = listOf(
                        "🌸  **Soft Pastel Identity** & eye-soothing cosmic Dark modes mapped under Material You tokens.",
                        "📈  **Cubic wave canvas-drawn** mood spline chart calculating and plotting emotional trends.",
                        "🔥  **Streak retention engines** and consecutive trackers, featuring fire indicators.",
                        "📋  **Offline-first SQLite Room database** updating real-time records safely in background fibers.",
                        "📅  **Glow halo calendar grids** indexing days with active logs dynamically."
                    )

                    highlights.forEach { points ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = points.substring(0, 3),
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = points.substring(3),
                                fontSize = 12.sp,
                                color = Color(0xFF4A4468),
                                lineHeight = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}
