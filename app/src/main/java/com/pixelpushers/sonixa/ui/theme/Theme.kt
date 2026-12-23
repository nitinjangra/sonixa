package com.pixelpushers.sonixa.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.pixelpushers.sonixa.data.preferences.AppTheme

private val DarkColorScheme = darkColorScheme(
    primary = AccentMintDark,
    onPrimary = Color.Black,
    background = BackgroundDark,
    onBackground = TextDark,
    surface = SurfaceDark,
    onSurface = TextDark,
    surfaceVariant = LineDark,
    onSurfaceVariant = MutedTextDark
)

private val LightColorScheme = lightColorScheme(
    primary = AccentMintLight,
    onPrimary = Color.White,
    background = BackgroundLight,
    onBackground = TextLight,
    surface = SurfaceLight,
    onSurface = TextLight,
    surfaceVariant = LineLight,
    onSurfaceVariant = MutedTextLight
)

private val BlackColorScheme = darkColorScheme(
    primary = AccentMintDark,
    onPrimary = Color.Black,
    background = BackgroundBlack,
    onBackground = TextBlack,
    surface = SurfaceBlack,
    onSurface = TextBlack,
    surfaceVariant = LineBlack,
    onSurfaceVariant = MutedTextBlack
)

fun resolveIsDark(appTheme: AppTheme, isSystemDark: Boolean, isNightTime: Boolean): Boolean {
    return when (appTheme) {
        AppTheme.SYSTEM -> isSystemDark
        AppTheme.LIGHT -> false
        AppTheme.DARK, AppTheme.BLACK -> true
        AppTheme.DAY_NIGHT_AUTO -> isNightTime
    }
}

@Composable
fun SonixaTheme(
    appTheme: AppTheme = AppTheme.SYSTEM,
    materialDesignEnabled: Boolean = true,
    materialYouEnabled: Boolean = true,
    highContrastTextEnabled: Boolean = false,
    dynamicAccentColor: Color? = null,
    secondaryAccentColor: Color? = null,
    content: @Composable () -> Unit
) {
    val isSystemDark = isSystemInDarkTheme()
    val context = LocalContext.current

    val isNightTime = remember {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        hour !in 6..17
    }

    val isDark = resolveIsDark(appTheme, isSystemDark, isNightTime)

    val baseColorScheme = when (appTheme) {
        AppTheme.SYSTEM -> if (isSystemDark) DarkColorScheme else LightColorScheme
        AppTheme.LIGHT -> LightColorScheme
        AppTheme.DARK -> DarkColorScheme
        AppTheme.BLACK -> BlackColorScheme
        AppTheme.DAY_NIGHT_AUTO -> if (isNightTime) DarkColorScheme else LightColorScheme
    }

    val finalColorScheme = when {
        dynamicAccentColor != null -> {
            val fallbackBase = if (appTheme == AppTheme.BLACK) BlackColorScheme else baseColorScheme
            fallbackBase.copy(
                primary = dynamicAccentColor,
                secondary = secondaryAccentColor ?: dynamicAccentColor
            )
        }
        appTheme == AppTheme.BLACK -> BlackColorScheme
        materialDesignEnabled && materialYouEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            baseColorScheme
        }
    }

    val colorSchemeWithContrast = if (highContrastTextEnabled) {
        val contrastOnText = if (isDark) Color.White else Color.Black
        val contrastMutedText = if (isDark) Color(0xFFE8E8E8) else Color(0xFF171717)
        finalColorScheme.copy(
            onBackground = contrastOnText,
            onSurface = contrastOnText,
            onSurfaceVariant = contrastMutedText,
            onPrimaryContainer = contrastOnText,
            onSecondaryContainer = contrastOnText
        )
    } else {
        finalColorScheme
    }

    MaterialTheme(
        colorScheme = colorSchemeWithContrast,
        typography = Typography,
        content = content
    )
}
