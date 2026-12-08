package com.echolabs.linkclick.data

import android.content.Context
import android.util.Log
import com.clerk.api.Clerk
import com.clerk.api.network.serialization.ClerkResult
import com.clerk.api.network.serialization.errorMessage
import com.clerk.api.session.GetTokenOptions
import dev.convex.android.AuthProvider
import dev.convex.android.AuthState
import dev.convex.android.ConvexClientWithAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.clerk.api.user.User as ClerkUser

/** Name of the Clerk JWT template whose tokens Convex accepts (`applicationID: "convex"` in convex/auth.config.ts). */
const val CONVEX_JWT_TEMPLATE = "convex"

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val user: User) : SessionState
}

/** Who is signed in, and how to sign them out. */
interface Authenticator {
    val session: StateFlow<SessionState>
    suspend fun signOut()
}

/**
 * Hands Convex the Clerk session token minted from the `convex` JWT template.
 * Clerk caches it and refreshes it before expiry; Convex asks again whenever its copy goes stale.
 */
class ClerkConvexAuthProvider(private val template: String = CONVEX_JWT_TEMPLATE) : AuthProvider<String> {
    override suspend fun login(context: Context, onIdToken: (String?) -> Unit): Result<String> = fetchToken()

    override suspend fun loginFromCache(onIdToken: (String?) -> Unit): Result<String> = fetchToken()

    // Clearing Convex's credentials only. Signing out of Clerk is ClerkSession.signOut's job,
    // so a Convex logout can never end a Clerk sign-in that is still in progress.
    override suspend fun logout(context: Context): Result<Void?> = Result.success(null)

    override fun extractIdToken(authResult: String): String = authResult

    private suspend fun fetchToken(): Result<String> =
        when (val result = Clerk.auth.getToken(GetTokenOptions(template = template))) {
            is ClerkResult.Success -> Result.success(result.value)
            is ClerkResult.Failure -> Result.failure(
                IllegalStateException("Clerk token for template '$template' failed: ${result.errorMessage}", result.throwable),
            )
        }
}

/**
 * Follows Clerk's signed-in user and keeps the Convex client authenticated as them.
 * The UI shows the library as soon as Clerk has a user; [convexAuthenticated] says when Convex
 * has accepted the token, and data subscriptions wait for it.
 */
class ClerkSession(
    private val client: ConvexClientWithAuth<String>,
    private val context: Context,
    scope: CoroutineScope,
) : Authenticator {

    override val session: StateFlow<SessionState> = combine(
        Clerk.isInitialized,
        Clerk.isAuthFlowCompleteFlow,
        Clerk.userFlow,
    ) { initialized, complete, user ->
        sessionState(initialized, complete, user?.toAppUser())
    }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.Eagerly, SessionState.Loading)

    val convexAuthenticated: StateFlow<Boolean> = client.authState
        .map { it is AuthState.Authenticated }
        .stateIn(scope, SharingStarted.Eagerly, false)

    init {
        scope.launch {
            session.map { (it as? SessionState.SignedIn)?.user?.id }
                .distinctUntilChanged()
                .collectLatest { userId ->
                    if (userId == null) {
                        client.logout(context)
                        return@collectLatest
                    }
                    // Retry with backoff: a token fetch fails offline, and the session should come back on its own.
                    var backoff = 1_000L
                    while (true) {
                        val result = client.loginFromCache()
                        if (result.isSuccess) break
                        Log.w(TAG, "Convex sign-in failed, retrying in ${backoff}ms", result.exceptionOrNull())
                        delay(backoff)
                        backoff = (backoff * 2).coerceAtMost(30_000L)
                    }
                }
        }
    }

    override suspend fun signOut() {
        Clerk.auth.signOut()
        client.logout(context)
    }

    private companion object {
        const val TAG = "ClerkSession"
    }
}

fun sessionState(initialized: Boolean, authFlowComplete: Boolean, user: User?): SessionState = when {
    !initialized -> SessionState.Loading
    authFlowComplete && user != null -> SessionState.SignedIn(user)
    else -> SessionState.SignedOut
}

private fun ClerkUser.toAppUser(): User {
    val email = primaryEmailAddress?.emailAddress ?: emailAddresses?.firstOrNull()?.emailAddress
    return User(id = id, name = displayName(firstName, lastName, username, email), email = email.orEmpty())
}

/** What the header greets the user by: their name, else username, else the part of the email before the @. */
fun displayName(firstName: String?, lastName: String?, username: String?, email: String?): String {
    val full = listOfNotNull(firstName, lastName).joinToString(" ") { it.trim() }.trim()
    return full.ifBlank { null }
        ?: username?.takeIf { it.isNotBlank() }
        ?: email?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: "there"
}
