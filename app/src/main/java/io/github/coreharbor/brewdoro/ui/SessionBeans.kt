// Copyright (c) 2026 Brewdoro contributors. SPDX-License-Identifier: MIT
package io.github.coreharbor.brewdoro.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.coreharbor.brewdoro.R
import io.github.coreharbor.brewdoro.domain.TimerSnapshot

@Composable
internal fun SessionBeans(state: TimerSnapshot) {
    val position = sessionPosition(state)
    val description = if (beanState(state, position) == BeanState.CURRENT) {
        stringResource(R.string.session_position, position)
    } else {
        stringResource(R.string.cycle_completed, state.completedFocus)
    }
    Row(
        modifier = Modifier.testTag("session_label").semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for (index in 1..4) CoffeeBean(beanState(state, index))
    }
}

@Composable
private fun CoffeeBean(state: BeanState) {
    val outlined = state == BeanState.CURRENT
    val edge by animateColorAsState(
        if (state == BeanState.UPCOMING) LinuxPalette.Muted else LinuxPalette.Coffee,
        tween(300), label = "bean_edge",
    )
    val fill by animateColorAsState(
        when (state) {
            BeanState.COMPLETED -> LinuxPalette.Coffee
            BeanState.CURRENT -> LinuxPalette.Background
            BeanState.UPCOMING -> LinuxPalette.Muted
        }, tween(300), label = "bean_fill",
    )
    val groove by animateColorAsState(
        if (outlined) LinuxPalette.Coffee else LinuxPalette.Background,
        tween(300), label = "bean_groove",
    )
    val crease = remember {
        Path().apply {
            moveTo(8f, 3f)
            cubicTo(4.6f, 6.5f, 11.4f, 9.5f, 8f, 13f)
        }
    }
    Canvas(Modifier.size(16.dp)) {
        scale(size.width / 16f, pivot = Offset.Zero) {
            rotate(34f, pivot = Offset(8f, 8f)) {
                drawOval(edge, Offset(2.4f, .8f), Size(11.2f, 14.4f))
                drawOval(fill, Offset(3.55f, 1.95f), Size(8.9f, 12.1f))
                drawPath(crease, groove, style = Stroke(1.05f, cap = StrokeCap.Round))
            }
        }
    }
}
