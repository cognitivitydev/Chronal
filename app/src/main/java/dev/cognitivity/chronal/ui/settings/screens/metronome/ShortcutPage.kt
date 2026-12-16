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

package dev.cognitivity.chronal.ui.settings.screens.metronome

import dev.cognitivity.chronal.R
import dev.cognitivity.chronal.settings.Settings
import dev.cognitivity.chronal.ui.settings.data.SettingsPage
import dev.cognitivity.chronal.ui.settings.items.SettingItem

object ShortcutPage : SettingsPage(
    id = "shortcut",
    title = R.string.page_settings_gestures,
    items = listOf(
        SettingItem.RadioGroupItem(
            setting = Settings.FAVORITE_SHORTCUT,
            options = listOf(
                SettingItem.RadioOption(0, R.string.metronome_shortcut_change_display),
                SettingItem.RadioOption(1, R.string.metronome_shortcut_maximize_mode),
                SettingItem.RadioOption(2, R.string.metronome_shortcut_fullscreen_mode),
                SettingItem.RadioOption(3, R.string.metronome_shortcut_edit_sound),
                SettingItem.RadioOption(4, R.string.metronome_shortcut_edit_modifiers),
            ),
        )
    )
)