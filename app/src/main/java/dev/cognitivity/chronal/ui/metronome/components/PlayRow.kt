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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.cognitivity.chronal.R
import dev.cognitivity.chronal.activity.MainActivity
import dev.cognitivity.chronal.ui.metronome.MetronomeViewModel

@Composable
fun PlayRow(
    mainActivity: MainActivity,
    viewModel: MetronomeViewModel,
    onTogglePlay: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val playing by viewModel.playing.collectAsState()
    val modesExpanded by viewModel.modesExpanded.collectAsState()
    val settingsExpanded by viewModel.shortcutMenuExpanded.collectAsState()

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayRowShortcutButton(
            checked = modesExpanded,
            onCheckedChange = {
                viewModel.setModesExpanded(it)
            },
            text = { stringResource(R.string.metronome_switch_display_mode) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.outline_browse_24),
                    contentDescription = stringResource(R.string.metronome_switch_display_mode),
                    modifier = Modifier.size(IconButtonDefaults.largeIconSize)
                )
            }
        )
        PlayButton(
            playing = playing,
            onTogglePlay = onTogglePlay,
            modifier = Modifier.minimumInteractiveComponentSize()
                .size(IconButtonDefaults.largeContainerSize(IconButtonDefaults.IconButtonWidthOption.Uniform)),
        )
        PlayRowShortcutButton(
            checked = settingsExpanded,
            onCheckedChange = {
                viewModel.setShortcutMenuExpanded(it)
            },
            text = { stringResource(R.string.generic_more_options) },
            icon = {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.generic_more_options),
                    modifier = Modifier.size(IconButtonDefaults.largeIconSize)
                )
                PlayRowShortcutMenu(
                    mainActivity = mainActivity,
                    viewModel = viewModel
                )
            }
        )
    }

    DisplaySelectorSheet(viewModel)
    SoundVibrationSheet(viewModel)
}