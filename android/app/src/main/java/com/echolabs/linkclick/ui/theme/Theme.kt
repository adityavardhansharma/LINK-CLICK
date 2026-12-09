package com.echolabs.linkclick.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.data.Folder

// Flick is dark by design: the spaces carry the colour, the ground stays ink.
private val FlickColors = darkColorScheme(
    primary = Tomato,
    onPrimary = TomatoInk,
    primaryContainer = Tomato,
    onPrimaryContainer = TomatoInk,
    secondary = Muted,
    onSecondary = Ground,
    secondaryContainer = Surface2,
    onSecondaryContainer = InkWhite,
    tertiary = Cobalt.base,
    onTertiary = InkWhite,
    background = Ground,
    onBackground = InkWhite,
    surface = Ground,
    onSurface = InkWhite,
    surfaceVariant = Surface2,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = Color(0xFF09090A),
    surfaceContainerLow = Surface1,
    surfaceContainer = Surface1,
    surfaceContainerHigh = Surface2,
    surfaceContainerHighest = Surface3,
    surfaceBright = Surface3,
    outline = Color(0xFF3A3A42),
    outlineVariant = Color(0xFF26262C),
    error = Danger,
    onError = InkWhite,
    errorContainer = Color(0xFF3A0F14),
    onErrorContainer = Color(0xFFFFD9DC),
    inverseSurface = InkWhite,
    inverseOnSurface = Ground,
    inversePrimary = Tomato,
    scrim = Color.Black,
)

val LinkClickShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp),
)

/** [darkTheme] is kept for callers; Flick always draws on ink. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun LinkClickTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FlickColors,
        typography = LinkClickTypography,
        shapes = LinkClickShapes,
        content = content,
    )
}

/**
 * Each space's palette, assigned in the order spaces were made so neighbours never share a colour.
 * Screens read it from [LocalSpacePalettes]; without one (tests, previews) the id picks a palette.
 */
fun spacePalettes(folders: List<Folder>): Map<String, SpacePalette> =
    folders.sortedBy { it.createdAt }.mapIndexed { i, f -> f.id to SpacePalettes[i % SpacePalettes.size] }.toMap()

val LocalSpacePalettes = staticCompositionLocalOf<Map<String, SpacePalette>> { emptyMap() }

fun Map<String, SpacePalette>.paletteFor(folderId: String): SpacePalette =
    this[folderId] ?: SpacePalettes[Math.floorMod(folderId.hashCode(), SpacePalettes.size)]

/** A space's colour by name, for older screens that only know the name. */
fun folderTint(seed: String): Color = SpacePalettes[Math.floorMod(seed.hashCode(), SpacePalettes.size)].base
