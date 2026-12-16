/*
 * Chronal: Metronome app for Android
 * Copyright (C) 2026  cognitivity
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package dev.cognitivity.chronal.ui.metronome.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle
import dev.cognitivity.chronal.ui.MorphedShape

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayButton(
    playing: Boolean,
    onTogglePlay: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val shapeA = remember { MaterialShapes.Cookie9Sided }
    val shapeB = remember { RoundedPolygon.rectangle(width = 1f, height = 1f, rounding = CornerRounding(radius = 0.3333f)).normalized() }
    val morph = remember { Morph(shapeA, shapeB) }

    val morphProgress by animateFloatAsState(
        targetValue = if(playing) 0f else 1f,
        animationSpec = MotionScheme.expressive().defaultSpatialSpec(),
        label = "morphProgress"
    )

    val animatedRotation = remember { Animatable(0f) }
    LaunchedEffect(playing) {
        if(playing) {
            animatedRotation.animateTo(
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    tween(6000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            animatedRotation.snapTo(0f)
        }
    }

    val animatedColor by animateColorAsState(
        targetValue = if (!playing) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primary,
        animationSpec = MotionScheme.expressive().defaultSpatialSpec(),
        label = "animatedColor"
    )

    Box(
        modifier = modifier.fillMaxWidth()
            .clip(
                MorphedShape(
                    morph,
                    morphProgress,
                    animatedRotation.value
                )
            )
            .background(animatedColor)
            .clickable {
                onTogglePlay(!playing)
            },
        contentAlignment = Alignment.Center,
    ) {
        PlayPauseIcon(
            paused = !playing,
            modifier = Modifier.size(48.dp)
                .align(Alignment.Center)
        )
    }
}