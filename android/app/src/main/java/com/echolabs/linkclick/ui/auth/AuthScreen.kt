package com.echolabs.linkclick.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.clerk.ui.auth.AuthView
import com.echolabs.linkclick.ui.components.BrandMark
import com.echolabs.linkclick.ui.components.Wordmark

/**
 * Clerk's prebuilt sign-in / sign-up flow (email, password, social, passkeys: whatever the Clerk
 * dashboard enables), with the app's mark on top. When it completes, Clerk's session flow flips
 * the root over to the library.
 */
@Composable
fun AuthScreen() {
    AuthView(
        isDismissible = false,
        // No Google Web client is configured in Clerk yet, so native One Tap would fail; use browser OAuth.
        preferGoogleOneTap = false,
        logo = { AuthLogo() },
    )
}

@Composable
private fun AuthLogo() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 8.dp)) {
        BrandMark(size = 60.dp)
        Spacer(Modifier.height(16.dp))
        Wordmark(style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "Every link worth keeping, in one quiet place.",
            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
