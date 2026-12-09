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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import coil.compose.AsyncImage
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.ui.util.FileCategory
import com.echolabs.linkclick.ui.util.fileCategory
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

/** Site favicon for a saved web page, or a file-type badge for an uploaded file. */
@Composable
fun LinkIcon(link: Link, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    if (link.isFile) {
        FileTypeIcon(fileCategory(link.fileName, link.fileType), size, modifier)
    } else {
        Favicon(link.url, size, modifier)
    }
}

private fun FileCategory.style(): Pair<ImageVector, Color> = when (this) {
    FileCategory.Image -> Icons.Rounded.Image to Color(0xFF7C3AED)
    FileCategory.Pdf -> Icons.Rounded.PictureAsPdf to Color(0xFFDC2626)
    FileCategory.Document -> Icons.Rounded.Description to Color(0xFF2563EB)
    FileCategory.Spreadsheet -> Icons.Rounded.TableChart to Color(0xFF059669)
    FileCategory.Presentation -> Icons.Rounded.Slideshow to Color(0xFFEA580C)
    FileCategory.Archive -> Icons.Rounded.FolderZip to Color(0xFFB45309)
    FileCategory.Audio -> Icons.Rounded.AudioFile to Color(0xFFDB2777)
    FileCategory.Video -> Icons.Rounded.VideoFile to Color(0xFFC026D3)
    FileCategory.Code -> Icons.Rounded.Code to Color(0xFF475569)
    FileCategory.Text -> Icons.AutoMirrored.Rounded.Article to Color(0xFF57534E)
    FileCategory.Other -> Icons.AutoMirrored.Rounded.InsertDriveFile to Color(0xFF78716C)
}

@Composable
fun FileTypeIcon(category: FileCategory, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val (icon, tint) = category.style()
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * 0.55f))
    }
}
