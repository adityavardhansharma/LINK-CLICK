package com.echolabs.linkclick.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echolabs.linkclick.data.Authenticator
import com.echolabs.linkclick.data.SessionState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Sign-in itself happens inside Clerk's AuthView; this only exposes who is signed in and signs them out. */
class SessionViewModel(private val auth: Authenticator) : ViewModel() {
    val session: StateFlow<SessionState> = auth.session

    fun signOut() {
        viewModelScope.launch { auth.signOut() }
    }
}
