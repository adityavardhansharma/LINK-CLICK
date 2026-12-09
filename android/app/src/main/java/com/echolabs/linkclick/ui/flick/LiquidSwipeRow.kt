package com.echolabs.linkclick.ui.flick

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.ui.components.LinkIcon
import com.echolabs.linkclick.ui.theme.Butter
import com.echolabs.linkclick.ui.theme.Danger
import com.echolabs.linkclick.ui.theme.SpacePalette
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

private val RowHeight = 70.dp
private val PullDistance = 132.dp
private val ActionsWidth = 128.dp

/**
 * An item row with Flick's three moves: swipe right to copy (a tomato liquid follows the row and
 * bulges toward the thumb), swipe left to reveal Move and Delete, hold for the action ring.
 * A tap opens the item. Every gesture also exists as an accessibility action.
 */
@Composable
fun LiquidSwipeRow(
    link: Link,
    palette: SpacePalette,
    subtitle: String,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onHold: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    tag: (@Composable () -> Unit)? = null,
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pullPx = with(density) { PullDistance.toPx() }
    val actionsPx = with(density) { ActionsWidth.toPx() }
    val commitPx = pullPx * 0.7f
    val offset = remember(link.id) { Animatable(0f) }
    var armed by remember(link.id) { mutableStateOf(false) }
    var copied by remember(link.id) { mutableStateOf(false) }

    fun settle(target: Float) = scope.launch { offset.animateTo(target, Motion.soft()) }

    fun commitCopy() {
        copied = true
        onCopy()
        scope.launch {
            offset.animateTo(pullPx, Motion.soft())
            delay(420)
            offset.animateTo(0f, Motion.soft())
            copied = false
        }
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(RowHeight)
            .clip(RoundedCornerShape(22.dp))
            .background(palette.deep)
            .semantics {
                onClick(label = "Open") { onOpen(); true }
                customActions = listOf(
                    CustomAccessibilityAction("Copy link") { onCopy(); true },
                    CustomAccessibilityAction("More actions") { onHold(); true },
                    CustomAccessibilityAction("Move to another space") { onMove(); true },
                    CustomAccessibilityAction("Delete") { onDelete(); true },
                )
            },
    ) {
        val x = offset.value

        // Liquid copy track: its right edge bulges toward the finger like a meniscus.
        if (x > 0f) {
            Canvas(Modifier.fillMaxSize()) {
                val w = x + 6.dp.toPx()
                val bulge = min(22.dp.toPx(), w * 0.3f)
                val h = size.height
                val path = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w - bulge, 0f)
                    cubicTo(w - bulge * 0.15f, h * 0.12f, w, h * 0.3f, w, h / 2f)
                    cubicTo(w, h * 0.7f, w - bulge * 0.15f, h * 0.88f, w - bulge, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path, Tomato)
            }
            Row(
                Modifier.fillMaxHeight().padding(start = 16.dp).alpha(((x - with(density) { 36.dp.toPx() }) / (pullPx * 0.4f)).coerceIn(0f, 1f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(34.dp).clip(CircleShape).background(TomatoInk), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, null, tint = Tomato, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    if (copied) "Copied" else if (x >= commitPx) "Let go" else "Copy",
                    style = MaterialTheme.typography.labelLarge,
                    color = TomatoInk,
                )
            }
        }

        // Move / Delete under the row when it's swiped left.
        if (x < 0f) {
            Row(
                Modifier.align(Alignment.CenterEnd).padding(end = 9.dp).alpha((-x / actionsPx).coerceIn(0f, 1f)),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RoundAction(Icons.Rounded.DriveFileMove, "Move to another space", Butter.base, Butter.ink) { settle(0f); onMove() }
                RoundAction(Icons.Rounded.DeleteOutline, "Delete", Danger, Color.White) { settle(0f); onDelete() }
            }
        }

        // The row.
        Row(
            Modifier
                .offset { IntOffset(x.roundToInt(), 0) }
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.row)
                .pointerInput(link.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            armed = false
                            when {
                                offset.value >= commitPx -> commitCopy()
                                offset.value <= -actionsPx * 0.5f -> settle(-actionsPx)
                                else -> settle(0f)
                            }
                        },
                        onDragCancel = { armed = false; settle(0f) },
                        onHorizontalDrag = { change, dx ->
                            change.consume()
                            // Past the commit line the row gets heavier, so the line is felt, not just seen.
                            val resistance = if (offset.value > commitPx || offset.value < -actionsPx) 0.35f else 1f
                            val next = (offset.value + dx * resistance).coerceIn(-actionsPx * 1.2f, pullPx * 1.25f)
                            scope.launch { offset.snapTo(next) }
                            val nowArmed = next >= commitPx
                            if (nowArmed != armed) {
                                armed = nowArmed
                                if (nowArmed) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                    )
                }
                .pointerInput(link.id) {
                    detectTapGestures(
                        onTap = { if (offset.value != 0f) settle(0f) else onOpen() },
                        onLongPress = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            settle(0f)
                            onHold()
                        },
                    )
                }
                .padding(start = 12.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LinkIcon(link, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(link.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (tag != null) {
                Spacer(Modifier.width(8.dp))
                tag()
            }
        }
    }
}

@Composable
private fun RoundAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    Box(
        Modifier.size(52.dp).clip(CircleShape).background(container).press(onClick, label = label),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = content, modifier = Modifier.size(21.dp)) }
}

/** Small coloured tag naming the space an item lives in (search results). */
@Composable
fun SpaceTag(name: String, palette: SpacePalette) {
    Box(
        Modifier.height(26.dp).clip(RoundedCornerShape(13.dp)).background(palette.base).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) { Text(name, style = MaterialTheme.typography.labelMedium, color = palette.ink, maxLines = 1) }
}

