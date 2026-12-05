package com.arisefree.presentation.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00D4AA),
    primaryContainer = Color(0xFF004D3F),
    secondary = Color(0xFF6C63FF),
    secondaryContainer = Color(0xFF2A2475),
    tertiary = Color(0xFFFF6B6B),
    tertiaryContainer = Color(0xFF751A1A),
    surface = Color(0xFF121212),
    surfaceVariant = Color(0xFF1E1E1E),
    background = Color(0xFF0A0A0A),
    error = Color(0xFFCF6679),
    onPrimary = Color(0xFF000000),
    onPrimaryContainer = Color(0xFFB8F5E8),
    onSecondary = Color(0xFF000000),
    onSecondaryContainer = Color(0xFFDAD6FF),
    onTertiary = Color(0xFF000000),
    onSurface = Color(0xFFE6E6E6),
    onSurfaceVariant = Color(0xFFCAC4D0),
    onBackground = Color(0xFFE6E6E6),
    onError = Color(0xFF000000),
    outline = Color(0xFF8E8E93),
    outlineVariant = Color(0xFF424247),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFFE6E6E6),
    inverseOnSurface = Color(0xFF121212),
    inversePrimary = Color(0xFF008F7A)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF009B7D),
    primaryContainer = Color(0xFFB8F5E8),
    secondary = Color(0xFF5C52D6),
    secondaryContainer = Color(0xFFDAD6FF),
    tertiary = Color(0xFFC62828),
    tertiaryContainer = Color(0xFFFFDAD6),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF5F5F5),
    background = Color(0xFFFAFAFA),
    error = Color(0xFFBA1A1A),
    onPrimary = Color(0xFFFFFFFF),
    onPrimaryContainer = Color(0xFF003028),
    onSecondary = Color(0xFFFFFFFF),
    onSecondaryContainer = Color(0xFF1A144A),
    onTertiary = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1A1A),
    onSurfaceVariant = Color(0xFF424247),
    onBackground = Color(0xFF1A1A1A),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFF737373),
    outlineVariant = Color(0xFFC4C4C4),
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),
    inverseSurface = Color(0xFF121212),
    inverseOnSurface = Color(0xFFE6E6E6),
    inversePrimary = Color(0xFF00D4AA)
)

@Composable
fun AriseFreeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val context = LocalContext.current
    val activity = context as? Activity

    SideEffect {
        activity?.window?.let {
            WindowCompat.setDecorFitsSystemWindows(it, false)
            it.statusBarColor = colorScheme.background.toArgb()
            it.navigationBarColor = colorScheme.background.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

object Typography {
    val displayLarge = androidx.compose.material3.Typography.default.displayLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    )
    val displayMedium = androidx.compose.material3.Typography.default.displayMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    )
    val displaySmall = androidx.compose.material3.Typography.default.displaySmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    )
    val headlineLarge = androidx.compose.material3.Typography.default.headlineLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    )
    val headlineMedium = androidx.compose.material3.Typography.default.headlineMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
    )
    val headlineSmall = androidx.compose.material3.Typography.default.headlineSmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
    )
    val titleLarge = androidx.compose.material3.Typography.default.titleLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
    )
    val titleMedium = androidx.compose.material3.Typography.default.titleMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    )
    val titleSmall = androidx.compose.material3.Typography.default.titleSmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    )
    val bodyLarge = androidx.compose.material3.Typography.default.bodyLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    )
    val bodyMedium = androidx.compose.material3.Typography.default.bodyMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    )
    val bodySmall = androidx.compose.material3.Typography.default.bodySmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    )
    val labelLarge = androidx.compose.material3.Typography.default.labelLarge.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    )
    val labelMedium = androidx.compose.material3.Typography.default.labelMedium.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
    )
    val labelSmall = androidx.compose.material3.Typography.default.labelSmall.copy(
        fontFamily = androidx.compose.ui.text.font.FontFamily.Default
    )
}