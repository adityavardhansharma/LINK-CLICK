package com.echolabs.linkclick.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Live data and actions backed by the same Convex functions the web app calls.
 * Every call carries the session token; Convex resolves the user from it.
 */
interface LinkRepository {
    /** True while the realtime connection to Convex is up. */
    val isConnected: StateFlow<Boolean>

    /** Emits the signed-in user, `null` for an expired/unknown session. Transport errors are not emitted. */
    fun currentUser(token: String): Flow<User?>

    suspend fun login(emailOrUsername: String, password: String): AuthResult
    suspend fun signup(username: String, email: String, password: String): AuthResult
    suspend fun logout(token: String)

    fun folders(token: String): Flow<List<Folder>>
    fun links(token: String): Flow<List<Link>>

    suspend fun createFolder(token: String, name: String)
    suspend fun renameFolder(token: String, folderId: String, name: String)
    suspend fun deleteFolder(token: String, folderId: String)

    suspend fun createLink(token: String, draft: LinkDraft)
    suspend fun updateLink(token: String, linkId: String, draft: LinkDraft)
    suspend fun deleteLink(token: String, linkId: String)
}

data class LinkDraft(
    val title: String,
    val url: String,
    val folderId: String,
    val keywords: List<String>,
)
