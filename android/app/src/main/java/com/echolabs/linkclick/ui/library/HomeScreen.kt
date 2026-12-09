package com.echolabs.linkclick.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.data.User
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.LibraryState
import com.echolabs.linkclick.ui.components.LinkIcon
import com.echolabs.linkclick.ui.flick.Dock
import com.echolabs.linkclick.ui.flick.Motion
import com.echolabs.linkclick.ui.flick.SearchOverlay
import com.echolabs.linkclick.ui.flick.press
import com.echolabs.linkclick.ui.flick.spaceBrush
import com.echolabs.linkclick.ui.theme.LocalSpacePalettes
import com.echolabs.linkclick.ui.theme.SpacePalette
import com.echolabs.linkclick.ui.theme.SpacePalettes
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk
import com.echolabs.linkclick.ui.theme.paletteFor
import com.echolabs.linkclick.ui.util.fileDetails
import com.echolabs.linkclick.ui.util.hostOf
import com.echolabs.linkclick.ui.util.plural
import com.echolabs.linkclick.ui.util.relativeTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Strip = 62.dp
private val FrontHeight = 330.dp

/**
 * Home: every space is a card in a stack. Tap a card at the back and it glides to the front;
 * its newest items settle in one after another and copy with a tap.
 */
@Composable
fun HomeScreen(
    user: User,
    state: LibraryState,
    connected: Boolean,
    actions: LibraryActions,
    frontId: String? = null,
    onFront: (String) -> Unit = {},
    searchOpen: Boolean = false,
    onSearchOpen: (Boolean) -> Unit = {},
) {
    val palettes = LocalSpacePalettes.current
    var localFront by remember { mutableStateOf(frontId) }
    val front = frontId ?: localFront
    val showSearch = searchOpen || state.searching

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                // Room for the catch island, which floats over the top of every screen.
                .padding(top = 64.dp, bottom = 120.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text("Spaces", style = MaterialTheme.typography.displayMedium, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    val things = state.folders.sumOf { it.linkCount }
                    Text(
                        if (state.loaded) "${plural(state.folders.size, "space")} · ${plural(things, "thing")} kept" else "Opening your spaces…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.6f),
                    )
                }
                AccountButton(user, actions.signOut)
            }

            AnimatedVisibility(!connected) {
                Row(
                    Modifier.padding(start = 16.dp, top = 12.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.08f)).padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.CloudOff, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Offline — changes sync when you’re back", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                }
            }

            Spacer(Modifier.height(20.dp))
            when {
                !state.loaded -> LoadingStack()
                state.folders.isEmpty() -> EmptyStack(actions.newFolder)
                else -> SpaceStack(
                    spaces = state.folders,
                    palettes = { palettes.paletteFor(it) },
                    frontId = front,
                    onFront = { localFront = it; onFront(it) },
                    actions = actions,
                )
            }
        }

        Dock(
            onSpaces = {},
            onAdd = { actions.addLink(front ?: state.folders.firstOrNull()?.id) },
            onSearch = { onSearchOpen(true) },
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
        )

        AnimatedVisibility(
            visible = showSearch,
            enter = fadeIn(tween(180)) + slideInVertically(Motion.soft()) { -it / 12 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it / 12 },
        ) {
            SearchOverlay(
                state = state,
                onQuery = actions.onQuery,
                onClose = { actions.onQuery(""); onSearchOpen(false) },
                actions = actions,
            )
        }
    }
}

@Composable
private fun SpaceStack(
    spaces: List<FolderSummary>,
    palettes: (String) -> SpacePalette,
    frontId: String?,
    onFront: (String) -> Unit,
    actions: LibraryActions,
) {
    val front = spaces.firstOrNull { it.id == frontId } ?: spaces.first()
    val ordered = spaces.filter { it.id != front.id } + front
    val height = Strip * (ordered.size - 1) + FrontHeight

    Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(height)) {
        ordered.forEachIndexed { i, space ->
            key(space.id) {
                val isFront = space.id == front.id
                val top by animateDpAsState(Strip * i, Motion.soft(), label = "card-top")
                val cardHeight by animateDpAsState(if (isFront) FrontHeight else Strip + 40.dp, Motion.soft(), label = "card-height")
                val depth = ordered.size - 1 - i
                val scale by animateFloatAsState(if (isFront) 1f else (1f - 0.015f * depth).coerceAtLeast(0.9f), Motion.soft(), label = "card-scale")
                SpaceCard(
                    space = space,
                    palette = palettes(space.id),
                    isFront = isFront,
                    onPick = { if (isFront) actions.openFolder(space) else onFront(space.id) },
                    actions = actions,
                    modifier = Modifier
                        .zIndex(i.toFloat())
                        .offset(y = top)
                        .height(cardHeight)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            transformOrigin = TransformOrigin(0.5f, 0f)
                        },
                )
            }
        }
    }
}

