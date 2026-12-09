package com.echolabs.linkclick.ui.theme

import androidx.compose.ui.graphics.Color
import com.clerk.api.ui.ClerkColors
import com.clerk.api.ui.ClerkTheme

private val flickClerkColors = ClerkColors(
    primary = Tomato,
    primaryForeground = TomatoInk,
    background = Ground,
    foreground = InkWhite,
    mutedForeground = Muted,
    input = Surface1,
    inputForeground = InkWhite,
    border = Color(0xFF2A2A30),
    ring = Tomato,
    muted = Surface1,
    neutral = Muted,
    danger = Danger,
)

/** Dresses Clerk's prebuilt sign-in screens in Flick's ink and tomato. */
val clerkTheme = ClerkTheme(lightColors = flickClerkColors, darkColors = flickClerkColors)
