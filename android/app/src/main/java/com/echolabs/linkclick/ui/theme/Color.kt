package com.echolabs.linkclick.ui.theme

import androidx.compose.ui.graphics.Color

// Light palette is the web app's globals.css, verbatim.
internal val Parchment = Color(0xFFF5F1E6)
internal val Ink = Color(0xFF4A3F35)
internal val Paper = Color(0xFFFFFCF5)
internal val Copper = Color(0xFFA67C52)
internal val CopperDeep = Color(0xFF735A3A)
internal val Sand = Color(0xFFE2D8C3)
internal val SandInk = Color(0xFF5C4D3F)
internal val Linen = Color(0xFFECE5D8)
internal val Umber = Color(0xFF7D6B56)
internal val Wheat = Color(0xFFD4C8AA)
internal val Rule = Color(0xFFDBD0BA)
internal val Brick = Color(0xFFB54A35)

// Dark palette: same family, lit by lamplight.
internal val NightBackground = Color(0xFF16120F)
internal val NightSurface = Color(0xFF1F1A16)
internal val NightSurfaceHigh = Color(0xFF2A231D)
internal val NightSurfaceHighest = Color(0xFF342B24)
internal val NightInk = Color(0xFFEFE6D6)
internal val NightMuted = Color(0xFFB5A58F)
internal val NightCopper = Color(0xFFD9A877)
internal val NightRule = Color(0xFF3D332A)
internal val NightBrick = Color(0xFFE8826B)

/** Warm tints used to give each folder its own identity, picked by name hash. */
internal val FolderTints = listOf(
    Color(0xFFA67C52), // copper
    Color(0xFF8D6E4C), // walnut
    Color(0xFF6F7D5C), // olive
    Color(0xFF9A5B45), // terracotta
    Color(0xFF5E6E78), // slate
    Color(0xFFB08A3E), // ochre
    Color(0xFF7A5C73), // plum
)
