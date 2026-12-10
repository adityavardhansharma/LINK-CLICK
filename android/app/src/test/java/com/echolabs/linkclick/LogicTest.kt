package com.echolabs.linkclick

import com.echolabs.linkclick.data.SessionState
import com.echolabs.linkclick.data.UploadManager
import com.echolabs.linkclick.data.displayName
import com.echolabs.linkclick.data.sessionState
import com.echolabs.linkclick.data.userMessage
import com.echolabs.linkclick.ui.libraryState
import com.echolabs.linkclick.ui.util.FileCategory
import com.echolabs.linkclick.ui.util.extractUrl
import com.echolabs.linkclick.ui.util.fileCategory
import com.echolabs.linkclick.ui.util.formatBytes
import com.echolabs.linkclick.ui.util.normalizeUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LogicTest {
    @Test fun normalizesUrls() {
        assertEquals("https://github.com", normalizeUrl(" github.com "))
        assertEquals("http://example.com/a?b=1", normalizeUrl("http://example.com/a?b=1"))
        assertNull(normalizeUrl("not a url"))
        assertNull(normalizeUrl("https://nodot"))
    }

    @Test fun classifiesUploadedFiles() {
        assertEquals(FileCategory.Pdf, fileCategory("Report.PDF", null))
        assertEquals(FileCategory.Document, fileCategory("cv.docx", "application/octet-stream"))
        assertEquals(FileCategory.Image, fileCategory("photo", "image/jpeg"))
        assertEquals(FileCategory.Other, fileCategory("data.bin", "application/octet-stream"))
        assertEquals("1.5 KB", formatBytes(1536.0))
        assertEquals("12 MB", formatBytes(12.0 * 1024 * 1024))
    }

    @Test fun titlesUploadsFromFileNames() {
        assertEquals("Brand guidelines 2025", UploadManager.titleFor("Brand guidelines 2025.pdf"))
        assertEquals("archive.tar", UploadManager.titleFor("archive.tar.gz"))
        assertEquals(".env", UploadManager.titleFor(".env"))
    }

    @Test fun extractsSharedUrl() {
        assertEquals("https://x.com/post/1", extractUrl("Look at this https://x.com/post/1."))
    }

    @Test fun cleansConvexErrors() {
        val raw = "[CONVEX M(folders:createFolder)] [Request ID: abc] Server Error\nUncaught Error: Folder with this name already exists\n    at handler (../convex/folders.ts:18:10)"
        assertEquals("Folder with this name already exists", RuntimeException(raw).userMessage())
    }

    @Test fun searchMatchesLikeTheServer() {
        val state = libraryState(SampleData.folders, SampleData.links, "KOTLIN")
        assertEquals(setOf("l4", "l6"), state.results.map { it.link.id }.toSet())
        assertEquals(9, state.linkCount)
        assertEquals("Design inspiration", state.folders.first().name)
    }

    @Test fun sessionFollowsClerk() {
        val user = SampleData.user
        assertEquals(SessionState.Loading, sessionState(initialized = false, authFlowComplete = true, user = user))
        assertEquals(SessionState.SignedOut, sessionState(initialized = true, authFlowComplete = false, user = null))
        // Signed in to Clerk but still finishing session tasks: stay on Clerk's screens.
        assertEquals(SessionState.SignedOut, sessionState(initialized = true, authFlowComplete = false, user = user))
        assertEquals(SessionState.SignedIn(user), sessionState(initialized = true, authFlowComplete = true, user = user))
    }

    @Test fun greetsByBestAvailableName() {
        assertEquals("Ada Lovelace", displayName("Ada", "Lovelace", "ada", "ada@x.dev"))
        assertEquals("ada", displayName(null, " ", "ada", "ada@x.dev"))
        assertEquals("ada.l", displayName(null, null, null, "ada.l@x.dev"))
        assertEquals("there", displayName(null, null, null, null))
    }
}
