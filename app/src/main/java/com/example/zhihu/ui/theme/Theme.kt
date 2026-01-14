package com.example.zhihu.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme =
        darkColorScheme(
                primary = Primary,
                onPrimary = White,
                primaryContainer = PrimaryDark,
                onPrimaryContainer = White,
                secondary = Gray500,
                onSecondary = White,
                secondaryContainer = Gray700,
                onSecondaryContainer = Gray200,
                tertiary = ZhihuBlueLight,
                onTertiary = White,
                background = BackgroundDark,
                onBackground = TextPrimaryDark,
                surface = SurfaceDark,
                onSurface = TextPrimaryDark,
                surfaceVariant = CardDark,
                onSurfaceVariant = TextSecondaryDark,
                outline = DividerDark,
                error = Red,
                onError = White
        )

private val LightColorScheme =
        lightColorScheme(
                primary = Primary,
                onPrimary = White,
                primaryContainer = PrimaryLight,
                onPrimaryContainer = White,
                secondary = Gray500,
                onSecondary = White,
                secondaryContainer = Gray200,
                onSecondaryContainer = Gray700,
                tertiary = ZhihuBlue,
                onTertiary = White,
                background = BackgroundLight,
                onBackground = TextPrimaryLight,
                surface = SurfaceLight,
                onSurface = TextPrimaryLight,
                surfaceVariant = CardLight,
                onSurfaceVariant = TextSecondaryLight,
                outline = DividerLight,
                error = Red,
                onError = White
        )

@Composable
fun ZhihuTheme(
        darkTheme: Boolean = isSystemInDarkTheme(),
        // 是否使用动态颜色（Android 12+）
        dynamicColor: Boolean = false,
        content: @Composable () -> Unit
) {
    val colorScheme =
            when {
                dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                    val context = LocalContext.current
                    if (darkTheme) dynamicDarkColorScheme(context)
                    else dynamicLightColorScheme(context)
                }
                darkTheme -> DarkColorScheme
                else -> LightColorScheme
            }

    // 选择扩展颜色
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    // 使用 CompositionLocalProvider 提供扩展颜色
    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
    }
}
