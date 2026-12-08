package com.echolabs.linkclick

import com.echolabs.linkclick.data.Folder
import com.echolabs.linkclick.data.Link
import com.echolabs.linkclick.data.User

object SampleData {
    private val now = System.currentTimeMillis().toDouble()
    private const val H = 3_600_000.0

    val user = User("user_2abc", "aditya", "aditya@echolabs.dev")

    val folders = listOf(
        Folder("f1", name = "Design inspiration", userId = "u1", createdAt = now - 900 * H, updatedAt = now - 2 * H),
        Folder("f2", name = "Engineering", userId = "u1", createdAt = now - 800 * H, updatedAt = now - 5 * H),
        Folder("f3", name = "Reading list", userId = "u1", createdAt = now - 700 * H, updatedAt = now - 30 * H),
        Folder("f4", name = "Recipes", userId = "u1", createdAt = now - 600 * H, updatedAt = now - 200 * H),
        Folder("f5", name = "Travel 2027", userId = "u1", createdAt = now - 10 * H, updatedAt = now - 10 * H),
    )

    private fun link(id: String, folder: String, title: String, url: String, hoursAgo: Double, vararg keywords: String) =
        Link(id, title = title, url = url, keywords = keywords.toList(), folderId = folder, userId = "u1",
            createdAt = now - hoursAgo * H, updatedAt = now - hoursAgo * H)

    val links = listOf(
        link("l1", "f1", "Linear — The issue tracker you'll enjoy using", "https://linear.app", 2.0, "saas", "ui", "craft"),
        link("l2", "f1", "Refactoring UI", "https://www.refactoringui.com/book", 26.0, "design", "book"),
        link("l3", "f1", "Mobbin: UI & UX design inspiration", "https://mobbin.com/browse/android/apps", 72.0, "mobile", "patterns"),
        link("l4", "f2", "Convex Android client", "https://docs.convex.dev/client/android", 5.0, "convex", "kotlin", "sync", "realtime"),
        link("l5", "f2", "Jetpack Compose animation guide", "https://developer.android.com/develop/ui/compose/animation", 50.0, "compose", "android"),
        link("l6", "f2", "Kotlin coroutines best practices", "https://kotlinlang.org/docs/coroutines-guide.html", 120.0, "kotlin"),
        link("l7", "f3", "How to do great work — Paul Graham", "https://paulgraham.com/greatwork.html", 30.0, "essay"),
        link("l8", "f3", "The Pragmatic Engineer", "https://newsletter.pragmaticengineer.com", 140.0, "newsletter"),
        link("l9", "f4", "Serious Eats: The best focaccia", "https://www.seriouseats.com/focaccia", 200.0, "bread", "weekend"),
    )
}
