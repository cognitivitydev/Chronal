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

package dev.cognitivity.chronal.settings.types.consts

import dev.cognitivity.chronal.R

enum class MetronomeDisplayMode(val nameRes: Int, val iconRes: Int) {
    CLOCK(R.string.metronome_display_clock, R.drawable.outline_timelapse_24),
    CONDUCTOR(R.string.metronome_display_conductor, R.drawable.outline_person_24),
    GRID(R.string.metronome_display_grid, R.drawable.outline_apps_24),
    PIE(R.string.metronome_display_pie, R.drawable.outline_donut_large_24)
}