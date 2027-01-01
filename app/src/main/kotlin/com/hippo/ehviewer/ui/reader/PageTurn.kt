package com.hippo.ehviewer.ui.reader

import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class ReleasePinch(private val initialSpan: Float, private val touchSlop: Float) {
    private var lastSpan = initialSpan
    private var ended = false

    fun update(fingers: Int, span: Float = 0f): Float? {
        if (ended) return null
        when (fingers) {
            2 -> lastSpan = span
            1 -> return null
            else -> ended = true
        }
        if (fingers != 0 || initialSpan <= 0f || lastSpan <= 0f || abs(lastSpan - initialSpan) <= touchSlop) return null
        return lastSpan / initialSpan
    }
}

internal class PageTurns(
    private val scope: CoroutineScope,
    private val pageCount: Int,
    private val prepare: suspend (Int) -> Unit,
    private val display: suspend (Int) -> Unit,
) {
    private var pending: Job? = null
    private var target = 0

    fun move(current: Int, delta: Int) {
        val next = (if (pending?.isActive == true) target else current) + delta
        if (next in 0 until pageCount) jump(current, next)
    }

    fun jump(current: Int, next: Int) {
        pending?.cancel()
        if (next == current) return
        target = next
        pending = scope.launch {
            prepare(next)
            display(next)
        }
    }

    fun cancel() {
        pending?.cancel()
    }
}

internal fun swipePageDelta(dx: Float, dy: Float, vertical: Boolean, rtl: Boolean, threshold: Float): Int {
    val distance = if (vertical) dy else dx
    val crossAxis = if (vertical) dx else dy
    if (abs(distance) < threshold || abs(distance) <= abs(crossAxis)) return 0
    return if ((distance < 0) xor (rtl && !vertical)) 1 else -1
}
