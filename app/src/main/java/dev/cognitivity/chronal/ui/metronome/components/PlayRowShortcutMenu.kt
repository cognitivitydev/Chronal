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

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.cognitivity.chronal.activity.FullscreenActivity
import dev.cognitivity.chronal.activity.MainActivity
import dev.cognitivity.chronal.settings.types.consts.ShortcutOption
import dev.cognitivity.chronal.ui.metronome.MetronomeViewModel

@Composable
fun PlayRowShortcutMenu(
    mainActivity: MainActivity,
    viewModel: MetronomeViewModel
) {
    val isModesExpanded by viewModel.modesExpanded.collectAsState()
    val isMaximized by viewModel.fullscreenMode.collectAsState()

    val isExpanded by viewModel.shortcutMenuExpanded.collectAsState()

    class ShortcutAction(
        val option: ShortcutOption,
        val checked: Boolean?,
        val action: () -> Unit
    )

    val groups = listOf(
        listOf(
            ShortcutAction(ShortcutOption.CHANGE_DISPLAY, isModesExpanded) {
                viewModel.setModesExpanded(!isModesExpanded)
                viewModel.setShortcutMenuExpanded(false)
            },
            ShortcutAction(ShortcutOption.MAXIMIZE, isMaximized) {
                viewModel.setFullscreenMode(!isMaximized)
                viewModel.setShortcutMenuExpanded(false)
            },
            ShortcutAction(ShortcutOption.FULLSCREEN, null) {
                mainActivity.runActivity(FullscreenActivity::class.java)
                viewModel.setShortcutMenuExpanded(false)
            }
        ),
        listOf(
            ShortcutAction(ShortcutOption.EDIT_SOUND, null) {
                viewModel.setShortcutMenuExpanded(false)
                viewModel.setSoundSettingsExpanded(true)
            },
            ShortcutAction(ShortcutOption.EDIT_MODIFIERS, false) {
                viewModel.setShortcutMenuExpanded(false)
            }
        )
    )

    DropdownMenuPopup(
        expanded = isExpanded,
        onDismissRequest = { viewModel.setShortcutMenuExpanded(false) }
    ) {
        val groupCount = groups.size
        groups.forEachIndexed { groupIndex, group ->
            if(groupIndex > 0) {
                Spacer(modifier = Modifier.height(MenuDefaults.GroupSpacing))
            }
            DropdownMenuGroup(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                shapes = MenuDefaults.groupShape(groupIndex, groupCount)
            ) {
                group.forEachIndexed { index, item ->
                    if(item.checked == null) {
                        DropdownMenuItem(
                            colors = MenuDefaults.itemColors(),
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(item.option.iconRes),
                                    contentDescription = stringResource(item.option.nameId)
                                )
                            },
                            text = { Text(stringResource(item.option.nameId)) },
                            onClick = {
                                item.action()
                            },
                            shape = MenuDefaults.itemShape(index, group.size).shape
                        )
                    } else {
                        CheckableDropdownMenuItem(
                            colors = MenuDefaults.selectableItemColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(item.option.iconRes),
                                    contentDescription = null
                                )
                            },
                            text = { Text(stringResource(item.option.nameId)) },
                            checked = item.checked,
                            onCheckedChange = {
                                item.action()
                            },
                            shapes = MenuDefaults.itemShape(index, group.size)
                        )
                    }
                }
            }
        }
    }
}