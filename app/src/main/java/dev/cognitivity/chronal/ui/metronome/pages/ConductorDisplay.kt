/*
 * Chronal: Metronome app for Android
 * Copyright (C) 2025-2026  cognitivity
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

package dev.cognitivity.chronal.ui.metronome.pages

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.cognitivity.chronal.R
import dev.cognitivity.chronal.metronome.Metronome
import dev.cognitivity.chronal.metronome.tracks.ClickTrack
import dev.cognitivity.chronal.metronome.tracks.MetronomeTrack
import dev.cognitivity.chronal.rhythm.metronome.Measure
import dev.cognitivity.chronal.rhythm.metronome.elements.RhythmAtom
import dev.cognitivity.chronal.rhythm.metronome.elements.RhythmNote
import dev.cognitivity.chronal.rhythm.metronome.elements.RhythmRest
import dev.cognitivity.chronal.rhythm.metronome.elements.RhythmTuplet
import dev.cognitivity.chronal.round
import dev.cognitivity.chronal.settings.Settings
import dev.cognitivity.chronal.ui.metronome.MetronomeViewModel
import dev.cognitivity.chronal.ui.metronome.components.ConductorPath
import dev.cognitivity.chronal.ui.metronome.components.TempoChanger
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ConductorDisplay(
    viewModel: MetronomeViewModel,
    metronome: Metronome,
    tracks: List<MetronomeTrack>,
    modifier: Modifier = Modifier
) {
    val displayTrack = (tracks.firstOrNull { it.enabled && it is ClickTrack } as? ClickTrack) ?: return
    val (color, onColor) = displayTrack.color.getPalette()
    val playing by viewModel.playing.collectAsState()
    val flipped by viewModel.flipConductor.collectAsState()
    val customGrouping by viewModel.groupedConductor.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val rhythm = remember(displayTrack) { displayTrack.getRhythm() }
    var currentMeasure by remember(displayTrack) { mutableStateOf(rhythm.measures[0]) }
    var nextMeasure by remember(displayTrack) {
        mutableStateOf(rhythm.measures.getOrNull(1))
    }

    val beats = remember(currentMeasure, customGrouping) { getBeats(customGrouping, currentMeasure) }
    val pattern = remember(beats.size) { getConductorPath(beats.size) }

    val nextMeasureBeats = remember(nextMeasure, customGrouping) {
        nextMeasure?.let { getBeats(customGrouping, it) }.orEmpty()
    }

    val currentBeat = remember { Animatable(0f) }
    var lastBeatId by remember(displayTrack) { mutableStateOf<Pair<Int, Int>?>(null) }

    LaunchedEffect(displayTrack, customGrouping) {
        displayTrack.editEvents.collect {
            val updatedRhythm = displayTrack.getRhythm()
            currentMeasure = updatedRhythm.measures[0]
            nextMeasure = updatedRhythm.measures.getOrNull(1)
        }
    }

    LaunchedEffect(displayTrack, customGrouping) {
        displayTrack.updateEvents.collect { beat ->
            val currentRhythm = displayTrack.getRhythm()
            val timestamp = metronome.timestamp

            coroutineScope.launch {
                delay(Settings.VISUAL_LATENCY.get().milliseconds)
                if (!metronome.playing || timestamp != metronome.timestamp) return@launch
                displayTrack.vibrate(beat)

                currentMeasure = currentRhythm.measures[beat.measure]
                if(nextMeasure != null) {
                    nextMeasure = currentRhythm.measures.getOrNull(beat.measure + 1) ?: currentRhythm.measures.first()
                }

                val beats = getBeats(customGrouping, currentMeasure)
                val beatId = Pair(beat.measure, beat.index)

                if(lastBeatId == beatId) return@launch
                lastBeatId = beatId

                var globalIndex = 0
                var currentDuration = 0.0
                for(element in currentMeasure.elements) {
                    if(globalIndex >= beat.index) break
                    when(element) {
                        is RhythmAtom -> {
                            globalIndex++
                            currentDuration += element.getDuration()
                        }
                        is RhythmTuplet -> {
                            for(tuple in element.notes) {
                                if(globalIndex >= beat.index) break
                                globalIndex++
                                currentDuration += tuple.getDuration()
                            }
                        }
                    }
                }

                var beatIndex = beats.indexOfFirst { it.startTime.round(6) == currentDuration.round(6) }.takeIf { it >= 0 } ?: return@launch
                while(beatId == lastBeatId && beatIndex < beats.size) {
                    val stepDuration = beats[beatIndex].duration

                    val startValue = currentDuration
                    val endValue = currentDuration + stepDuration

                    currentBeat.snapTo(startValue.toFloat())
                    currentBeat.animateTo(
                        targetValue = endValue.toFloat(),
                        animationSpec = tween(
                            durationMillis = (stepDuration * 60000.0 / metronome.bpm * displayTrack.beatValue).toInt(),
                            easing = CubicBezierEasing(0f, 0f, 0.5f, 0.75f)
                        )
                    )
                    currentDuration = endValue
                    beatIndex++
                }
            }
        }
    }

    LaunchedEffect(displayTrack) {
        displayTrack.pauseEvents.collect { playing ->
            if(!playing) return@collect
            coroutineScope.launch {
                currentBeat.snapTo(0f)
            }
        }
    }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier.fillMaxSize()
                .weight(1f)
                .padding(8.dp)
        ) {
            Card(
                modifier = Modifier.animateContentSize(
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                )
            ) {
                if(playing && beats.size != nextMeasureBeats.size && nextMeasureBeats.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                val string = stringResource(R.string.metronome_conductor_next_beats, nextMeasureBeats.size)
                                append(string)

                                val beats = nextMeasureBeats.size.toString()
                                val start = string.indexOf(beats)
                                if(start >= 0) {
                                    addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, start + beats.length)
                                }
                            },
                            style = MaterialTheme.typography.bodyMediumEmphasized,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if(customGrouping && nextMeasureBeats.any { it.duration != 1.0 / nextMeasure!!.timeSig.second.toDouble() }) {
                            val beatValues = nextMeasureBeats.joinToString("+") {
                                (it.duration * nextMeasure!!.timeSig.second).toInt().toString()
                            }
                            Text(
                                text = "($beatValues)",
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            ConductorPath(
                pattern = pattern,
                beats = beats,
                measure = currentMeasure,
                beat = currentBeat.value,
                playing = playing,
                flipped = flipped,
                color = color,
                onColor = onColor,
                modifier = Modifier.fillMaxSize()
                    .padding(8.dp),
            )
        }

        TempoChanger(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(8.dp),
            bpm = metronome.bpm,
            onIncrement = { viewModel.setBpm(metronome.bpm + 1) },
            onDecrement = { viewModel.setBpm(metronome.bpm - 1) },
            onClick = { viewModel.setShowBpmDialog(true) }
        )
    }
}

data class ConductorPattern(
    val path: Path,
    val segments: List<Float>
)

data class ConductorBeat(
    val startTime: Double,
    val duration: Double,
    val endTime: Double = startTime + duration
)

private fun getBeats(customGrouping: Boolean, measure: Measure): List<ConductorBeat> {
    if(!customGrouping) {
        val beatDuration = 1.0 / measure.timeSig.second.toDouble()
        return List(measure.timeSig.first) { ConductorBeat(it * beatDuration, beatDuration) }
    }

    var currentDuration = 0.0
    val beats = mutableListOf<ConductorBeat>()
    for(element in measure.elements) {
        when(element) {
            is RhythmNote -> {
                beats.add(ConductorBeat(currentDuration, element.getDuration()))
                currentDuration += element.getDuration()
            }
            is RhythmRest -> {
                if(beats.isEmpty()) beats.add(ConductorBeat(currentDuration, element.getDuration()))
                else {
                    beats[beats.lastIndex] = beats[beats.lastIndex].copy(duration = beats[beats.lastIndex].duration + element.getDuration())
                }
                currentDuration += element.getDuration()
            }
            is RhythmTuplet -> {
                for(tuple in element.notes) {
                    if(tuple is RhythmRest) {
                        if(beats.isEmpty()) beats.add(ConductorBeat(currentDuration, tuple.getDuration()))
                        else {
                            beats[beats.lastIndex] = beats[beats.lastIndex].copy(duration = beats[beats.lastIndex].duration + tuple.getDuration())
                        }
                    } else {
                        beats.add(ConductorBeat(currentDuration, tuple.getDuration()))
                    }
                }
                currentDuration += element.getDuration()
            }
        }
    }
    return beats
}

private fun getConductorPath(beats: Int): ConductorPattern {
    fun measure(path: Path): Float {
        val measurer = PathMeasure()
        measurer.setPath(path, false)
        return measurer.length
    }
    when(beats) {
        1 -> {
            val segmentLengths = mutableListOf<Float>()
            val path = Path().apply {
                moveTo(50f, 0f)
                relativeLineTo(0f, 100f)
                segmentLengths += measure(this)
                relativeLineTo(0f, -100f)
                segmentLengths += measure(this)
                close()
            }
            return ConductorPattern(path, segmentLengths)
        }
        2 -> {
            val segmentLengths = mutableListOf<Float>()
            val path = Path().apply {
                moveTo(50f, 0f)
                relativeCubicTo(0f, 0f, -0.04f, 1.56f, 0f, 2.91f)
                relativeCubicTo(0f, 0.03f, 0f, 0.05f, 0f, 0.05f)
                relativeCubicTo(0.11f, 5.17f, 0.02f, 11.5f, 0.06f, 16.93f)
                relativeCubicTo(0.25f, 40.33f, -0.99f, 64.32f, 12.9f, 74.89f)
                relativeCubicTo(2.28f, 1.73f, 6.16f, 4.03f, 12.4f, 4.99f)
                segmentLengths += measure(this)
                relativeCubicTo(2.7f, -0.04f, 7.21f, -0.53f, 11.64f, -3.3f)
                relativeCubicTo(11.24f, -7.01f, 11.07f, -21.79f, 11.05f, -22.79f)
                relativeCubicTo(-0.39f, 0.99f, -6.35f, 15.42f, -18.64f, 16.72f)
                segmentLengths += measure(this)
                relativeCubicTo(-5.34f, 0.56f, -9.5f, -1.6f, -10.52f, -2.16f)
                relativeCubicTo(-7.49f, -4.12f, -11.04f, -13.24f, -14.53f, -39.81f)
                cubicTo(51.06f, 23.28f, 50.11f, 0f, 50f, 0f)
                segmentLengths += measure(this)
                close()
            }
            return ConductorPattern(path, segmentLengths)
        }
        3 -> {
            val segmentLengths = mutableListOf<Float>()
            val path = Path().apply {
                moveTo(50f, 0f)
                relativeLineTo(0f, 100f)
                segmentLengths += measure(this)
                relativeCubicTo(0.14f, -6.18f, 1.27f, -12.84f, 5.55f, -15.03f)
                relativeCubicTo(8.34f, -4.28f, 20.15f, 12.77f, 31.55f, 8.76f)
                segmentLengths += measure(this)
                relativeCubicTo(8.65f, -3.04f, 12.14f, -17.09f, 10.41f, -19.3f)
                relativeCubicTo(-1.03f, -0.72f, -4.4f, 6.63f, -11.01f, 7.66f)
                segmentLengths += measure(this)
                relativeCubicTo(-6.84f, 1.07f, -13.11f, -5.21f, -15.78f, -7.89f)
                cubicTo(53.63f, 58.08f, 50.45f, 7.89f, 50f, 0f)
                segmentLengths += measure(this)
                close()
            }
            return ConductorPattern(path, segmentLengths)
        }
        4 -> {
            val segmentLengths = mutableListOf<Float>()
            val path = Path().apply {
                moveTo(50f, 0f)
                relativeLineTo(0f, 100f)
                segmentLengths += measure(this)
                relativeCubicTo(-0.26f, -0.72f, -4.97f, -13.03f, -17.96f, -15.69f)
                relativeCubicTo(-8.04f, -1.31f, -15.04f, 2.69f, -21.04f, 6.69f)
                relativeCubicTo(-7f, 5f, -11f, 4f, -11f, 0f)
                segmentLengths += measure(this)
                relativeCubicTo(0f, -6f, 7f, -13f, 15.61f, -15.92f)
                relativeCubicTo(18.39f, -7.08f, 58.39f, 13.92f, 67.39f, 13.92f)
                segmentLengths += measure(this)
                relativeCubicTo(8f, 0f, 17f, -5f, 17f, -11f)
                relativeCubicTo(0f, -12f, -10f, -2f, -15f, -2f)
                segmentLengths += measure(this)
                relativeCubicTo(-11f, 0f, -19.43f, -13.74f, -35f, -76f)
                segmentLengths += measure(this)
                close()
            }
            return ConductorPattern(path, segmentLengths)
        }
        5 -> {
            val segmentLengths = mutableListOf<Float>()
            val path = Path().apply {
                moveTo(50f, 0f)
                relativeLineTo(0f, 100f)
                segmentLengths += measure(this)
                relativeCubicTo(-0.7f, -2.11f, -3.49f, -9.72f, -11.36f, -14.06f)
                relativeCubicTo(-8.16f, -4.5f, -18.58f, -3.72f, -26.93f, 1.92f)
                relativeCubicTo(-4.55f, 3.07f, -7.34f, 4.94f, -8.29f, 4.15f)
                segmentLengths += measure(this)
                relativeCubicTo(-1.77f, -1.48f, 2.99f, -13.1f, 9.67f, -17.93f)
                relativeCubicTo(17.79f, -12.87f, 51.91f, 16.92f, 53.91f, 17.92f)
                segmentLengths += measure(this)
                relativeCubicTo(0f, -4f, 2f, -6f, 4f, -6f)
                relativeCubicTo(2f, 0f, 13f, 7f, 17.06f, 5.26f)
                segmentLengths += measure(this)
                relativeCubicTo(1.94f, -1.26f, 6.94f, -4.26f, 6.94f, -9.26f)
                relativeCubicTo(0f, -2f, -1f, -4f, -2f, -5f)
                relativeCubicTo(-4f, -4f, -6f, -5f, -15f, -1f)
                segmentLengths += measure(this)
                relativeCubicTo(-10f, 3f, -27.55f, -63.85f, -28f, -76f)
                segmentLengths += measure(this)
                close()
            }
            return ConductorPattern(path, segmentLengths)
        }
        6 -> {
            val segmentLengths = mutableListOf<Float>()
            val path = Path().apply {
                moveTo(50f, 0f)
                relativeLineTo(0f, 100f)
                segmentLengths += measure(this)
                relativeCubicTo(0.04f, -0.78f, 0f, -8f, -3f, -10f)
                relativeCubicTo(-5f, -3f, -11.7f, -1.21f, -16.75f, 4.5f)
                segmentLengths += measure(this)
                relativeCubicTo(-0.65f, -1.99f, -1.62f, -3.22f, -2.49f, -4.01f)
                relativeCubicTo(-6.76f, -6.49f, -13.76f, -3.49f, -22.78f, 2.93f)
                segmentLengths += measure(this)
                relativeCubicTo(-1.97f, -4.5f, -2.23f, -7.9f, -0.76f, -10.22f)
                relativeCubicTo(7.78f, -12.2f, 26.56f, -3.8f, 63.78f, 6.8f)
                segmentLengths += measure(this)
                relativeCubicTo(0f, -3f, 2f, -5f, 5f, -5f)
                relativeCubicTo(4f, 0f, 10f, 7f, 14f, 7f)
                segmentLengths += measure(this)
                relativeCubicTo(4f, 0f, 8f, -5f, 8f, -9f)
                relativeCubicTo(0f, -4f, -4f, -9f, -8f, -9f)
                relativeCubicTo(-6f,  0f, -8f, 4f, -13f, 4f)
                segmentLengths += measure(this)
                relativeCubicTo(-5f, 0f, -8f, -2f, -9f, -4f)
                relativeCubicTo(-2f, -4f, -12.92f, -30.94f, -15.01f, -73.99f)
                segmentLengths += measure(this)
                close()
            }
            return ConductorPattern(path, segmentLengths)
        }
        else -> {
            return ConductorPattern(Path(), mutableListOf())
        }
    }
}