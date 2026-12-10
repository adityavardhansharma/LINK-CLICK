package com.echolabs.linkclick

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.echolabs.linkclick.data.SessionState
import com.echolabs.linkclick.ui.LinkClickRoot
import com.echolabs.linkclick.ui.SessionViewModel
import com.echolabs.linkclick.ui.theme.LinkClickTheme
import com.echolabs.linkclick.ui.util.extractUrl
import com.echolabs.linkclick.ui.util.normalizeUrl

class MainActivity : ComponentActivity() {
    private val app get() = application as LinkClickApp

    private val sessionVm: SessionViewModel by viewModels {
        viewModelFactory { initializer { SessionViewModel(app.session) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        // Flick always draws on ink, so the system bars keep light icons whatever the system theme.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        check(app.isConfigured) { "Set convex.url in android/gradle.properties or local.properties" }
        splash.setKeepOnScreenCondition { sessionVm.session.value is SessionState.Loading }
        if (savedInstanceState == null) receiveShare(intent)
        setContent {
            LinkClickTheme { LinkClickRoot(app, sessionVm) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        receiveShare(intent)
    }

    private fun receiveShare(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        // A shared file (a photo, a PDF…) is uploaded; shared text is saved as a link.
        val stream = streamOf(intent)
        if (stream != null) {
            app.sharedFileInbox.value = stream
            return
        }
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val url = extractUrl(text) ?: normalizeUrl(text) ?: return
        val title = intent.getStringExtra(Intent.EXTRA_SUBJECT)
            ?: text.replace(url, "").trim().takeIf { it.isNotBlank() && it.length < 140 }
        app.sharedLinkInbox.value = SharedLink(url, title)
    }

    @Suppress("DEPRECATION")
    private fun streamOf(intent: Intent): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        else intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
}
