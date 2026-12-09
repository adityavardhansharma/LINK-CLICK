package com.echolabs.linkclick.ui.flick

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.ui.components.Favicon
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk
import com.echolabs.linkclick.ui.util.displayUrl

/** What the island is showing: a link waiting on the clipboard, or one just caught into a space. */
sealed interface CatchState {
    data class Ready(val url: String) : CatchState
    data class Caught(val url: String, val spaceName: String) : CatchState
}

/**
 * The catch island: grows out of the top of the screen when a link is on the clipboard.
 * Catching files it into the current space; the island swells 3% to confirm, then tucks away.
 */
@Composable
fun CatchIsland(
    state: CatchState?,
    onCatch: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keep drawing the last state while the island tucks away.
    val last = remember { mutableStateOf(state) }
    if (state != null) last.value = state
    AnimatedVisibility(
        visible = state != null,
        enter = fadeIn(tween(180)) + expandHorizontally(Motion.soft(), expandFrom = Alignment.CenterHorizontally),
        exit = fadeOut(tween(160)) + shrinkHorizontally(Motion.soft(), shrinkTowards = Alignment.CenterHorizontally),
        modifier = modifier,
    ) {
        val current = last.value ?: return@AnimatedVisibility
        val swell = remember { Animatable(1f) }
        LaunchedEffect(current is CatchState.Caught) {
            if (current is CatchState.Caught) {
                swell.animateTo(1.03f, tween(140))
                swell.animateTo(1f, Motion.soft())
            }
        }
        val url = when (current) {
            is CatchState.Ready -> current.url
            is CatchState.Caught -> current.url
        }
        Row(
            Modifier
                .graphicsLayer { scaleX = swell.value; scaleY = swell.value }
                .widthIn(max = 340.dp)
                .shadow(18.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(Color.Black)
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(28.dp))
                .height(56.dp)
                .padding(start = 8.dp, end = 6.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = current is CatchState.Caught,
                transitionSpec = { (fadeIn(tween(200)) + scaleIn(Motion.snappy(), initialScale = 0.7f)).togetherWith(fadeOut(tween(120))) },
                label = "island-tile",
            ) { caught ->
                if (caught) {
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(Tomato), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Check, null, tint = TomatoInk, modifier = Modifier.size(22.dp))
                    }
                } else {
                    Favicon(url, size = 40.dp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f, fill = false).widthIn(min = 120.dp, max = 190.dp)) {
                Text(
                    when (current) {
                        is CatchState.Ready -> "ON YOUR CLIPBOARD"
                        is CatchState.Caught -> "CAUGHT INTO ${current.spaceName.uppercase()}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (current is CatchState.Caught) Color(0xFFFF7A5C) else Color.White.copy(alpha = 0.55f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(displayUrl(url), style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(10.dp))
            if (current is CatchState.Ready) {
                Box(
                    Modifier.height(44.dp).clip(RoundedCornerShape(22.dp)).background(Tomato).press(onCatch, label = "Catch this link").padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Catch", style = MaterialTheme.typography.labelLarge, color = TomatoInk) }
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(22.dp)).press(onDismiss, label = "Dismiss"),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Rounded.Close, "Dismiss", tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp)) }
            } else {
                Spacer(Modifier.width(6.dp))
            }
        }
    }
}
