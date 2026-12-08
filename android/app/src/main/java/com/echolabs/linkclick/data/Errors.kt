package com.echolabs.linkclick.data

private val uncaughtError = Regex("""Uncaught Error: (.+?)(?:\s+at\s|\n|$)""")

/**
 * Convex reports `throw new Error("Folder with this name already exists")` as
 * "[CONVEX M(folders:createFolder)] [Request ID: …] Server Error\nUncaught Error: Folder with this name already exists\n    at handler …".
 * Pull out the human sentence the backend wrote.
 */
fun Throwable.userMessage(fallback: String = "Something went wrong. Check your connection and try again."): String {
    val raw = message ?: return fallback
    uncaughtError.find(raw)?.let { return it.groupValues[1].trim() }
    return if (raw.length in 1..120 && !raw.contains("CONVEX")) raw else fallback
}
