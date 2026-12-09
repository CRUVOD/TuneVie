package com.example.tunevie

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tunevie.data.remote.ArtistSummary
import com.example.tunevie.ui.screens.ArtistsScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArtistsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun toggleDisplaysAndSelectsTheCorrectArtistKind() {
        val artist = ArtistSummary("Track artist", 1, 1, 100)
        val albumArtist = ArtistSummary("Album artist", 2, 1, 200)
        var selectedArtist: ArtistSummary? = null
        var selectedAlbumArtist: ArtistSummary? = null

        composeRule.setContent {
            ArtistsScreen(
                artists = listOf(artist),
                albumArtists = listOf(albumArtist),
                onArtistSelected = { selectedArtist = it },
                onAlbumArtistSelected = { selectedAlbumArtist = it }
            )
        }

        composeRule.onNodeWithText("Track artist").performClick()
        composeRule.runOnIdle { assertEquals(artist, selectedArtist) }
        composeRule.onNodeWithText("Album artist").assertDoesNotExist()
        composeRule.onNodeWithText("Show album artists").performClick()
        composeRule.onNodeWithText("Track artist").assertDoesNotExist()
        composeRule.onNodeWithText("Album artist").performClick()
        composeRule.runOnIdle { assertEquals(albumArtist, selectedAlbumArtist) }
        composeRule.onNodeWithText("Show artists").performClick()
        composeRule.onNodeWithText("Track artist").assertIsDisplayed()
    }
}
