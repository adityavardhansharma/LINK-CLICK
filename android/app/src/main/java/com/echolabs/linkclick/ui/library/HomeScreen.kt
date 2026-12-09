package com.echolabs.linkclick.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.data.User
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.LibraryState
import com.echolabs.linkclick.ui.components.EmptyState
import com.echolabs.linkclick.ui.components.LinkIcon
import com.echolabs.linkclick.ui.components.Overline
import com.echolabs.linkclick.ui.components.PrimaryButton
import com.echolabs.linkclick.ui.components.SearchField
import com.echolabs.linkclick.ui.components.Wordmark
import com.echolabs.linkclick.ui.theme.Baskerville
import com.echolabs.linkclick.ui.theme.folderTint
import com.echolabs.linkclick.ui.util.greeting
import com.echolabs.linkclick.ui.util.plural
import com.echolabs.linkclick.ui.util.relativeTime

@Composable
fun HomeScreen(
    user: User,
    state: LibraryState,
    connected: Boolean,
    actions: LibraryActions,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    val colors = MaterialTheme.colorScheme
    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (state.folders.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { actions.addLink(null) },
                    icon = { Icon(Icons.Rounded.Add, null) },
                    text = { Text("Add link", style = MaterialTheme.typography.labelLarge) },
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    shape = RoundedCornerShape(20.dp),
                )
            }
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 120.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            full { Header(user, actions.signOut) }
            full {
                AnimatedVisibility(!connected, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    OfflineBanner()
                }
            }
            full { SearchField(state.query, actions.onQuery, modifier = Modifier.padding(top = 4.dp)) }

            when {
                !state.loaded -> loadingSkeleton()
                state.searching -> searchResults(state, actions)
                else -> overview(state, actions)
            }
        }
    }
}

private fun LazyGridScope.full(key: Any? = null, content: @Composable () -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }) { content() }

private fun LazyGridScope.overview(state: LibraryState, actions: LibraryActions) {
    full { StatsCard(state) }

    if (state.recent.isNotEmpty()) {
        full { SectionHeader("Recently added", Modifier.padding(top = 12.dp)) }
        full {
            // Keyed lists keep the old first card in view; jump back so a new save is visible.
            val shelf = rememberLazyListState()
            val newest = state.recent.first().link.id
            LaunchedEffect(newest) { shelf.animateScrollToItem(0) }
            LazyRow(state = shelf, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.recent, key = { it.link.id }) { hit ->
                    RecentLinkCard(hit.link, hit.folderName, onOpen = { actions.openLink(hit.link) }, onLongPress = { actions.linkMenu(hit.link) })
                }
            }
        }
    }

    full {
        SectionHeader("Folders", Modifier.padding(top = 12.dp)) {
            Pill("New folder", Icons.Rounded.CreateNewFolder, actions.newFolder)
        }
    }
    if (state.folders.isEmpty()) {
        full {
            EmptyState(
                icon = Icons.Rounded.Folder,
                title = "Start your library",
                body = "Folders keep your links tidy. Create one for work, reading, recipes, anything.",
                action = { PrimaryButton("Create first folder", actions.newFolder, icon = Icons.Rounded.CreateNewFolder) },
            )
        }
    } else {
        items(state.folders, key = { it.id }) { folder ->
            FolderCard(folder, onClick = { actions.openFolder(folder) }, onRename = { actions.renameFolder(folder) }, onDelete = { actions.deleteFolder(folder) })
        }
    }
}

private fun LazyGridScope.searchResults(state: LibraryState, actions: LibraryActions) {
    full {
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 8.dp)) {
            Text("Results", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            Overline(plural(state.results.size, "match", "matches"))
        }
    }
    if (state.results.isEmpty()) {
        full {
            EmptyState(
                icon = Icons.Rounded.SearchOff,
                title = "Nothing found",
                body = "No titles, URLs or keywords match “${state.query.trim()}”.",
            )
        }
    } else {
        items(state.results, key = { it.link.id }, span = { GridItemSpan(maxLineSpan) }) { hit ->
            LinkRow(
                hit.link,
                query = state.query.trim(),
                folderName = hit.folderName,
                onOpen = { actions.openLink(hit.link) },
                onCopy = { actions.copyLink(hit.link) },
                onMore = { actions.linkMenu(hit.link) },
            )
        }
    }
}

