// Copyright (c) 2026 Brewdoro contributors. SPDX-License-Identifier: MIT
package io.github.coreharbor.brewdoro.ui

import kotlin.math.PI
import kotlin.math.sin

internal object CoffeeSteam {
    // Each wisp completes a whole number of rises over four surface cycles.
    const val LOOP_MS = CoffeeSurface.PERIOD_MS * 4

    fun opacity(level: Float): Float =
        if (level.isFinite()) 0.35f * (level / 0.2f).coerceIn(0f, 1f) else 0f

    const val BASE_Y = 6f
    enum class Wisp(val center: Float, val height: Float, val cycles: Int, private val offset: Double) {
        LEFT(37f, 25f, 6, 0.0),
        MIDDLE(58f, 28f, 5, 2.1),
        RIGHT(79f, 24f, 7, 4.2);

        fun x(rise: Float, elapsedMs: Long): Float {
            val phase = (elapsedMs % LOOP_MS).toDouble() / LOOP_MS * cycles
            val wave = sin(2 * PI * (rise - phase) + offset)
            return center + (1f + 2.2f * rise) * wave.toFloat()
        }
    }
}
