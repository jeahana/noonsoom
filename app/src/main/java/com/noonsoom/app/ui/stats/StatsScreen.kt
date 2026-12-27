package com.noonsoom.app.ui.stats

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.database.ExerciseSessionEntity
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.common.ExerciseDurationPill
import com.noonsoom.app.ui.common.ExerciseIconCircle
import com.noonsoom.app.ui.common.OrganicCard
import com.noonsoom.app.ui.common.OrganicDivider
import com.noonsoom.app.ui.common.OrganicPillChip
import com.noonsoom.app.ui.common.OrganicScreenHeader
import com.noonsoom.app.ui.common.OrganicSegmentedCapsule
import com.noonsoom.app.ui.common.ProUpgradeDialog
import com.noonsoom.app.ui.common.findActivity
import com.noonsoom.app.ui.common.metricLabelRes
import com.noonsoom.app.ui.common.titleRes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    var showProDialog by remember { mutableStateOf(false) }

    LaunchedEffect(billingState.statusMessage) {
        val msg = billingState.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        viewModel.clearBillingMessage()
    }

    val totalBlinks = state.dailyUsage.sumOf { it.blinkTriggerCount }
    val totalExercises = state.dailyUsage.sumOf { it.completedExerciseCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OrganicScreenHeader(
            title = stringResource(R.string.nav_stats)
        )

        // 기간 선택 세그먼트 캡슐 (7일 무료 / 30일 Pro)
        OrganicSegmentedCapsule(
            options = listOf(7, 30),
            selected = state.selectedDays,
            labelProvider = { days -> stringResource(R.string.stats_last_days, days) },
            lockedPredicate = { days -> days == 30 && !state.isProUnlocked },
            onSelect = { days ->
                if (days == 30 && !state.isProUnlocked) {
                    showProDialog = true
                } else {
                    viewModel.setDays(days)
                }
            }
        )

        // 기간 요약 (2열 둥근 타일 + 시안 4 원형 아이콘 배지)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatsSummaryTile(
                label = stringResource(R.string.stats_total_blinks),
                value = stringResource(R.string.unit_times, totalBlinks),
                icon = Icons.Rounded.Visibility,
                badgeBg = MaterialTheme.colorScheme.primaryContainer,
                badgeTint = MaterialTheme.colorScheme.primary,
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            StatsSummaryTile(
                label = stringResource(R.string.stats_total_ex),
                value = stringResource(R.string.unit_times, totalExercises),
                icon = Icons.Rounded.SelfImprovement,
                badgeBg = MaterialTheme.colorScheme.tertiaryContainer,
                badgeTint = MaterialTheme.colorScheme.tertiary,
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        // 모듈 필터 필(Pill) 스트립
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OrganicPillChip(
                label = stringResource(R.string.common_all),
                selected = state.selectedFilter == null,
                onClick = { viewModel.setFilter(null) }
            )
            ExerciseType.entries.forEach { type ->
                OrganicPillChip(
                    label = stringResource(type.titleRes()),
                    selected = state.selectedFilter == type,
                    onClick = { viewModel.setFilter(type) }
                )
            }
        }

        // 부드러운 그라데이션 영역 차트
        TrendChartCard(
            sessions = state.sessions.reversed(),
            filter = state.selectedFilter
        )

        Text(
            text = stringResource(R.string.stats_recent_sessions, state.sessions.size),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        if (state.sessions.isEmpty()) {
            OrganicCard {
                Text(
                    text = stringResource(R.string.stats_empty),
                    modifier = Modifier.padding(18.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            val recent = state.sessions.take(20)
            OrganicCard {
                recent.forEachIndexed { index, session ->
                    SessionRowItem(session = session)
                    if (index < recent.lastIndex) {
                        OrganicDivider()
                    }
                }
            }
        }
    }

    if (showProDialog) {
        ProUpgradeDialog(
            formattedPrice = billingState.formattedPrice,
            onPurchase = {
                showProDialog = false
                if (activity != null) {
                    viewModel.purchasePro(activity)
                }
            },
            onRestore = {
                showProDialog = false
                viewModel.restorePurchases()
            },
            onDismiss = { showProDialog = false }
        )
    }
}

@Composable
private fun StatsSummaryTile(
    label: String,
    value: String,
    icon: ImageVector,
    badgeBg: Color,
    badgeTint: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    OrganicCard(modifier = modifier, cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}

@Composable
private fun TrendChartCard(
    sessions: List<ExerciseSessionEntity>,
    filter: ExerciseType?
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotFillColor = MaterialTheme.colorScheme.surface
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    OrganicCard {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (filter != null) {
                    stringResource(
                        R.string.stats_trend_filtered,
                        stringResource(filter.titleRes()),
                        stringResource(filter.metricLabelRes())
                    )
                } else {
                    stringResource(R.string.stats_trend_title)
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            if (sessions.size < 2) {
                Text(
                    text = stringResource(R.string.stats_trend_need_two),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                ) {
                    val values = sessions.map { it.primaryMetric }
                    val minVal = values.minOrNull() ?: 0f
                    val maxVal = (values.maxOrNull() ?: 100f).let { if (it <= minVal) minVal + 1f else it }
                    val padX = 16f
                    val padY = 18f
                    val chartW = size.width - padX * 2
                    val chartH = size.height - padY * 2
                    val bottomY = padY + chartH

                    for (i in 0..2) {
                        val y = padY + chartH * (i / 2f)
                        drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1.5f)
                    }

                    val points = values.mapIndexed { idx, v ->
                        val x = padX + chartW * (idx.toFloat() / (values.size - 1))
                        val norm = ((v - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                        val y = padY + chartH * (1f - norm)
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, bottomY)
                        lineTo(points.first().x, bottomY)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            startY = padY,
                            endY = bottomY
                        )
                    )
                    drawPath(
                        path = linePath,
                        color = lineColor,
                        style = Stroke(width = 5f, cap = StrokeCap.Round)
                    )
                    points.forEach { pt ->
                        drawCircle(color = dotFillColor, radius = 7.5f, center = pt)
                        drawCircle(color = lineColor, radius = 5.5f, center = pt)
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionRowItem(session: ExerciseSessionEntity) {
    val type = ExerciseType.fromName(session.moduleType)
    val dateFormat = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
    val dateStr = dateFormat.format(Date(session.timestamp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExerciseIconCircle(type = type, size = 40.dp, iconSize = 20.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(type.titleRes()),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$dateStr · ${stringResource(R.string.unit_sec, session.durationSeconds)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        ExerciseDurationPill(
            type = type,
            text = "${stringResource(type.metricLabelRes())} ${session.primaryMetric.toInt()}${type.metricUnit}"
        )
    }
}
