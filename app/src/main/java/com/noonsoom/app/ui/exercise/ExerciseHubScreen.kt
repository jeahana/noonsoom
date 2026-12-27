package com.noonsoom.app.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.core.model.PursuitPattern
import com.noonsoom.app.ui.common.ExerciseDurationPill
import com.noonsoom.app.ui.common.ExerciseIconCircle
import com.noonsoom.app.ui.common.OrganicCard
import com.noonsoom.app.ui.common.OrganicDivider
import com.noonsoom.app.ui.common.OrganicInfoHint
import com.noonsoom.app.ui.common.OrganicPillChip
import com.noonsoom.app.ui.common.OrganicScreenHeader
import com.noonsoom.app.ui.common.OrganicSegmentedCapsule
import com.noonsoom.app.ui.common.nameRes
import com.noonsoom.app.ui.common.subtitleRes
import com.noonsoom.app.ui.common.titleRes

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseHubScreen(
    onStartExercise: (ExerciseType) -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val config by viewModel.config.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            OrganicScreenHeader(
                title = stringResource(R.string.ex_hub_title)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.ex_hub_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

        // 시안 3: 5가지 눈운동 루틴 단일 통합 카드 리스트
        OrganicCard {
            ExerciseType.entries.forEachIndexed { index, type ->
                val dynamicBadge = when (type) {
                    ExerciseType.FOCUS_SHIFT -> stringResource(R.string.unit_times, config.focusShiftSets)
                    ExerciseType.PURSUIT_SACCADE -> stringResource(R.string.unit_sec, config.pursuitDurationSeconds)
                    ExerciseType.BLINK_BREATHE -> stringResource(R.string.unit_sec, config.breatheDurationSeconds)
                    ExerciseType.PALMING -> stringResource(R.string.unit_sec, 45)
                    ExerciseType.CONVERGENCE -> stringResource(R.string.unit_sec, 50)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartExercise(type) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExerciseIconCircle(type = type, size = 44.dp, iconSize = 22.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(type.titleRes()),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ExerciseDurationPill(type = type, text = dynamicBadge)
                        }
                        Text(
                            text = stringResource(type.subtitleRes()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.ex_start_btn),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (index < ExerciseType.entries.lastIndex) {
                    OrganicDivider()
                }
            }
        }

        val isDark = MaterialTheme.colorScheme.background.red < 0.2f
        OrganicInfoHint(
            text = stringResource(R.string.ex_medical_disclaimer),
            iconTint = if (isDark) Color(0xFFFFCA28) else Color(0xFFD98A00),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        )

        // 눈운동 설정 (Direction 4 통일형 그룹 카드 + 필 세그먼트 캡슐)
        Text(
            text = stringResource(R.string.ex_settings_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OrganicCard {
            ExerciseOptionRow(
                title = stringResource(R.string.ex_set_focus_count),
                options = listOf(7, 8, 9, 10),
                selected = config.focusShiftSets,
                labelBuilder = { stringResource(R.string.unit_times, it) },
                onSelect = viewModel::setFocusShiftSets
            )
            OrganicDivider()
            ExerciseOptionRow(
                title = stringResource(R.string.ex_set_pursuit_time),
                options = listOf(35, 40, 45, 55),
                selected = config.pursuitDurationSeconds,
                labelBuilder = { stringResource(R.string.unit_sec, it) },
                onSelect = viewModel::setPursuitDurationSeconds
            )
            OrganicDivider()
            ExerciseOptionRow(
                title = stringResource(R.string.ex_set_breathe_time),
                options = listOf(50, 60, 70, 80),
                selected = config.breatheDurationSeconds,
                labelBuilder = { stringResource(R.string.unit_sec, it) },
                onSelect = viewModel::setBreatheDurationSeconds
            )
            OrganicDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.ex_set_combo_patterns),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PursuitPattern.basePatterns.forEach { pattern ->
                        OrganicPillChip(
                            label = stringResource(pattern.nameRes()),
                            selected = pattern in config.comboPursuitPatterns,
                            onClick = { viewModel.toggleComboPursuitPattern(pattern) }
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.ex_set_combo_min_one),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OrganicDivider()
            FilledTonalButton(
                onClick = viewModel::resetExerciseSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(44.dp),
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.ex_reset_defaults),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        }
    }
}

@Composable
private fun ExerciseOptionRow(
    title: String,
    options: List<Int>,
    selected: Int,
    labelBuilder: @Composable (Int) -> String,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        OrganicSegmentedCapsule(
            options = options,
            selected = selected,
            labelProvider = labelBuilder,
            onSelect = onSelect
        )
    }
}