@Composable
private fun SpaceCard(
    space: FolderSummary,
    palette: SpacePalette,
    isFront: Boolean,
    onPick: () -> Unit,
    actions: LibraryActions,
    modifier: Modifier = Modifier,
) {
    val ink = palette.ink
    val items = space.links.take(3)
    var copiedId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(copiedId) {
        if (copiedId != null) {
            delay(1300)
            copiedId = null
        }
    }

    // Items settle in one after another (30ms apart) each time this card comes to the front.
    val appear = remember { List(3) { Animatable(if (isFront) 1f else 0f) } }
    LaunchedEffect(isFront) {
        if (isFront) {
            appear.forEach { it.snapTo(0f) }
            appear.forEachIndexed { j, a -> launch { delay(120L + 30L * j); a.animateTo(1f, Motion.soft()) } }
        }
    }

    Column(
        modifier
            .fillMaxWidth()
            .shadow(if (isFront) 24.dp else 10.dp, RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp))
            .background(spaceBrush(palette))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(30.dp)),
    ) {
        Row(
            Modifier.fillMaxWidth().height(66.dp).press(onPick, label = if (isFront) "Open ${space.name}" else "Show ${space.name}").padding(start = 22.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(space.name, style = MaterialTheme.typography.headlineMedium, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Row(Modifier.padding(end = 10.dp)) {
                items.forEachIndexed { j, link ->
                    LinkIcon(
                        link,
                        size = 26.dp,
                        modifier = Modifier.offset(x = (-7 * j).dp).border(2.dp, palette.base, RoundedCornerShape(9.dp)),
                    )
                }
            }
            Box(
                Modifier.height(30.dp).widthIn(min = 34.dp).clip(RoundedCornerShape(15.dp)).background(palette.pill).padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Text("${space.linkCount}", style = MaterialTheme.typography.labelMedium, color = ink) }
        }

        Column(Modifier.padding(horizontal = 12.dp).padding(top = 2.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (items.isEmpty()) {
                Text(
                    "Nothing in ${space.name} yet. Catch a link or tap + to add one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ink.copy(alpha = 0.8f),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                )
            }
            items.forEachIndexed { j, link ->
                val copied = copiedId == link.id
                val p = appear[j].value
                Row(
                    Modifier
                        .graphicsLayer { alpha = p; translationY = (1f - p) * 10.dp.toPx() }
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (copied) Tomato else palette.chip)
                        .press({ actions.copyLink(link); copiedId = link.id }, label = "Copy link to ${link.title}")
                        .padding(start = 9.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LinkIcon(link, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        val textInk = if (copied) TomatoInk else ink
                        Text(link.title, style = MaterialTheme.typography.titleMedium, color = textInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(itemLine(link), style = MaterialTheme.typography.bodySmall, color = textInk.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(
                        Modifier.height(28.dp).clip(RoundedCornerShape(14.dp)).background(if (copied) TomatoInk.copy(alpha = 0.12f) else palette.pill).padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (copied) Icon(Icons.Rounded.Check, "Copied", tint = TomatoInk, modifier = Modifier.size(16.dp))
                        else Text("Copy", style = MaterialTheme.typography.labelMedium, color = ink)
                    }
                }
            }
            Row(
                Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.pill)
                    .press({ actions.openFolder(space) }, label = "Open ${space.name}"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Open ${space.name}", style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = ink, modifier = Modifier.size(16.dp))
            }
        }
    }
}

internal fun itemLine(link: Link): String =
    "${if (link.isFile) fileDetails(link) else hostOf(link.url)} · ${relativeTime(link.createdAt)}"

@Composable
private fun AccountButton(user: User, onSignOut: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    val initials = user.name.split(' ', '.', '_').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
        .ifEmpty { user.email.take(2).uppercase() }
    Box {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Brush.sweepGradient(SpacePalettes.map { it.base } + Tomato + SpacePalettes.first().base))
                .press({ open = true }, label = "Account")
                .padding(3.dp)
                .clip(CircleShape)
                .background(Color(0xFF16161C)),
            contentAlignment = Alignment.Center,
        ) { Text(initials, style = MaterialTheme.typography.labelMedium, color = Color.White) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = {
                    Column {
                        Text(user.name, style = MaterialTheme.typography.titleSmall)
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                    }
                },
                onClick = {},
                enabled = false,
            )
            DropdownMenuItem(
                text = { Text("Sign out") },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Logout, null) },
                onClick = { open = false; onSignOut() },
            )
        }
    }
}

@Composable
private fun LoadingStack() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(Strip * 2 + FrontHeight)) {
        repeat(3) { i ->
            Box(
                Modifier
                    .offset(y = Strip * i)
                    .fillMaxWidth()
                    .height(if (i == 2) FrontHeight else Strip + 40.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color.White.copy(alpha = 0.05f + 0.03f * i)),
            )
        }
    }
}

@Composable
private fun EmptyStack(onNewSpace: () -> Unit) {
    val palette = SpacePalettes.first()
    Column(
        Modifier
            .padding(horizontal = 14.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(spaceBrush(palette))
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Make your first space", style = MaterialTheme.typography.headlineMedium, color = palette.ink)
        Text(
            "Spaces hold the links and files you keep. Make one, then catch links from your clipboard or share them here from any app.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.ink.copy(alpha = 0.85f),
        )
        Row(
            Modifier
                .padding(top = 8.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .press(onNewSpace, label = "New space")
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Add, null, tint = palette.base, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("New space", style = MaterialTheme.typography.labelLarge, color = palette.base)
        }
    }
}
