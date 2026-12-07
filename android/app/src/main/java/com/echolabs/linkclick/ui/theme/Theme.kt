package com.echolabs.linkclick.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Copper,
    onPrimary = Color.White,
    primaryContainer = Sand,
    onPrimaryContainer = CopperDeep,
    secondary = SandInk,
    onSecondary = Color.White,
    secondaryContainer = Sand,
    onSecondaryContainer = SandInk,
    tertiary = CopperDeep,
    background = Parchment,
    onBackground = Ink,
    surface = Parchment,
    onSurface = Ink,
    surfaceVariant = Linen,
    onSurfaceVariant = Umber,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Paper,
    surfaceContainer = Paper,
    surfaceContainerHigh = Linen,
    surfaceContainerHighest = Sand,
    surfaceBright = Paper,
    outline = Wheat,
    outlineVariant = Rule,
    error = Brick,
    onError = Color.White,
    errorContainer = Color(0xFFF6E1DA),
    onErrorContainer = Color(0xFF7A2B1B),
    inverseSurface = Ink,
    inverseOnSurface = Parchment,
    inversePrimary = NightCopper,
    scrim = Color(0xFF1C1713),
)

private val DarkColors = darkColorScheme(
    primary = NightCopper,
    onPrimary = Color(0xFF2B1D10),
    primaryContainer = Color(0xFF4A3622),
    onPrimaryContainer = Color(0xFFF3D9BE),
    secondary = NightMuted,
    onSecondary = NightBackground,
    secondaryContainer = NightSurfaceHighest,
    onSecondaryContainer = NightInk,
    tertiary = Color(0xFFE9C9A6),
    background = NightBackground,
    onBackground = NightInk,
    surface = NightBackground,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = Color(0xFF110E0B),
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHighest,
    surfaceBright = NightSurfaceHigh,
    outline = Color(0xFF5A4C3F),
    outlineVariant = NightRule,
    error = NightBrick,
    onError = Color(0xFF3A0E05),
    errorContainer = Color(0xFF4A1C12),
    onErrorContainer = Color(0xFFFFDAD1),
    inverseSurface = NightInk,
    inverseOnSurface = NightBackground,
    inversePrimary = Copper,
    scrim = Color.Black,
)

val LinkClickShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun LinkClickTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = LinkClickTypography,
        shapes = LinkClickShapes,
        content = content,
    )
}

val ColorScheme.isDark: Boolean get() = background == NightBackground

fun folderTint(seed: String): Color = FolderTints[Math.floorMod(seed.hashCode(), FolderTints.size)]
