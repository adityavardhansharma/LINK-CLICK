package com.echolabs.linkclick.ui.library

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.echolabs.linkclick.SharedLink
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.data.LinkDraft
import com.echolabs.linkclick.data.LinkRepository
import com.echolabs.linkclick.data.UploadManager
import com.echolabs.linkclick.data.User
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.LibraryViewModel
import com.echolabs.linkclick.ui.flick.AddSheet
import com.echolabs.linkclick.ui.flick.CatchIsland
import com.echolabs.linkclick.ui.flick.CatchState
import com.echolabs.linkclick.ui.flick.DetailScreen
import com.echolabs.linkclick.ui.flick.FlickToastHost
import com.echolabs.linkclick.ui.flick.HoldRing
import com.echolabs.linkclick.ui.flick.UploadIsland
import com.echolabs.linkclick.ui.flick.Motion
import com.echolabs.linkclick.ui.theme.LocalSpacePalettes
import com.echolabs.linkclick.ui.theme.paletteFor
import com.echolabs.linkclick.ui.theme.spacePalettes
import com.echolabs.linkclick.ui.util.extractUrl
import com.echolabs.linkclick.ui.util.hostOf
import com.echolabs.linkclick.ui.util.normalizeUrl
import com.echolabs.linkclick.ui.util.plural
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

private data class FolderDialog(val renaming: FolderSummary?)

private data class AddRequest(val spaceId: String?, val url: String = "", val title: String = "")

