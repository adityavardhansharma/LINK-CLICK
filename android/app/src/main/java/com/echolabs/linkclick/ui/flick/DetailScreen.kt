package com.echolabs.linkclick.ui.flick

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.ui.components.LinkIcon
import com.echolabs.linkclick.ui.components.LocalFaviconsEnabled
import com.echolabs.linkclick.ui.theme.SpacePalette
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk
import com.echolabs.linkclick.ui.util.FileCategory
import com.echolabs.linkclick.ui.util.displayUrl
import com.echolabs.linkclick.ui.util.fileCategory
import com.echolabs.linkclick.ui.util.formatBytes
import com.echolabs.linkclick.ui.util.hostOf
import com.echolabs.linkclick.ui.util.relativeTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** One item, full screen, in its space's colour. Copy by sliding the knob across. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    link: Link,
    spaceName: String,
    palette: SpacePalette,
    onBack: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val ink = palette.ink
    var menu by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(spaceBrush(palette))) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 140.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                FrostButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back", ink, onBack)
                Spacer(Modifier.weight(1f))
                FrostButton(Icons.Rounded.Share, "Share", ink, onShare)
                Spacer(Modifier.width(8.dp))
                Box {
                    FrostButton(Icons.Rounded.MoreHoriz, "More", ink) { menu = true }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text("Open") },
                            leadingIcon = { Icon(Icons.Rounded.OpenInNew, null) },
                            onClick = { menu = false; onOpen() },
                        )
                        DropdownMenuItem(
                            text = { Text("Move or edit") },
                            leadingIcon = { Icon(Icons.Rounded.DriveFileMove, null) },
                            onClick = { menu = false; onMove() },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
                            onClick = { menu = false; onDelete() },
                        )
                    }
                }
            }

            Preview(link, Modifier.padding(horizontal = 56.dp, vertical = 16.dp).fillMaxWidth())

            Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(link.title, style = MaterialTheme.typography.displaySmall, color = ink)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Chip(spaceName, solid = true, ink = ink)
                    if (link.isFile) link.fileSize?.let { Chip(formatBytes(it), ink = ink) }
                    else Chip(hostOf(link.url), ink = ink)
                    Chip("Added ${relativeTime(link.createdAt)}", ink = ink)
                    link.keywords.forEach { Chip(it, ink = ink) }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.18f))
                        .press(onOpen, label = "Open")
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Link, null, tint = ink.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(displayUrl(link.url), style = MaterialTheme.typography.bodyMedium, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.OpenInNew, null, tint = ink.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }
        }

        SlideToCopy(
            onCopy = onCopy,
            dark = !palette.isLight,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
        )
    }
}

@Composable
private fun Preview(link: Link, modifier: Modifier) {
    val category = if (link.isFile) fileCategory(link.fileName, link.fileType) else null
    Box(
        modifier
            .rotate(-2.5f)
            .shadow(36.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFFBFAF7))
            .aspectRatio(if (category == FileCategory.Image) 0.8f else 0.86f),
        contentAlignment = Alignment.Center,
    ) {
        if (category == FileCategory.Image && LocalFaviconsEnabled.current) {
            AsyncImage(model = link.url, contentDescription = link.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LinkIcon(link, size = 88.dp, modifier = Modifier.shadow(12.dp, RoundedCornerShape(27.dp)))
                Spacer(Modifier.height(16.dp))
                Text(
                    if (link.isFile) (link.fileName ?: "File") else hostOf(link.url),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF101114),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun Chip(text: String, ink: Color, solid: Boolean = false) {
    Box(
        Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(if (solid) Color.White else ink.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelMedium, color = if (solid) Color(0xFF101114) else ink, maxLines = 1) }
}

@Composable
private fun FrostButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, ink: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(ink.copy(alpha = 0.14f))
            .border(1.dp, ink.copy(alpha = 0.14f), CircleShape)
            .press(onClick, label = label),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = ink, modifier = Modifier.size(20.dp)) }
}

/**
 * Slide the knob across to copy. The fill follows the finger; letting go before 85% springs back.
 * Tapping the knob copies too, so it works without the gesture. It nudges once on first view.
 */
@Composable
fun SlideToCopy(onCopy: () -> Unit, dark: Boolean, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val knob = remember { Animatable(0f) }
    var copied by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(36.dp))
            .background(if (dark) Color.Black.copy(alpha = 0.32f) else Color.Black.copy(alpha = 0.12f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(36.dp)),
    ) {
        val travel = with(density) { (maxWidth - 72.dp).toPx() }

        fun copy() {
            if (copied) return
            copied = true
            onCopy()
            scope.launch {
                knob.animateTo(travel, Motion.soft())
                delay(1400)
                knob.animateTo(0f, Motion.soft())
                copied = false
            }
        }

        LaunchedEffect(Unit) {
            delay(800)
            knob.animateTo(with(density) { 12.dp.toPx() }, tween(380))
            knob.animateTo(0f, tween(420))
        }

        val fraction = if (travel > 0f) (knob.value / travel).coerceIn(0f, 1f) else 0f
        Box(
            Modifier
                .fillMaxHeight()
                .width(with(density) { (knob.value.coerceAtLeast(0f) + 72.dp.toPx()).toDp() })
                .clip(RoundedCornerShape(36.dp))
                .background(Tomato.copy(alpha = 0.25f + 0.75f * fraction)),
        )
        Text(
            if (copied) "Link copied" else "Slide to copy link",
            style = MaterialTheme.typography.labelLarge,
            color = if (copied || fraction > 0.5f) TomatoInk else Color.White.copy(alpha = 0.85f),
            modifier = Modifier.align(Alignment.Center).padding(start = if (copied) 0.dp else 40.dp),
        )
        Box(
            Modifier
                .offset { IntOffset(knob.value.roundToInt(), 0) }
                .padding(6.dp)
                .size(60.dp)
                .shadow(10.dp, CircleShape)
                .clip(CircleShape)
                .background(if (copied) TomatoInk else Tomato)
                .semantics { contentDescription = if (copied) "Link copied" else "Copy link" }
                .press({ copy() }, label = "Copy link")
                .pointerInput(travel) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (knob.value >= travel * 0.85f) copy()
                            else scope.launch { knob.animateTo(0f, Motion.soft()) }
                        },
                        onDragCancel = { scope.launch { knob.animateTo(0f, Motion.soft()) } },
                        onHorizontalDrag = { change, dx ->
                            if (copied) return@detectHorizontalDragGestures
                            change.consume()
                            scope.launch { knob.snapTo((knob.value + dx).coerceIn(0f, travel)) }
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (copied) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                null,
                tint = if (copied) Tomato else TomatoInk,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
