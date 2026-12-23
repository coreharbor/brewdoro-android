// Copyright (c) 2026 Brewdoro contributors. SPDX-License-Identifier: MIT
package io.github.coreharbor.brewdoro.ui

import io.github.coreharbor.brewdoro.domain.ClockReading
import io.github.coreharbor.brewdoro.domain.TimerEngine
import io.github.coreharbor.brewdoro.domain.TimerMode
import io.github.coreharbor.brewdoro.domain.TimerSnapshot
import io.github.coreharbor.brewdoro.domain.TimerStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimerPresentationTest {
    @Test fun displayRoundsUpWithoutChangingTimerState() {
        assertEquals(TimerDisplay(25, 0), timerDisplay(1_500_000L, 1_500_000L))
        assertEquals(TimerDisplay(1, 1), timerDisplay(60_001L, 1_500_000L))
        assertEquals(TimerDisplay(0, 1), timerDisplay(1L, 1_500_000L))
        assertEquals(TimerDisplay(0, 0), timerDisplay(0L, 1_500_000L))
        assertEquals(TimerDisplay(180, 0), timerDisplay(10_800_000L, 10_800_000L))
    }

    @Test fun displayClampsUnexpectedInputs() {
        assertEquals(TimerDisplay(0, 0), timerDisplay(-1L, 60_000L))
        assertEquals(TimerDisplay(1, 0), timerDisplay(Long.MAX_VALUE, 60_000L))
        assertEquals(TimerDisplay(0, 0), timerDisplay(10L, -1L))
    }

    @Test fun cyclePositionMatchesLinuxWithoutDoubleCountingFinishedFocus() {
        for (completed in 0..4) {
            assertEquals((completed + 1).coerceAtMost(4), sessionPosition(TimerSnapshot(completedFocus = completed)))
            for (mode in listOf(TimerMode.SHORT_BREAK, TimerMode.LONG_BREAK)) {
                assertEquals(completed.coerceAtLeast(1), sessionPosition(TimerSnapshot(mode = mode, completedFocus = completed)))
            }
        }
        assertEquals(1, sessionPosition(TimerSnapshot(status = TimerStatus.FINISHED, remainingMs = 0,
            nextMode = TimerMode.SHORT_BREAK, completedFocus = 1)))
        assertEquals(4, sessionPosition(TimerSnapshot(status = TimerStatus.FINISHED, remainingMs = 0,
            nextMode = TimerMode.LONG_BREAK, completedFocus = 4)))
    }

    private fun beans(state: TimerSnapshot) = (1..4).map { beanState(state, it) }

    @Test fun secondFocusKeepsItsOutlineThroughPauseAndTimerReset() {
        val engine = TimerEngine()
        val now = ClockReading(1_000_000L, 100_000L, "test")
        val idle = TimerSnapshot(completedFocus = 1)
        val active = engine.start(idle, now).snapshot
        val paused = engine.pause(active, now).snapshot
        val stopped = engine.resetFromMain(paused, now).snapshot
        val second = listOf(BeanState.COMPLETED, BeanState.CURRENT, BeanState.UPCOMING, BeanState.UPCOMING)
        for (state in listOf(idle, active, paused, stopped)) assertEquals(second, beans(state))
        val cleared = engine.resetFromMain(stopped, now).snapshot
        assertEquals(listOf(BeanState.CURRENT) + List(3) { BeanState.UPCOMING }, beans(cleared))
    }

    @Test fun onlyFocusHasAnOutlineAndBreaksKeepTheActualCompletedCount() {
        for (count in 0..4) {
            val state = TimerSnapshot(completedFocus = count)
            for (mode in TimerMode.entries) {
                val row = beans(state.copy(mode = mode))
                assertEquals(List(count) { BeanState.COMPLETED }, row.take(count))
                val current = if (mode == TimerMode.FOCUS && count < 4) 1 else 0
                assertEquals(current, row.count { it == BeanState.CURRENT })
                assertEquals(4 - count - current, row.count { it == BeanState.UPCOMING })
            }
        }
        val finished = TimerSnapshot(status = TimerStatus.FINISHED, remainingMs = 0,
            nextMode = TimerMode.SHORT_BREAK, completedFocus = 1)
        assertEquals(listOf(BeanState.COMPLETED) + List(3) { BeanState.UPCOMING }, beans(finished))
    }

    @Test fun durationDraftRangeIsBounded() {
        assertFalse(validMinutes(null))
        assertFalse(validMinutes(0))
        assertFalse(validMinutes(181))
        assertTrue(validMinutes(1))
        assertTrue(validMinutes(180))
    }
}
