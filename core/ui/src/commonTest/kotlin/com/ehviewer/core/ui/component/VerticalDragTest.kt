package com.ehviewer.core.ui.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VerticalDragTest {
    private val drag = VerticalDrag(8f)

    @Test
    fun commitsNetDistanceOnlyOnRelease() {
        assertNull(drag.update(1f, -70f, pressed = true))
        assertTrue(drag.claimed)
        assertNull(drag.update(0f, -120f, pressed = true))
        assertEquals(-45f, drag.update(0f, -45f, pressed = false))
    }

    @Test
    fun ignoresTapAndJitter() {
        assertNull(drag.update(2f, 4f, pressed = true))
        assertNull(drag.update(0f, 8f, pressed = false))
        assertFalse(drag.claimed)
    }

    @Test
    fun keepsHorizontalSwipeWithChild() {
        assertNull(drag.update(20f, 9f, pressed = true))
        assertNull(drag.update(10f, 55f, pressed = false))
        assertFalse(drag.claimed)
    }

    @Test
    fun returningToOriginDoesNotScrollOrClick() {
        assertNull(drag.update(0f, 90f, pressed = true))
        assertNull(drag.update(0f, 2f, pressed = false))
        assertTrue(drag.claimed)
    }

    @Test
    fun acceptsFastDownwardSwipe() {
        assertEquals(100f, drag.update(2f, 100f, pressed = false))
    }
}
