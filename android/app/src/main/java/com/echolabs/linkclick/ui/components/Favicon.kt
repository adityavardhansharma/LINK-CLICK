package com.echolabs.linkclick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.ui.theme.FunnelSans
import com.echolabs.linkclick.ui.util.FileCategory
import com.echolabs.linkclick.ui.util.fileCategory
import com.echolabs.linkclick.ui.util.fileExtension
import com.echolabs.linkclick.ui.util.hostOf

/** Lets screenshot tests render monograms without touching the network. */
val LocalFaviconsEnabled = staticCompositionLocalOf { true }

// Deep tones that read well as a letter on a white tile, picked by host.
private val MonogramInks = listOf(
    Color(0xFFF24E1E), Color(0xFF1F3FF0), Color(0xFF0F7A55), Color(0xFFB7410E),
    Color(0xFF5E6AD2), Color(0xFFEA4C89), Color(0xFF111111), Color(0xFF1A73E8),
)

private fun tileShape(size: Dp) = RoundedCornerShape(size * 0.31f)

/** Site favicon on a white tile, the way icons sit on a phone. A coloured letter shows until it loads. */
@Composable
fun Favicon(url: String, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val host = remember(url) { hostOf(url) }
    val ink = MonogramInks[Math.floorMod(host.hashCode(), MonogramInks.size)]
    var loaded by remember(url) { mutableStateOf(false) }
    Box(
        modifier.size(size).clip(tileShape(size)).background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        if (!loaded) {
            Text(
                host.firstOrNull { it.isLetterOrDigit() }?.toString() ?: "•",
                fontFamily = FunnelSans,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.43f).sp,
                color = ink,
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

/** The tile for any item: favicon for a web page, a type label for an uploaded file. */
@Composable
fun LinkIcon(link: Link, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    if (link.isFile) FileTypeIcon(link.fileName, link.fileType, size, modifier)
    else Favicon(link.url, size, modifier)
}

internal fun fileInk(category: FileCategory): Color = when (category) {
    FileCategory.Pdf -> Color(0xFFE5372B)
    FileCategory.Image -> Color(0xFF1F3FF0)
    FileCategory.Document -> Color(0xFF1A73E8)
    FileCategory.Spreadsheet -> Color(0xFF14955F)
    FileCategory.Presentation -> Color(0xFFD9620B)
    FileCategory.Archive -> Color(0xFF8A5A00)
    FileCategory.Audio, FileCategory.Video -> Color(0xFFB0247F)
    FileCategory.Code, FileCategory.Text, FileCategory.Other -> Color(0xFF3D3D44)
}

@Composable
fun FileTypeIcon(fileName: String?, fileType: String?, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val category = fileCategory(fileName, fileType)
    val ext = fileExtension(fileName).uppercase().take(4).ifEmpty { "FILE" }
    Box(
        modifier.size(size).clip(tileShape(size)).background(Color.White),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            ext,
            fontFamily = FunnelSans,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * if (ext.length > 3) 0.2f else 0.24f).sp,
            color = fileInk(category),
            maxLines = 1,
        )
    }
}
