package com.echolabs.linkclick.ui.library

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.echolabs.linkclick.SharedLink
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.data.LinkRepository
import com.echolabs.linkclick.data.User
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.LibraryViewModel
import com.echolabs.linkclick.ui.util.plural
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private sealed interface PendingDelete {
    data class OfFolder(val folder: FolderSummary) : PendingDelete
    data class OfLink(val link: Link) : PendingDelete
}

private data class FolderDialog(val renaming: FolderSummary?)

@Composable
fun LibraryHost(
    user: User,
    token: String,
    repository: LinkRepository,
    sharedInbox: MutableStateFlow<SharedLink?>,
    onSignOut: () -> Unit,
) {
    val vm: LibraryViewModel = viewModel(
        key = "library-$token",
        factory = viewModelFactory { initializer { LibraryViewModel(repository, token) } },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val connected by vm.isConnected.collectAsStateWithLifecycle()
    val shared by sharedInbox.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toolbarColor = MaterialTheme.colorScheme.background.toArgb()

    var openFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    var editor by remember { mutableStateOf<EditorRequest?>(null) }
    var menuFor by remember { mutableStateOf<Link?>(null) }
    var folderDialog by remember { mutableStateOf<FolderDialog?>(null) }
    var pendingDelete by remember { mutableStateOf<PendingDelete?>(null) }

    LaunchedEffect(vm) { vm.messages.collect { snackbar.showSnackbar(it) } }

    // A deleted folder (here or on the web) closes its screen.
    val openFolder = openFolderId?.let { state.folder(it) }
    LaunchedEffect(state.loaded, openFolder) {
        if (state.loaded && openFolderId != null && openFolder == null) openFolderId = null
    }

    // Links shared from other apps open the editor once the library has loaded.
    LaunchedEffect(shared, state.loaded) {
        val incoming = shared ?: return@LaunchedEffect
        if (!state.loaded) return@LaunchedEffect
        sharedInbox.value = null
        if (state.folders.isEmpty()) {
            snackbar.showSnackbar("Create a folder first, then share the link again")
            folderDialog = FolderDialog(null)
        } else {
            editor = EditorRequest(folderId = openFolderId, url = incoming.url, title = incoming.title.orEmpty())
        }
    }

    fun folderName(link: Link) = state.folder(link.folderId)?.name ?: "Unknown"

    val actions = LibraryActions(
        onQuery = vm::setQuery,
        openFolder = { openFolderId = it.id },
        back = { openFolderId = null },
        openLink = { link -> openInBrowser(context, link.url, toolbarColor) },
        copyLink = { link ->
            clipboard.setText(AnnotatedString(link.url))
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch { snackbar.showSnackbar("Link copied") }
        },
        linkMenu = { link ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            menuFor = link
        },
        addLink = { folderId ->
            if (state.folders.isEmpty()) folderDialog = FolderDialog(null)
            else editor = EditorRequest(folderId = folderId ?: openFolderId)
        },
        newFolder = { folderDialog = FolderDialog(null) },
        renameFolder = { folderDialog = FolderDialog(it) },
        deleteFolder = { pendingDelete = PendingDelete.OfFolder(it) },
        signOut = onSignOut,
    )

    BackHandler(enabled = openFolderId != null) { openFolderId = null }
    BackHandler(enabled = openFolderId == null && state.searching) { vm.setQuery("") }

    AnimatedContent(
        targetState = openFolder,
        contentKey = { it?.id },
        transitionSpec = {
            val forward = targetState != null
            (slideInHorizontally(tween(320)) { w -> if (forward) w / 4 else -w / 4 } + fadeIn(tween(320)))
                .togetherWith(slideOutHorizontally(tween(320)) { w -> if (forward) -w / 4 else w / 4 } + fadeOut(tween(200)))
        },
        label = "library",
    ) { folder ->
        if (folder == null) HomeScreen(user, state, connected, actions, snackbar)
        else FolderScreen(folder, actions, snackbar)
    }

    editor?.let { request ->
        LinkEditorSheet(
            request = request,
            folders = state.folders,
            onDismiss = { editor = null },
            onSave = { id, draft ->
                vm.saveLink(id, draft).onSuccess {
                    vm.notify(if (id == null) "Saved to ${state.folder(draft.folderId)?.name ?: "folder"}" else "Link updated")
                }
            },
        )
    }

    menuFor?.let { link ->
        LinkActionsSheet(
            link = link,
            folderName = folderName(link),
            onDismiss = { menuFor = null },
            onOpen = { actions.openLink(link) },
            onCopy = { actions.copyLink(link) },
            onShare = { shareLink(context, link) },
            onEdit = { editor = EditorRequest(editing = link) },
            onMove = { editor = EditorRequest(editing = link) },
            onDelete = { pendingDelete = PendingDelete.OfLink(link) },
        )
    }

    folderDialog?.let { dialog ->
        FolderNameDialog(
            initial = dialog.renaming?.name,
            onDismiss = { folderDialog = null },
            onSubmit = { name ->
                if (dialog.renaming == null) vm.createFolder(name).onSuccess { vm.notify("Folder “${name.trim()}” created") }
                else vm.renameFolder(dialog.renaming.id, name)
            },
        )
    }

    when (val target = pendingDelete) {
        is PendingDelete.OfFolder -> ConfirmDeleteDialog(
            title = "Delete “${target.folder.name}”?",
            body = if (target.folder.linkCount == 0) "This folder is empty."
            else "Its ${plural(target.folder.linkCount, "link")} will be deleted too. This can't be undone.",
            onDismiss = { pendingDelete = null },
            onConfirm = { vm.deleteFolder(target.folder) },
        )
        is PendingDelete.OfLink -> ConfirmDeleteDialog(
            title = "Delete link?",
            body = "“${target.link.title}” will be removed from ${folderName(target.link)}.",
            onDismiss = { pendingDelete = null },
            onConfirm = { vm.deleteLink(target.link) },
        )
        null -> Unit
    }
}

private fun openInBrowser(context: Context, url: String, toolbarColor: Int) {
    val uri = Uri.parse(url)
    runCatching {
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .setDefaultColorSchemeParams(CustomTabColorSchemeParams.Builder().setToolbarColor(toolbarColor).build())
            .build()
            .launchUrl(context, uri)
    }.onFailure {
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}

private fun shareLink(context: Context, link: Link) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, link.title)
        putExtra(Intent.EXTRA_TEXT, link.url)
    }
    context.startActivity(Intent.createChooser(send, link.title))
}
