package com.hippo.ehviewer.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Test

class PageTurnTest {
    @Test
    fun horizontalSwipeRespectsReadingDirection() {
        assertEquals(1, swipePageDelta(-80f, 5f, false, false, 40f))
        assertEquals(-1, swipePageDelta(-80f, 5f, false, true, 40f))
        assertEquals(1, swipePageDelta(80f, 5f, false, true, 40f))
    }

    @Test
    fun verticalSwipeIgnoresLayoutDirection() {
        assertEquals(1, swipePageDelta(2f, -40f, true, true, 40f))
        assertEquals(-1, swipePageDelta(2f, 50f, true, false, 40f))
    }

    @Test
    fun ignoresShortAndCrossAxisGestures() {
        assertEquals(0, swipePageDelta(-39f, 0f, false, false, 40f))
        assertEquals(0, swipePageDelta(-80f, 90f, false, false, 40f))
        assertEquals(0, swipePageDelta(80f, 80f, true, false, 40f))
    }
}