private fun LazyGridScope.loadingSkeleton() {
    full { SkeletonBlock(Modifier.fillMaxWidth().height(148.dp)) }
    items(4) { SkeletonBlock(Modifier.fillMaxWidth().height(150.dp)) }
}

@Composable
private fun SkeletonBlock(modifier: Modifier) {
    Box(modifier.clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)))
}

@Composable
private fun Header(user: User, onSignOut: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var menu by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)) {
        Column(Modifier.weight(1f)) {
            Wordmark(style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(2.dp))
            Text(
                "${greeting()}, ${user.name}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary)))
                    .border(2.dp, colors.surfaceContainerLowest.copy(alpha = 0.6f), CircleShape)
                    .clickable { menu = true },
            ) {
                Text(
                    user.name.take(1).uppercase(),
                    fontFamily = Baskerville,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onPrimary,
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(user.name, style = MaterialTheme.typography.titleMedium)
                    Text(user.email, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                }
                HorizontalDivider(Modifier.padding(vertical = 4.dp), color = colors.outlineVariant)
                DropdownMenuItem(
                    text = { Text("Sign out") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Logout, null) },
                    onClick = { menu = false; onSignOut() },
                )
            }
        }
    }
}

@Composable
private fun StatsCard(state: LibraryState) {
    val colors = MaterialTheme.colorScheme
    val onCard = Color(0xFFFFFBF4)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF8A6440), colors.primary, Color(0xFFC49A6C))))
            .padding(22.dp),
    ) {
        Column {
            Overline("Your library", color = onCard.copy(alpha = 0.75f))
            Spacer(Modifier.height(14.dp))
            Row {
                Stat(state.linkCount, "links", onCard, Modifier.weight(1f))
                Stat(state.folders.size, "folders", onCard, Modifier.weight(1f))
                Stat(state.keywordCount, "keywords", onCard, Modifier.weight(1f))
            }
            val latest = state.recent.firstOrNull()
            if (latest != null) {
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(onCard.copy(alpha = 0.2f)))
                Spacer(Modifier.height(12.dp))
                Text(
                    "Last saved ${relativeTime(latest.link.createdAt)} · ${latest.link.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = onCard.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun Stat(value: Int, label: String, color: Color, modifier: Modifier) {
    Column(modifier) {
        Crossfade(value, label = "stat") { v ->
            Text("$v", style = MaterialTheme.typography.displaySmall, color = color)
        }
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.75f))
    }
}

@Composable
private fun OfflineBanner() {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.secondaryContainer)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Icon(Icons.Rounded.CloudOff, null, tint = colors.onSecondaryContainer, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text("Reconnecting… changes will sync when you're back online.", style = MaterialTheme.typography.bodySmall, color = colors.onSecondaryContainer)
    }
}

@Composable
fun FolderCard(folder: FolderSummary, onClick: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tint = folderTint(folder.name)
    var menu by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier
                .clickable(onClick = onClick)
                .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.13f), Color.Transparent)))
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(tint),
                ) {
                    Icon(Icons.Rounded.Folder, null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.weight(1f))
                Box {
                    IconButton(onClick = { menu = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.MoreHoriz, "Folder options", tint = colors.onSurfaceVariant)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, shape = RoundedCornerShape(18.dp)) {
                        DropdownMenuItem(
                            text = { Text("Rename") },
                            leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null) },
                            onClick = { menu = false; onRename() },
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = colors.error) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = colors.error) },
                            onClick = { menu = false; onDelete() },
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(folder.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Overline(plural(folder.linkCount, "link"))
            Spacer(Modifier.height(14.dp))
            FaviconStack(folder)
        }
    }
}

@Composable
private fun FaviconStack(folder: FolderSummary) {
    val links = folder.links.distinctBy { if (it.isFile) it.id else it.url.substringAfter("://").substringBefore('/') }.take(4)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(28.dp)) {
        if (links.isEmpty()) {
            Text("Empty", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
        }
        links.forEachIndexed { i, link ->
            LinkIcon(link, size = 28.dp, modifier = Modifier.offset(x = (-8 * i).dp))
        }
        if (folder.linkCount > links.size && links.isNotEmpty()) {
            Text(
                "+${folder.linkCount - links.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.offset(x = (-8 * links.size + 6).dp),
            )
        }
    }
}
