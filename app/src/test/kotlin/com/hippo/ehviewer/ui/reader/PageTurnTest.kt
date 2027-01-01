package com.hippo.ehviewer.ui.reader

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PageTurnTest {
    @Test
    fun pinchCommitsOnlyAfterLastFingerLifts() {
        val pinch = ReleasePinch(initialSpan = 100f, touchSlop = 8f)
        assertNull(pinch.update(2, 140f))
        assertNull(pinch.update(2, 200f))
        assertNull(pinch.update(1))
        assertEquals(2f, pinch.update(0))
    }

    @Test
    fun pinchUsesFinalSpanAndIgnoresJitter() {
        val pinch = ReleasePinch(100f, 8f)
        assertNull(pinch.update(2, 180f))
        assertNull(pinch.update(2, 50f))
        assertEquals(0.5f, pinch.update(0))
        val jitter = ReleasePinch(100f, 8f)
        assertNull(jitter.update(2, 104f))
        assertNull(jitter.update(0))
    }

    @Test
    fun extraFingerCancelsPinch() {
        val pinch = ReleasePinch(100f, 8f)
        assertNull(pinch.update(2, 200f))
        assertNull(pinch.update(3))
        assertNull(pinch.update(0))
    }

    @Test
    fun keepsCurrentPageUntilTargetIsReady() = runBlocking {
        val ready = CompletableDeferred<Unit>()
        val displayed = mutableListOf(0)
        val turns = PageTurns(this, 4, { ready.await() }, { displayed.add(it) })
        turns.move(0, 1)
        yield()
        assertEquals(listOf(0), displayed)
        ready.complete(Unit)
        coroutineContext.job.children.toList().joinAll()
        assertEquals(listOf(0, 1), displayed)
    }

    @Test
    fun rapidTurnsOnlyShowLatestTargetAndRespectBounds() = runBlocking {
        val displayed = mutableListOf<Int>()
        val turns = PageTurns(this, 3, { yield() }, { displayed.add(it) })
        turns.move(0, -1)
        turns.move(0, 1)
        turns.move(0, 1)
        turns.move(0, 1)
        coroutineContext.job.children.toList().joinAll()
        assertEquals(listOf(2), displayed)
    }

    @Test
    fun turningBackCancelsPendingPage() = runBlocking {
        val displayed = mutableListOf<Int>()
        val turns = PageTurns(this, 3, { yield() }, { displayed.add(it) })
        turns.move(0, 1)
        turns.move(0, -1)
        coroutineContext.job.children.toList().joinAll()
        assertEquals(emptyList<Int>(), displayed)
    }

    @Test
    fun slowPageKeepsPreviousFrameUntilReady() = runBlocking {
        val displayed = mutableListOf(0)
        val ready = CompletableDeferred<Unit>()
        val turns = PageTurns(this, 4, { ready.await() }, { displayed.add(it) })
        turns.jump(0, 3)
        delay(400)
        assertEquals(listOf(0), displayed)
        ready.complete(Unit)
        coroutineContext.job.children.toList().joinAll()
        assertEquals(listOf(0, 3), displayed)
    }

    @Test
    fun exitCancelsPendingTurn() = runBlocking {
        val displayed = mutableListOf<Int>()
        val turns = PageTurns(this, 4, { CompletableDeferred<Unit>().await() }, { displayed.add(it) })
        turns.jump(0, 3)
        yield()
        turns.cancel()
        coroutineContext.job.children.toList().joinAll()
        assertEquals(emptyList<Int>(), displayed)
    }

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
