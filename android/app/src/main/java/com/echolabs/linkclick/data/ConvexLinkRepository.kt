package com.echolabs.linkclick.data

import android.util.Log
import dev.convex.android.ConvexClient
import dev.convex.android.WebSocketState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

// The Convex client calls into native code that can block until the WebSocket is up,
// so every call runs on Dispatchers.IO; calling it from the main thread caused ANRs on launch.
class ConvexLinkRepository(
    private val client: ConvexClient,
    scope: CoroutineScope,
) : LinkRepository {

    override val isConnected: StateFlow<Boolean> = client.webSocketStateFlow
        .map { it == WebSocketState.CONNECTED }
        .stateIn(scope, SharingStarted.Eagerly, true)

    override fun currentUser(token: String): Flow<User?> =
        client.subscribe<User?>("sessions:getCurrentUser", mapOf("token" to token)).successes()

    override suspend fun login(emailOrUsername: String, password: String): AuthResult = io {
        client.action<AuthResult>("auth:login", mapOf("emailOrUsername" to emailOrUsername, "password" to password))
    }

    override suspend fun signup(username: String, email: String, password: String): AuthResult = io {
        client.action<AuthResult>("auth:signup", mapOf("username" to username, "email" to email, "password" to password))
    }

    override suspend fun logout(token: String) = io {
        client.mutation("sessions:logout", mapOf("token" to token))
    }

    override fun folders(token: String): Flow<List<Folder>> =
        client.subscribe<List<Folder>>("folders:getUserFolders", mapOf("token" to token)).successes()

    override fun links(token: String): Flow<List<Link>> =
        client.subscribe<List<Link>>("links:getAllUserLinks", mapOf("token" to token)).successes()

    // createFolder/createLink return the new document id, so they need a typed call to decode it.
    override suspend fun createFolder(token: String, name: String) = io {
        client.mutation<String>("folders:createFolder", mapOf("token" to token, "name" to name))
        Unit
    }

    override suspend fun renameFolder(token: String, folderId: String, name: String) = io {
        client.mutation("folders:updateFolder", mapOf("token" to token, "folderId" to folderId, "name" to name))
    }

    override suspend fun deleteFolder(token: String, folderId: String) = io {
        client.mutation("folders:deleteFolder", mapOf("token" to token, "folderId" to folderId))
    }

    override suspend fun createLink(token: String, draft: LinkDraft) = io {
        client.mutation<String>("links:createLink", draft.toArgs() + ("token" to token))
        Unit
    }

    override suspend fun updateLink(token: String, linkId: String, draft: LinkDraft) = io {
        client.mutation("links:updateLink", draft.toArgs() + mapOf("token" to token, "linkId" to linkId))
    }

    override suspend fun deleteLink(token: String, linkId: String) = io {
        client.mutation("links:deleteLink", mapOf("token" to token, "linkId" to linkId))
    }

    private fun LinkDraft.toArgs(): Map<String, Any?> = mapOf(
        "title" to title,
        "url" to url,
        "folderId" to folderId,
        "keywords" to keywords,
    )

    private suspend fun <T> io(block: suspend () -> T): T = withContext(Dispatchers.IO) { block() }

    private fun <T> Flow<Result<T>>.successes(): Flow<T> = mapNotNull { result ->
        result.onFailure { Log.w(TAG, "Convex subscription error", it) }
        result.getOrNull()
    }
        .catch { Log.e(TAG, "Convex subscription closed", it) }
        .distinctUntilChanged()
        .flowOn(Dispatchers.IO)

    private companion object {
        const val TAG = "ConvexLinkRepository"
    }
}
