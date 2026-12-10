package com.echolabs.linkclick.ui.flick

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.data.LinkDraft
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.components.Favicon
import com.echolabs.linkclick.ui.theme.Chalk
import com.echolabs.linkclick.ui.theme.Cobalt
import com.echolabs.linkclick.ui.theme.Forest
import com.echolabs.linkclick.ui.theme.ChalkInk
import com.echolabs.linkclick.ui.theme.ChalkLine
import com.echolabs.linkclick.ui.theme.ChalkMuted
import com.echolabs.linkclick.ui.theme.Danger
import com.echolabs.linkclick.ui.theme.LocalSpacePalettes
import com.echolabs.linkclick.ui.theme.Tomato
import com.echolabs.linkclick.ui.theme.TomatoInk
import com.echolabs.linkclick.ui.theme.paletteFor
import com.echolabs.linkclick.ui.util.displayUrl
import com.echolabs.linkclick.ui.util.hostOf
import com.echolabs.linkclick.ui.util.normalizeUrl
import kotlinx.coroutines.launch

/**
 * The add sheet: pick a space, then drop in the link on your clipboard with one tap
 * or type one. Titles are optional and fall back to the site name.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSheet(
    spaces: List<FolderSummary>,
    initialSpaceId: String?,
    clipboardUrl: String?,
    initialUrl: String = "",
    initialTitle: String = "",
    onDismiss: () -> Unit,
    onNewSpace: () -> Unit,
    onSave: suspend (LinkDraft) -> Result<Unit>,
    /** Open the photo picker / file picker; the upload goes into the chosen space. */
    onPickPhotos: (spaceId: String) -> Unit = {},
    onPickFile: (spaceId: String) -> Unit = {},
    uploading: Boolean = false,
) {
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val palettes = LocalSpacePalettes.current
    var spaceId by rememberSaveable { mutableStateOf(initialSpaceId ?: spaces.firstOrNull()?.id) }
    var url by rememberSaveable { mutableStateOf(initialUrl) }
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun save(rawUrl: String) {
        val normalized = normalizeUrl(rawUrl)
        val target = spaceId
        when {
            normalized == null -> error = "That doesn’t look like a link. Try example.com/article."
            target == null -> error = "Make a space first."
            saving -> Unit
            else -> {
                saving = true
                error = null
                scope.launch {
                    onSave(LinkDraft(title = title.trim().ifEmpty { hostOf(normalized) }, url = normalized, folderId = target, keywords = emptyList()))
                        .onSuccess { sheet.hide(); onDismiss() }
                        .onFailure { error = it.message }
                    saving = false
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheet,
        containerColor = Chalk,
        contentColor = ChalkInk,
        shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
        dragHandle = {
            Box(Modifier.padding(top = 10.dp).size(width = 40.dp, height = 5.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFFCFCBC0)))
        },
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(horizontal = 16.dp).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Add to", style = MaterialTheme.typography.headlineLarge, color = ChalkInk, modifier = Modifier.padding(start = 6.dp, top = 12.dp))

            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                spaces.forEach { s ->
                    val selected = s.id == spaceId
                    val palette = palettes.paletteFor(s.id)
                    Row(
                        Modifier
                            .height(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (selected) ChalkInk else Color.White)
                            .border(1.dp, if (selected) ChalkInk else ChalkLine, RoundedCornerShape(22.dp))
                            .selectable(selected = selected, role = Role.RadioButton, onClick = { spaceId = s.id; error = null })
                            .padding(start = 8.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(26.dp).clip(CircleShape).background(palette.base))
                        Spacer(Modifier.width(8.dp))
                        Text(s.name, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else ChalkInk, maxLines = 1)
                    }
                }
                Row(
                    Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, ChalkLine, RoundedCornerShape(22.dp))
                        .press(onNewSpace, label = "New space")
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Add, null, tint = ChalkInk, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New space", style = MaterialTheme.typography.labelMedium, color = ChalkInk)
                }
            }

            if (clipboardUrl != null && url.isEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = Tomato, spotColor = Tomato)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Tomato)
                        .press({ save(clipboardUrl) }, label = "Add the link on your clipboard")
                        .padding(start = 14.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Favicon(clipboardUrl, size = 52.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("PASTE FROM CLIPBOARD", style = MaterialTheme.typography.labelSmall, color = TomatoInk.copy(alpha = 0.7f))
                        Text(displayUrl(clipboardUrl), style = MaterialTheme.typography.titleMedium, color = TomatoInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.size(44.dp).clip(CircleShape).background(TomatoInk), contentAlignment = Alignment.Center) {
                        if (saving) CircularProgressIndicator(color = Tomato, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        else Icon(Icons.Rounded.Add, null, tint = Tomato, modifier = Modifier.size(22.dp))
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                UploadTile(
                    label = "Photos",
                    icon = Icons.Rounded.Image,
                    container = Cobalt.base,
                    content = Cobalt.ink,
                    enabled = !uploading,
                    modifier = Modifier.weight(1f),
                ) { spaceId?.let(onPickPhotos) ?: run { error = "Make a space first." } }
                UploadTile(
                    label = "Files",
                    icon = Icons.Rounded.Description,
                    container = Forest.base,
                    content = Forest.ink,
                    enabled = !uploading,
                    modifier = Modifier.weight(1f),
                ) { spaceId?.let(onPickFile) ?: run { error = "Make a space first." } }
            }

            SheetField(
                value = url,
                onValueChange = { url = it; error = null },
                placeholder = if (clipboardUrl != null) "Or type a link" else "Type or paste a link",
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Next,
                leading = { Icon(Icons.Rounded.Link, null, tint = ChalkMuted, modifier = Modifier.size(18.dp)) },
            )
            SheetField(
                value = title,
                onValueChange = { title = it },
                placeholder = "Title (optional)",
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done,
                onDone = { if (url.isNotBlank()) save(url) },
            )

            error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Danger, modifier = Modifier.padding(start = 6.dp)) }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(27.dp))
                    .background(if (url.isNotBlank()) ChalkInk else ChalkInk.copy(alpha = 0.25f))
                    .press({ save(url) }, enabled = url.isNotBlank() && !saving, label = "Save link"),
                contentAlignment = Alignment.Center,
            ) {
                if (saving && url.isNotBlank()) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                else Text("Save link", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }

            Text(
                if (uploading) "A file is uploading — you can add another when it’s done." else "Photos and files up to 64 MB. They upload in the background and land in the space you picked.",
                style = MaterialTheme.typography.bodySmall,
                color = ChalkMuted,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}

@Composable
private fun SheetField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    onDone: () -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, ChalkLine, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = ChalkMuted, maxLines = 1)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = ChalkInk),
                cursorBrush = SolidColor(Tomato),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                keyboardActions = KeyboardActions(onDone = { onDone() }, onNext = null),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun UploadTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    container: Color,
    content: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .height(112.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(if (enabled) container else container.copy(alpha = 0.4f))
            .press(onClick, enabled = enabled, label = "Upload from $label")
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Icon(icon, null, tint = content, modifier = Modifier.size(26.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = content)
    }
}
