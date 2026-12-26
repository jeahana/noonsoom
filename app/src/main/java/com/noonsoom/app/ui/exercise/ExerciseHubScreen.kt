package com.noonsoom.app.ui.exercise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.common.subtitleRes
import com.noonsoom.app.ui.common.titleRes

@Composable
fun ExerciseHubScreen(
    onStartExercise: (ExerciseType) -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val config by viewModel.config.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.ex_hub_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.ex_hub_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ExerciseType.entries.forEach { type ->
            val dynamicBadge = when (type) {
                ExerciseType.FOCUS_SHIFT -> stringResource(R.string.unit_times, config.focusShiftSets)
                ExerciseType.PURSUIT_SACCADE -> stringResource(R.string.unit_sec, config.pursuitDurationSeconds)
                ExerciseType.BLINK_BREATHE -> stringResource(R.string.unit_sec, config.breatheDurationSeconds)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(type.titleRes()),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = dynamicBadge,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = stringResource(type.subtitleRes()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onStartExercise(type) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.ex_start_btn))
                    }
                }
            }
        }

        // 눈운동 설정
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.ex_settings_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                ExerciseOptionRow(
                    title = stringResource(R.string.ex_set_focus_count),
                    options = listOf(7, 8, 9, 10),
                    selected = config.focusShiftSets,
                    labelBuilder = { stringResource(R.string.unit_times, it) },
                    onSelect = viewModel::setFocusShiftSets
                )

                ExerciseOptionRow(
                    title = stringResource(R.string.ex_set_pursuit_time),
                    options = listOf(35, 40, 45, 55),
                    selected = config.pursuitDurationSeconds,
                    labelBuilder = { stringResource(R.string.unit_sec, it) },
                    onSelect = viewModel::setPursuitDurationSeconds
                )

                ExerciseOptionRow(
                    title = stringResource(R.string.ex_set_breathe_time),
                    options = listOf(50, 60, 70, 80),
                    selected = config.breatheDurationSeconds,
                    labelBuilder = { stringResource(R.string.unit_sec, it) },
                    onSelect = viewModel::setBreatheDurationSeconds
                )

                FilledTonalButton(
                    onClick = viewModel::resetExerciseSettings,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.ex_reset_defaults))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseOptionRow(
    title: String,
    options: List<Int>,
    selected: Int,
    labelBuilder: @Composable (Int) -> String,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEach { value ->
                FilterChip(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    label = { Text(labelBuilder(value)) }
                )
            }
        }
    }
}
