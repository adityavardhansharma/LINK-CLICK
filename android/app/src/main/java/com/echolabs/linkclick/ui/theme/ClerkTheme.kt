package com.echolabs.linkclick.ui.theme

import androidx.compose.ui.graphics.Color
import com.clerk.api.ui.ClerkColors
import com.clerk.api.ui.ClerkTheme

/** Dresses Clerk's prebuilt sign-in screens in the app's parchment-and-copper palette. */
val clerkTheme = ClerkTheme(
    lightColors = ClerkColors(
        primary = Copper,
        primaryForeground = Color.White,
        background = Parchment,
        foreground = Ink,
        mutedForeground = Umber,
        input = Paper,
        inputForeground = Ink,
        border = Rule,
        ring = Copper,
        muted = Linen,
        neutral = Umber,
        danger = Brick,
    ),
    darkColors = ClerkColors(
        primary = NightCopper,
        primaryForeground = NightBackground,
        background = NightBackground,
        foreground = NightInk,
        mutedForeground = NightMuted,
        input = NightSurfaceHigh,
        inputForeground = NightInk,
        border = NightRule,
        ring = NightCopper,
        muted = NightSurface,
        neutral = NightMuted,
        danger = NightBrick,
    ),
)
