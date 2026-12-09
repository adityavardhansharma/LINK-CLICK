package com.echolabs.linkclick.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.echolabs.linkclick.R

@OptIn(ExperimentalTextApi::class)
private fun variable(res: Int, weight: FontWeight) = Font(
    resId = res,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Screen titles and space names. */
val FunnelDisplay = FontFamily(
    variable(R.font.funnel_display_variable, FontWeight.SemiBold),
    variable(R.font.funnel_display_variable, FontWeight.Bold),
    variable(R.font.funnel_display_variable, FontWeight.ExtraBold),
)

/** Everything else. */
val FunnelSans = FontFamily(
    variable(R.font.funnel_sans_variable, FontWeight.Normal),
    variable(R.font.funnel_sans_variable, FontWeight.Medium),
    variable(R.font.funnel_sans_variable, FontWeight.SemiBold),
    variable(R.font.funnel_sans_variable, FontWeight.Bold),
    variable(R.font.funnel_sans_variable, FontWeight.ExtraBold),
)

private val display = TextStyle(fontFamily = FunnelDisplay, fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum")
private val sans = TextStyle(fontFamily = FunnelSans, fontFeatureSettings = "tnum")

val LinkClickTypography = Typography(
    displayLarge = display.copy(fontSize = 54.sp, lineHeight = 52.sp, letterSpacing = (-0.045).em),
    displayMedium = display.copy(fontSize = 42.sp, lineHeight = 44.sp, letterSpacing = (-0.035).em),
    displaySmall = display.copy(fontSize = 32.sp, lineHeight = 34.sp, letterSpacing = (-0.035).em),
    headlineLarge = display.copy(fontSize = 30.sp, lineHeight = 34.sp, letterSpacing = (-0.035).em),
    headlineMedium = display.copy(fontSize = 24.sp, lineHeight = 28.sp, letterSpacing = (-0.03).em),
    headlineSmall = display.copy(fontSize = 20.sp, lineHeight = 24.sp, letterSpacing = (-0.02).em),
    titleLarge = display.copy(fontSize = 19.sp, lineHeight = 24.sp, letterSpacing = (-0.02).em),
    titleMedium = sans.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp),
    titleSmall = sans.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 18.sp),
    bodyLarge = sans.copy(fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = sans.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = sans.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = sans.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, lineHeight = 20.sp),
    labelMedium = sans.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 16.sp),
    labelSmall = sans.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.06.em),
)
