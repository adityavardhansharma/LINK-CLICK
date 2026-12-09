package com.echolabs.linkclick.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk

/** The app mark: a tomato tile with a chain link. */
@Composable
fun BrandMark(size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val corner = RoundedCornerShape(size * 0.31f)
    Box(
        modifier.size(size).shadow(size * 0.3f, corner, ambientColor = Tomato, spotColor = Tomato).clip(corner).background(Tomato),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Link, contentDescription = null, tint = TomatoInk, modifier = Modifier.size(size * 0.56f).rotate(-45f))
    }
}

/** "link·click" in Funnel Display, the dot in tomato. */
@Composable
fun Wordmark(style: TextStyle = MaterialTheme.typography.headlineMedium, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = Color.White)) { append("link") }
            withStyle(SpanStyle(color = Tomato)) { append("·") }
            withStyle(SpanStyle(color = Color.White)) { append("click") }
        },
        style = style,
        modifier = modifier,
    )
}
