// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.hammer1900.still.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

@Stable
class ReorderState {
    var draggingKey by mutableStateOf<Any?>(null)
        private set
    var dragOffsetY by mutableFloatStateOf(0f)
        private set
    var currentIndex by mutableIntStateOf(-1)
        private set

    internal var itemCount = 0
    internal var itemHeightPx = 0
    internal var pointerRootY = 0f
    internal var viewportTop = 0f
    internal var viewportBottom = 0f

    fun isDragging(itemKey: Any): Boolean = draggingKey == itemKey

    fun start(
        itemKey: Any,
        index: Int,
        count: Int,
        heightPx: Int,
    ) {
        draggingKey = itemKey
        currentIndex = index
        itemCount = count
        itemHeightPx = heightPx
        dragOffsetY = 0f
    }

    fun drag(deltaY: Float, onMove: (from: Int, to: Int) -> Unit) {
        if (draggingKey == null) return
        dragOffsetY += deltaY
        val height = itemHeightPx
        if (height <= 0) return
        val threshold = height / 2f
        while (dragOffsetY > threshold && currentIndex < itemCount - 1) {
            onMove(currentIndex, currentIndex + 1)
            currentIndex += 1
            dragOffsetY -= height
        }
        while (dragOffsetY < -threshold && currentIndex > 0) {
            onMove(currentIndex, currentIndex - 1)
            currentIndex -= 1
            dragOffsetY += height
        }
    }

    internal fun stepBy(direction: Int, onMove: (from: Int, to: Int) -> Unit) {
        val target = currentIndex + direction
        if (currentIndex !in 0 until itemCount || target !in 0 until itemCount) return
        onMove(currentIndex, target)
        currentIndex = target
        dragOffsetY = 0f
    }

    fun end() {
        draggingKey = null
        currentIndex = -1
        itemCount = 0
        dragOffsetY = 0f
    }

    internal fun updateViewport(top: Float, bottom: Float) {
        viewportTop = top
        viewportBottom = bottom
    }

    internal fun updatePointer(y: Float) {
        pointerRootY = y
    }
}

@Composable
fun rememberReorderState(): ReorderState = remember { ReorderState() }

fun Modifier.reorderViewport(state: ReorderState): Modifier =
    onGloballyPositioned { coordinates ->
        val bounds = coordinates.boundsInRoot()
        state.updateViewport(bounds.top, bounds.bottom)
    }

@Composable
fun ReorderGrip(
    state: ReorderState,
    itemKey: Any,
    label: String,
    index: Int,
    itemCount: Int,
    itemHeightPx: Int,
    onMove: (from: Int, to: Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollBy: (suspend (Float) -> Float)? = null,
) {
    val latestIndex = rememberUpdatedState(index)
    val latestCount = rememberUpdatedState(itemCount)
    val latestHeight = rememberUpdatedState(itemHeightPx)
    val latestOnMove = rememberUpdatedState(onMove)
    val latestScrollBy = rememberUpdatedState(scrollBy)
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val edgePx = with(density) { 64.dp.toPx() }
    val scrollStepPx = with(density) { 8.dp.toPx() }
    var autoScrollJob by remember { mutableStateOf<Job?>(null) }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val upLabel = stringResource(R.string.move_up)
    val downLabel = stringResource(R.string.move_down)
    val reorderDescription = stringResource(R.string.reorder_item, label)

    fun stopDrag(cancelled: Boolean) {
        autoScrollJob?.cancel()
        autoScrollJob = null
        if (cancelled || state.draggingKey == itemKey) state.end()
    }

    DisposableEffect(itemKey) {
        onDispose {
            autoScrollJob?.cancel()
            if (state.draggingKey == itemKey) state.end()
        }
    }

    Box(
        modifier = modifier
            .size(StillTokens.MinimumTouchTarget)
            .onGloballyPositioned { coordinates = it }
            .semantics {
                contentDescription = reorderDescription
                customActions = buildList {
                    if (latestIndex.value > 0) {
                        add(
                            CustomAccessibilityAction(upLabel) {
                                latestOnMove.value(latestIndex.value, latestIndex.value - 1)
                                true
                            },
                        )
                    }
                    if (latestIndex.value < latestCount.value - 1) {
                        add(
                            CustomAccessibilityAction(downLabel) {
                                latestOnMove.value(latestIndex.value, latestIndex.value + 1)
                                true
                            },
                        )
                    }
                }
            }
            .pointerInput(itemKey) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        coordinates?.let { coords ->
                            state.updatePointer(coords.localToRoot(startOffset).y)
                        }
                        state.start(
                            itemKey = itemKey,
                            index = latestIndex.value,
                            count = latestCount.value,
                            heightPx = latestHeight.value,
                        )
                        autoScrollJob?.cancel()
                        autoScrollJob = scope.launch {
                            var accumulated = 0f
                            while (isActive && state.draggingKey == itemKey) {
                                val dir = when {
                                    state.pointerRootY < state.viewportTop + edgePx -> -1
                                    state.pointerRootY > state.viewportBottom - edgePx -> 1
                                    else -> 0
                                }
                                val scroll = latestScrollBy.value
                                if (dir != 0 && scroll != null) {
                                    val consumed = scroll(dir * scrollStepPx)
                                    if (consumed != 0f) {
                                        accumulated += abs(consumed)
                                        val height = state.itemHeightPx.coerceAtLeast(1)
                                        if (accumulated >= height) {
                                            accumulated = 0f
                                            state.stepBy(dir, latestOnMove.value)
                                        }
                                    }
                                } else {
                                    accumulated = 0f
                                }
                                delay(16L)
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        coordinates?.let { coords ->
                            state.updatePointer(coords.localToRoot(change.position).y)
                        }
                        state.drag(dragAmount.y, latestOnMove.value)
                    },
                    onDragEnd = { stopDrag(cancelled = false) },
                    onDragCancel = { stopDrag(cancelled = true) },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val stroke = 1.6.dp.toPx()
            val left = size.width * 0.12f
            val right = size.width * 0.88f
            listOf(0.25f, 0.5f, 0.75f).forEach { fraction ->
                val y = size.height * fraction
                drawLine(
                    color = Muted,
                    start = Offset(left, y),
                    end = Offset(right, y),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
