package com.noonsoom.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.core.database.ExerciseSessionEntity
import com.noonsoom.app.core.model.ExerciseType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val totalBlinks = state.dailyUsage.sumOf { it.blinkTriggerCount }
    val totalExercises = state.dailyUsage.sumOf { it.completedExerciseCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "통계 & 기록",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // 기간 필터 (7일 / 30일)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(7, 30).forEach { days ->
                FilterChip(
                    selected = state.selectedDays == days,
                    onClick = { viewModel.setDays(days) },
                    label = { Text("최근 ${days}일") }
                )
            }
        }

        // 기간 요약
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("누적 깜박임 유도", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${totalBlinks}회",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("눈운동 완료", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${totalExercises}회",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 모듈 필터
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = state.selectedFilter == null,
                onClick = { viewModel.setFilter(null) },
                label = { Text("전체") }
            )
            ExerciseType.entries.forEach { type ->
                FilterChip(
                    selected = state.selectedFilter == type,
                    onClick = { viewModel.setFilter(type) },
                    label = { Text(type.title) }
                )
            }
        }

        // 지표 추이 차트
        TrendChartCard(
            sessions = state.sessions.reversed(),
            filter = state.selectedFilter
        )

        Text(
            text = "최근 세션 (${state.sessions.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (state.sessions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text(
                    text = "아직 기록된 눈운동 세션이 없습니다.",
                    modifier = Modifier.padding(18.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            state.sessions.take(20).forEach { session ->
                SessionRowCard(session = session)
            }
        }
    }
}

@Composable
private fun TrendChartCard(
    sessions: List<ExerciseSessionEntity>,
    filter: ExerciseType?
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (filter != null) "${filter.title} · ${filter.metricLabel} 추이" else "세션 지표 추이",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            if (sessions.size < 2) {
                Text(
                    text = "세션이 2회 이상 쌓이면 추이 그래프가 표시됩니다.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val values = sessions.map { it.primaryMetric }
                    val minVal = (values.minOrNull() ?: 0f)
                    val maxVal = (values.maxOrNull() ?: 100f).let { if (it <= minVal) minVal + 1f else it }
                    val pad = 16f
                    val chartW = size.width - pad * 2
                    val chartH = size.height - pad * 2

                    // 기준선
                    for (i in 0..2) {
                        val y = pad + chartH * (i / 2f)
                        drawLine(gridColor, Offset(pad, y), Offset(size.width - pad, y), strokeWidth = 1.5f)
                    }

                    val path = Path()
                    values.forEachIndexed { idx, v ->
                        val x = pad + chartW * (idx.toFloat() / (values.size - 1))
                        val norm = ((v - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                        val y = pad + chartH * (1f - norm)
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(lineColor, radius = 5.5f, center = Offset(x, y))
                    }
                    drawPath(path, lineColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
                }
            }
        }
    }
}

@Composable
private fun SessionRowCard(session: ExerciseSessionEntity) {
    val type = ExerciseType.fromName(session.moduleType)
    val dateFormat = SimpleDateFormat("MM/dd HH:mm", Locale.KOREA)
    val dateStr = dateFormat.format(Date(session.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(type.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "$dateStr · ${session.durationSeconds}초",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${type.metricLabel} ${session.primaryMetric.toInt()}${type.metricUnit}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
