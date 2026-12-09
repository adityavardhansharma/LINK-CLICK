package com.echolabs.linkclick.ui.theme

import androidx.compose.ui.graphics.Color

// Flick: one confident colour per space, one action colour (Tomato), everything else ink.

internal val Ground = Color(0xFF0C0C0D)
internal val Surface1 = Color(0xFF17171A)
internal val Surface2 = Color(0xFF1E1E22)
internal val Surface3 = Color(0xFF2A2A30)
internal val InkWhite = Color(0xFFFFFFFF)
internal val Muted = Color(0xFFA3A3A8)
internal val Hairline = Color(0x14FFFFFF)

/** The single action colour: Catch, +, Copied, slide to copy. Text on it is [TomatoInk]. */
val Tomato = Color(0xFFFF4F2E)
val TomatoInk = Color(0xFF140804)
val Danger = Color(0xFFFF4D5E)

/** Chalk: the light sheet surface used by bottom sheets. */
val Chalk = Color(0xFFF3F1EB)
val ChalkInk = Color(0xFF101114)
val ChalkMuted = Color(0xFF5E6170)
val ChalkLine = Color(0xFFE3E0D7)

/**
 * A space's colours. [base] fills its card, [light] is the same hue lit from the top-left,
 * [ink] is text on the card, [deep] is the screen ground inside the space and [row] its item rows.
 */
data class SpacePalette(
    val name: String,
    val base: Color,
    val light: Color,
    val ink: Color,
    val deep: Color,
    val row: Color,
) {
    val isLight: Boolean get() = ink != InkWhite
    /** Translucent fill for chips and pills on the card. */
    val chip: Color get() = if (isLight) Color.White.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.14f)
    val pill: Color get() = if (isLight) ink.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.18f)
}

val Cobalt = SpacePalette("Cobalt", Color(0xFF1F3FF0), Color(0xFF4F6BFF), InkWhite, Color(0xFF070A1C), Color(0xFF121735))
val Butter = SpacePalette("Butter", Color(0xFFFFD43D), Color(0xFFFFEA94), Color(0xFF1C1604), Color(0xFF151103), Color(0xFF26200C))
val Forest = SpacePalette("Forest", Color(0xFF0F5A43), Color(0xFF1F8A68), InkWhite, Color(0xFF04130E), Color(0xFF10251E))
val Sky = SpacePalette("Sky", Color(0xFF6DBDFA), Color(0xFFB5E0FF), Color(0xFF06202E), Color(0xFF041119), Color(0xFF10212D))
val ChalkSpace = SpacePalette("Chalk", Color(0xFFE6E2D8), Color(0xFFFFFFFF), Color(0xFF16140F), Color(0xFF111110), Color(0xFF1E1D1A))

val SpacePalettes = listOf(Cobalt, Butter, Forest, Sky, ChalkSpace)

/** Colour for file-type labels on white tiles. */
internal val PdfRed = Color(0xFFE5372B)
internal val SheetGreen = Color(0xFF14955F)
