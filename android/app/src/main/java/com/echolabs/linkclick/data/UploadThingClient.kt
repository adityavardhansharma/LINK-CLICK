package com.echolabs.linkclick.data

import android.content.ContentResolver
import android.net.Uri
import com.clerk.api.Clerk
import com.clerk.api.network.serialization.ClerkResult
import com.clerk.api.network.serialization.errorMessage
import com.clerk.api.session.GetTokenOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.coroutines.coroutineContext

/** A file picked on the phone, ready to upload. */
data class LocalFile(val uri: Uri, val name: String, val size: Long, val type: String)

/** What UploadThing returns for a finished upload: what links:createFileLink needs. */
data class UploadedFile(val key: String, val url: String, val name: String, val size: Long, val type: String)

class UploadException(message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * Uploads a file the same way the website's `useUploadThing` hook does:
 * 1. POST the file's name, size and type to the site's /api/uploadthing route (the `linkFile`
 *    endpoint), signed in with the Clerk session token. The route checks the user and the
 *    64 MB limit and answers with a presigned upload URL.
 * 2. PUT the bytes to that URL as multipart form data, reporting progress as they go.
 * The answer carries the file's public `ufsUrl`.
 */
class UploadThingClient(
    private val webUrl: String,
    private val contentResolver: ContentResolver,
    private val sessionToken: suspend () -> String = ::clerkSessionToken,
) {
    // Nulls stay explicit so the request carries `"input": null`, as the web client sends.
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun upload(file: LocalFile, onProgress: (sent: Long, total: Long) -> Unit): UploadedFile = withContext(Dispatchers.IO) {
        val presigned = requestPresignedUrl(file)
        val result = put(presigned.url, file, onProgress)
        val fileUrl = result.ufsUrl ?: result.url ?: throw UploadException("The upload finished without a file link")
        UploadedFile(key = presigned.key, url = fileUrl, name = file.name, size = file.size, type = file.type)
    }

    private suspend fun requestPresignedUrl(file: LocalFile): Presigned {
        val endpoint = URL("${webUrl.trimEnd('/')}/api/uploadthing?actionType=upload&slug=$SLUG")
        val body = json.encodeToString(
            PresignRequest.serializer(),
            PresignRequest(files = listOf(FileInfo(file.name, file.size, file.type, System.currentTimeMillis()))),
        )
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 30_000
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer ${sessionToken()}")
            setRequestProperty("x-uploadthing-version", UPLOADTHING_VERSION)
            setRequestProperty("x-uploadthing-package", "link-click-android")
        }
        try {
            connection.outputStream.use { it.write(body.toByteArray()) }
            val text = connection.readBody()
            if (connection.responseCode !in 200..299) throw UploadException(errorMessage(text) ?: "The server refused the upload (${connection.responseCode})")
            return json.decodeFromString<List<Presigned>>(text).firstOrNull() ?: throw UploadException("The server didn't return an upload URL")
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun put(url: String, file: LocalFile, onProgress: (Long, Long) -> Unit): UploadResult {
        val boundary = "----LinkClick${UUID.randomUUID().toString().replace("-", "")}"
        val safeName = file.name.replace("\"", "'").replace("\r", " ").replace("\n", " ")
        val head = (
            "--$boundary\r\n" +
                "Content-Disposition: form-data; name=\"file\"; filename=\"$safeName\"\r\n" +
                "Content-Type: ${file.type}\r\n\r\n"
            ).toByteArray()
        val tail = "\r\n--$boundary--\r\n".toByteArray()
        val total = head.size + file.size + tail.size

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            connectTimeout = 20_000
            readTimeout = 120_000
            setFixedLengthStreamingMode(total)
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            setRequestProperty("Range", "bytes=0-")
            setRequestProperty("x-uploadthing-version", UPLOADTHING_VERSION)
        }
        try {
            connection.outputStream.use { out ->
                out.write(head)
                val input = contentResolver.openInputStream(file.uri) ?: throw UploadException("Couldn't read ${file.name}")
                input.use { stream ->
                    val buffer = ByteArray(64 * 1024)
                    var sent = 0L
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = stream.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        sent += read
                        onProgress(sent, file.size)
                    }
                }
                out.write(tail)
            }
            val text = connection.readBody()
            if (connection.responseCode !in 200..299) throw UploadException(errorMessage(text) ?: "Upload failed (${connection.responseCode})")
            val result = json.decodeFromString<UploadResult>(text)
            result.error?.let { throw UploadException(it) }
            return result
        } finally {
            connection.disconnect()
        }
    }

    private fun HttpURLConnection.readBody(): String {
        val stream = if (responseCode in 200..299) inputStream else errorStream
        return stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }

    private fun errorMessage(text: String): String? =
        runCatching { json.decodeFromString<ErrorBody>(text).message }.getOrNull()?.takeIf { it.isNotBlank() }

    @Serializable private data class FileInfo(val name: String, val size: Long, val type: String, val lastModified: Long)
    @Serializable private data class PresignRequest(val files: List<FileInfo>, val input: String? = null)
    @Serializable private data class Presigned(val url: String, val key: String)
    @Serializable private data class UploadResult(val ufsUrl: String? = null, val url: String? = null, val error: String? = null)
    @Serializable private data class ErrorBody(val message: String? = null)

    companion object {
        /** The route in src/app/api/uploadthing/core.ts. */
        const val SLUG = "linkFile"
        /** Matches the uploadthing package the website runs. */
        const val UPLOADTHING_VERSION = "7.7.4"
        const val MAX_BYTES = 64L * 1024 * 1024
    }
}

/** The plain Clerk session token (no JWT template): what the website's Clerk middleware verifies. */
suspend fun clerkSessionToken(): String =
    when (val result = Clerk.auth.getToken(GetTokenOptions())) {
        is ClerkResult.Success -> result.value
        is ClerkResult.Failure -> throw UploadException("Couldn't confirm you're signed in: ${result.errorMessage}", result.throwable)
    }
