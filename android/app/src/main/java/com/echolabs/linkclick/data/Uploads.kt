package com.echolabs.linkclick.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** One upload, as the island shows it. */
data class UploadState(
    val name: String,
    val type: String,
    val spaceName: String,
    val sent: Long,
    val total: Long,
    val phase: Phase,
    val message: String? = null,
    /** The saved file's link, once it's filed. */
    val url: String? = null,
) {
    enum class Phase { Uploading, Saving, Done, Failed }
    val fraction: Float get() = if (total <= 0) 0f else (sent.toFloat() / total).coerceIn(0f, 1f)
}

/**
 * Runs uploads in the app's scope so they keep going while you move between screens.
 * One at a time: the island has room for one, and phones upload faster that way.
 */
class UploadManager(
    private val client: UploadThingClient,
    private val repository: LinkRepository,
    private val contentResolver: ContentResolver,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow<UploadState?>(null)
    val state: StateFlow<UploadState?> = _state.asStateFlow()
    private var job: Job? = null

    val busy: Boolean get() = _state.value?.phase.let { it == UploadState.Phase.Uploading || it == UploadState.Phase.Saving }

    /** Reads the name, size and type of a picked or shared file. */
    fun describe(uri: Uri): LocalFile? {
        var name: String? = null
        var size = -1L
        runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val n = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val s = c.getColumnIndex(OpenableColumns.SIZE)
                    if (n >= 0 && !c.isNull(n)) name = c.getString(n)
                    if (s >= 0 && !c.isNull(s)) size = c.getLong(s)
                }
            }
        }
        if (size < 0) return null
        val type = contentResolver.getType(uri) ?: "application/octet-stream"
        return LocalFile(uri, name ?: uri.lastPathSegment ?: "file", size, type)
    }

    fun start(file: LocalFile, folderId: String, spaceName: String) {
        if (busy) return
        if (file.size > UploadThingClient.MAX_BYTES) {
            _state.value = UploadState(file.name, file.type, spaceName, 0, file.size, UploadState.Phase.Failed, "Files can be up to 64 MB")
            clearLater()
            return
        }
        _state.value = UploadState(file.name, file.type, spaceName, 0, file.size, UploadState.Phase.Uploading)
        job = scope.launch {
            runCatching {
                var lastReported = 0L
                val uploaded = client.upload(file) { sent, total ->
                    // A few hundred updates per file is plenty for a smooth ring.
                    if (sent - lastReported >= total / 200 || sent == total) {
                        lastReported = sent
                        _state.value = _state.value?.copy(sent = sent, total = total)
                    }
                }
                _state.value = _state.value?.copy(sent = file.size, phase = UploadState.Phase.Saving)
                repository.createFileLink(titleFor(file.name), folderId, uploaded)
                uploaded
            }.onSuccess { uploaded ->
                _state.value = _state.value?.copy(phase = UploadState.Phase.Done, url = uploaded.url)
            }.onFailure { error ->
                _state.value = _state.value?.copy(phase = UploadState.Phase.Failed, message = error.userMessage())
            }
            clearLater()
        }
    }

    fun dismiss() {
        if (!busy) _state.value = null
    }

    private fun clearLater() {
        scope.launch {
            val shown = _state.value
            delay(if (shown?.phase == UploadState.Phase.Failed) 5_000L else 3_500L)
            if (_state.value === shown) _state.value = null
        }
    }

    companion object {
        /** "Brand guidelines 2025.pdf" → "Brand guidelines 2025", as the website does. */
        fun titleFor(fileName: String): String {
            val dot = fileName.lastIndexOf('.')
            return if (dot > 0) fileName.substring(0, dot) else fileName
        }
    }
}
