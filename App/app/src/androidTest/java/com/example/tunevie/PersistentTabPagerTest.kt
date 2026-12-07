package com.example.tunevie

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistentTabPagerTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun keepsPagesAndRememberedStateAcrossTabAndOverlayChanges() {
        val overlayVisible = mutableStateOf(false)
        val created = IntArray(3)
        val disposed = IntArray(3)
        lateinit var pagerState: PagerState
        lateinit var scope: CoroutineScope

        composeRule.setContent {
            pagerState = rememberPagerState(pageCount = { 3 })
            scope = rememberCoroutineScope()
            PersistentTabPager(
                state = pagerState,
                overlayVisible = overlayVisible.value,
                modifier = Modifier.fillMaxSize(),
                pageContent = { page ->
                    DisposableEffect(page) {
                        created[page]++
                        onDispose { disposed[page]++ }
                    }
                    var count by remember { mutableIntStateOf(0) }
                    Button(onClick = { count++ }) { Text("Page $page: $count") }
                },
                overlayContent = { Text("Overlay") }
            )
        }

        composeRule.onNodeWithText("Page 0: 0").performClick()
        composeRule.runOnIdle { scope.launch { pagerState.scrollToPage(2) } }
        composeRule.onNodeWithText("Page 2: 0").assertIsDisplayed()
        composeRule.runOnIdle { overlayVisible.value = true }
        composeRule.onNodeWithText("Overlay").assertIsDisplayed()
        composeRule.runOnIdle { overlayVisible.value = false }
        composeRule.runOnIdle { scope.launch { pagerState.scrollToPage(0) } }
        composeRule.onNodeWithText("Page 0: 1").assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(listOf(1, 1, 1), created.toList())
            assertEquals(listOf(0, 0, 0), disposed.toList())
        }
    }
}
