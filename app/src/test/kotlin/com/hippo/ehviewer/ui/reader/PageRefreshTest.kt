package com.hippo.ehviewer.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PageRefreshTest {
    private val requests = mutableListOf<RefreshRequest>()

    @Test
    fun noDriverNeverSubmits() {
        val refresh = PageRefresh(RefreshCapability.SYSTEM, 1, requests::add)
        refresh.onDisplayed(0)
        refresh.request(RefreshRequest.FULL)
        assertTrue(requests.isEmpty())
    }

    @Test
    fun fullOnlySkipsFastUiAndOrdinaryPages() {
        val refresh = PageRefresh(RefreshCapability.FULL_ONLY, 6, requests::add)
        for (viewport in 0L..12L) {
            refresh.onDisplayed(viewport)
            refresh.request(RefreshRequest.UI)
            refresh.request(RefreshRequest.FAST)
            refresh.onDisplayed(viewport)
            assertEquals((viewport / 6).toInt(), requests.size)
        }
        assertTrue(requests.all { it == RefreshRequest.FULL })
    }

    @Test
    fun manualRefreshRestartsIntervalAndRevisitsCount() {
        val refresh = PageRefresh(RefreshCapability.ALL, 6, requests::add)
        for (viewport in 0L..4L) refresh.onDisplayed(viewport)
        refresh.request(RefreshRequest.FULL)
        for (viewport in listOf(3L, 4L, 5L, 6L, 7L, 8L)) refresh.onDisplayed(viewport)
        assertEquals(listOf(5, 11), requests.indices.filter { requests[it] == RefreshRequest.FULL })
    }

    @Test
    fun zeroIntervalStillAllowsManualRefresh() {
        val refresh = PageRefresh(RefreshCapability.ALL, 0, requests::add)
        refresh.onDisplayed(2)
        refresh.onDisplayed(3)
        refresh.request(RefreshRequest.FULL)
        assertEquals(listOf(RefreshRequest.PAGE, RefreshRequest.PAGE, RefreshRequest.FULL), requests)
    }

    @Test
    fun failureStopsRequestsForSession() {
        val refresh = PageRefresh(RefreshCapability.FULL_ONLY, 1) {
            requests.add(it)
            false
        }
        for (viewport in 0L..10L) refresh.onDisplayed(viewport)
        assertEquals(listOf(RefreshRequest.FULL), requests)
    }

    @Test
    fun clipKeepsBoundsDistinctFromDimensions() {
        val window = RefreshArea(40, 60, 140, 210)
        val clipped = requireNotNull(RefreshArea(0, 50, 160, 240).clipTo(window))
        assertEquals(window, clipped)
        assertEquals(100, clipped.width)
        assertEquals(150, clipped.height)
        assertEquals(null, RefreshArea(0, 0, 40, 60).clipTo(window))
    }

    @Test
    fun mergeIncludesSharedEdgeButExcludesCornerAndGap() {
        val area = RefreshArea(40, 60, 140, 210)
        val merged = RefreshArea(40, 60, 200, 210)
        assertEquals(merged, area.merge(RefreshArea(140, 100, 200, 180)))
        assertEquals(merged, area.merge(RefreshArea(110, 100, 200, 180)))
        assertEquals(null, area.merge(RefreshArea(140, 210, 200, 250)))
        assertEquals(null, area.merge(RefreshArea(141, 100, 200, 180)))
    }
}
