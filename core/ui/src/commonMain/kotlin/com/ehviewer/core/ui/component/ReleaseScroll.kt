package com.ehviewer.core.ui.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.launch

@Composable
fun Modifier.verticalDragOnRelease(onRelease: (Float) -> Unit): Modifier {
    val release by rememberUpdatedState(onRelease)
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val drag = VerticalDrag(viewConfiguration.touchSlop)
            do {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.singleOrNull() ?: return@awaitEachGesture
                if (change.id != down.id || change.isConsumed) return@awaitEachGesture
                if (!drag.claimed && change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis) {
                    return@awaitEachGesture
                }
                val shift = change.position - down.position
                val distance = drag.update(shift.x, shift.y, change.pressed)
                if (drag.claimed) change.consume()
                if (distance != null) release(distance)
            } while (change.pressed)
        }
    }
}

@Composable
fun Modifier.scrollOnRelease(state: ScrollableState, reverseLayout: Boolean = false, enabled: Boolean = true): Modifier {
    if (!enabled) return this
    val scope = rememberCoroutineScope()
    val dispatcher = remember { NestedScrollDispatcher() }
    val connection = remember { object : NestedScrollConnection {} }
    return nestedScroll(connection, dispatcher).verticalDragOnRelease { distance ->
        scope.launch {
            val source = NestedScrollSource.UserInput
            val delta = Offset(0f, distance)
            val available = delta - dispatcher.dispatchPreScroll(delta, source)
            val direction = if (reverseLayout) 1f else -1f
            val consumed = Offset(0f, state.scrollBy(available.y * direction) * direction)
            dispatcher.dispatchPostScroll(consumed, available - consumed, source)
            dispatcher.dispatchPreFling(Velocity.Zero)
            dispatcher.dispatchPostFling(Velocity.Zero, Velocity.Zero)
        }
    }
}

@Composable
fun Modifier.verticalScrollOnRelease(state: ScrollState): Modifier = scrollOnRelease(state).verticalScroll(state)
