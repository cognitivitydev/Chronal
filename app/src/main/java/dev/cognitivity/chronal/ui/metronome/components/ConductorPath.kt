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

import android.graphics.Matrix
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.copy
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.cognitivity.chronal.R
import dev.cognitivity.chronal.rhythm.metronome.Measure
import dev.cognitivity.chronal.toPx
import dev.cognitivity.chronal.ui.metronome.pages.ConductorBeat
import dev.cognitivity.chronal.ui.metronome.pages.ConductorPattern

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConductorPath(
    pattern: ConductorPattern,
    beats: List<ConductorBeat>,
    measure: Measure,
    beat: Float,
    playing: Boolean,
    flipped: Boolean,
    color: Color,
    onColor: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        if(pattern.segments.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .background(MaterialTheme.colorScheme.error, MaterialShapes.SoftBurst.toShape()),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.outline_person_off_24),
                        contentDescription = stringResource(R.string.generic_error),
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onError
                    )
                }
                Text(
                    text = stringResource(R.string.metronome_conductor_not_supported, beats.size),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.bodyLargeEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            DrawPath(flipped, pattern.path.copy(), 0f, 0f, color = onColor, style = Stroke(width = 4.dp.toPx()))
            if(!playing && beat == 0f) {
                return@Box
            }

            val measureDuration = measure.timeSig.first / measure.timeSig.second.toFloat()
            val reorderedSegments = pattern.segments.dropLast(1)
            val lastBeatDuration = beats.lastOrNull()?.duration?.toFloat() ?: (1f / measure.timeSig.second)
            var remaining = if(pattern.segments.size > 2) 50f else 10f

            // downbeats
            val downTime = (measureDuration - (lastBeatDuration / 3f))..measureDuration
            if(beat in downTime) {
                val progress = (beat - downTime.start) / (downTime.endInclusive - downTime.start)
                DrawTrail(
                    pattern = pattern,
                    flipped = flipped,
                    color = color,
                    end = pattern.segments[0] * progress,
                    length = remaining
                )

                if(pattern.segments[0] * progress - remaining <= 0f) {
                    remaining -= pattern.segments[0] * progress
                } else {
                    remaining = 0f
                }
            }

            // other beats
            for(reversedIndex in reorderedSegments.indices) {
                val i = reorderedSegments.size - 1 - reversedIndex
                if(i >= beats.size) continue

                val start = reorderedSegments[i]
                val end = if(i == reorderedSegments.lastIndex) pattern.segments.last() else reorderedSegments[i + 1]

                val targetBeat = beats[i].startTime.toFloat()
                val nextBeat = (beats[i].endTime).toFloat()

                if(nextBeat > targetBeat && beat in targetBeat..nextBeat && remaining > 0f) {
                    val factor = (beat - targetBeat) / (nextBeat - targetBeat)
                    val lengthMultiplier = if (i == reorderedSegments.lastIndex) 1.5f else 1f
                    val selectedEnd = lengthMultiplier * (end - start) * factor + start
                    DrawTrail(
                        pattern = pattern,
                        flipped = flipped,
                        color = color,
                        end = selectedEnd,
                        length = remaining
                    )

                    if(selectedEnd - remaining <= start) {
                        remaining -= selectedEnd
                    } else {
                        remaining = 0f
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.DrawPath(flipped: Boolean, path: Path, start: Float, end: Float, color: Color, style: DrawStyle = Stroke(width = 6.dp.toPx())) {
    Canvas(
        modifier = Modifier.aspectRatio(1f)
            .fillMaxSize()
            .align(Alignment.Center)
            .graphicsLayer(
                scaleX = if (flipped) -1f else 1f,
                scaleY = 1f,
            )
    ) {
        val matrix = Matrix()
        val pathSize = path.getBounds().size
        val sx = size.width / pathSize.width
        val sy = size.height / pathSize.height
        val scale = if (sx < sy) sx else sy
        matrix.setScale(scale, scale)
        path.asAndroidPath().transform(matrix)
        val measurer = PathMeasure()
        measurer.setPath(path, false)
        val newPath = Path()
        measurer.getSegment(start * scale, if(end == 0f) measurer.length else end * scale, newPath, true)

        drawPath(
            path = newPath,
            color = color,
            style = style
        )
    }
}

@Composable
fun BoxScope.DrawTrail(
    pattern: ConductorPattern,
    flipped: Boolean,
    color: Color,
    end: Float,
    length: Float,
    start: Float = end - length
) {
    DrawPath(flipped, pattern.path.copy(), start.coerceAtLeast(0f), end, color = color)
}
