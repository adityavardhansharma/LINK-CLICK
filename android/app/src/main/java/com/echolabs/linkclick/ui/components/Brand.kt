package com.echolabs.linkclick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em

@Composable
fun copperBrush(): Brush {
    val primary = MaterialTheme.colorScheme.primary
    return Brush.linearGradient(listOf(primary, primary.copy(alpha = 0.62f).compositeOverSurface()))
}

@Composable
private fun Color.compositeOverSurface(): Color {
    val bg = MaterialTheme.colorScheme.surface
    return Color(
        red = red * alpha + bg.red * (1 - alpha),
        green = green * alpha + bg.green * (1 - alpha),
        blue = blue * alpha + bg.blue * (1 - alpha),
    )
}

/** The app mark: a copper tile with a chain link, echoing the web header logo. */
@Composable
fun BrandMark(size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val corner = RoundedCornerShape(size * 0.3f)
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier
            .size(size)
            .shadow(size * 0.25f, corner, ambientColor = primary, spotColor = primary)
            .background(
                Brush.linearGradient(listOf(primary, MaterialTheme.colorScheme.tertiary)),
                corner,
            )
            .border(1.dp, Color.White.copy(alpha = 0.18f), corner),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Rounded.Link,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(size * 0.56f).rotate(-45f),
        )
    }
}

/** "LINK CLICK": copper gradient LINK, ink CLICK, like the web header. */
@Composable
fun Wordmark(style: TextStyle = MaterialTheme.typography.titleLarge, modifier: Modifier = Modifier) {
    val brush = copperBrush()
    val ink = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(brush = brush, fontWeight = FontWeight.Black)) { append("LINK") }
            withStyle(SpanStyle(color = ink, fontWeight = FontWeight.Black)) { append(" CLICK") }
        },
        style = style.copy(letterSpacing = (-0.01).em),
        modifier = modifier,
    )
}
