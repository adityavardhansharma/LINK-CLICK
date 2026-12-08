package com.echolabs.linkclick.ui.library

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.components.EmptyState
import com.echolabs.linkclick.ui.components.Overline
import com.echolabs.linkclick.ui.components.PrimaryButton
import com.echolabs.linkclick.ui.theme.folderTint
import com.echolabs.linkclick.ui.util.plural
import com.echolabs.linkclick.ui.util.relativeTime

@Composable
fun FolderScreen(
    folder: FolderSummary,
    actions: LibraryActions,
    snackbar: SnackbarHostState = remember { SnackbarHostState() },
) {
    val colors = MaterialTheme.colorScheme
    val tint = folderTint(folder.name)
    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (folder.links.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { actions.addLink(folder.id) },
                    icon = { Icon(Icons.Rounded.Add, null) },
                    text = { Text("Add link", style = MaterialTheme.typography.labelLarge) },
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    shape = RoundedCornerShape(20.dp),
                )
            }
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(tint.copy(alpha = 0.22f), tint.copy(alpha = 0.04f), Color.Transparent)))
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 12.dp),
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = actions.back,
                                colors = IconButtonDefaults.iconButtonColors(containerColor = colors.surfaceContainerLow.copy(alpha = 0.8f)),
                            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
                            Spacer(Modifier.weight(1f))
                            FolderMenu(onRename = { actions.renameFolder(folder) }, onDelete = { actions.deleteFolder(folder) })
                        }
                        Column(Modifier.padding(horizontal = 12.dp)) {
                            Spacer(Modifier.height(20.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(20.dp)).background(tint),
                            ) {
                                Icon(Icons.Rounded.Folder, null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(folder.name, style = MaterialTheme.typography.displaySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(6.dp))
                            Overline("${plural(folder.linkCount, "link")}  ·  updated ${relativeTime(folder.folder.updatedAt)}")
                        }
                    }
                }
            }

            if (folder.links.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Rounded.AddLink,
                        title = "No links yet",
                        body = "Save your first link here. Tip: share any page to LINK CLICK from your browser.",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        action = { PrimaryButton("Add first link", { actions.addLink(folder.id) }, icon = Icons.Rounded.Add) },
                    )
                }
            } else {
                items(folder.links, key = { it.id }) { link ->
                    LinkRow(
                        link,
                        onOpen = { actions.openLink(link) },
                        onCopy = { actions.copyLink(link) },
                        onMore = { actions.linkMenu(link) },
                        modifier = Modifier.padding(horizontal = 20.dp).animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun FolderMenu(onRename: () -> Unit, onDelete: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { open = true },
            colors = IconButtonDefaults.iconButtonColors(containerColor = colors.surfaceContainerLow.copy(alpha = 0.8f)),
        ) { Icon(Icons.Rounded.MoreVert, "Folder options") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, shape = RoundedCornerShape(18.dp)) {
            DropdownMenuItem(
                text = { Text("Rename folder") },
                leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null) },
                onClick = { open = false; onRename() },
            )
            DropdownMenuItem(
                text = { Text("Delete folder", color = colors.error) },
                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = colors.error) },
                onClick = { open = false; onDelete() },
            )
        }
    }
}
