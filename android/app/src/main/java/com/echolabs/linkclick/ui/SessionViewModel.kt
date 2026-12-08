package com.echolabs.linkclick.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echolabs.linkclick.data.LinkRepository
import com.echolabs.linkclick.data.SessionStore
import com.echolabs.linkclick.data.User
import com.echolabs.linkclick.data.userMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val user: User, val token: String) : SessionState
}

enum class AuthMode { SignIn, SignUp }

data class AuthFormState(
    val mode: AuthMode = AuthMode.SignIn,
    val identifier: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val submitting: Boolean = false,
    val error: String? = null,
) {
    val canSubmit: Boolean
        get() = !submitting && password.isNotBlank() && when (mode) {
            AuthMode.SignIn -> identifier.isNotBlank()
            AuthMode.SignUp -> username.isNotBlank() && email.isNotBlank()
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SessionViewModel(
    private val repository: LinkRepository,
    private val store: SessionStore,
) : ViewModel() {

    val session: StateFlow<SessionState> = store.session
        .map { it?.token }
        .distinctUntilChanged()
        .flatMapLatest { token ->
            if (token == null) return@flatMapLatest flowOf(SessionState.SignedOut)
            repository.currentUser(token)
                .map { user ->
                    if (user == null) {
                        // Expired or revoked on the server, same as the web's getCurrentUser → null.
                        store.clear()
                        SessionState.SignedOut
                    } else {
                        store.saveUser(user)
                        SessionState.SignedIn(user, token)
                    }
                }
                .onStart {
                    // Open straight into the library with the last known profile while Convex confirms.
                    val known = store.session.first()?.user
                    emit(if (known != null) SessionState.SignedIn(known, token) else SessionState.Loading)
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    private val _form = MutableStateFlow(AuthFormState())
    val form: StateFlow<AuthFormState> = _form.asStateFlow()

    fun updateForm(transform: AuthFormState.() -> AuthFormState) {
        _form.update { it.transform().copy(error = null) }
    }

    fun setMode(mode: AuthMode) = updateForm { copy(mode = mode) }

    fun submit() {
        val form = _form.value
        if (!form.canSubmit) return
        _form.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            runCatching {
                when (form.mode) {
                    AuthMode.SignIn -> repository.login(form.identifier.trim(), form.password)
                    AuthMode.SignUp -> repository.signup(form.username.trim(), form.email.trim(), form.password)
                }
            }.onSuccess { result ->
                store.saveToken(result.token)
                _form.value = AuthFormState(mode = form.mode)
            }.onFailure { e ->
                _form.update { it.copy(submitting = false, error = e.userMessage()) }
            }
        }
    }

    fun signOut() {
        val current = session.value as? SessionState.SignedIn ?: return
        viewModelScope.launch {
            runCatching { repository.logout(current.token) }
            store.clear()
        }
    }
}
