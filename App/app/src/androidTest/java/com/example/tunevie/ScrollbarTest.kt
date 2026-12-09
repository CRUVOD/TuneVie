package com.example.tunevie

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.tunevie.ui.components.simpleVerticalScrollbar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScrollbarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun draggingThumbReachesBothEnds() {
        lateinit var state: LazyListState
        composeRule.setContent {
            state = rememberLazyListState()
            LazyColumn(
                modifier = Modifier.size(300.dp, 400.dp)
                    .testTag("list")
                    .simpleVerticalScrollbar(state),
                state = state
            ) {
                items(100) { Text("Item $it", modifier = Modifier.size(250.dp, 50.dp)) }
            }
        }

        composeRule.onNodeWithTag("list").performTouchInput {
            down(topRight + Offset(-1f, 1f))
            moveTo(bottomRight + Offset(-1f, 0f))
            up()
        }
        composeRule.runOnIdle {
            assertFalse(state.canScrollForward)
            assertTrue(state.firstVisibleItemIndex > 0)
        }

        composeRule.onNodeWithTag("list").performTouchInput {
            down(bottomRight + Offset(-1f, -1f))
            moveTo(topRight + Offset(-1f, 0f))
            up()
        }
        composeRule.runOnIdle {
            assertEquals(0, state.firstVisibleItemIndex)
            assertEquals(0, state.firstVisibleItemScrollOffset)
        }
    }

    @Test
    fun shortListStillRespondsToClicksNearRightEdge() {
        var clicks = 0
        composeRule.setContent {
            val state = rememberLazyListState()
            LazyColumn(
                modifier = Modifier.size(300.dp, 400.dp).simpleVerticalScrollbar(state),
                state = state
            ) {
                items(listOf("Only item")) { label ->
                    Box(Modifier.size(300.dp, 50.dp).testTag("item").clickable { clicks++ }) {
                        Text(label)
                    }
                }
            }
        }

        composeRule.onNodeWithTag("item").performTouchInput {
            click(topRight + Offset(-1f, 1f))
        }
        composeRule.runOnIdle { assertEquals(1, clicks) }
    }
}
