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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.cognitivity.chronal.R
import dev.cognitivity.chronal.settings.Settings
import dev.cognitivity.chronal.settings.types.consts.MetronomeDisplayMode
import dev.cognitivity.chronal.ui.metronome.MetronomeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisplaySelectorSheet(viewModel: MetronomeViewModel) {
    val scope = rememberCoroutineScope()

    val displayMode by viewModel.displayMode.collectAsState()
    val showSheet by viewModel.modesExpanded.collectAsState()

    val sheetState = rememberBottomSheetState(SheetValue.Hidden)

    if(showSheet) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                viewModel.setModesExpanded(false)
            }
        ) {
            Text(
                text = stringResource(R.string.metronome_shortcut_change_display),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()).selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                val count = MetronomeDisplayMode.entries.size

                for([index, mode] in MetronomeDisplayMode.entries.withIndex()) {
                    val selected = displayMode.ordinal == index
                    SegmentedListItem(
                        selected = selected,
                        onClick = {
                            viewModel.setDisplayMode(mode)
                            scope.launch {
                                Settings.LAST_DISPLAY_MODE.save(index)
                            }
                        },
                        shapes = ListItemDefaults.segmentedShapes(index, count),
                        leadingContent = {
                            RadioButton(
                                selected = selected,
                                onClick = null
                            )
                        },
                        trailingContent = {
                            if(selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null
                                )
                            } else {
                                Icon(
                                    painter = painterResource(mode.iconRes),
                                    contentDescription = null
                                )
                            }
                        },
                        content = { Text(stringResource(mode.nameRes)) },
                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    )

                    // additional settings
                    if(mode == MetronomeDisplayMode.CONDUCTOR) {
                        val flipConductor by viewModel.flipConductor.collectAsState()
                        AnimatedVisibility(
                            visible = displayMode == MetronomeDisplayMode.CONDUCTOR,
                            enter = expandVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
                            exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
                            modifier = Modifier.padding(start = 16.dp)
                        ) {
                            SegmentedListItem(
                                selected = flipConductor,
                                onClick = { viewModel.setFlipConductor(!flipConductor) },
                                shapes = ListItemDefaults.segmentedShapes(index + 1, count + 1),
                                leadingContent = {
                                    Icon(
                                        painter = painterResource(R.drawable.outline_flip_24),
                                        contentDescription = stringResource(R.string.metronome_conductor_flip)
                                    )
                                },
                                trailingContent = {
                                    Switch(
                                        checked = flipConductor,
                                        onCheckedChange = { viewModel.setFlipConductor(it) }
                                    )
                                },
                                content = { Text(stringResource(R.string.metronome_conductor_flip)) },
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}