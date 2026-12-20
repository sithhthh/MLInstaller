package com.sithhth.installer.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressTrackerTest {

    @Test
    fun percentIsNullWhenTotalUnknown() {
        assertNull(CopyProgress(5, 0, "f").percent)
    }

    @Test
    fun percentIsClampedTo100() {
        assertEquals(100, CopyProgress(200, 100, "f").percent)
    }

    @Test
    fun firstUpdateIsAlwaysEmitted() {
        val tracker = ProgressTracker(100, 120) { 0L }
        assertNotNull(tracker.add(10, "f"))
    }

    @Test
    fun updatesAreThrottledAndFinalOneIsNeverDropped() {
        var now = 0L
        val tracker = ProgressTracker(100, 100) { now }

        assertNotNull(tracker.add(10, "f"))   // first
        assertNull(tracker.add(10, "f"))      // same instant -> throttled
        now = 200
        assertNotNull(tracker.add(10, "f"))   // interval elapsed
        now = 201
        assertNotNull(tracker.add(70, "f"))   // reached total -> must be emitted
    }
}
