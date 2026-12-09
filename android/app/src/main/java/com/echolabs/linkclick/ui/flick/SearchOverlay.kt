package com.echolabs.linkclick.ui.flick

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.ui.LibraryState
import com.echolabs.linkclick.ui.SearchHit
import com.echolabs.linkclick.ui.components.LinkIcon
import com.echolabs.linkclick.ui.library.LibraryActions
import com.echolabs.linkclick.ui.library.itemLine
import com.echolabs.linkclick.ui.theme.ChalkInk
import com.echolabs.linkclick.ui.theme.ChalkMuted
import com.echolabs.linkclick.ui.theme.LocalSpacePalettes
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.paletteFor

private enum class Kind(val label: String) { All("Everything"), Links("Links"), Files("Files") }

/** Search everything: the best match as a card in its space's colour, the rest as swipeable rows. */
@Composable
fun SearchOverlay(
    state: LibraryState,
    onQuery: (String) -> Unit,
    onClose: () -> Unit,
    actions: LibraryActions,
) {
    BackHandler(onBack = onClose)
    val palettes = LocalSpacePalettes.current
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    var kind by remember { mutableStateOf(Kind.All) }

    val hits = state.results.filter {
        when (kind) {
            Kind.All -> true
            Kind.Links -> !it.link.isFile
            Kind.Files -> it.link.isFile
        }
    }
    val fileCount = state.results.count { it.link.isFile }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .weight(1f)
                    .height(52.dp)
                    .border(4.dp, Tomato.copy(alpha = 0.35f), RoundedCornerShape(30.dp))
                    .padding(4.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White)
                    .padding(start = 14.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, null, tint = ChalkInk, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (state.query.isEmpty()) Text("Titles, sites, file names, keywords", style = MaterialTheme.typography.bodyLarge, color = ChalkMuted, maxLines = 1)
                    BasicTextField(
                        value = state.query,
                        onValueChange = onQuery,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = ChalkInk),
                        cursorBrush = SolidColor(Tomato),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    )
                }
                if (state.query.isNotEmpty()) {
                    Box(Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFECEAE4)).press({ onQuery("") }, label = "Clear"), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, "Clear", tint = ChalkMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Box(Modifier.height(48.dp).press(onClose, label = "Cancel").padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.75f))
            }
        }

        if (state.query.isNotBlank()) {
            Row(Modifier.padding(start = 16.dp, top = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Kind.entries.forEach { k ->
                    val count = when (k) {
                        Kind.All -> state.results.size
                        Kind.Links -> state.results.size - fileCount
                        Kind.Files -> fileCount
                    }
                    val on = k == kind
                    Box(
                        Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(if (on) Color.White else Color(0xFF1C1C20))
                            .press({ kind = k }, label = k.label)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${k.label} · $count", style = MaterialTheme.typography.labelMedium, color = if (on) ChalkInk else Color.White)
                    }
                }
            }
        }

        when {
            state.query.isBlank() -> Hint("Search titles, sites, file names and keywords across every space.")
            hits.isEmpty() -> Hint("Nothing matches “${state.query.trim()}”.")
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "top") { TopHit(hits.first(), state.query, actions) }
                if (hits.size > 1) {
                    item(key = "more") {
                        Text(
                            "${hits.size - 1} MORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.padding(start = 6.dp, top = 8.dp),
                        )
                    }
                }
                items(hits.drop(1), key = { it.link.id }) { hit ->
                    val palette = palettes.paletteFor(hit.link.folderId)
                    LiquidSwipeRow(
                        link = hit.link,
                        palette = palette.copy(row = Color(0xFF17171A), deep = Color(0xFF0C0C0D)),
                        subtitle = itemLine(hit.link),
                        onOpen = { actions.openItem(hit.link) },
                        onCopy = { actions.copyLink(hit.link) },
                        onHold = { actions.holdItem(hit.link) },
                        onMove = { actions.moveLink(hit.link) },
                        onDelete = { actions.deleteLink(hit.link) },
                        tag = { SpaceTag(hit.folderName, palette) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.6f),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 48.dp),
    )
}

@Composable
private fun TopHit(hit: SearchHit, query: String, actions: LibraryActions) {
    val palette = LocalSpacePalettes.current.paletteFor(hit.link.folderId)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(spaceBrush(palette))
            .press({ actions.openItem(hit.link) }, label = "Open ${hit.link.title}")
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("TOP HIT · ${hit.folderName.uppercase()}", style = MaterialTheme.typography.labelSmall, color = palette.ink.copy(alpha = 0.7f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinkIcon(hit.link, size = 52.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(marked(hit.link.title, query, palette.ink), style = MaterialTheme.typography.headlineSmall, color = palette.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(itemLine(hit.link), style = MaterialTheme.typography.bodySmall, color = palette.ink.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(24.dp)).background(palette.ink).press({ actions.copyLink(hit.link) }, label = "Copy link"),
                contentAlignment = Alignment.Center,
            ) { Text("Copy link", style = MaterialTheme.typography.labelLarge, color = palette.base) }
            Box(
                Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(24.dp)).background(palette.chip).press({ actions.openLink(hit.link) }, label = "Open"),
                contentAlignment = Alignment.Center,
            ) { Text("Open", style = MaterialTheme.typography.labelLarge, color = palette.ink) }
        }
    }
}

/** Underline the matched part in tomato, like a highlighter. */
private fun marked(text: String, term: String, ink: Color) = buildAnnotatedString {
    val t = term.trim()
    val i = if (t.isEmpty()) -1 else text.lowercase().indexOf(t.lowercase())
    if (i < 0) {
        append(text)
    } else {
        append(text.substring(0, i))
        pushStyle(SpanStyle(background = Tomato.copy(alpha = 0.45f), color = ink))
        append(text.substring(i, i + t.length))
        pop()
        append(text.substring(i + t.length))
    }
}
