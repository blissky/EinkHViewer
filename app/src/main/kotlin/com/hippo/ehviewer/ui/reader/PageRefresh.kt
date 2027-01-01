package com.hippo.ehviewer.ui.reader

internal enum class RefreshCapability { SYSTEM, FULL_ONLY, ALL }

internal enum class RefreshRequest { PAGE, FULL, FAST, UI }

internal class PageRefresh(
    private val capability: RefreshCapability,
    private val interval: Int,
    private val submit: (RefreshRequest) -> Boolean,
) {
    private var lastViewport: Long? = null
    private var turns = 0
    private var available = capability != RefreshCapability.SYSTEM

    fun onDisplayed(viewport: Long) {
        if (!available || viewport == lastViewport) return
        if (lastViewport != null && interval > 0) turns++
        lastViewport = viewport
        request(if (interval > 0 && turns >= interval) RefreshRequest.FULL else RefreshRequest.PAGE)
    }

    fun request(request: RefreshRequest) {
        if (!available || capability == RefreshCapability.FULL_ONLY && request != RefreshRequest.FULL) return
        available = submit(request)
        if (available && request == RefreshRequest.FULL) turns = 0
    }
}

internal data class RefreshArea(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width get() = right - left
    val height get() = bottom - top

    fun clipTo(window: RefreshArea): RefreshArea? {
        val clipped = RefreshArea(
            maxOf(left, window.left),
            maxOf(top, window.top),
            minOf(right, window.right),
            minOf(bottom, window.bottom),
        )
        return clipped.takeIf { it.width > 0 && it.height > 0 }
    }

    fun merge(other: RefreshArea): RefreshArea? {
        val overlapX = minOf(right, other.right) - maxOf(left, other.left)
        val overlapY = minOf(bottom, other.bottom) - maxOf(top, other.top)
        if (overlapX < 0 || overlapY < 0 || (overlapX == 0 && overlapY == 0)) return null
        return RefreshArea(
            minOf(left, other.left),
            minOf(top, other.top),
            maxOf(right, other.right),
            maxOf(bottom, other.bottom),
        )
    }
}
