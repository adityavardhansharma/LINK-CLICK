package com.echolabs.linkclick

import android.app.Application
import com.clerk.api.Clerk
import com.echolabs.linkclick.data.ClerkConvexAuthProvider
import com.echolabs.linkclick.data.ClerkSession
import com.echolabs.linkclick.data.ConvexLinkRepository
import com.echolabs.linkclick.data.LinkRepository
import com.echolabs.linkclick.data.UploadManager
import com.echolabs.linkclick.data.UploadThingClient
import android.net.Uri
import com.echolabs.linkclick.ui.theme.clerkTheme
import dev.convex.android.ConvexClientWithAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.MutableStateFlow

class LinkClickApp : Application() {
    val appScope: CoroutineScope = MainScope()

    val isConfigured: Boolean get() = BuildConfig.CONVEX_URL.startsWith("https://")

    override fun onCreate() {
        super.onCreate()
        // Key from res/values/clerk.xml, written by `npx clerk init --framework android`.
        Clerk.initialize(this, getString(R.string.clerk_publishable_key), theme = clerkTheme)
    }

    // One client for the process lifetime, as Convex recommends. Lazy so nothing native loads before it's needed.
    private val convex: ConvexClientWithAuth<String> by lazy {
        ConvexClientWithAuth(BuildConfig.CONVEX_URL, ClerkConvexAuthProvider())
    }

    val session: ClerkSession by lazy { ClerkSession(convex, this, appScope) }

    val repository: LinkRepository by lazy {
        ConvexLinkRepository(convex, session.convexAuthenticated, appScope)
    }

    val uploads: UploadManager by lazy {
        UploadManager(UploadThingClient(BuildConfig.WEB_URL, contentResolver), repository, contentResolver, appScope)
    }

    /** A URL shared into the app from another app, waiting to be saved. */
    val sharedLinkInbox = MutableStateFlow<SharedLink?>(null)

    /** A file (photo, PDF, …) shared into the app from another app, waiting to be uploaded. */
    val sharedFileInbox = MutableStateFlow<Uri?>(null)
}

data class SharedLink(val url: String, val title: String?)
