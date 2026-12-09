package com.echolabs.linkclick.ui.library

import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.ui.FolderSummary

/** Everything a library screen can ask for; wired to the ViewModel and Android intents in LibraryHost. */
class LibraryActions(
    val onQuery: (String) -> Unit = {},
    val openFolder: (FolderSummary) -> Unit = {},
    val back: () -> Unit = {},
    val openSearch: () -> Unit = {},
    /** Full-screen item view (tap on a row). */
    val openItem: (Link) -> Unit = {},
    /** The page itself, in a Custom Tab. */
    val openLink: (Link) -> Unit = {},
    val copyLink: (Link) -> Unit = {},
    /** Hold ring (long press). */
    val holdItem: (Link) -> Unit = {},
    val moveLink: (Link) -> Unit = {},
    /** Deletes after a short Undo window. */
    val deleteLink: (Link) -> Unit = {},
    val addLink: (folderId: String?) -> Unit = {},
    val newFolder: () -> Unit = {},
    val renameFolder: (FolderSummary) -> Unit = {},
    val deleteFolder: (FolderSummary) -> Unit = {},
    val signOut: () -> Unit = {},
)
