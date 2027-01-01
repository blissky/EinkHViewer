package com.hippo.ehviewer.ui.reader

import kotlin.math.abs

internal fun swipePageDelta(dx: Float, dy: Float, vertical: Boolean, rtl: Boolean, threshold: Float): Int {
    val distance = if (vertical) dy else dx
    val crossAxis = if (vertical) dx else dy
    if (abs(distance) < threshold || abs(distance) <= abs(crossAxis)) return 0
    return if ((distance < 0) xor (rtl && !vertical)) 1 else -1
}
