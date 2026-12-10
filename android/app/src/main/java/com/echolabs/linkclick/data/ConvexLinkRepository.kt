package com.echolabs.linkclick.data

import android.util.Log
import dev.convex.android.ConvexClient
import dev.convex.android.WebSocketState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext

// The Convex client calls into native code that can block until the WebSocket is up,
// so every call runs on Dispatchers.IO; calling it from the main thread caused ANRs on launch.
@OptIn(ExperimentalCoroutinesApi::class)
class ConvexLinkRepository(
    private val client: ConvexClient,
    private val authenticated: StateFlow<Boolean>,
    scope: CoroutineScope,
) : LinkRepository {

    override val isConnected: StateFlow<Boolean> = client.webSocketStateFlow
        .map { it == WebSocketState.CONNECTED }
        .stateIn(scope, SharingStarted.Eagerly, true)

    override fun folders(): Flow<List<Folder>> = whenAuthenticated {
        client.subscribe<List<Folder>>("folders:getUserFolders").successes()
    }

    override fun links(): Flow<List<Link>> = whenAuthenticated {
        client.subscribe<List<Link>>("links:getAllUserLinks").successes()
    }

    // createFolder/createLink return the new document id, so they need a typed call to decode it.
    override suspend fun createFolder(name: String) = io {
        client.mutation<String>("folders:createFolder", mapOf("name" to name))
        Unit
    }

    override suspend fun renameFolder(folderId: String, name: String) = io {
        client.mutation("folders:updateFolder", mapOf("folderId" to folderId, "name" to name))
    }

    override suspend fun deleteFolder(folderId: String) = io {
        client.mutation("folders:deleteFolder", mapOf("folderId" to folderId))
    }

    override suspend fun createLink(draft: LinkDraft) = io {
        client.mutation<String>("links:createLink", draft.toArgs())
        Unit
    }

    override suspend fun updateLink(linkId: String, draft: LinkDraft) = io {
        client.mutation("links:updateLink", draft.toArgs() + ("linkId" to linkId))
    }

    override suspend fun deleteLink(linkId: String) = io {
        client.mutation("links:deleteLink", mapOf("linkId" to linkId))
    }

    override suspend fun createFileLink(title: String, folderId: String, file: UploadedFile) = io {
        client.mutation<String>(
            "links:createFileLink",
            mapOf(
                "title" to title,
                "folderId" to folderId,
                "file" to mapOf(
                    "key" to file.key,
                    "url" to file.url,
                    "name" to file.name,
                    // Convex v.number() is a float64; a Kotlin Long would be sent as an int64.
                    "size" to file.size.toDouble(),
                    "type" to file.type,
                ),
            ),
        )
        Unit
    }

    /**
     * Subscribes only once Convex has accepted the Clerk token. Subscribing earlier would run the
     * query anonymously and flash an empty library. If auth drops, the last result stays on screen.
     */
    private fun <T> whenAuthenticated(subscribe: () -> Flow<T>): Flow<T> =
        authenticated.flatMapLatest { signedIn -> if (signedIn) subscribe() else emptyFlow() }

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
