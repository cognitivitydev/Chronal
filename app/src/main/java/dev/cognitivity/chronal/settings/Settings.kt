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

package dev.cognitivity.chronal.settings

import android.os.Build
import com.google.gson.JsonArray
import dev.cognitivity.chronal.ChronalApp
import dev.cognitivity.chronal.metronome.tracks.MetronomeTrack
import dev.cognitivity.chronal.settings.types.BooleanSetting
import dev.cognitivity.chronal.settings.types.FloatSetting
import dev.cognitivity.chronal.settings.types.IntSetting
import dev.cognitivity.chronal.settings.types.JsonSetting
import dev.cognitivity.chronal.settings.types.LongSetting
import dev.cognitivity.chronal.settings.types.StringSetting
import dev.cognitivity.chronal.settings.types.consts.MetronomeDisplayMode
import dev.cognitivity.chronal.settings.types.consts.ShortcutOption
import dev.cognitivity.chronal.settings.types.consts.StartScreen
import dev.cognitivity.chronal.settings.types.consts.VibrationStrength
import dev.cognitivity.chronal.settings.types.json.ColorScheme
import dev.cognitivity.chronal.settings.types.json.Instrument
import dev.cognitivity.chronal.settings.types.json.Instruments
import dev.cognitivity.chronal.settings.types.json.MetronomePreset
import dev.cognitivity.chronal.settings.types.json.TempoMarking
import dev.cognitivity.chronal.settings.types.json.metronome.MetronomeConfig
import dev.cognitivity.chronal.settings.types.json.metronome.MetronomeConfigTrack

object Settings {
    // General
    val COLOR_SCHEME = JsonSetting(
        key = "color_scheme",
        defaultValue = ColorScheme.default(),
        serializer = { it.toJson() },
        deserializer = { ColorScheme.fromJson(it.asJsonObject) }
    )
    val START_SCREEN = IntSetting("start_screen", StartScreen.METRONOME)
    val SHOW_DEVELOPER_OPTIONS = BooleanSetting("show_developer_options", false)

    // Metronome
    val VISUAL_LATENCY = IntSetting("visual_latency", 100)
    val SHOW_BEATS = BooleanSetting("show_beats", true)
    val SHOW_SUBDIVISIONS = BooleanSetting("show_subdivisions", true)
    val HIGH_CONTRAST = BooleanSetting("high_contrast", false)
    val NO_ANIMATION = BooleanSetting("no_animation", false)
    val TEMPO_MARKINGS = JsonSetting(
        key = "tempo_markings",
        defaultValue = TempoMarking.default(),
        serializer = { markings ->
            JsonArray().apply {
                markings.forEach { add(it.toJson()) }
            }
        },
        deserializer = { json ->
            json.asJsonArray.map { TempoMarking.fromJson(it.asJsonObject) }.toMutableList()
        }
    )
    val GESTURE_SWIPE_ENABLED = BooleanSetting("gesture_swipe_enabled", true)
    val GESTURE_SWIPE_SENSITIVITY = FloatSetting("gesture_swipe_sensitivity", 0.5f)
    val GESTURE_SWIPE_INVERTED = BooleanSetting("gesture_swipe_inverted", false)
    val GESTURE_TAP_ENABLED = BooleanSetting("gesture_tap_enabled", true)
    val GESTURE_HOLD_ENABLED = BooleanSetting("gesture_hold_enabled", true)
    val GESTURE_HOLD_DURATION = IntSetting("gesture_hold_duration", 1500)
    val FAVORITE_SHORTCUT = IntSetting("favorite_shortcut", ShortcutOption.CHANGE_DISPLAY.ordinal)

    // Tuner
    val TUNER_FREQUENCY = IntSetting("tuner_frequency", 440)
    val SHOW_OCTAVE = BooleanSetting("show_octave", false)
    val TRANSPOSE_NOTES = BooleanSetting("transpose_notes", false)
    val STRING_TUNER = BooleanSetting("string_tuner", false)
    val PRIMARY_INSTRUMENT = JsonSetting(
        key = "primary_instrument",
        defaultValue = Instrument("B♭ Trumpet", "B♭ Tpt.", -1),
        serializer = { it.toJson() },
        deserializer = { Instrument.fromJson(it.asJsonObject) }
    )
    val INSTRUMENTS = JsonSetting(
        key = "instruments",
        defaultValue = Instruments.default(),
        serializer = { it.toJson() },
        deserializer = { Instruments.fromJson(it.asJsonArray) }
    )
    val AUDIO_THRESHOLD = FloatSetting("audio_threshold", 0.5f)
    val ACCIDENTALS = IntSetting("accidentals", 2)
    val NOTE_NAMES = IntSetting("note_names", 0)
    val TUNER_LAYOUT = FloatSetting("tuner_layout", 0.33f)

