package com.echolabs.linkclick.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echolabs.linkclick.data.Folder
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.data.LinkDraft
import com.echolabs.linkclick.data.LinkRepository
import com.echolabs.linkclick.data.userMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FolderSummary(
    val folder: Folder,
    val links: List<Link>,
) {
    val id get() = folder.id
    val name get() = folder.name
    val linkCount get() = links.size
}

data class SearchHit(val link: Link, val folderName: String)

data class LibraryState(
    val loaded: Boolean = false,
    val folders: List<FolderSummary> = emptyList(),
    val recent: List<SearchHit> = emptyList(),
    val linkCount: Int = 0,
    val keywordCount: Int = 0,
    val query: String = "",
    val results: List<SearchHit> = emptyList(),
) {
    val searching get() = query.isNotBlank()
    fun folder(id: String): FolderSummary? = folders.firstOrNull { it.id == id }
}

/**
 * Everything the signed-in user sees, from two live Convex subscriptions
 * (folders:getUserFolders + links:getAllUserLinks). Folder views, counts and search derive from them,
 * so every screen updates the instant the web app (or another phone) changes something.
 */
class LibraryViewModel(
    private val repository: LinkRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    val isConnected: StateFlow<Boolean> = repository.isConnected

    private val folders = MutableStateFlow<List<Folder>?>(null)
    private val links = MutableStateFlow<List<Link>?>(null)

    init {
        viewModelScope.launch { repository.folders().collect { folders.value = it } }
        viewModelScope.launch { repository.links().collect { links.value = it } }
    }

    val state: StateFlow<LibraryState> = combine(folders, links, query) { folders, links, query ->
        if (folders == null || links == null) LibraryState(query = query) else libraryState(folders, links, query)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, LibraryState())

    fun setQuery(value: String) {
        query.value = value
    }

    suspend fun createFolder(name: String): Result<Unit> =
        attempt { repository.createFolder(name.trim()) }

    suspend fun renameFolder(folderId: String, name: String): Result<Unit> =
        attempt { repository.renameFolder(folderId, name.trim()) }

    fun deleteFolder(folder: FolderSummary) = fireAndReport("Deleted “${folder.name}”") {
        repository.deleteFolder(folder.id)
    }

    suspend fun saveLink(editingId: String?, draft: LinkDraft): Result<Unit> = attempt {
        if (editingId == null) repository.createLink(draft)
        else repository.updateLink(editingId, draft)
    }

    fun deleteLink(link: Link) = fireAndReport("Link deleted") {
        repository.deleteLink(link.id)
    }

    /** Delete after the Undo window has passed; only a failure is reported (and [onFailure] restores the row). */
    fun deleteLinkQuietly(link: Link, onFailure: () -> Unit) {
        viewModelScope.launch {
            runCatching { repository.deleteLink(link.id) }.onFailure {
                onFailure()
                _messages.send(it.userMessage())
            }
        }
    }

    fun notify(message: String) {
        _messages.trySend(message)
    }

    private suspend fun attempt(block: suspend () -> Unit): Result<Unit> =
        runCatching { block() }.recoverCatching { throw IllegalStateException(it.userMessage(), it) }

    private fun fireAndReport(success: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            runCatching { block() }
                .onSuccess { _messages.send(success) }
                .onFailure { _messages.send(it.userMessage()) }
        }
    }
}

fun libraryState(folders: List<Folder>, links: List<Link>, query: String = ""): LibraryState {
    val byFolder = links.groupBy { it.folderId }
    val names = folders.associate { it.id to it.name }
    return LibraryState(
        loaded = true,
        folders = folders
            .sortedByDescending { it.updatedAt }
            .map { f -> FolderSummary(f, byFolder[f.id].orEmpty().sortedByDescending { it.updatedAt }) },
        recent = links.sortedByDescending { it.createdAt }.take(5)
            .map { SearchHit(it, names[it.folderId] ?: "Unknown") },
        linkCount = links.size,
        keywordCount = links.flatMap { it.keywords }.map { it.lowercase() }.toSet().size,
        query = query,
        results = if (query.isBlank()) emptyList() else links.sortedByDescending { it.updatedAt }
            .filter { it.matches(query.trim()) }
            .map { SearchHit(it, names[it.folderId] ?: "Unknown") },
    )
}

/** Same rules as links:searchLinks: case-insensitive substring of title, URL, file name or any keyword. */
fun Link.matches(term: String): Boolean {
    val t = term.lowercase()
    return title.lowercase().contains(t) ||
        url.lowercase().contains(t) ||
        fileName?.lowercase()?.contains(t) == true ||
        keywords.any { it.lowercase().contains(t) }
}
