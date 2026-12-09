package com.echolabs.linkclick

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.echolabs.linkclick.ui.LibraryState
import com.echolabs.linkclick.ui.components.LocalFaviconsEnabled
import com.echolabs.linkclick.ui.libraryState
import com.echolabs.linkclick.ui.library.FolderScreen
import com.echolabs.linkclick.ui.library.HomeScreen
import com.echolabs.linkclick.ui.library.LibraryActions
import com.echolabs.linkclick.ui.flick.DetailScreen
import com.echolabs.linkclick.ui.flick.HoldRing
import com.echolabs.linkclick.ui.theme.SpacePalettes
import com.echolabs.linkclick.ui.theme.LinkClickTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
// The sign-in screen is Clerk's AuthView, which needs a live Clerk instance, so it is not captured here.
class ScreenshotTest {
    private val library = libraryState(SampleData.folders, SampleData.links)

    private fun shot(name: String, dark: Boolean = false, content: @Composable () -> Unit) =
        captureRoboImage("screenshots/$name.png") {
            CompositionLocalProvider(LocalFaviconsEnabled provides false) {
                LinkClickTheme(darkTheme = dark) {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                }
            }
        }

    @Test fun home() = shot("03_home") {
        HomeScreen(SampleData.user, library, connected = true, actions = LibraryActions())
    }

    @Test fun homeDark() = shot("04_home_dark", dark = true) {
        HomeScreen(SampleData.user, library, connected = true, actions = LibraryActions())
    }

    @Test fun search() = shot("05_search") {
        HomeScreen(SampleData.user, libraryState(SampleData.folders, SampleData.links, "kotlin"), connected = true, actions = LibraryActions())
    }

    @Test fun folder() = shot("06_folder") {
        FolderScreen(library.folder("f2")!!, LibraryActions())
    }

    @Test fun folderDark() = shot("07_folder_dark", dark = true) {
        FolderScreen(library.folder("f1")!!, LibraryActions())
    }

    @Test fun emptyFolder() = shot("08_folder_empty") {
        FolderScreen(library.folder("f5")!!, LibraryActions())
    }

    @Test fun emptyLibraryOffline() = shot("09_empty_offline") {
        HomeScreen(SampleData.user, libraryState(emptyList(), emptyList()), connected = false, actions = LibraryActions())
    }

    @Test fun detail() = shot("11_detail") {
        DetailScreen(SampleData.links[3], "Engineering", SpacePalettes[2], {}, {}, {}, {}, {}, {})
    }

    @Test fun hold() = shot("12_hold") {
        HoldRing(SampleData.links[0], "Design inspiration", SpacePalettes[0], {}, {}, {}, {}, {}, {})
    }

    @Test fun loading() = shot("10_loading") {
        HomeScreen(SampleData.user, LibraryState(), connected = true, actions = LibraryActions())
    }
}
