package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CyanBright,
    onPrimary = SlateVoid,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = CyanBright,
    secondary = TealSecondary,
    onSecondary = SlateVoid,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = AmberAccent,
    onTertiary = SlateVoid,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = Color(0xFFFFD699),
    background = SlateVoid,
    onBackground = SlateTextPrimary,
    surface = SlateDeep,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLowest = SlateVoid,
    surfaceContainerLow = SlateDeep,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = SlateSurfaceHigh,
    surfaceContainerHighest = Color(0xFF213D54),
    outline = SlateOutline,
    outlineVariant = Color(0xFF1F384C),
    error = ErrorRedDark,
    onError = SlateVoid,
)

private val LightColorScheme = lightColorScheme(
    primary = CyanDeep,
    onPrimary = Color.White,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = CyanDark,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = Color(0xFF003B36),
    tertiary = Color(0xFFC97200),
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF4A2B00),
    background = PorcelainBg,
    onBackground = PorcelainTextPrimary,
    surface = PorcelainSurface,
    onSurface = PorcelainTextPrimary,
    surfaceVariant = PorcelainSurfaceLow,
    onSurfaceVariant = PorcelainTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F9FC),
    surfaceContainer = PorcelainSurfaceLow,
    surfaceContainerHigh = Color(0xFFE0E9F0),
    surfaceContainerHighest = Color(0xFFD5E1EA),
    outline = PorcelainOutline,
    outlineVariant = Color(0xFFDDE7EE),
    error = ErrorRed,
    onError = Color.White,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RotateProTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isKhmer: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = appTypography(isKhmer),
        shapes = AppShapes,
        content = content,
    )
}