    // Notifications
    val METRONOME_CONTROLS_NOTIFICATION = BooleanSetting("metronome_controls_notification", true)
    val PRACTICE_REMINDER_NOTIFICATION = BooleanSetting("practice_reminder_notification", true)
    val PRACTICE_REMINDER_TIME = IntSetting("practice_reminder_time", 18 * 60) // 18:00
    val PRACTICE_REMINDER_SNOOZE = IntSetting("practice_reminder_snooze", 10) // time in minutes: 0 / 10 / 30 / 60 / 90

    // Internal
    val APP_LANGUAGE = StringSetting("language", "system")
    val METRONOME_CONFIG = JsonSetting(
        key = "metronome_config",
        defaultValue = MetronomeConfig.default(),
        serializer = { it.toJson() },
        deserializer = { MetronomeConfig.fromJson(it.asJsonObject) }
    )
    val METRONOME_PRESETS = JsonSetting(
        key = "metronome_presets",
        defaultValue = mutableListOf(
            MetronomePreset.exampleDefault(),
            MetronomePreset.examplePolyrhythm()
        ),
        serializer = { presets ->
            JsonArray().apply {
                presets.forEach { add(it.toJson()) }
            }
        },
        deserializer = { json -> json.asJsonArray.map { MetronomePreset.fromJson(it.asJsonObject) }.toMutableList() }
    )
    val FULLSCREEN_WARNING = BooleanSetting("fullscreen_warning", true)
    val VOLUME = FloatSetting("volume", 1.0f)
    val VIBRATION = LongSetting("vibration", VibrationStrength.MEDIUM.duration)
    val LAST_DISPLAY_MODE = IntSetting("last_display_mode", MetronomeDisplayMode.CLOCK.ordinal)

    val VERSION = StringSetting("version", "0.0.0")
    val VERSION_CODE = IntSetting("version_code", 0)
    val LAST_VERSION = StringSetting("last_version", "0.0.0")
    val LAST_VERSION_CODE = IntSetting("last_version_code", 0)
    val LAST_OPEN = LongSetting("last_open", 0L)
    val REVIEW_TIMESTAMP = LongSetting("review_timestamp", System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000)) // 1 week
    val REVIEW_COUNT = IntSetting("review_count", 0)

    fun getCurrentVersionCode(): Int {
        val packageInfo = ChronalApp.getInstance().packageManager.getPackageInfo(ChronalApp.getInstance().packageName, 0)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            packageInfo.longVersionCode.toInt()
        } else {
            packageInfo.versionCode
        }
    }

    fun getCurrentVersionName(): String {
        val packageInfo = ChronalApp.getInstance().packageManager.getPackageInfo(ChronalApp.getInstance().packageName, 0)
        return packageInfo.versionName ?: "0.0.0"
    }

    fun getTrack(index: Int): MetronomeConfigTrack? {
        return METRONOME_CONFIG.get().tracks.getOrNull(index)
    }

    fun getBpm() = METRONOME_CONFIG.get().bpm
    fun setBpm(newValue: Float) {
        val config = METRONOME_CONFIG.get()
        METRONOME_CONFIG.set(config.copy(bpm = newValue))
    }

    fun setTrack(index: Int, update: (MetronomeConfigTrack) -> MetronomeConfigTrack) {
        val config = METRONOME_CONFIG.get()
        val tracks = config.tracks.toMutableList()
        val track = tracks.getOrNull(index) ?: return
        tracks[index] = update(track)
        METRONOME_CONFIG.set(config.copy(tracks = tracks))
    }

    fun updateTrack(index: Int, update: (MetronomeConfigTrack) -> MetronomeConfigTrack): Boolean {
        val config = METRONOME_CONFIG.get()
        val tracks = config.tracks.toMutableList()
        val track = tracks.getOrNull(index) ?: return false
        tracks[index] = update(track)
        METRONOME_CONFIG.set(config.copy(tracks = tracks))
        return true
    }

    fun addTrack(metronomeConfigTrack: MetronomeConfigTrack): Int {
        val config = METRONOME_CONFIG.get()
        val tracks = config.tracks.toMutableList()
        tracks.add(metronomeConfigTrack)
        METRONOME_CONFIG.set(config.copy(tracks = tracks))
        ChronalApp.getInstance().metronome.tracks = tracks.map { MetronomeTrack.fromSetting(it) }.toMutableList()
        return tracks.size - 1
    }

    fun removeTrack(metronomeConfigTrack: MetronomeConfigTrack): Boolean {
        val config = METRONOME_CONFIG.get()
        val tracks = config.tracks.toMutableList()
        // ensure at least 1 active track
        if(tracks.count { it != metronomeConfigTrack && it.enabled } == 0) return false

        if(!tracks.contains(metronomeConfigTrack)) return false

        tracks.remove(metronomeConfigTrack)
        METRONOME_CONFIG.set(config.copy(tracks = tracks))

        ChronalApp.getInstance().metronome.tracks = config.tracks.map { MetronomeTrack.fromSetting(it) }.toMutableList()
        return true
    }
}