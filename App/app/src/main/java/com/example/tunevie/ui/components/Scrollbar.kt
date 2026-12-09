package com.example.tunevie.ui.components


import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private data class ScrollbarMetrics(
    val offset: Float,
    val height: Float,
    val itemExtent: Float,
    val scrollRange: Float
)

private fun scrollbarMetrics(
    state: LazyListState,
    height: Float,
    minimumThumbHeight: Float
): ScrollbarMetrics? {
    val layout = state.layoutInfo
    val items = layout.visibleItemsInfo
    if (height <= 0f || items.isEmpty() || layout.totalItemsCount == 0 ||
        (!state.canScrollBackward && !state.canScrollForward)
    ) return null

    val itemExtent = items.map { it.size.toFloat() }.average().toFloat() + layout.mainAxisItemSpacing
    if (itemExtent <= 0f) return null
    val contentExtent = itemExtent * layout.totalItemsCount +
        layout.beforeContentPadding + layout.afterContentPadding
    val scrollRange = (contentExtent - height).coerceAtLeast(1f)
    val thumbHeight = (height * height / contentExtent)
        .coerceIn(minimumThumbHeight.coerceAtMost(height), height)
    val travel = height - thumbHeight
    val progress = when {
        !state.canScrollBackward -> 0f
        !state.canScrollForward -> 1f
        else -> (state.firstVisibleItemIndex * itemExtent + state.firstVisibleItemScrollOffset) /
            scrollRange
    }.coerceIn(0f, 1f)

    return ScrollbarMetrics(progress * travel, thumbHeight, itemExtent, scrollRange)
}

@Composable
fun Modifier.simpleVerticalScrollbar(
    state: LazyListState,
    width: Dp = 4.dp,
    color: Color = Color.Gray.copy(alpha = 0.7f)
): Modifier {
    var dragging by remember(state) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var scrollJob by remember(state) { mutableStateOf<Job?>(null) }
    val alpha by animateFloatAsState(
        targetValue = if (state.isScrollInProgress || dragging) 1f else 0.5f,
        animationSpec = tween(durationMillis = if (state.isScrollInProgress || dragging) 150 else 500),
        label = "scrollbarAlpha"
    )

    return pointerInput(state, width) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val metrics = scrollbarMetrics(state, size.height.toFloat(), 32.dp.toPx())
            val touchWidth = maxOf(width.toPx(), 32.dp.toPx())
            if (metrics != null && down.position.x >= size.width - touchWidth &&
                down.position.y >= metrics.offset &&
                down.position.y <= metrics.offset + metrics.height
            ) {
                val travel = size.height - metrics.height
                if (travel > 0f) {
                    down.consume()
                    scrollJob?.cancel()
                    dragging = true
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            val progress = ((metrics.offset + change.position.y - down.position.y) /
                                travel).coerceIn(0f, 1f)
                            change.consume()
                            scrollJob?.cancel()
                            scrollJob = scope.launch {
                                val count = state.layoutInfo.totalItemsCount
                                if (count > 0) {
                                    when (progress) {
                                        0f -> state.scrollToItem(0)
                                        1f -> state.scrollToItem(count - 1)
                                        else -> {
                                            val position = progress * metrics.scrollRange
                                            val index = (position / metrics.itemExtent).toInt()
                                                .coerceIn(0, count - 1)
                                            val offset = (position - index * metrics.itemExtent)
                                                .toInt().coerceAtLeast(0)
                                            state.scrollToItem(index, offset)
                                        }
                                    }
                                }
                            }
                        }
                    } finally {
                        dragging = false
                    }
                }
            }
        }
    }.drawWithContent {
        drawContent()
        val metrics = scrollbarMetrics(state, size.height, 32.dp.toPx())
        if (metrics != null) {
            val scrollbarWidth = width.toPx()
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width - scrollbarWidth, metrics.offset),
                size = Size(scrollbarWidth, metrics.height),
                cornerRadius = CornerRadius(scrollbarWidth / 2),
                alpha = alpha
            )
        }
    }
}
