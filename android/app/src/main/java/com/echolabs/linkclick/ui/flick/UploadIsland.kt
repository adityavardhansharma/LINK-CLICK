package com.echolabs.linkclick.ui.flick

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.data.UploadState
import com.echolabs.linkclick.data.UploadState.Phase
import com.echolabs.linkclick.ui.components.FileTypeIcon
import com.echolabs.linkclick.ui.theme.Danger
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk

/**
 * The island while a file uploads: the file's tile, what's happening, and a progress ring.
 * When it's filed, the ring turns into a tick and the link can be copied right there.
 */
@Composable
fun UploadIsland(
    state: UploadState?,
    onCopy: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val last = remember { mutableStateOf(state) }
    if (state != null) last.value = state
    AnimatedVisibility(
        visible = state != null,
        enter = fadeIn(tween(180)) + expandHorizontally(Motion.soft(), expandFrom = Alignment.CenterHorizontally),
        exit = fadeOut(tween(160)) + shrinkHorizontally(Motion.soft(), shrinkTowards = Alignment.CenterHorizontally),
        modifier = modifier,
    ) {
        val current = last.value ?: return@AnimatedVisibility
        val progress by animateFloatAsState(
            if (current.phase == Phase.Uploading) current.fraction else 1f,
            Motion.soft(),
            label = "upload-progress",
        )
        Row(
            Modifier
                .widthIn(max = 340.dp)
                .shadow(18.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.Black)
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(28.dp))
                .height(56.dp)
                .padding(start = 8.dp, end = 8.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FileTypeIcon(current.name, current.type, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f, fill = false).widthIn(min = 130.dp, max = 190.dp)) {
                Text(
                    when (current.phase) {
                        Phase.Uploading -> "UPLOADING · ${(current.fraction * 100).toInt()}%"
                        Phase.Saving -> "FILING INTO ${current.spaceName.uppercase()}"
                        Phase.Done -> "FILED IN ${current.spaceName.uppercase()}"
                        Phase.Failed -> "UPLOAD FAILED"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when (current.phase) {
                        Phase.Done -> Color(0xFFFF7A5C)
                        Phase.Failed -> Danger
                        else -> Color.White.copy(alpha = 0.55f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (current.phase == Phase.Failed) current.message ?: current.name else current.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            when (current.phase) {
                Phase.Done -> {
                    val url = current.url
                    if (url != null) {
                        Box(
                            Modifier.height(44.dp).clip(RoundedCornerShape(22.dp)).background(Tomato).press({ onCopy(url) }, label = "Copy file link").padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text("Copy", style = MaterialTheme.typography.labelLarge, color = TomatoInk) }
                    } else {
                        Icon(Icons.Rounded.Check, null, tint = Tomato, modifier = Modifier.size(24.dp))
                    }
                }
                Phase.Failed -> Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(22.dp)).press(onDismiss, label = "Dismiss"),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Rounded.Close, "Dismiss", tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp)) }
                else -> Canvas(Modifier.size(30.dp)) {
                    val stroke = 3.dp.toPx()
                    val inset = stroke / 2
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke),
                    )
                    drawArc(
                        color = Tomato,
                        startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                        size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}