@Composable
fun LibraryHost(
    user: User,
    repository: LinkRepository,
    sharedInbox: MutableStateFlow<SharedLink?>,
    uploads: UploadManager,
    sharedFiles: MutableStateFlow<Uri?>,
    onSignOut: () -> Unit,
) {
    val vm: LibraryViewModel = viewModel(
        key = "library-${user.id}",
        factory = viewModelFactory { initializer { LibraryViewModel(repository) } },
    )
    val rawState by vm.state.collectAsStateWithLifecycle()
    val connected by vm.isConnected.collectAsStateWithLifecycle()
    val shared by sharedInbox.collectAsStateWithLifecycle()
    val sharedFile by sharedFiles.collectAsStateWithLifecycle()
    val upload by uploads.state.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current
    val windowInfo = LocalWindowInfo.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toolbarColor = MaterialTheme.colorScheme.background.toArgb()

    var openFolderId by rememberSaveable { mutableStateOf<String?>(null) }
    var frontId by rememberSaveable { mutableStateOf<String?>(null) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var holdId by remember { mutableStateOf<String?>(null) }
    var add by remember { mutableStateOf<AddRequest?>(null) }
    var editor by remember { mutableStateOf<EditorRequest?>(null) }
    var folderDialog by remember { mutableStateOf<FolderDialog?>(null) }
    var pendingFolderDelete by remember { mutableStateOf<FolderSummary?>(null) }
    // Items swiped away but still inside their Undo window.
    var hidden by remember { mutableStateOf(emptySet<String>()) }
    var island by remember { mutableStateOf<CatchState?>(null) }
    var dismissedClips by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var clipboardUrl by remember { mutableStateOf<String?>(null) }
    // The last item shown in detail, so it keeps drawing while the screen slides away.
    val lastDetail = remember { arrayOfNulls<Link>(1) }

    val state = remember(rawState, hidden) {
        if (hidden.isEmpty()) rawState
        else rawState.copy(
            folders = rawState.folders.map { f -> f.copy(links = f.links.filterNot { it.id in hidden }) },
            recent = rawState.recent.filterNot { it.link.id in hidden },
            results = rawState.results.filterNot { it.link.id in hidden },
        )
    }
    val palettes = remember(state.folders) { spacePalettes(state.folders.map { it.folder }) }
    val allLinks = remember(state.folders) { state.folders.flatMap { it.links } }
    fun linkById(id: String?): Link? = id?.let { wanted -> allLinks.firstOrNull { it.id == wanted } }
    fun folderName(link: Link) = state.folder(link.folderId)?.name ?: "Unknown"

    LaunchedEffect(vm) { vm.messages.collect { snackbar.showSnackbar(it) } }

    // A deleted folder (here or on the web) closes its screen.
    val openFolder = openFolderId?.let { state.folder(it) }
    LaunchedEffect(state.loaded, openFolder) {
        if (state.loaded && openFolderId != null && openFolder == null) openFolderId = null
    }

    // When the app comes to the front, look at the clipboard: a link we don't have yet shows in the island.
    LaunchedEffect(windowInfo.isWindowFocused, state.loaded) {
        if (!windowInfo.isWindowFocused || !state.loaded) return@LaunchedEffect
        val text = runCatching { clipboard.getText()?.text }.getOrNull().orEmpty()
        val url = extractUrl(text) ?: normalizeUrl(text)?.takeIf { text.contains('.') && !text.contains('\n') }
        clipboardUrl = url
        island = when {
            url == null || url in dismissedClips -> null
            allLinks.any { it.url.trimEnd('/') == url.trimEnd('/') } -> null
            island is CatchState.Caught -> island
            else -> CatchState.Ready(url)
        }
    }

    // Links shared from other apps open the add sheet once the library has loaded.
    LaunchedEffect(shared, state.loaded) {
        val incoming = shared ?: return@LaunchedEffect
        if (!state.loaded) return@LaunchedEffect
        sharedInbox.value = null
        if (state.folders.isEmpty()) {
            snackbar.showSnackbar("Make a space first, then share again")
            folderDialog = FolderDialog(null)
        } else {
            add = AddRequest(openFolderId ?: frontId, incoming.url, incoming.title.orEmpty())
        }
    }

    fun currentSpaceId(): String? = openFolderId ?: frontId ?: state.folders.firstOrNull()?.id

    // Where the next picked file goes: the space chosen in the add sheet.
    var uploadSpaceId by remember { mutableStateOf<String?>(null) }
    fun startUpload(uri: Uri, spaceId: String?) {
        val target = spaceId ?: currentSpaceId() ?: run { folderDialog = FolderDialog(null); return }
        val file = uploads.describe(uri)
        if (file == null) {
            scope.launch { snackbar.showSnackbar("Couldn’t read that file") }
            return
        }
        add = null
        uploads.start(file, target, state.folder(target)?.name ?: "your space")
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) startUpload(uri, uploadSpaceId)
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) startUpload(uri, uploadSpaceId)
    }

    // Files shared from other apps upload into the space you're in.
    LaunchedEffect(sharedFile, state.loaded) {
        val incoming = sharedFile ?: return@LaunchedEffect
        if (!state.loaded) return@LaunchedEffect
        sharedFiles.value = null
        when {
            state.folders.isEmpty() -> {
                snackbar.showSnackbar("Make a space first, then share again")
                folderDialog = FolderDialog(null)
            }
            uploads.busy -> snackbar.showSnackbar("Another file is still uploading")
            else -> startUpload(incoming, currentSpaceId())
        }
    }

    val actions = LibraryActions(
        onQuery = vm::setQuery,
        openFolder = { openFolderId = it.id; frontId = it.id },
        back = { openFolderId = null },
        openSearch = { openFolderId = null; searchOpen = true },
        openItem = { detailId = it.id },
        openLink = { link -> openInBrowser(context, link.url, toolbarColor) },
        copyLink = { link ->
            clipboard.setText(AnnotatedString(link.url))
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            // What we just copied is already saved, so it shouldn't show up in the island.
            dismissedClips = (dismissedClips + link.url).takeLast(20)
            scope.launch { snackbar.showSnackbar(if (link.isFile) "File link copied" else "Link copied") }
        },
        holdItem = { holdId = it.id },
        moveLink = { editor = EditorRequest(editing = it) },
        deleteLink = { link ->
            hidden = hidden + link.id
            if (detailId == link.id) detailId = null
            scope.launch {
                val result = snackbar.showSnackbar("Deleted", actionLabel = "Undo", duration = SnackbarDuration.Short)
                if (result == SnackbarResult.ActionPerformed) hidden = hidden - link.id
                else vm.deleteLinkQuietly(link) { hidden = hidden - link.id }
            }
        },
        addLink = { folderId ->
            if (state.folders.isEmpty()) folderDialog = FolderDialog(null)
            else add = AddRequest(folderId ?: currentSpaceId())
        },
        newFolder = { folderDialog = FolderDialog(null) },
        renameFolder = { folderDialog = FolderDialog(it) },
        deleteFolder = { pendingFolderDelete = it },
        signOut = onSignOut,
    )

    BackHandler(enabled = openFolderId != null && detailId == null && holdId == null) { openFolderId = null }

    CompositionLocalProvider(LocalSpacePalettes provides palettes) {
        Box(Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = openFolder,
                contentKey = { it?.id },
                transitionSpec = {
                    val forward = targetState != null
                    (slideInHorizontally(Motion.soft()) { w -> if (forward) w / 5 else -w / 5 } + fadeIn(tween(260)))
                        .togetherWith(slideOutHorizontally(Motion.soft()) { w -> if (forward) -w / 5 else w / 5 } + fadeOut(tween(180)))
                },
                label = "library",
            ) { folder ->
                if (folder == null) {
                    HomeScreen(
                        user = user,
                        state = state,
                        connected = connected,
                        actions = actions,
                        frontId = frontId,
                        onFront = { frontId = it },
                        searchOpen = searchOpen,
                        onSearchOpen = { searchOpen = it },
                    )
                } else {
                    FolderScreen(folder, actions)
                }
            }

            val detailLink = linkById(detailId)
            if (detailLink != null) lastDetail[0] = detailLink
            AnimatedVisibility(
                visible = detailLink != null,
                enter = slideInVertically(Motion.soft()) { it / 6 } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(220)) { it / 6 } + fadeOut(tween(180)),
            ) {
                val link = lastDetail[0]
                if (link != null) {
                    DetailScreen(
                        link = link,
                        spaceName = folderName(link),
                        palette = palettes.paletteFor(link.folderId),
                        onBack = { detailId = null },
                        onCopy = { actions.copyLink(link) },
                        onOpen = { actions.openLink(link) },
                        onShare = { shareLink(context, link) },
                        onMove = { actions.moveLink(link) },
                        onDelete = { actions.deleteLink(link) },
                    )
                }
            }

            linkById(holdId)?.let { link ->
                HoldRing(
                    link = link,
                    spaceName = folderName(link),
                    palette = palettes.paletteFor(link.folderId),
                    onDismiss = { holdId = null },
                    onCopy = { actions.copyLink(link) },
                    onOpen = { actions.openLink(link) },
                    onShare = { shareLink(context, link) },
                    onMove = { actions.moveLink(link) },
                    onDelete = { actions.deleteLink(link) },
                )
            }

            UploadIsland(
                state = upload,
                onCopy = { url ->
                    clipboard.setText(AnnotatedString(url))
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    dismissedClips = (dismissedClips + url).takeLast(20)
                    uploads.dismiss()
                    scope.launch { snackbar.showSnackbar("File link copied") }
                },
                onDismiss = uploads::dismiss,
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 6.dp),
            )

            CatchIsland(
                // The upload has the island while it runs.
                state = if (upload != null) null else island,
                onCatch = {
                    val ready = island as? CatchState.Ready ?: return@CatchIsland
                    val spaceId = currentSpaceId()
                    if (spaceId == null) {
                        folderDialog = FolderDialog(null)
                        return@CatchIsland
                    }
                    val spaceName = state.folder(spaceId)?.name ?: "your space"
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    dismissedClips = (dismissedClips + ready.url).takeLast(20)
                    island = CatchState.Caught(ready.url, spaceName)
                    scope.launch {
                        vm.saveLink(null, LinkDraft(title = hostOf(ready.url), url = ready.url, folderId = spaceId, keywords = emptyList()))
                            .onFailure { snackbar.showSnackbar(it.message ?: "Couldn’t catch that link") }
                        delay(1800)
                        if (island is CatchState.Caught) island = null
                    }
                },
                onDismiss = {
                    (island as? CatchState.Ready)?.let { dismissedClips = (dismissedClips + it.url).takeLast(20) }
                    island = null
                },
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 6.dp),
            )

            FlickToastHost(
                snackbar,
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 96.dp),
            )
        }

        add?.let { request ->
            AddSheet(
                spaces = state.folders,
                initialSpaceId = request.spaceId,
                clipboardUrl = clipboardUrl?.takeIf { url -> allLinks.none { it.url.trimEnd('/') == url.trimEnd('/') } },
                initialUrl = request.url,
                initialTitle = request.title,
                onDismiss = { add = null },
                onNewSpace = { add = null; folderDialog = FolderDialog(null) },
                onPickPhotos = { spaceId ->
                    uploadSpaceId = spaceId
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                },
                onPickFile = { spaceId ->
                    uploadSpaceId = spaceId
                    filePicker.launch(arrayOf("*/*"))
                },
                uploading = uploads.busy,
                onSave = { draft ->
                    vm.saveLink(null, draft).onSuccess {
                        dismissedClips = (dismissedClips + draft.url).takeLast(20)
                        if (island is CatchState.Ready && (island as CatchState.Ready).url == draft.url) island = null
                        vm.notify("Saved to ${state.folder(draft.folderId)?.name ?: "your space"}")
                    }
                },
            )
        }

        editor?.let { request ->
            LinkEditorSheet(
                request = request,
                folders = state.folders,
                onDismiss = { editor = null },
                onSave = { id, draft ->
                    vm.saveLink(id, draft).onSuccess {
                        vm.notify(if (id == null) "Saved to ${state.folder(draft.folderId)?.name ?: "your space"}" else "Saved")
                    }
                },
            )
        }

        folderDialog?.let { dialog ->
            FolderNameDialog(
                initial = dialog.renaming?.name,
                onDismiss = { folderDialog = null },
                onSubmit = { name ->
                    if (dialog.renaming == null) vm.createFolder(name).onSuccess { vm.notify("Space “${name.trim()}” made") }
                    else vm.renameFolder(dialog.renaming.id, name)
                },
            )
        }

        pendingFolderDelete?.let { folder ->
            ConfirmDeleteDialog(
                title = "Delete “${folder.name}”?",
                body = if (folder.linkCount == 0) "This space is empty."
                else "Its ${plural(folder.linkCount, "item")} will be deleted too, including uploaded files. This can't be undone.",
                onDismiss = { pendingFolderDelete = null },
                onConfirm = { vm.deleteFolder(folder) },
            )
        }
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
