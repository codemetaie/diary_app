package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiaryEntry
import com.example.ui.DiaryViewModel
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ShowcaseScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WriteScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PastelPrimary
import com.example.ui.theme.PastelPrimaryLight

class MainActivity : ComponentActivity() {
    private val viewModel: DiaryViewModel by viewModels {
        DiaryViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isShowcaseMode by viewModel.showcaseMode.collectAsState()
            val entries by viewModel.allEntries.collectAsState()
            val isMockupDarkMode by viewModel.isMockupDarkMode.collectAsState()

            val selectedThemeName by viewModel.selectedThemeName.collectAsState()
            val selectedFontName by viewModel.selectedFontName.collectAsState()
            val isCustomAccentEnabled by viewModel.isCustomAccentEnabled.collectAsState()
            val customAccentColorHex by viewModel.customAccentColorHex.collectAsState()

            MyApplicationTheme(
                darkTheme = if (isShowcaseMode) false else isMockupDarkMode,
                themeName = selectedThemeName,
                fontName = selectedFontName,
                isAccentEnabled = isCustomAccentEnabled,
                customAccentHex = customAccentColorHex
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (isShowcaseMode) {
                            // Professional Design Presentation/Showcase View (Side-by-Side Light/Dark Mockups)
                            ShowcaseScreen(
                                viewModel = viewModel,
                                entries = entries,
                                modifier = Modifier.fillMaxSize(),
                                onInteractiveAppView = { isDark ->
                                    // Custom inline render inside the mockup
                                    InteractiveAppContent(
                                        viewModel = viewModel,
                                        entries = entries,
                                        isInsideMockup = true,
                                        isDarkThemeValue = isDark
                                    )
                                }
                            )
                        } else {
                            // Full-screen Real-time Interactive Journaling Application
                            InteractiveAppContent(
                                viewModel = viewModel,
                                entries = entries,
                                isInsideMockup = false,
                                isDarkThemeValue = isMockupDarkMode
                            )

                            // Quick Floating Switch back to Showcase Showcase Mode
                            GlobalPresenterToggle(
                                onShowcaseClick = { viewModel.setShowcaseMode(true) },
                                onThemeToggle = { viewModel.toggleMockupDarkMode() },
                                isDarkNow = isMockupDarkMode,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 48.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveAppContent(
    viewModel: DiaryViewModel,
    entries: List<DiaryEntry>,
    isInsideMockup: Boolean,
    isDarkThemeValue: Boolean
) {
    val currentTab by viewModel.currentTab.collectAsState()

    Scaffold(
        bottomBar = {
            // Do not show the navigation bar when typing in the Note/Write Editor view to optimize inputs
            if (currentTab != "Write") {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                        .testTag("app_bottom_nav")
                ) {
                    NavigationBarItem(
                        selected = currentTab == "Home",
                        onClick = { viewModel.selectTab("Home") },
                        icon = {
                            Icon(imageVector = Icons.Default.Home, contentDescription = "Home")
                        },
                        label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PastelPrimary,
                            selectedTextColor = PastelPrimary,
                            indicatorColor = PastelPrimaryLight,
                            unselectedIconColor = Color(0xFF6E688D).copy(alpha = 0.7f),
                            unselectedTextColor = Color(0xFF6E688D).copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("nav_tab_home")
                    )

                    NavigationBarItem(
                        selected = currentTab == "Calendar",
                        onClick = { viewModel.selectTab("Calendar") },
                        icon = {
                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = "Calendar")
                        },
                        label = { Text("Calendar", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PastelPrimary,
                            selectedTextColor = PastelPrimary,
                            indicatorColor = PastelPrimaryLight,
                            unselectedIconColor = Color(0xFF6E688D).copy(alpha = 0.7f),
                            unselectedTextColor = Color(0xFF6E688D).copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("nav_tab_calendar")
                    )

                    NavigationBarItem(
                        selected = currentTab == "Stats",
                        onClick = { viewModel.selectTab("Stats") },
                        icon = {
                            Icon(imageVector = Icons.Default.Insights, contentDescription = "Stats")
                        },
                        label = { Text("Stats", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PastelPrimary,
                            selectedTextColor = PastelPrimary,
                            indicatorColor = PastelPrimaryLight,
                            unselectedIconColor = Color(0xFF6E688D).copy(alpha = 0.7f),
                            unselectedTextColor = Color(0xFF6E688D).copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("nav_tab_stats")
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn().togetherWith(fadeOut())
                },
                label = "ScreenSwitch"
            ) { targetTab ->
                when (targetTab) {
                    "Home" -> HomeScreen(
                        viewModel = viewModel,
                        entries = entries,
                        modifier = Modifier.fillMaxSize()
                    )
                    "Calendar" -> CalendarScreen(
                        viewModel = viewModel,
                        entries = entries,
                        modifier = Modifier.fillMaxSize()
                    )
                    "Stats" -> StatsScreen(
                        viewModel = viewModel,
                        entries = entries,
                        modifier = Modifier.fillMaxSize()
                    )
                    "Write" -> WriteScreen(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun GlobalPresenterToggle(
    onShowcaseClick: () -> Unit,
    onThemeToggle: () -> Unit,
    isDarkNow: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .wrapContentWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Showcase button
            IconButton(
                onClick = onShowcaseClick,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "Back to Showcase",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = "Live Sandbox",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            VerticalDivider(modifier = Modifier.height(18.dp), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f))

            // Dark Mode toggle inside sandbox
            IconButton(
                onClick = onThemeToggle,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = if (isDarkNow) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle Dark Mode",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

