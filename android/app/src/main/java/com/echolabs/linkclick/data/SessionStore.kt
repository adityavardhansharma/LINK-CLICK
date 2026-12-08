package com.echolabs.linkclick.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

data class StoredSession(val token: String, val user: User?)

/**
 * Persists the Convex session token (the web keeps it in `localStorage["linkme-token"]`),
 * plus the last known profile so the app opens instantly, even offline.
 */
class SessionStore(private val context: Context) {
    private val tokenKey = stringPreferencesKey("token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val usernameKey = stringPreferencesKey("username")
    private val emailKey = stringPreferencesKey("email")

    val session: Flow<StoredSession?> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[tokenKey] ?: return@map null
        val id = prefs[userIdKey]
        val username = prefs[usernameKey]
        val email = prefs[emailKey]
        val user = if (id != null && username != null && email != null) User(id, username, email) else null
        StoredSession(token, user)
    }

    suspend fun saveToken(token: String) {
        context.sessionDataStore.edit {
            it.clear()
            it[tokenKey] = token
        }
    }

    suspend fun saveUser(user: User) {
        context.sessionDataStore.edit {
            it[userIdKey] = user.id
            it[usernameKey] = user.username
            it[emailKey] = user.email
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
