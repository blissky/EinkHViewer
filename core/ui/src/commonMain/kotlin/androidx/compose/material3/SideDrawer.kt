@file:Suppress("ktlint:standard:property-naming")

package androidx.compose.material3

import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.anchoredHorizontalDraggable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.PredictiveBackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Suppress("NotCloseable")
@Stable
class DrawerState2(initialValue: DrawerValue) {

    val anchoredDraggableState = AnchoredDraggableState(initialValue)

    /**
     * Whether the drawer is open.
     */
    val isOpen: Boolean
        get() = currentValue == DrawerValue.Open

    /**
     * Whether the drawer is closed.
     */
    val isClosed: Boolean
        get() = currentValue == DrawerValue.Closed

    /**
     * The current value of the state.
     *
     * If no swipe or animation is in progress, this corresponds to the start the drawer
     * currently in. If a swipe or an animation is in progress, this corresponds the state drawer
     * was in before the swipe or animation started.
     */
    val currentValue: DrawerValue
        get() {
            return anchoredDraggableState.settledValue
        }

    /**
     * Whether the state is currently animating.
     */
    val isAnimationRunning: Boolean
        get() {
            return anchoredDraggableState.isAnimationRunning
        }

    suspend fun open() = snapTo(DrawerValue.Open)

    suspend fun close() = snapTo(DrawerValue.Closed)

    /**
     * Set the state without any animation and suspend until it's set
     *
     * @param targetValue The new target value
     */
    suspend fun snapTo(targetValue: DrawerValue) {
        anchoredDraggableState.snapTo(targetValue)
    }

    /**
     * The target value of the drawer state.
     *
     * If a swipe is in progress, this is the value that the Drawer would animate to if the
     * swipe finishes. If an animation is running, this is the target value of that animation.
     * Finally, if no swipe or animation is in progress, this is the same as the [currentValue].
     */
    val targetValue: DrawerValue
        get() = anchoredDraggableState.targetValue

    /**
     * The current position (in pixels) of the drawer sheet, or Float.NaN before the offset is
     * initialized.
     *
     * @see [AnchoredDraggableState.offset] for more information.
     */
    @Deprecated(
        message = "Please access the offset through currentOffset, which returns the value " +
            "directly instead of wrapping it in a state object.",
        replaceWith = ReplaceWith("currentOffset"),
    )
    val offset: State<Float> = object : State<Float> {
        override val value: Float get() = anchoredDraggableState.offset
    }

    /**
     * The current position (in pixels) of the drawer sheet, or Float.NaN before the offset is
     * initialized.
     *
     * @see [AnchoredDraggableState.offset] for more information.
     */
    val currentOffset: Float get() = anchoredDraggableState.offset

    internal var density: Density? by mutableStateOf(null)

    private fun requireDensity() = requireNotNull(density) {
        "The density on BottomDrawerState ($this) was not set. Did you use BottomDrawer" +
            " with the BottomDrawer composable?"
    }

    companion object {
        /**
         * The default [Saver] implementation for [DrawerState2].
         */
        fun Saver() = Saver<DrawerState2, DrawerValue>(
            save = { it.currentValue },
            restore = { DrawerState2(it) },
        )
    }
}

/**
 * Create and [remember] a [DrawerState2].
 *
 * @param initialValue The initial value of the state.
 */
@Composable
fun rememberDrawerState2(
    initialValue: DrawerValue,
): DrawerState2 = rememberSaveable(saver = DrawerState2.Saver()) {
    DrawerState2(initialValue)
}

@Composable
fun ModalSideDrawer(
    drawerContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    drawerState: DrawerState2 = rememberDrawerState2(DrawerValue.Closed),
    gesturesEnabled: Boolean = true,
    scrimColor: Color = DrawerDefaults.scrimColor,
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var maxValue by remember { mutableFloatStateOf(with(density) { DrawerDefaults.MaximumDrawerWidth.toPx() }) }
    val minValue = 0f

    SideEffect {
        drawerState.density = density
        drawerState.anchoredDraggableState.updateAnchors(
            DraggableAnchors {
                DrawerValue.Closed at maxValue
                DrawerValue.Open at minValue
            },
        )
    }

    Box(
        modifier.fillMaxSize().anchoredHorizontalDraggable(
            state = drawerState.anchoredDraggableState,
            enableDragFromStartToEnd = drawerState.isOpen,
            enableDragFromEndToStart = drawerState.isClosed,
            enabled = gesturesEnabled,
            flingBehavior = AnchoredDraggableDefaults.flingBehavior(
                state = drawerState.anchoredDraggableState,
                animationSpec = snap(),
            ),
        ),
    ) {
        Box(Modifier.graphicsLayer()) {
            content()
        }
        Scrim(
            open = drawerState.isOpen,
            onClose = {
                if (gesturesEnabled) {
                    scope.launch { drawerState.close() }
                }
            },
            color = scrimColor,
        )
        PredictiveBackHandler(drawerState.isOpen) { progress ->
            progress.collect {}
            drawerState.close()
        }
        Box(
            modifier = Modifier.offset {
                IntOffset(if (drawerState.isOpen) 0 else maxValue.roundToInt(), 0)
            }.align(Alignment.CenterEnd).onSizeChanged {
                val width = it.width
                if (width != 0) {
                    maxValue = width.toFloat()
                    drawerState.anchoredDraggableState.updateAnchors(
                        DraggableAnchors {
                            DrawerValue.Closed at maxValue
                            DrawerValue.Open at minValue
                        },
                    )
                }
            },
            contentAlignment = Alignment.CenterStart,
        ) {
            drawerContent()
        }
    }
}

@Composable
private fun Scrim(open: Boolean, onClose: () -> Unit, color: Color) {
    val dismissDrawer = if (open) {
        Modifier.pointerInput(onClose) { detectTapGestures { onClose() } }
    } else {
        Modifier
    }

    Canvas(Modifier.fillMaxSize().then(dismissDrawer)) {
        if (open) drawRect(color)
    }
}
