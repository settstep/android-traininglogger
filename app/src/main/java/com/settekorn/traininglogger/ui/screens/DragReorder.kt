package com.settekorn.traininglogger.ui.screens

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

private const val SCROLL_PIXELS_PER_FRAME = 12f

// Reordering by drag in a LazyColumn in which every item can be moved.
// The items need unique keys.
class DragReorderState(
    private val listState: LazyListState,
    private val keys: () -> List<Any>,
    private val onMove: (from: Int, to: Int) -> Unit
) {

    var draggedKey by mutableStateOf<Any?>(null)
        private set

    // Top edge of the dragged item, independent of its slot in the list
    private var draggedTop by mutableFloatStateOf(0f)

    // Pixels per frame while dragging at the edge
    internal var autoScroll by mutableFloatStateOf(0f)
        private set

    private fun itemInfo(key: Any?): LazyListItemInfo? =
        listState.layoutInfo.visibleItemsInfo.find { it.key == key }

    // Distance between the position under the finger and the slot in the list
    fun offsetOf(key: Any): Float =
        if (key != draggedKey) 0f
        else itemInfo(key)?.let { draggedTop - it.offset } ?: 0f

    fun start(key: Any) {
        val info = itemInfo(key) ?: return
        draggedTop = info.offset.toFloat()
        draggedKey = key
    }

    fun drag(deltaY: Float) {
        val info = itemInfo(draggedKey) ?: return
        draggedTop += deltaY
        val layout = listState.layoutInfo
        autoScroll = when {
            draggedTop < layout.viewportStartOffset -> -SCROLL_PIXELS_PER_FRAME
            draggedTop + info.size > layout.viewportEndOffset -> SCROLL_PIXELS_PER_FRAME
            else -> 0f
        }
        moveIfNeeded()
    }

    fun stop() {
        draggedKey = null
        autoScroll = 0f
    }

    internal suspend fun scrollWhileAtEdge() {
        while (autoScroll != 0f) {
            withFrameNanos { }
            if (listState.scrollBy(autoScroll) == 0f) break
            moveIfNeeded()
        }
    }

    // Catches up on a move that had to wait for the layout
    internal suspend fun followLayout() {
        if (draggedKey != null) {
            snapshotFlow { listState.layoutInfo }.collect { moveIfNeeded() }
        }
    }

    private fun moveIfNeeded() {
        val dragged = itemInfo(draggedKey) ?: return
        // After a move, wait until the list has been laid out again
        if (keys().getOrNull(dragged.index) != draggedKey) return

        val center = draggedTop + dragged.size / 2f
        val others = listState.layoutInfo.visibleItemsInfo
        val target =
            others.lastOrNull { it.index > dragged.index && center > it.offset + it.size / 2f }
                ?: others.firstOrNull { it.index < dragged.index && center < it.offset + it.size / 2f }
                ?: return

        // Otherwise the list would scroll along with the former top item
        val firstVisible = listState.firstVisibleItemIndex
        if (dragged.index == firstVisible || target.index == firstVisible) {
            listState.requestScrollToItem(firstVisible, listState.firstVisibleItemScrollOffset)
        }
        onMove(dragged.index, target.index)
    }
}

// keys must return the current order right after onMove, before the next recomposition
@Composable
fun rememberDragReorderState(
    listState: LazyListState,
    keys: () -> List<Any>,
    onMove: (from: Int, to: Int) -> Unit
): DragReorderState {

    val currentKeys by rememberUpdatedState(keys)
    val currentOnMove by rememberUpdatedState(onMove)
    val state = remember(listState) {
        DragReorderState(
            listState,
            keys = { currentKeys() },
            onMove = { from, to -> currentOnMove(from, to) }
        )
    }

    LaunchedEffect(state.draggedKey) {
        state.followLayout()
    }
    LaunchedEffect(state.autoScroll) {
        state.scrollWhileAtEdge()
    }
    return state
}

fun Modifier.dragHandle(state: DragReorderState, key: Any): Modifier =
    pointerInput(state, key) {
        detectDragGestures(
            onDragStart = { state.start(key) },
            onDragEnd = { state.stop() },
            onDragCancel = { state.stop() },
            onDrag = { change, amount ->
                change.consume()
                state.drag(amount.y)
            }
        )
    }
