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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.cognitivity.chronal.metronome.Metronome
import dev.cognitivity.chronal.settings.types.consts.MetronomeDisplayMode
import dev.cognitivity.chronal.ui.metronome.MetronomeViewModel
import dev.cognitivity.chronal.ui.metronome.pages.CircularDisplay
import dev.cognitivity.chronal.ui.metronome.pages.ConductorDisplay
import dev.cognitivity.chronal.ui.metronome.pages.CountInDisplay
import dev.cognitivity.chronal.ui.metronome.pages.GridDisplay
import dev.cognitivity.chronal.ui.metronome.pages.PieDisplay

@Composable
fun MetronomeDisplay(
    viewModel: MetronomeViewModel,
    metronome: Metronome,
    modifier: Modifier = Modifier,
) {
    val countInActive by metronome.countInActive.collectAsState()
    val displayMode by viewModel.displayMode.collectAsState()
    val tracks by viewModel.tracks.collectAsState()

    Box(
        modifier = modifier
    ) {
        if(countInActive) {
            CountInDisplay(metronome)
        } else {
            when(displayMode) {
                MetronomeDisplayMode.CLOCK -> CircularDisplay(viewModel, tracks)
                MetronomeDisplayMode.CONDUCTOR -> ConductorDisplay(viewModel, metronome, tracks)
                MetronomeDisplayMode.GRID -> GridDisplay(viewModel, tracks)
                MetronomeDisplayMode.PIE -> PieDisplay(viewModel, tracks)
            }
        }
        if(metronome.preparing) {
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.75f))
            ) {
                CircularWavyProgressIndicator(
                    progress = { metronome.preparationProgress },
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}