package com.echolabs.linkclick.ui.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.data.LinkDraft
import com.echolabs.linkclick.ui.FolderSummary
import com.echolabs.linkclick.ui.components.LcTextField
import com.echolabs.linkclick.ui.components.Overline
import com.echolabs.linkclick.ui.components.PrimaryButton
import com.echolabs.linkclick.ui.theme.folderTint
import com.echolabs.linkclick.ui.util.extractUrl
import com.echolabs.linkclick.ui.util.hostOf
import com.echolabs.linkclick.ui.util.normalizeUrl
import kotlinx.coroutines.launch

/** What the editor opens with: an existing link to edit, or prefilled values for a new one. */
data class EditorRequest(
    val editing: Link? = null,
    val folderId: String? = null,
    val url: String = "",
    val title: String = "",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LinkEditorSheet(
    request: EditorRequest,
    folders: List<FolderSummary>,
    onDismiss: () -> Unit,
    onSave: suspend (editingId: String?, LinkDraft) -> Result<Unit>,
) {
    val colors = MaterialTheme.colorScheme
    val editing = request.editing
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current

    var url by rememberSaveable { mutableStateOf(editing?.url ?: request.url) }
    var title by rememberSaveable { mutableStateOf(editing?.title ?: request.title) }
    var folderId by rememberSaveable { mutableStateOf(editing?.folderId ?: request.folderId ?: folders.singleOrNull()?.id) }
    var keywordInput by rememberSaveable { mutableStateOf("") }
    val keywords = remember { mutableStateListOf<String>().apply { addAll(editing?.keywords.orEmpty()) } }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    fun commitKeyword() {
        keywordInput.split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { k ->
            if (keywords.none { it.equals(k, ignoreCase = true) }) keywords.add(k)
        }
        keywordInput = ""
    }

    fun save() {
        commitKeyword()
        // An uploaded file keeps its UploadThing URL; only its title, folder and keywords are editable.
        val fileItem = editing?.takeIf { it.isFile }
        val normalized = if (fileItem != null) fileItem.url else normalizeUrl(url)
        when {
            normalized == null -> error = "Enter a valid URL, like example.com"
            folderId == null -> error = "Choose a folder"
            else -> {
                saving = true
                error = null
                val draft = LinkDraft(
                    title = title.trim().ifEmpty { fileItem?.fileName ?: hostOf(normalized) },
                    url = normalized,
                    folderId = folderId!!,
                    keywords = keywords.toList(),
                )
                scope.launch {
                    onSave(editing?.id, draft)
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
        containerColor = colors.surfaceContainerLow,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 20.dp),
        ) {
            Column {
                Overline(if (editing == null) "New link" else "Edit link")
                Spacer(Modifier.height(4.dp))
                Text(
                    if (editing == null) "Save something worth keeping" else editing.title,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                )
            }

            if (editing?.isFile != true) LcTextField(
                value = url,
                onValueChange = { url = it; error = null },
                label = "URL",
                placeholder = "example.com/article",
                leadingIcon = Icons.Rounded.Link,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                trailing = {
                    if (url.isEmpty()) {
                        IconButton(onClick = {
                            clipboard.getText()?.text?.let { text -> url = extractUrl(text) ?: text.trim() }
                        }) { Icon(Icons.Rounded.ContentPaste, "Paste") }
                    }
                },
            )
            LcTextField(
                value = title,
                onValueChange = { title = it; error = null },
                label = "Title",
                placeholder = if (editing?.isFile == true) "Leave empty to use the file name" else "Leave empty to use the site name",
                leadingIcon = Icons.Rounded.Title,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
            )

            Column {
                Overline("Folder")
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    folders.forEach { f ->
                        val selected = f.id == folderId
                        FilterChip(
                            selected = selected,
                            onClick = { folderId = f.id; error = null },
                            label = { Text(f.name, style = MaterialTheme.typography.labelLarge) },
                            leadingIcon = {
                                Icon(
                                    if (selected) Icons.Rounded.Check else Icons.Rounded.Folder,
                                    null,
                                    tint = if (selected) colors.onPrimary else folderTint(f.name),
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary,
                            ),
                        )
                    }
                }
            }

            LcTextField(
                value = keywordInput,
                onValueChange = { v ->
                    keywordInput = v
                    if (v.endsWith(",")) commitKeyword()
                },
                label = "Keywords",
                placeholder = "design, reading, later",
                supporting = "Press enter or comma to add. Keywords make links easy to find.",
                leadingIcon = Icons.Rounded.Sell,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { commitKeyword() }),
            )
            AnimatedVisibility(keywords.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    keywords.forEach { k ->
                        InputChip(
                            selected = false,
                            onClick = { keywords.remove(k) },
                            label = { Text(k, style = MaterialTheme.typography.labelMedium) },
                            trailingIcon = { Icon(Icons.Rounded.Close, "Remove $k", modifier = Modifier.size(16.dp)) },
                            shape = RoundedCornerShape(10.dp),
                            colors = InputChipDefaults.inputChipColors(containerColor = colors.secondaryContainer),
                        )
                    }
                }
            }

            AnimatedVisibility(error != null) {
                Text(error.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = colors.error)
            }

            Row {
                PrimaryButton(
                    text = if (editing == null) "Save link" else "Save changes",
                    onClick = ::save,
                    enabled = url.isNotBlank(),
                    loading = saving,
                    icon = Icons.Rounded.Check,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
