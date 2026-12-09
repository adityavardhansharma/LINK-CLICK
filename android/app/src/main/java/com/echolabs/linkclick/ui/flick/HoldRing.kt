package com.echolabs.linkclick.ui.flick

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.ui.components.LinkIcon
import com.echolabs.linkclick.ui.theme.ChalkInk
import com.echolabs.linkclick.ui.theme.ChalkMuted
import com.echolabs.linkclick.ui.theme.Danger
import com.echolabs.linkclick.ui.theme.SpacePalette
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk
import com.echolabs.linkclick.ui.util.displayUrl
import com.echolabs.linkclick.ui.util.fileDetails
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class RingAction(val label: String, val icon: ImageVector, val tint: Color, val primary: Boolean, val run: () -> Unit)

/**
 * Hold on an item: it lifts into a preview and five actions ease out from under the thumb.
 * Tapping anywhere else, or Back, puts it down.
 */
@Composable
fun HoldRing(
    link: Link,
    spaceName: String,
    palette: SpacePalette,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onMove: () -> Unit,
    onDelete: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    fun then(block: () -> Unit): () -> Unit = { onDismiss(); block() }
    val actions = listOf(
        RingAction("Share", Icons.Rounded.Share, Color.White, false, then(onShare)),
        RingAction("Open", Icons.Rounded.OpenInNew, Color.White, false, then(onOpen)),
        RingAction("Copy link", Icons.Rounded.ContentCopy, TomatoInk, true, then(onCopy)),
        RingAction("Move", Icons.Rounded.DriveFileMove, Color(0xFFFFD43D), false, then(onMove)),
        RingAction("Delete", Icons.Rounded.DeleteOutline, Danger, false, then(onDelete)),
    )
    // Fan-out: each bubble eases out from the centre, 20ms after its neighbour nearer the middle.
    val progress = remember(link.id) { actions.map { Animatable(0f) } }
    val lift = remember(link.id) { Animatable(0f) }
    LaunchedEffect(link.id) {
        launch { lift.animateTo(1f, Motion.soft()) }
        val order = listOf(2, 1, 3, 0, 4)
        order.forEachIndexed { step, i ->
            launch {
                delay(step * 20L)
                progress[i].animateTo(1f, Motion.soft())
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xD9040610))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
    ) {
        // The lifted item.
        Column(
            Modifier
                .statusBarsPadding()
                .padding(top = 40.dp, start = 20.dp, end = 20.dp)
                .graphicsLayer {
                    alpha = lift.value
                    translationY = (1f - lift.value) * 10.dp.toPx()
                    val s = 0.98f + 0.02f * lift.value
                    scaleX = s; scaleY = s
                }
                .shadow(40.dp, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .background(Color.White)
                .fillMaxWidth(),
        ) {
            Box(Modifier.fillMaxWidth().height(112.dp).background(spaceBrush(palette))) {
                LinkIcon(
                    link,
                    size = 56.dp,
                    modifier = Modifier.align(Alignment.BottomStart).offset(x = 18.dp, y = 22.dp).shadow(10.dp, RoundedCornerShape(18.dp)),
                )
            }
            Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 20.dp)) {
                Text(link.title, style = MaterialTheme.typography.headlineSmall, color = ChalkInk, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (link.isFile) fileDetails(link) else displayUrl(link.url),
                    style = MaterialTheme.typography.bodySmall,
                    color = ChalkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.clip(RoundedCornerShape(14.dp)).background(palette.base).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(spaceName, style = MaterialTheme.typography.labelMedium, color = palette.ink)
                    }
                    link.keywords.take(2).forEach { k ->
                        Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFFEEEEF2)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text(k, style = MaterialTheme.typography.labelMedium, color = ChalkInk)
                        }
                    }
                }
            }
        }

        // The ring.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val cx = maxWidth / 2
            val cy = maxHeight * 0.72f
            val radius = 112.dp
            actions.forEachIndexed { i, action ->
                val angle = Math.toRadians(180.0 - i * 45.0)
                val size: Dp = if (action.primary) 76.dp else 60.dp
                val tx = cx + radius * cos(angle).toFloat() - size / 2
                val ty = cy - radius * sin(angle).toFloat() - size / 2
                val p = progress[i].value
                Column(
                    Modifier.offset { IntOffset(tx.roundToPx(), ty.roundToPx()) }.width(size),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .graphicsLayer {
                                // Start a third of the way in toward the thumb, smaller and clear.
                                val inward = 0.35f * (1f - p)
                                translationX = -radius.toPx() * cos(angle).toFloat() * inward
                                translationY = radius.toPx() * sin(angle).toFloat() * inward
                                val s = 0.75f + 0.25f * p
                                scaleX = s; scaleY = s
                                alpha = p
                            }
                            .size(size)
                            .shadow(if (action.primary) 18.dp else 10.dp, CircleShape, ambientColor = if (action.primary) Tomato else Color.Black, spotColor = if (action.primary) Tomato else Color.Black)
                            .clip(CircleShape)
                            .background(if (action.primary) Tomato else Color(0xFF22242F))
                            .border(1.dp, Color.White.copy(alpha = if (action.primary) 0f else 0.1f), CircleShape)
                            .press(action.run, label = action.label),
                        contentAlignment = Alignment.Center,
                    ) { Icon(action.icon, action.label, tint = action.tint, modifier = Modifier.size(if (action.primary) 28.dp else 22.dp)) }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        action.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.wrapContentWidth(unbounded = true).alpha(p),
                    )
                }
            }
        }

        Text(
            "Tap an action, or anywhere to put it down",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp),
        )
    }
}
