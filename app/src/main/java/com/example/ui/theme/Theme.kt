package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.local.AppThemeMode

val LocalExtendedGoldColors = staticCompositionLocalOf { GoldenExtendedColors }

@Composable
fun DhanvarshaTheme(
    themeMode: AppThemeMode = AppThemeMode.GOLDEN,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.GOLDEN -> GoldenColorScheme
        AppThemeMode.DARK -> DarkGoldColorScheme
        AppThemeMode.LIGHT -> LightGoldColorScheme
    }

    val extendedColors = when (themeMode) {
        AppThemeMode.GOLDEN -> GoldenExtendedColors
        AppThemeMode.DARK -> DarkExtendedColors
        AppThemeMode.LIGHT -> LightExtendedColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !extendedColors.isDark
                controller.isAppearanceLightNavigationBars = !extendedColors.isDark
            }
        }
    }

    CompositionLocalProvider(LocalExtendedGoldColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DhanvarshaTypography,
            content = content
        )
    }
}
