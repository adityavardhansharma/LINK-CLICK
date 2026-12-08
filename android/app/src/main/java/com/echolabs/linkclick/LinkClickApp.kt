package com.echolabs.linkclick

import android.app.Application
import com.echolabs.linkclick.data.ConvexLinkRepository
import com.echolabs.linkclick.data.LinkRepository
import com.echolabs.linkclick.data.SessionStore
import dev.convex.android.ConvexClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow

class LinkClickApp : Application() {
    val appScope: CoroutineScope = MainScope()

    val isConfigured: Boolean get() = BuildConfig.CONVEX_URL.startsWith("https://")

    // One client for the process lifetime, as Convex recommends. Lazy so nothing native loads before it's needed.
    val repository: LinkRepository by lazy {
        ConvexLinkRepository(ConvexClient(BuildConfig.CONVEX_URL), appScope)
    }

    val sessionStore: SessionStore by lazy { SessionStore(this) }

    /** A URL shared into the app from another app, waiting to be saved. */
    val sharedLinkInbox = MutableStateFlow<SharedLink?>(null)
}

data class SharedLink(val url: String, val title: String?)
