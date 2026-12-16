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

import android.content.Intent
import android.media.AudioTrack
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.cognitivity.chronal.ChronalApp
import dev.cognitivity.chronal.R
import dev.cognitivity.chronal.activity.LatencyActivity
import dev.cognitivity.chronal.metronome.VibrationPlayer
import dev.cognitivity.chronal.metronome.tracks.ClickTrack
import dev.cognitivity.chronal.settings.Setting
import dev.cognitivity.chronal.settings.Settings
import dev.cognitivity.chronal.settings.types.consts.VibrationStrength
import dev.cognitivity.chronal.settings.types.json.metronome.MetronomeConfigAudioTrack
import dev.cognitivity.chronal.settings.types.json.metronome.MetronomeConfigClickTrack
import dev.cognitivity.chronal.ui.metronome.MetronomeViewModel
import kotlinx.coroutines.launch
import dev.cognitivity.chronal.metronome.tracks.AudioTrack as MetronomeAudioTrack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundVibrationSheet(viewModel: MetronomeViewModel) {
    val scope = rememberCoroutineScope()
    val showSheet by viewModel.soundSettingsExpanded.collectAsState()

    val sheetState = rememberBottomSheetState(SheetValue.Hidden)

    var volume by remember { mutableFloatStateOf(Settings.VOLUME.get()) }
    val volumeSliderState = rememberSliderState(
        value = volume,
        trackRange = AudioTrack.getMinVolume()..AudioTrack.getMaxVolume()
    )
    var volumeExpanded by remember { mutableStateOf(false) }

    var vibrationStrength by remember { mutableStateOf(VibrationStrength.fromDuration(Settings.VIBRATION.get())) }
    var vibration by remember { mutableFloatStateOf(VibrationStrength.entries.indexOf(vibrationStrength).toFloat()) }
    val vibrationSliderState = rememberSliderState(
        value = vibration,
        steps = 3,
        trackRange = 0f..4f
    )
    var vibrationExpanded by remember { mutableStateOf(false) }

    if (showSheet) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                viewModel.setSoundSettingsExpanded(false)
            }
        ) {
            Text(
                text = stringResource(R.string.metronome_shortcut_edit_sound),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()).selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {

                val audioTrack = viewModel.audioTrack
                val audioDevice = audioTrack.routedDevice
                if(audioDevice != null) {
                    val audioDeviceName = audioDevice.productName
                    val context = LocalContext.current

                    SegmentedListItem(
                        onClick = {
                            viewModel.setPlaying(false)
                            context.startActivity(
                                Intent(ChronalApp.getInstance(), LatencyActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        },
                        shapes = ListItemDefaults.segmentedShapes(0, 1),
                        leadingContent = {
                            Icon(
                                painterResource(R.drawable.baseline_music_note_24),
                                contentDescription = null
                            )
                        },
                        content = {
                            Text(
                                buildAnnotatedString {
                                    val string = stringResource(R.string.metronome_shortcut_edit_sound_device, audioDeviceName)
                                    append(string)

                                    val start = string.indexOf(audioDeviceName.toString())
                                    if(start >= 0) {
                                        addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, start + audioDeviceName.length)
                                    }
                                }
                            )
                        },
                        supportingContent = {
                            Text(stringResource(R.string.metronome_shortcut_edit_sound_device_latency, Settings.VISUAL_LATENCY.get()))
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            headlineColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            supportingColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.75f),
                            leadingIconColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }

                val tracks by viewModel.tracks.collectAsState()

                val audioTracks = tracks.filterIsInstance<MetronomeAudioTrack>()
                val showAudioTracks = audioTracks.isNotEmpty()
                SegmentedListItem(
                    shapes = ListItemDefaults.segmentedShapes(0, if(showAudioTracks) 2 else 1),
                    content = {
                        Text(stringResource(R.string.metronome_shortcut_edit_sound_volume_master))
                    },
                    supportingContent = {
                        MediumSliderWithInset(
                            sliderState = volumeSliderState,
                            onValueChange = { newValue ->
                                volume = newValue
                                audioTrack.setVolume(newValue)
                            },
                            onValueChangeFinished = {
                                scope.launch {
                                    Settings.VOLUME.save(volume)
                                }
                            },
                            insetIcons = mapOf(
                                0.0f..0.0f to painterResource(R.drawable.baseline_volume_mute_24),
                                0.0f..0.5f to painterResource(R.drawable.baseline_volume_down_24),
                                0.5f..1.0f to painterResource(R.drawable.baseline_volume_up_24),
                            )
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                )
                if(showAudioTracks) {
                    SegmentedListItem(
                        onClick = { volumeExpanded = !volumeExpanded },
                        shapes = ListItemDefaults.segmentedShapes(index = 1, count = if(volumeExpanded) audioTracks.size+2 else 2),
                        trailingContent = {
                            Icon(
                                imageVector = if(volumeExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                            )
                        },
                        content = { Text(stringResource(R.string.metronome_shortcut_edit_sound_volume_individual)) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                    AnimatedVisibility(
                        visible = volumeExpanded,
                        enter = expandVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
                        exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                            for(audioTrack in audioTracks) {
                                val i = audioTracks.indexOf(audioTrack)
                                var trackVolume by remember { mutableFloatStateOf(audioTrack.volume) }
                                val sliderState = rememberSliderState(
                                    value = trackVolume,
                                    trackRange = 0f..1f
                                )

                                SegmentedListItem(
                                    enabled = audioTrack.enabled,
                                    shapes = ListItemDefaults.segmentedShapes(index = i + 1, count = audioTracks.size + 1),
                                    content = { Text(audioTrack.name) },
                                    supportingContent = {
                                        Column {
                                            Text(stringResource(R.string.audio_track_editor_volume_value, (trackVolume * 100).toInt()))
                                            Slider(
                                                state = sliderState,
                                                enabled = audioTrack.enabled,
                                                onValueChange = {
                                                    sliderState.value = it
                                                    trackVolume = it
                                                    audioTrack.volume = it
                                                },
                                                onValueChangeFinished = {
                                                    Settings.setTrack(tracks.indexOf(audioTrack)) {
                                                        (it as MetronomeConfigAudioTrack).copy(
                                                            volume = trackVolume
                                                        )
                                                    }

                                                    scope.launch {
                                                        Setting.saveAll()
                                                    }
                                                }
                                            )
                                        }
                                    },
                                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                val clickTracks = tracks.filterIsInstance<ClickTrack>()
                val showClickTracks = clickTracks.isNotEmpty()
                SegmentedListItem(
                    shapes = ListItemDefaults.segmentedShapes(0, if(showClickTracks) 2 else 1),
                    content = {
                        Text(stringResource(R.string.metronome_shortcut_edit_sound_vibration_master))
                    },
                    supportingContent = {
                        MediumSliderWithInset(
                            sliderState = vibrationSliderState,
                            onValueChange = { newValue ->
                                vibration = newValue
                                vibrationStrength = VibrationStrength.entries.getOrElse(newValue.toInt()) { VibrationStrength.MEDIUM }
                                VibrationPlayer.send(vibrationStrength)

                                scope.launch {
                                    Settings.VIBRATION.save(vibrationStrength.duration)
                                }
                            },
                            insetIcons = mapOf(
                                0.0f..0.0f to painterResource(R.drawable.outline_mobile_off_24),
                                0.0f..0.5f to painterResource(R.drawable.outline_mobile_sensor_lo_24),
                                0.5f..1.0f to painterResource(R.drawable.outline_mobile_sensor_hi_24),
                            )
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                )
                if(showAudioTracks) {
                    SegmentedListItem(
                        onClick = { vibrationExpanded = !vibrationExpanded },
                        shapes = ListItemDefaults.segmentedShapes(index = 1, count = if(vibrationExpanded) audioTracks.size+2 else 2),
                        trailingContent = {
                            Icon(
                                imageVector = if(vibrationExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                            )
                        },
                        content = { Text(stringResource(R.string.metronome_shortcut_edit_sound_vibration_individual)) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                    AnimatedVisibility(
                        visible = vibrationExpanded,
                        enter = expandVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
                        exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                            for(clickTrack in clickTracks) {
                                val i = clickTracks.indexOf(clickTrack)
                                var trackVibrate by remember { mutableStateOf(clickTrack.vibrate) }

                                LaunchedEffect(trackVibrate) {
                                    Settings.setTrack(tracks.indexOf(clickTrack)) {
                                        (it as MetronomeConfigClickTrack).copy(
                                            vibrate = trackVibrate
                                        )
                                    }
                                    Setting.saveAll()
                                }

                                SegmentedListItem(
                                    enabled = clickTrack.enabled,
                                    checked = trackVibrate,
                                    onCheckedChange = { newValue ->
                                        trackVibrate = newValue
                                        clickTrack.vibrate = newValue
                                        Settings.setTrack(tracks.indexOf(clickTrack)) {
                                            (it as MetronomeConfigClickTrack).copy(
                                                vibrate = newValue
                                            )
                                        }

                                        scope.launch {
                                            Setting.saveAll()
                                        }
                                    },
                                    shapes = ListItemDefaults.segmentedShapes(index = i + 1, count = clickTracks.size + 1),
                                    content = { Text(clickTrack.name) },
                                    trailingContent = {
                                        Checkbox(
                                            enabled = clickTrack.enabled,
                                            checked = trackVibrate,
                                            onCheckedChange = { newValue ->
                                                trackVibrate = newValue
                                                clickTrack.vibrate = newValue
                                                Settings.setTrack(tracks.indexOf(clickTrack)) {
                                                    (it as MetronomeConfigClickTrack).copy(
                                                        vibrate = newValue
                                                    )
                                                }

                                                scope.launch {
                                                    Setting.saveAll()
                                                }
                                            }
                                        )
                                    },
                                    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MediumSliderWithInset(
    sliderState: SliderState,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit = {},
    insetIcons: Map<ClosedFloatingPointRange<Float>, Painter>
) {
    val interactionSource = remember { MutableInteractionSource() }

    Slider(
        state = sliderState,
        interactionSource = interactionSource,
        onValueChange = { newValue ->
            sliderState.value = newValue
            onValueChange(newValue)
        },
        onValueChangeFinished = {
            onValueChangeFinished()
        },
        thumb = {
            SliderDefaults.Thumb(
                interactionSource = interactionSource,
                thumbSize = DpSize(4.dp, 52.dp),
            )
        },
        track = {
            val activeTickColor = SliderDefaults.colors().activeTickColor
            val inactiveTickColor = SliderDefaults.colors().inactiveTickColor
            val animationSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

            val iconSize = DpSize(24.dp, 24.dp)
            val iconPadding = iconSize.width / 2f
            val thumbTrackGapSize = 6.dp

            val trackIcon: DrawScope.(Offset, Color) -> Unit = { offset, color ->
                translate(offset.x + iconPadding.toPx(), offset.y) {
                    val icon = insetIcons.entries.firstOrNull { [range, _] ->
                        sliderState.coercedValueAsFraction in range
                    } ?: insetIcons.entries.last()

                    with(icon.value) {
                        draw(iconSize.toSize(), colorFilter = ColorFilter.tint(color))
                    }
                }
            }

            val instantAnimation = sliderState.steps != 0
            var shouldOffsetIcon by remember { mutableStateOf(false) }
            val iconAlpha = remember { Animatable(1f) }
            LaunchedEffect(shouldOffsetIcon) {
                iconAlpha.animateTo(
                    targetValue = if(shouldOffsetIcon) 0f else 1f,
                    animationSpec = animationSpec
                )
            }

            SliderDefaults.Track(
                sliderState = sliderState,
                modifier = Modifier.height(40.dp)
                    .drawWithContent {
                        drawContent()

                        val yOffset = size.height / 2 - iconSize.toSize().height / 2
                        val activeTrackWidth = size.width * sliderState.coercedValueAsFraction - thumbTrackGapSize.toPx()
                        shouldOffsetIcon = iconSize.toSize().width + iconPadding.toPx() * 2 >= activeTrackWidth

                        val alpha = if(instantAnimation) {
                            if(shouldOffsetIcon) 0f else 1f
                        } else {
                            iconAlpha.value
                        }

                        trackIcon(Offset(0f, yOffset), activeTickColor.copy(alpha = alpha))

                        val inactiveTrackStart = activeTrackWidth + thumbTrackGapSize.toPx() * 2
                        trackIcon(Offset(inactiveTrackStart, yOffset), inactiveTickColor.copy(alpha = 1f-alpha))
                    },
                trackCornerSize = 12.dp,
                drawStopIndicator = null,
                thumbTrackGapSize = thumbTrackGapSize,
                drawTick = { offset, color ->
                    if(offset.x > iconSize.toSize().width + iconPadding.toPx() * 2) {
                        drawCircle(color = color, center = offset, radius = SliderDefaults.TickSize.toPx() / 2f)
                    }
                }
            )
        },
    )
}