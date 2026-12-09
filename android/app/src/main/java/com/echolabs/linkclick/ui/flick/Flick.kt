package com.echolabs.linkclick.ui.flick

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.ui.theme.ChalkInk
import com.echolabs.linkclick.ui.theme.SpacePalette
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk

/**
 * Flick motion: calm springs, nothing loops. One soft spring for movement and one quick
 * curve for presses, so every screen feels like the same material.
 */
object Motion {
    /** Cards, rows and sheets moving into place: a hint of overshoot, no wobble. */
    fun <T> soft() = spring<T>(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
    /** Small things settling (ticks, chips). */
    fun <T> snappy() = spring<T>(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium)
    const val PressScale = 0.97f
}

/** Clickable that dips to 97% while pressed, with no ripple. */
@Composable
fun Modifier.press(onClick: () -> Unit, enabled: Boolean = true, label: String? = null): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) Motion.PressScale else 1f, tween(160), label = "press")
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClickLabel = label, role = Role.Button, onClick = onClick)
}

/** The card fill: the space's colour, lit from the top-left in its own lighter hue. */
fun spaceBrush(palette: SpacePalette): Brush = Brush.radialGradient(
    colors = listOf(palette.light, palette.base),
    center = Offset(0f, 0f),
    radius = 900f,
)

/** Frosted pill used for the dock and floating controls. */
fun Modifier.glass(shape: RoundedCornerShape = RoundedCornerShape(50)): Modifier = this
    .shadow(24.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
    .clip(shape)
    .background(Color(0xE61C1C22))
    .border(1.dp, Color.White.copy(alpha = 0.09f), shape)

/** Bottom dock: spaces, add (tomato), search. */
@Composable
fun Dock(
    onSpaces: () -> Unit,
    onAdd: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    spacesActive: Boolean = true,
) {
    Row(
        modifier.glass().height(66.dp).padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DockButton(Icons.Rounded.ViewAgenda, "Spaces", onSpaces, active = spacesActive)
        Box(
            Modifier
                .size(width = 64.dp, height = 48.dp)
                .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = Tomato, spotColor = Tomato)
                .clip(RoundedCornerShape(24.dp))
                .background(Tomato)
                .press(onAdd, label = "Add a link"),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.Add, "Add a link", tint = TomatoInk, modifier = Modifier.size(26.dp)) }
        DockButton(Icons.Rounded.Search, "Search", onSearch, active = false)
    }
}

@Composable
private fun DockButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, active: Boolean) {
    Box(
        Modifier
            .size(width = 54.dp, height = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (active) Color.White.copy(alpha = 0.1f) else Color.Transparent)
            .press(onClick, label = label),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = if (active) Color.White else Color.White.copy(alpha = 0.75f), modifier = Modifier.size(22.dp)) }
}

/** Snackbars as a white pill with a tomato tick and an optional action (Undo). */
@Composable
fun FlickToastHost(state: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(state, modifier) { data -> FlickToast(data) }
}

@Composable
private fun FlickToast(data: SnackbarData) {
    Row(
        Modifier
            .shadow(20.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White)
            .height(52.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(Tomato), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Check, null, tint = TomatoInk, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(data.visuals.message, style = MaterialTheme.typography.titleSmall, color = ChalkInk, maxLines = 1)
        Spacer(Modifier.width(if (data.visuals.actionLabel != null) 10.dp else 12.dp))
        data.visuals.actionLabel?.let { action ->
            Box(
                Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF0F0F3))
                    .press({ data.performAction() }, label = action)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Text(action, style = MaterialTheme.typography.labelMedium, color = ChalkInk) }
        }
    }
}
