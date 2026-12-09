package com.echolabs.linkclick.ui.library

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.flick.Dock
import com.echolabs.linkclick.ui.flick.LiquidSwipeRow
import com.echolabs.linkclick.ui.flick.press
import com.echolabs.linkclick.ui.flick.spaceBrush
import com.echolabs.linkclick.ui.theme.LocalSpacePalettes
import com.echolabs.linkclick.ui.theme.SpacePalette
import com.echolabs.linkclick.ui.theme.paletteFor
import com.echolabs.linkclick.ui.util.plural

private enum class Filter(val label: String) { All("All"), Links("Links"), Files("Files") }

/** Inside a space: its colour fills the top, items are rows you swipe to copy, move or delete. */
@Composable
fun FolderScreen(folder: FolderSummary, actions: LibraryActions) {
    val palette = LocalSpacePalettes.current.paletteFor(folder.id)
    var filter by rememberSaveable { mutableStateOf(Filter.All) }
    val files = folder.links.count { it.isFile }
    val shown = folder.links.filter {
        when (filter) {
            Filter.All -> true
            Filter.Links -> !it.isFile
            Filter.Files -> it.isFile
        }
    }

    Box(Modifier.fillMaxSize().background(palette.deep)) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "header") {
                Header(folder, palette, filter, files, onFilter = { filter = it }, actions = actions)
            }
            if (shown.isEmpty()) {
                item(key = "empty") {
                    Column(
                        Modifier.padding(horizontal = 12.dp).padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(palette.row).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            when {
                                folder.links.isEmpty() -> "Nothing in ${folder.name} yet"
                                filter == Filter.Files -> "No files in ${folder.name}"
                                else -> "No links in ${folder.name}"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            "Catch a link from your clipboard, share one here from any app, or tap +.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                        Row(
                            Modifier.height(44.dp).clip(RoundedCornerShape(22.dp)).background(palette.base).press({ actions.addLink(folder.id) }, label = "Add a link").padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = palette.ink, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add a link", style = MaterialTheme.typography.labelLarge, color = palette.ink)
                        }
                    }
                }
            }
            items(shown, key = { it.id }) { link ->
                LiquidSwipeRow(
                    link = link,
                    palette = palette,
                    subtitle = itemLine(link),
                    onOpen = { actions.openItem(link) },
                    onCopy = { actions.copyLink(link) },
                    onHold = { actions.holdItem(link) },
                    onMove = { actions.moveLink(link) },
                    onDelete = { actions.deleteLink(link) },
                    modifier = Modifier.animateItem().padding(horizontal = 12.dp),
                )
            }
        }

        Dock(
            onSpaces = actions.back,
            onAdd = { actions.addLink(folder.id) },
            onSearch = actions.openSearch,
            spacesActive = false,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
        )
    }
}

@Composable
private fun Header(
    folder: FolderSummary,
    palette: SpacePalette,
    filter: Filter,
    files: Int,
    onFilter: (Filter) -> Unit,
    actions: LibraryActions,
) {
    val ink = palette.ink
    var menu by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
            .background(spaceBrush(palette))
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeaderButton(Icons.AutoMirrored.Rounded.ArrowBack, "Back to spaces", ink, actions.back)
            Spacer(Modifier.weight(1f))
            Box {
                HeaderButton(Icons.Rounded.MoreHoriz, "Space options", ink) { menu = true }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null) },
                        onClick = { menu = false; actions.renameFolder(folder) },
                    )
                    DropdownMenuItem(
                        text = { Text("Delete space", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
                        onClick = { menu = false; actions.deleteFolder(folder) },
                    )
                }
            }
        }
        Text(folder.name, style = MaterialTheme.typography.displayLarge, color = ink, modifier = Modifier.padding(start = 4.dp, top = 22.dp))
        Text(
            "${plural(folder.linkCount - files, "link")} · ${plural(files, "file")}",
            style = MaterialTheme.typography.bodyMedium,
            color = ink.copy(alpha = 0.78f),
            modifier = Modifier.padding(start = 4.dp, top = 6.dp),
        )
        Row(Modifier.padding(top = 22.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Filter.entries.forEach { f ->
                val count = when (f) {
                    Filter.All -> folder.linkCount
                    Filter.Links -> folder.linkCount - files
                    Filter.Files -> files
                }
                val on = f == filter
                Box(
                    Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(if (on) Color.White else ink.copy(alpha = 0.14f))
                        .border(1.dp, if (on) Color.Transparent else ink.copy(alpha = 0.14f), RoundedCornerShape(19.dp))
                        .press({ onFilter(f) }, label = "Show ${f.label.lowercase()}")
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${f.label} $count", style = MaterialTheme.typography.labelMedium, color = if (on) palette.base.darkInkOn() else ink)
                }
            }
        }
    }
}

/** Text colour for the selected (white) chip: the space's own colour, or ink when that is too pale. */
private fun Color.darkInkOn(): Color = if ((red * 0.299f + green * 0.587f + blue * 0.114f) > 0.6f) Color(0xFF101114) else this

@Composable
private fun HeaderButton(icon: ImageVector, label: String, ink: Color, onClick: () -> Unit) {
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
