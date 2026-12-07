package com.echolabs.linkclick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.echolabs.linkclick.ui.theme.Baskerville
import com.echolabs.linkclick.ui.theme.folderTint
import com.echolabs.linkclick.ui.util.hostOf

/** Lets screenshot tests render monograms without touching the network. */
val LocalFaviconsEnabled = staticCompositionLocalOf { true }

/**
 * Site icon in a soft tile. Shows a tinted monogram of the domain until (or instead of) the real favicon,
 * so rows never look empty on a slow network.
 */
@Composable
fun Favicon(url: String, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val host = remember(url) { hostOf(url) }
    val tint = folderTint(host)
    val shape = RoundedCornerShape(size * 0.28f)
    var loaded by remember(url) { mutableStateOf(false) }
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(if (loaded) MaterialTheme.colorScheme.surfaceContainerLowest else tint.copy(alpha = 0.14f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), shape),
        contentAlignment = Alignment.Center,
    ) {
        if (!loaded) {
            Text(
                host.firstOrNull { it.isLetterOrDigit() }?.uppercase() ?: "•",
                fontFamily = Baskerville,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.42f).sp,
                color = tint,
            )
        }
        if (LocalFaviconsEnabled.current) {
            AsyncImage(
                model = "https://www.google.com/s2/favicons?sz=128&domain=$host",
                contentDescription = null,
                onSuccess = { loaded = true },
                modifier = Modifier.padding(size * 0.2f).size(size * 0.6f).clip(RoundedCornerShape(4.dp)),
            )
        }
    }
}
