package com.ehviewer.core.ui.component

import kotlin.math.abs

internal class VerticalDrag(private val touchSlop: Float) {
    private var horizontal = false
    var claimed = false
        private set

    fun update(dx: Float, dy: Float, pressed: Boolean): Float? {
        if (!claimed && !horizontal) {
            if (maxOf(abs(dx), abs(dy)) <= touchSlop) return null
            horizontal = abs(dx) >= abs(dy)
            claimed = !horizontal
        }
        return dy.takeIf { claimed && !pressed && abs(it) > touchSlop }
    }
}
