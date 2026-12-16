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

enum class ShortcutOption(val nameId: Int, val iconRes: Int) {
    CHANGE_DISPLAY(R.string.metronome_shortcut_change_display, R.drawable.outline_browse_24),
    MAXIMIZE(R.string.metronome_shortcut_maximize_mode, R.drawable.outline_open_in_full_24),
    FULLSCREEN(R.string.metronome_shortcut_fullscreen_mode, R.drawable.baseline_fullscreen_24),
    EDIT_SOUND(R.string.metronome_shortcut_edit_sound, R.drawable.outline_volume_up_24),
    EDIT_MODIFIERS(R.string.metronome_shortcut_edit_modifiers, R.drawable.outline_settings_24)
}