package com.noonsoom.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.overlay.AnimalCharacterCanvas

@Composable
fun HomeScreen(
    onStartExercise: (ExerciseType) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val continuousMin = state.runtime.continuousActiveSeconds / 60
    val continuousSec = state.runtime.continuousActiveSeconds % 60
    val today = state.todayUsage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "눈숨 케어",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // 마스터 케어 상태 카드
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimalCharacterCanvas(
                    character = state.config.animalCharacter,
                    blinkProgress = 0f,
                    size = 64.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (state.config.isServiceEnabled) {
                            if (state.runtime.isPaused) "일시정지됨" else "${state.config.animalCharacter.displayName}가 지켜보는 중"
                        } else {
                            "케어 꺼짐"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "연속 사용 %02d:%02d · %d분마다 깜박임".format(
                            continuousMin,
                            continuousSec,
                            state.config.blinkIntervalMinutes
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
                Switch(
                    checked = state.config.isServiceEnabled,
                    onCheckedChange = viewModel::toggleService
                )
            }
        }

        // 오늘의 요약
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryMetricCard(
                label = "깜박임 유도",
                value = "${today?.blinkTriggerCount ?: 0}회",
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                label = "눈운동 완료",
                value = "${today?.completedExerciseCount ?: 0}회",
                modifier = Modifier.weight(1f)
            )
            SummaryMetricCard(
                label = "활성 시간",
                value = "${today?.totalActiveMinutes ?: 0}분",
                modifier = Modifier.weight(1f)
            )
        }

        FilledTonalButton(
            onClick = viewModel::previewBlink,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.Visibility, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("${state.config.animalCharacter.displayName} 깜박임 미리보기")
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "빠른 눈운동 시작",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        ExerciseType.entries.forEach { type ->
            val durationBadge = when (type) {
                ExerciseType.FOCUS_SHIFT -> "${state.config.focusShiftSets}회"
                ExerciseType.PURSUIT_SACCADE -> "${state.config.pursuitDurationSeconds}초"
                ExerciseType.BLINK_BREATHE -> "${state.config.breatheDurationSeconds}초"
            }
            QuickExerciseCard(
                type = type,
                durationBadge = durationBadge,
                onClick = { onStartExercise(type) }
            )
        }
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickExerciseCard(
    type: ExerciseType,
    durationBadge: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = type.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = durationBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = type.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "시작",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
