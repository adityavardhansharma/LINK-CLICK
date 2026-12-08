package com.echolabs.linkclick.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.ui.AuthFormState
import com.echolabs.linkclick.ui.AuthMode
import com.echolabs.linkclick.ui.components.BrandMark
import com.echolabs.linkclick.ui.components.LcTextField
import com.echolabs.linkclick.ui.components.Overline
import com.echolabs.linkclick.ui.components.PrimaryButton
import com.echolabs.linkclick.ui.components.Wordmark

@Composable
fun AuthScreen(
    form: AuthFormState,
    onChange: (AuthFormState.() -> AuthFormState) -> Unit,
    onSubmit: () -> Unit,
    onModeChange: (AuthMode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val glow = colors.primary.copy(alpha = 0.16f)
    var showPassword by rememberSaveable { mutableStateOf(false) }
    val signUp = form.mode == AuthMode.SignUp

    Box(
        Modifier
            .fillMaxSize()
            .background(colors.background)
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(listOf(glow, glow.copy(alpha = 0f)), center = Offset(size.width * 0.85f, 0f), radius = size.width),
                    radius = size.width,
                    center = Offset(size.width * 0.85f, 0f),
                )
            },
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            Spacer(Modifier.height(24.dp))
            BrandMark(size = 68.dp)
            Spacer(Modifier.height(22.dp))
            Wordmark(style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(10.dp))
            Text(
                "Every link worth keeping,\nin one quiet place.",
                style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.8f)),
                shadowElevation = 2.dp,
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ModeSwitch(form.mode, onModeChange)
                    Column(Modifier.padding(top = 4.dp)) {
                        Text(
                            if (signUp) "Create your library" else "Welcome back",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (signUp) "Start organizing links into folders." else "Sign in to pick up where you left off.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }

                    if (signUp) {
                        LcTextField(
                            value = form.username,
                            onValueChange = { v -> onChange { copy(username = v) } },
                            label = "Username",
                            leadingIcon = Icons.Rounded.Person,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        )
                        LcTextField(
                            value = form.email,
                            onValueChange = { v -> onChange { copy(email = v) } },
                            label = "Email",
                            leadingIcon = Icons.Rounded.AlternateEmail,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        )
                    } else {
                        LcTextField(
                            value = form.identifier,
                            onValueChange = { v -> onChange { copy(identifier = v) } },
                            label = "Email or username",
                            leadingIcon = Icons.Rounded.Person,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        )
                    }
                    LcTextField(
                        value = form.password,
                        onValueChange = { v -> onChange { copy(password = v) } },
                        label = "Password",
                        leadingIcon = Icons.Rounded.Lock,
                        supporting = if (signUp) "At least 6 characters" else null,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { onSubmit() }),
                        trailing = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    if (showPassword) "Hide password" else "Show password",
                                )
                            }
                        },
                    )

                    AnimatedVisibility(form.error != null, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.errorContainer)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, null, tint = colors.error, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(form.error.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = colors.onErrorContainer)
                        }
                    }

                    PrimaryButton(
                        text = if (signUp) "Create account" else "Sign in",
                        onClick = onSubmit,
                        enabled = form.canSubmit,
                        loading = form.submitting,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Overline("Synced live with the LINK CLICK web app", color = colors.onSurfaceVariant.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ModeSwitch(mode: AuthMode, onModeChange: (AuthMode) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surfaceContainerHigh)
            .padding(4.dp),
    ) {
        AuthMode.entries.forEach { m ->
            val selected = m == mode
            val bg by animateColorAsState(if (selected) colors.surfaceContainerLowest else colors.surfaceContainerHigh, label = "tab")
            val fg by animateColorAsState(if (selected) colors.onSurface else colors.onSurfaceVariant, label = "tabText")
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .clickable { onModeChange(m) }
                    .padding(vertical = 11.dp),
            ) {
                Text(if (m == AuthMode.SignIn) "Sign in" else "Create account", style = MaterialTheme.typography.labelLarge, color = fg)
            }
        }
    }
}
