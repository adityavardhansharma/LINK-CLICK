package com.echolabs.linkclick.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Live data and actions backed by the same Convex functions the web app calls.
 * Calls carry no user argument: the Convex client sends the Clerk JWT and the backend reads the user from it.
 */
interface LinkRepository {
    /** True while the realtime connection to Convex is up. */
    val isConnected: StateFlow<Boolean>

    fun folders(): Flow<List<Folder>>
    fun links(): Flow<List<Link>>

    suspend fun createFolder(name: String)
    suspend fun renameFolder(folderId: String, name: String)
    suspend fun deleteFolder(folderId: String)

    suspend fun createLink(draft: LinkDraft)
    suspend fun updateLink(linkId: String, draft: LinkDraft)
    suspend fun deleteLink(linkId: String)

    /** Saves an uploaded file as an item whose link is its UploadThing URL (links:createFileLink). */
    suspend fun createFileLink(title: String, folderId: String, file: UploadedFile)
}

data class LinkDraft(
    val title: String,
    val url: String,
    val folderId: String,
    val keywords: List<String>,
)
