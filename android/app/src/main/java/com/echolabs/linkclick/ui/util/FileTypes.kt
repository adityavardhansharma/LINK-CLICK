package com.echolabs.linkclick.ui.util

import com.echolabs.linkclick.data.Link
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/** Mirrors src/lib/file-types.ts on the website. */
enum class FileCategory { Image, Pdf, Document, Spreadsheet, Presentation, Archive, Audio, Video, Code, Text, Other }

private val extensions = mapOf(
    FileCategory.Image to setOf("jpg", "jpeg", "png", "gif", "webp", "svg", "bmp", "ico", "heic", "heif", "avif", "tif", "tiff"),
    FileCategory.Pdf to setOf("pdf"),
    FileCategory.Document to setOf("doc", "docx", "odt", "rtf", "pages"),
    FileCategory.Spreadsheet to setOf("xls", "xlsx", "ods", "csv", "tsv", "numbers"),
    FileCategory.Presentation to setOf("ppt", "pptx", "odp", "key"),
    FileCategory.Archive to setOf("zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz"),
    FileCategory.Audio to setOf("mp3", "wav", "ogg", "m4a", "flac", "aac", "opus"),
    FileCategory.Video to setOf("mp4", "mov", "webm", "mkv", "avi", "m4v"),
    FileCategory.Code to setOf("js", "ts", "tsx", "jsx", "json", "html", "css", "py", "kt", "java", "c", "cpp", "go", "rs", "sh", "xml", "yml", "yaml"),
    FileCategory.Text to setOf("txt", "md", "log"),
)

fun fileExtension(fileName: String?): String {
    val dot = fileName?.lastIndexOf('.') ?: -1
    return if (dot > 0) fileName!!.substring(dot + 1).lowercase(Locale.ROOT) else ""
}

/** Extension first (more specific), then MIME type. */
fun fileCategory(fileName: String?, mimeType: String?): FileCategory {
    val ext = fileExtension(fileName)
    extensions.entries.firstOrNull { ext in it.value }?.let { return it.key }
    val mime = mimeType.orEmpty().lowercase(Locale.ROOT)
    return when {
        mime == "application/pdf" -> FileCategory.Pdf
        mime.startsWith("image/") -> FileCategory.Image
        mime.startsWith("audio/") -> FileCategory.Audio
        mime.startsWith("video/") -> FileCategory.Video
        "wordprocessing" in mime || mime == "application/msword" -> FileCategory.Document
        "spreadsheet" in mime || "excel" in mime -> FileCategory.Spreadsheet
        "presentation" in mime || "powerpoint" in mime -> FileCategory.Presentation
        "zip" in mime || "compressed" in mime || "tar" in mime -> FileCategory.Archive
        mime.startsWith("text/") -> FileCategory.Text
        else -> FileCategory.Other
    }
}

/** 1536 → "1.5 KB" (same rounding as the website). */
fun formatBytes(bytes: Double): String {
    if (!bytes.isFinite() || bytes <= 0) return "0 B"
    val units = listOf("B", "KB", "MB", "GB")
    val exponent = (ln(bytes) / ln(1024.0)).toInt().coerceIn(0, units.lastIndex)
    val value = bytes / 1024.0.pow(exponent)
    val shown = if (value >= 10 || exponent == 0) value.roundToInt().toString() else String.format(Locale.ROOT, "%.1f", value)
    return "$shown ${units[exponent]}"
}

/** "report.pdf · 1.2 MB" for an uploaded file. */
fun fileDetails(link: Link): String =
    listOfNotNull(link.fileName, link.fileSize?.let(::formatBytes)).joinToString(" · ").ifEmpty { "File" }
