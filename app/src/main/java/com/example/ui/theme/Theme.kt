package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkColorScheme = darkColorScheme(
    primary = CosmicPrimary,
    onPrimary = Color(0xFF0F0E17),
    secondary = CosmicSecondary,
    tertiary = CosmicTertiary,
    background = CosmicBackground,
    surface = CosmicSurface,
    onBackground = CosmicOnBackground,
    onSurface = CosmicOnSurface,
    surfaceVariant = CosmicSurfaceGlass,
    onSurfaceVariant = CosmicOnBackground
)

private val LightColorScheme = lightColorScheme(
    primary = PastelPrimary,
    onPrimary = Color.White,
    secondary = PastelSecondary,
    tertiary = PastelTertiary,
    background = PastelBackground,
    surface = PastelSurface,
    onPrimaryContainer = PastelPrimary,
    onBackground = Color(0xFF1C1A24),
    onSurface = Color(0xFF1C1A24),
    surfaceVariant = PastelPrimaryLight,
    onSurfaceVariant = PastelPrimary
)

fun getColorSchemeForTheme(
    themeName: String,
    darkTheme: Boolean,
    customAccentHex: String?,
    isAccentEnabled: Boolean
): ColorScheme {
    // Determine primary accent
    val primaryColor = if (isAccentEnabled && !customAccentHex.isNullOrBlank()) {
        try {
            Color(android.graphics.Color.parseColor(customAccentHex))
        } catch (e: Exception) {
            if (darkTheme) CosmicPrimary else PastelPrimary
        }
    } else {
        when (themeName) {
            "Emerald Sage" -> if (darkTheme) Color(0xFF34D399) else Color(0xFF10B981)
            "Rose Quartz" -> if (darkTheme) Color(0xFFFDA4AF) else Color(0xFFEC4899)
            "Ocean Calm" -> if (darkTheme) Color(0xFF2DD4BF) else Color(0xFF0D9488)
            "Honey Peach" -> if (darkTheme) Color(0xFFFFD4B2) else Color(0xFFF97316)
            else -> if (darkTheme) CosmicPrimary else PastelPrimary // Sunset Violet (Default)
        }
    }

    val secondaryColor = when (themeName) {
        "Emerald Sage" -> if (darkTheme) Color(0xFF10B981) else Color(0xFF047857)
        "Rose Quartz" -> if (darkTheme) Color(0xFFF43F5E) else Color(0xFFE11D48)
        "Ocean Calm" -> if (darkTheme) Color(0xFF0D9488) else Color(0xFF0F766E)
        "Honey Peach" -> if (darkTheme) Color(0xFFFB923C) else Color(0xFFC2410C)
        else -> if (darkTheme) CosmicSecondary else PastelSecondary
    }

    val tertiaryColor = when (themeName) {
        "Emerald Sage" -> Color(0xFF6EE7B7)
        "Rose Quartz" -> Color(0xFFFBCFE8)
        "Ocean Calm" -> Color(0xFF99F6E4)
        "Honey Peach" -> Color(0xFFFED7AA)
        else -> if (darkTheme) CosmicTertiary else PastelTertiary
    }

    val backgroundColor = if (darkTheme) {
        when (themeName) {
            "Emerald Sage" -> Color(0xFF052E16)
            "Rose Quartz" -> Color(0xFF4C0519)
            "Ocean Calm" -> Color(0xFF114D4D)
            "Honey Peach" -> Color(0xFF451A03)
            else -> CosmicBackground
        }
    } else {
        when (themeName) {
            "Emerald Sage" -> Color(0xFFECFDF5)
            "Rose Quartz" -> Color(0xFFFFF1F2)
            "Ocean Calm" -> Color(0xFFF0FDFA)
            "Honey Peach" -> Color(0xFFFFF7ED)
            else -> PastelBackground
        }
    }

    val surfaceColor = if (darkTheme) {
        when (themeName) {
            "Emerald Sage" -> Color(0xFF064E3B)
            "Rose Quartz" -> Color(0xFF881337)
            "Ocean Calm" -> Color(0xFF134E5E)
            "Honey Peach" -> Color(0xFF7C2D12)
            else -> CosmicSurface
        }
    } else {
        Color.White.copy(alpha = 0.75f) // Keeps high-class glassmorphic overlay depth rendering
    }

    val onBackground = if (darkTheme) Color(0xFFEDE8FC) else Color(0xFF1E1A34)
    val onSurface = if (darkTheme) Color.White else Color(0xFF1E1A34)

    return if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color(0xFF0F0E17),
            secondary = secondaryColor,
            tertiary = tertiaryColor,
            background = backgroundColor,
            surface = surfaceColor,
            onBackground = onBackground,
            onSurface = onSurface,
            surfaceVariant = Color(0x1F29263E),
            onSurfaceVariant = onBackground
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            secondary = secondaryColor,
            tertiary = tertiaryColor,
            background = backgroundColor,
            surface = surfaceColor,
            onPrimaryContainer = primaryColor,
            onBackground = onBackground,
            onSurface = onSurface,
            surfaceVariant = primaryColor.copy(alpha = 0.08f),
            onSurfaceVariant = primaryColor
        )
    }
}

fun getFontFamilyForName(fontName: String): FontFamily {
    return when (fontName) {
        "Serif" -> FontFamily.Serif
        "Monospace" -> FontFamily.Monospace
        "Cursive" -> FontFamily.Cursive
        else -> FontFamily.SansSerif
    }
}

fun getTypographyForFont(fontFamily: FontFamily): Typography {
    return Typography(
        displayLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.5).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.sp
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.25.sp
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.5.sp
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.5.sp
        )
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeName: String = "Sunset Violet",
    fontName: String = "Sans-Serif",
    isAccentEnabled: Boolean = false,
    customAccentHex: String = "#7C3AED",
    content: @Composable () -> Unit
) {
    val colorScheme = getColorSchemeForTheme(themeName, darkTheme, customAccentHex, isAccentEnabled)
    val fontFamily = getFontFamilyForName(fontName)
    val typography = getTypographyForFont(fontFamily)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
