// Copyright (c) 2026 Brewdoro contributors. SPDX-License-Identifier: MIT
package io.github.coreharbor.brewdoro.ui

import org.junit.Assert.*
import org.junit.Test

class CoffeeSteamTest {
    @Test fun wispsWeakenOnlyInLastFifth() {
        assertEquals(0f, CoffeeSteam.opacity(0f), 0f)
        assertEquals(0.175f, CoffeeSteam.opacity(.1f), .001f)
        assertEquals(CoffeeSteam.opacity(1f), CoffeeSteam.opacity(.2f), 0f)
    }

    @Test fun threeDistinctRhythmsWithTallestWispInMiddle() {
        val wisps = CoffeeSteam.Wisp.entries
        assertEquals(3, wisps.size)
        assertEquals(3, wisps.map { it.cycles }.distinct().size)
        assertTrue(wisps[1].height > maxOf(wisps[0].height, wisps[2].height))
        assertTrue(wisps.zipWithNext().all { (a, b) -> b.center - a.center > 8f })
        assertEquals(.35f, CoffeeSteam.opacity(1f), .001f)
    }

    @Test fun wispsRiseWithoutCrossingAndLoopSmoothly() {
        for (wisp in CoffeeSteam.Wisp.entries) {
            val bounds = (wisp.center - 4f)..(wisp.center + 4f)
            for (step in 0..24) {
                val rise = step / 24f
                for (ms in 0L..CoffeeSteam.LOOP_MS step 100L) {
                    assertTrue(wisp.x(rise, ms) in bounds)
                }
                assertEquals(wisp.x(rise, 0), wisp.x(rise, CoffeeSteam.LOOP_MS - 1), .01f)
            }
            val quarter = CoffeeSteam.LOOP_MS / wisp.cycles / 4
            val center = wisp.center
            assertEquals(wisp.x(0f, 0) - center,
                (wisp.x(.25f, quarter) - center) / 1.55f, .002f)
        }
    }
}
