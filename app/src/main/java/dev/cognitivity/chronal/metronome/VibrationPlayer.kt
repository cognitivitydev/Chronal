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

package dev.cognitivity.chronal.metronome

import android.content.Context
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dev.cognitivity.chronal.ChronalApp
import dev.cognitivity.chronal.settings.types.consts.VibrationStrength
import kotlin.math.pow


object VibrationPlayer {
    fun send(strength: VibrationStrength, modifier: Float = 1f) {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val duration = (strength.duration * modifier).toLong()
            if(duration <= 0) return
            val amplitude = (255 * modifier).toInt().coerceIn(1, 255)

            val vibration = VibrationEffect.createOneShot(duration, amplitude)

            val vibratorManager = ChronalApp.getInstance().getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.vibrate(CombinedVibration.createParallel(vibration))
        } else {
            // since amplitude is not available, edit the duration to simulate a weaker vibration
            val amplitudeModifier = if(modifier < 1f) modifier.pow(2) else modifier
            val duration = (strength.duration * amplitudeModifier).toLong()
            if(duration <= 0) return

            val vibrator = ChronalApp.getInstance().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(duration)
        }
    }
}