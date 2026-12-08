package com.echolabs.linkclick.ui.util

import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun relativeTime(epochMillis: Double, now: Long = System.currentTimeMillis()): String {
    val then = epochMillis.toLong()
    val diff = (now - then).coerceAtLeast(0)
    val minute = 60_000L
    val hour = 60 * minute
    val day = 24 * hour
    return when {
        diff < minute -> "just now"
        diff < hour -> "${diff / minute}m ago"
        diff < day -> "${diff / hour}h ago"
        diff < 2 * day -> "yesterday"
        diff < 7 * day -> "${diff / day}d ago"
        else -> {
            val sameYear = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.YEAR) ==
                Calendar.getInstance().apply { timeInMillis = then }.get(Calendar.YEAR)
            SimpleDateFormat(if (sameYear) "MMM d" else "MMM d, yyyy", Locale.getDefault()).format(Date(then))
        }
    }
}

/** "https://www.github.com/foo" → "github.com" */
fun hostOf(url: String): String =
    runCatching { Uri.parse(url).host }.getOrNull()?.removePrefix("www.")?.takeIf { it.isNotBlank() } ?: url

fun displayUrl(url: String): String =
    url.removePrefix("https://").removePrefix("http://").removePrefix("www.").trimEnd('/')

/**
 * The web form accepts anything `new URL()` parses. On a phone people type "github.com",
 * so add https:// when no scheme was given, then require a real host.
 */
fun normalizeUrl(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.isEmpty() || trimmed.contains(' ')) return null
    val withScheme = if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(trimmed)) trimmed else "https://$trimmed"
    val uri = runCatching { Uri.parse(withScheme) }.getOrNull() ?: return null
    if (uri.scheme.isNullOrBlank()) return null
    if (uri.scheme in setOf("http", "https") && (uri.host.isNullOrBlank() || !uri.host!!.contains('.'))) {
        return if (uri.host == "localhost") withScheme else null
    }
    return withScheme
}

fun greeting(now: Calendar = Calendar.getInstance()): String = when (now.get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Good night"
}

fun plural(count: Int, one: String, many: String = "${one}s") = "$count ${if (count == 1) one else many}"

/** Pull the first URL out of text shared from another app ("Check this out https://…"). */
fun extractUrl(text: String): String? =
    Regex("""https?://\S+""").find(text)?.value?.trimEnd('.', ',', ')', '"', '\'')
