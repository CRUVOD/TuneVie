package com.example.tunevie

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tunevie.data.remote.AlbumSummary
import com.example.tunevie.ui.screens.AlbumsScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlbumsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sortControlsReorderAlbumsAndSelectionUsesTheDisplayedAlbum() {
        val alpha = AlbumSummary("Alpha", "Artist", 5, 1, 100, null)
        val beta = AlbumSummary("Beta", "Artist", 2, 1, 300, null)
        val gamma = AlbumSummary("Gamma", "Artist", 3, 1, 200, null)
        val albums = mutableStateOf(listOf(alpha, beta, gamma))
        var selected: AlbumSummary? = null

        composeRule.setContent {
            AlbumsScreen(albums.value, { selected = it }, Modifier.fillMaxSize())
        }

        fun assertOrder(first: String, second: String) {
            val firstTop = composeRule.onNodeWithText(first).getUnclippedBoundsInRoot().top
            val secondTop = composeRule.onNodeWithText(second).getUnclippedBoundsInRoot().top
            assertTrue("$first should appear before $second", firstTop < secondTop)
        }

        composeRule.onNodeWithText("Album").performClick()
        composeRule.onNodeWithText("Duration").performClick()
        assertOrder("Alpha", "Gamma")
        assertOrder("Gamma", "Beta")

        composeRule.onNodeWithContentDescription("Sort direction: Ascending").performClick()
        assertOrder("Beta", "Gamma")
        assertOrder("Gamma", "Alpha")

        composeRule.onNodeWithText("Duration").performClick()
        composeRule.onNodeWithText("Song count").performClick()
        assertOrder("Alpha", "Gamma")
        assertOrder("Gamma", "Beta")
        composeRule.onNodeWithContentDescription("Sort direction: Descending").performClick()
        assertOrder("Beta", "Gamma")
        assertOrder("Gamma", "Alpha")
        composeRule.onNodeWithText("Beta").performClick()
        composeRule.runOnIdle { assertEquals(beta, selected) }

        composeRule.runOnIdle { albums.value = listOf(alpha, gamma) }
        assertOrder("Gamma", "Alpha")
    }
}
