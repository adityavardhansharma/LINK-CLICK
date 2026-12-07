package com.echolabs.linkclick.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.echolabs.linkclick.LinkClickApp
import com.echolabs.linkclick.ui.auth.AuthScreen
import com.echolabs.linkclick.ui.components.BrandMark
import com.echolabs.linkclick.ui.library.LibraryHost

@Composable
fun LinkClickRoot(app: LinkClickApp, sessionVm: SessionViewModel) {
    val session by sessionVm.session.collectAsStateWithLifecycle()
    val form by sessionVm.form.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = session,
        contentKey = { it::class },
        transitionSpec = { (fadeIn(tween(380)) + scaleIn(tween(380), initialScale = 0.98f)).togetherWith(fadeOut(tween(200))) },
        label = "session",
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) { state ->
        when (state) {
            SessionState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { BrandMark() }
            SessionState.SignedOut -> AuthScreen(
                form = form,
                onChange = sessionVm::updateForm,
                onSubmit = sessionVm::submit,
                onModeChange = sessionVm::setMode,
            )
            is SessionState.SignedIn -> LibraryHost(
                user = state.user,
                token = state.token,
                repository = app.repository,
                sharedInbox = app.sharedLinkInbox,
                onSignOut = sessionVm::signOut,
            )
        }
    }
}
