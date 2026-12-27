package com.noonsoom.app.ui.stats

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.database.DailyUsageEntity
import com.noonsoom.app.core.database.ExerciseSessionEntity
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.common.ExerciseIconCircle
import com.noonsoom.app.ui.common.OrganicCard
import com.noonsoom.app.ui.common.OrganicDivider
import com.noonsoom.app.ui.common.OrganicInfoHint
import com.noonsoom.app.ui.common.OrganicScreenHeader
import com.noonsoom.app.ui.common.OrganicSegmentedCapsule
import com.noonsoom.app.ui.common.ProUpgradeDialog
import com.noonsoom.app.ui.common.findActivity
import com.noonsoom.app.ui.common.titleRes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private sealed interface DailyActivityKind {
    data class Exercise(val type: ExerciseType) : DailyActivityKind
    data object Blink : DailyActivityKind
    data object TwentyRest : DailyActivityKind
}

private data class DailyActivityEntry(
    val date: LocalDate,
    val kind: DailyActivityKind,
    val count: Int,
    val lastTimestamp: Long
)

private data class DailyStatPoint(
    val date: LocalDate,
    val label: String,
    val exerciseCount: Int,
    val careScore: Int
)

@Composable
fun StatsScreen(
    viewModel: StatsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    var showProDialog by remember { mutableStateOf(false) }
    var showCareFormulaDialog by remember { mutableStateOf(false) }

    LaunchedEffect(billingState.statusMessage) {
        val msg = billingState.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        viewModel.clearBillingMessage()
    }

    val config = state.config
    val dailySeries = remember(state.dailyUsage, state.selectedDays, config) {
        buildDailySeries(
            days = state.selectedDays,
            usageList = state.dailyUsage,
            config = config
        )
    }

    val exerciseGoalMetCount = remember(dailySeries, config.dailyExerciseGoal) {
        dailySeries.count { it.exerciseCount >= config.dailyExerciseGoal }
    }
    val careGoalMetCount = remember(dailySeries, config.dailyCareScoreGoal) {
        dailySeries.count { it.careScore >= config.dailyCareScoreGoal }
    }
    val avgDailyActiveMinutes = remember(state.dailyUsage) {
        val total = state.dailyUsage.sumOf { it.totalActiveMinutes }
        val activeDays = state.dailyUsage.count { it.totalActiveMinutes > 0 }
        if (activeDays > 0) (total.toFloat() / activeDays).roundToInt() else 0
    }
    val dailyActivities = remember(state.dailyUsage, state.sessions) {
        buildDailyActivityEntries(
            usageList = state.dailyUsage,
            sessions = state.sessions,
            limit = 50
        )
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 고정 상단 영역: 타이틀 + 개방형 밑줄 기간 탭 (최근 7일 / 30일 / 90일)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                OrganicScreenHeader(
                    title = stringResource(R.string.nav_stats)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            StatsPeriodTabBar(
                options = listOf(7, 30, 90),
                selected = state.selectedDays,
                isProUnlocked = state.isProUnlocked,
                onSelect = { days ->
                    if (days > 7 && !state.isProUnlocked) {
                        showProDialog = true
                    } else {
                        viewModel.setDays(days)
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // 상단 3열 2줄 컴팩트 요약 (눈운동 목표 달성 · 눈 케어 목표 달성 · 일일 평균 활성시간)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatsSummaryTile(
                label = stringResource(R.string.stats_goal_ex_met),
                value = stringResource(R.string.unit_times, exerciseGoalMetCount),
                valueColor = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f)
            )
            StatsSummaryTile(
                label = stringResource(R.string.stats_goal_care_met),
                value = stringResource(R.string.unit_times, careGoalMetCount),
                valueColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            StatsSummaryTile(
                label = stringResource(R.string.stats_avg_active_time),
                value = formatActiveTime(avgDailyActiveMinutes),
                valueColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        // 위쪽 그래프: 일별 눈운동 횟수 막대 차트 + 목표선
        DailyExerciseBarChartCard(
            series = dailySeries,
            dailyGoal = config.dailyExerciseGoal
        )

        // 아래쪽 그래프: 일별 눈 케어 점수 (0~100점) 추이 차트 + 목표선
        DailyCareScoreChartCard(
            series = dailySeries,
            careScoreGoal = config.dailyCareScoreGoal,
            onShowFormula = { showCareFormulaDialog = true }
        )

        // 일별 활동 기록 (각 눈운동 · 눈 깜박임 · 20-20-20 원거리 휴식, 최근 50건)
        DailyActivitySection(entries = dailyActivities)

        // 90일 초과 자동 삭제 안내문 (좌측 정렬)
        OrganicInfoHint(
            text = stringResource(R.string.stats_retention_notice),
            centered = false,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp)
        )
        }
    }

    if (showCareFormulaDialog) {
        CareScoreFormulaDialog(
            onDismiss = { showCareFormulaDialog = false }
        )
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
private fun StatsPeriodTabBar(
    options: List<Int>,
    selected: Int,
    isProUnlocked: Boolean,
    onSelect: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            options.forEach { days ->
                val isSelected = days == selected
                val isLocked = days > 7 && !isProUnlocked
                val textColor = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelect(days) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.stats_last_days, days),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            maxLines = 1
                        )
                        if (isLocked) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Pro",
                                tint = textColor,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                            )
                    )
                }
            }
        }
        OrganicDivider()
    }
}

@Composable
private fun DailyExerciseBarChartCard(
    series: List<DailyStatPoint>,
    dailyGoal: Int
) {
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f
    val barMetColor = if (isDark) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        lerp(MaterialTheme.colorScheme.primary, Color.White, 0.48f)
    }
    val barBelowColor = barMetColor.copy(alpha = if (isDark) 0.55f else 0.52f)
    val goalLineColor = MaterialTheme.colorScheme.outline
    val goalLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val goalLabelText = stringResource(R.string.stats_goal_badge, dailyGoal)
    val textMeasurer = rememberTextMeasurer()
    val goalLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = goalLabelColor
    )

    val maxCount = series.maxOfOrNull { it.exerciseCount } ?: 0
    val rawMax = maxOf(maxCount, dailyGoal, 4)
    val maxY = ((rawMax + 3) / 4) * 4
    val yTicks = listOf(maxY, (maxY * 3) / 4, maxY / 2, maxY / 4, 0)

    OrganicCard {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.stats_daily_exercise_chart),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .width(28.dp)
                        .height(164.dp)
                        .padding(top = 12.dp, bottom = 2.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    yTicks.forEach { tick ->
                        Text("$tick", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(164.dp)
                        .padding(start = 8.dp)
                ) {
                    val topPad = 20.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                    val bottomY = topPad + chartH

                    for (i in 0..4) {
                        val y = topPad + chartH * (i / 4f)
                        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
                    }

                    val n = series.size.coerceAtLeast(1)
                    val slotW = size.width / n
                    val barW = (slotW * if (n <= 7) 0.48f else if (n <= 30) 0.62f else 0.72f).coerceIn(2f, 28f)
                    val radius = (barW / 2f).coerceAtMost(8f)

                    series.forEachIndexed { idx, pt ->
                        if (pt.exerciseCount > 0) {
                            val ratio = (pt.exerciseCount.toFloat() / maxY).coerceIn(0f, 1f)
                            val barH = (chartH * ratio).coerceAtLeast(4f)
                            val x = idx * slotW + (slotW - barW) / 2f
                            drawRoundRect(
                                color = if (pt.exerciseCount >= dailyGoal) barMetColor else barBelowColor,
                                topLeft = Offset(x, bottomY - barH),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(radius, radius)
                            )
                        }
                    }

                    val goalRatio = (dailyGoal.toFloat() / maxY).coerceIn(0f, 1f)
                    val goalY = bottomY - chartH * goalRatio
                    drawLine(
                        color = goalLineColor,
                        start = Offset(0f, goalY),
                        end = Offset(size.width, goalY),
                        strokeWidth = 2.6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )

                    val goalLayout = textMeasurer.measure(goalLabelText, style = goalLabelStyle)
                    val labelX = (size.width - goalLayout.size.width).coerceAtLeast(0f)
                    val labelY = (goalY - goalLayout.size.height - 3.dp.toPx()).coerceAtLeast(0f)
                    drawText(
                        textLayoutResult = goalLayout,
                        topLeft = Offset(labelX, labelY)
                    )
                }
            }

            ChartXAxisLabels(series = series, modifier = Modifier.padding(start = 36.dp))
        }
    }
}

@Composable
private fun DailyCareScoreChartCard(
    series: List<DailyStatPoint>,
    careScoreGoal: Int,
    onShowFormula: () -> Unit
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val goalLineColor = MaterialTheme.colorScheme.outline
    val dotFillColor = MaterialTheme.colorScheme.surface
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val labelMutedColor = MaterialTheme.colorScheme.onSurfaceVariant
    val goalLabelText = stringResource(R.string.stats_care_goal_badge, careScoreGoal)
    val textMeasurer = rememberTextMeasurer()
    val pointLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold
    )
    val goalLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = labelMutedColor
    )

    val activePoints = series.filter { it.careScore > 0 }
    val avgScore = if (activePoints.isNotEmpty()) {
        activePoints.map { it.careScore }.average().roundToInt()
    } else {
        0
    }

    OrganicCard {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.stats_care_score_chart),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.stats_avg_score, avgScore),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .width(28.dp)
                        .height(164.dp)
                        .padding(top = 12.dp, bottom = 2.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    listOf(100, 75, 50, 25, 0).forEach { tick ->
                        Text("$tick", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(164.dp)
                        .padding(start = 8.dp)
                ) {
                    val padX = 12.dp.toPx()
                    val topPad = 20.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
                    val bottomY = topPad + chartH

                    for (i in 0..4) {
                        val y = topPad + chartH * (i / 4f)
                        drawLine(gridColor, Offset(padX, y), Offset(size.width - padX, y), strokeWidth = 1.2f)
                    }

                    val goalRatio = (careScoreGoal / 100f).coerceIn(0f, 1f)
                    val goalY = bottomY - chartH * goalRatio
                    drawLine(
                        color = goalLineColor,
                        start = Offset(padX, goalY),
                        end = Offset(size.width - padX, goalY),
                        strokeWidth = 2.6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )

                    val goalLayout = textMeasurer.measure(goalLabelText, style = goalLabelStyle)
                    val labelX = (size.width - padX - goalLayout.size.width).coerceAtLeast(padX)
                    val labelY = (goalY - goalLayout.size.height - 3.dp.toPx()).coerceAtLeast(0f)
                    drawText(
                        textLayoutResult = goalLayout,
                        topLeft = Offset(labelX, labelY)
                    )

                    if (series.size >= 2) {
                        val points = series.mapIndexed { idx, pt ->
                            val x = padX + chartW * (idx.toFloat() / (series.size - 1))
                            val norm = (pt.careScore / 100f).coerceIn(0f, 1f)
                            val y = bottomY - chartH * norm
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
                                startY = topPad,
                                endY = bottomY
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(width = if (series.size <= 30) 4.2f else 2.8f, cap = StrokeCap.Round)
                        )

                        val labelIndices: List<Int> = if (series.size <= 14) {
                            series.indices.toList()
                        } else {
                            val peakIdx = series.indices.maxByOrNull { series[it].careScore }
                            val lastIdx = series.lastIndex
                            listOfNotNull(peakIdx, lastIdx).distinct()
                        }

                        val drawnRanges = mutableListOf<ClosedFloatingPointRange<Float>>()
                        labelIndices.forEach { idx ->
                            val pt = points[idx]
                            val score = series[idx].careScore
                            drawCircle(color = dotFillColor, radius = 6.5f, center = pt)
                            drawCircle(color = lineColor, radius = 4.5f, center = pt)

                            val layout = textMeasurer.measure(
                                text = "$score",
                                style = pointLabelStyle.copy(
                                    color = if (score > 0) lineColor else labelMutedColor
                                )
                            )
                            val labelX = (pt.x - layout.size.width / 2f)
                                .coerceIn(0f, (size.width - layout.size.width).coerceAtLeast(0f))
                            val labelY = (pt.y - layout.size.height - 6.dp.toPx()).coerceAtLeast(0f)
                            val xRange = (labelX - 2f)..(labelX + layout.size.width + 2f)
                            val overlaps = series.size > 14 && drawnRanges.any { r ->
                                xRange.start <= r.endInclusive && r.start <= xRange.endInclusive
                            }
                            if (!overlaps) {
                                drawText(
                                    textLayoutResult = layout,
                                    topLeft = Offset(labelX, labelY)
                                )
                                drawnRanges.add(xRange)
                            }
                        }
                    }
                }
            }

            ChartXAxisLabels(series = series, modifier = Modifier.padding(start = 36.dp))

            OrganicDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onShowFormula)
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = stringResource(R.string.stats_care_formula_link),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CareScoreFormulaDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.stats_care_formula_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.stats_care_formula_intro),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormulaItemRow(
                            title = stringResource(R.string.stats_care_formula_item_blink_title),
                            desc = stringResource(R.string.stats_care_formula_item_blink_desc)
                        )
                        OrganicDivider()
                        FormulaItemRow(
                            title = stringResource(R.string.stats_care_formula_item_rest_title),
                            desc = stringResource(R.string.stats_care_formula_item_rest_desc)
                        )
                        OrganicDivider()
                        FormulaItemRow(
                            title = stringResource(R.string.stats_care_formula_item_ex_title),
                            desc = stringResource(R.string.stats_care_formula_item_ex_desc)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.stats_care_formula_example_title),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.stats_care_formula_example_body),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_close), fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun FormulaItemRow(
    title: String,
    desc: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ChartXAxisLabels(
    series: List<DailyStatPoint>,
    modifier: Modifier = Modifier
) {
    if (series.isEmpty()) return
    val labels = if (series.size <= 7) {
        series.map { it.label }
    } else {
        listOf(
            series.first().label,
            series[series.size / 2].label,
            series.last().label
        )
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        labels.forEach { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StatsSummaryTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    OrganicCard(modifier = modifier, cornerRadius = 18.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun buildDailySeries(
    days: Int,
    usageList: List<DailyUsageEntity>,
    config: BlinkConfig
): List<DailyStatPoint> {
    val today = LocalDate.now()
    val isoFmt = DateTimeFormatter.ISO_LOCAL_DATE
    val shortFmt = DateTimeFormatter.ofPattern("M/d")
    val byDate = usageList.associateBy { it.date }
    val goal = config.dailyExerciseGoal.coerceAtLeast(1).toFloat()

    return (days - 1 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val usage = byDate[date.format(isoFmt)]
        val activeMin = usage?.totalActiveMinutes ?: 0
        val blinks = usage?.blinkTriggerCount ?: 0
        val rests = usage?.twentyRestCount ?: 0
        val exercises = usage?.completedExerciseCount ?: 0

        val score = if (activeMin == 0 && blinks == 0 && rests == 0 && exercises == 0) {
            0
        } else {
            val expectedBlinks = (activeMin.toFloat() / config.blinkIntervalMinutes.coerceAtLeast(1)).coerceAtLeast(1f)
            val expectedRests = (activeMin.toFloat() / config.nudgeIntervalMinutes.coerceAtLeast(2)).coerceAtLeast(1f)
            val blinkScore = (blinks / expectedBlinks).coerceIn(0f, 1f) * 35f
            val restScore = (rests / expectedRests).coerceIn(0f, 1f) * 35f
            val exerciseScore = (exercises / goal).coerceIn(0f, 1f) * 30f
            (blinkScore + restScore + exerciseScore).roundToInt().coerceIn(0, 100)
        }

        DailyStatPoint(
            date = date,
            label = date.format(shortFmt),
            exerciseCount = exercises,
            careScore = score
        )
    }
}

private fun formatActiveTime(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}

@Composable
private fun DailyActivitySection(
    entries: List<DailyActivityEntry>
) {
    val dateTimeFmt = remember { DateTimeFormatter.ofPattern("MM/dd HH:mm") }
    val dateOnlyFmt = remember { DateTimeFormatter.ofPattern("MM/dd") }
    val zone = remember { ZoneId.systemDefault() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.stats_daily_activity_title, entries.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (entries.isEmpty()) {
            OrganicCard {
                Text(
                    text = stringResource(R.string.stats_daily_activity_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            OrganicCard {
                entries.forEachIndexed { idx, entry ->
                    val title = when (val k = entry.kind) {
                        is DailyActivityKind.Exercise -> stringResource(k.type.titleRes())
                        DailyActivityKind.Blink -> stringResource(R.string.set_cat_blink)
                        DailyActivityKind.TwentyRest -> stringResource(R.string.home_twenty_title)
                    }
                    val timeText = if (entry.lastTimestamp > 0L) {
                        Instant.ofEpochMilli(entry.lastTimestamp).atZone(zone).format(dateTimeFmt)
                    } else {
                        entry.date.format(dateOnlyFmt)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (val k = entry.kind) {
                            is DailyActivityKind.Exercise -> {
                                ExerciseIconCircle(type = k.type, size = 36.dp, iconSize = 18.dp)
                            }
                            DailyActivityKind.Blink -> {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            DailyActivityKind.TwentyRest -> {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.unit_times, entry.count),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (idx < entries.lastIndex) {
                        OrganicDivider()
                    }
                }
            }
        }
    }
}

private fun buildDailyActivityEntries(
    usageList: List<DailyUsageEntity>,
    sessions: List<ExerciseSessionEntity>,
    limit: Int = 50
): List<DailyActivityEntry> {
    val zone = ZoneId.systemDefault()
    val isoFmt = DateTimeFormatter.ISO_LOCAL_DATE
    val result = mutableListOf<DailyActivityEntry>()

    // 1. 일별 각 눈운동 집계 (동일 날짜·동일 운동을 합산 + 최종 수행일시)
    sessions
        .mapNotNull { s ->
            val type = runCatching { ExerciseType.valueOf(s.moduleType) }.getOrNull() ?: return@mapNotNull null
            val date = Instant.ofEpochMilli(s.timestamp).atZone(zone).toLocalDate()
            Triple(date, type, s.timestamp)
        }
        .groupBy { (date, type, _) -> date to type }
        .forEach { (key, list) ->
            val (date, type) = key
            result.add(
                DailyActivityEntry(
                    date = date,
                    kind = DailyActivityKind.Exercise(type),
                    count = list.size,
                    lastTimestamp = list.maxOf { it.third }
                )
            )
        }

    // 2. 일별 눈 깜박임 · 20-20-20 원거리 휴식 집계
    usageList.forEach { usage ->
        val date = runCatching { LocalDate.parse(usage.date, isoFmt) }.getOrNull() ?: return@forEach
        if (usage.blinkTriggerCount > 0) {
            result.add(
                DailyActivityEntry(
                    date = date,
                    kind = DailyActivityKind.Blink,
                    count = usage.blinkTriggerCount,
                    lastTimestamp = usage.lastBlinkTimestamp
                )
            )
        }
        if (usage.twentyRestCount > 0) {
            result.add(
                DailyActivityEntry(
                    date = date,
                    kind = DailyActivityKind.TwentyRest,
                    count = usage.twentyRestCount,
                    lastTimestamp = usage.lastTwentyRestTimestamp
                )
            )
        }
    }

    return result
        .sortedWith(
            compareByDescending<DailyActivityEntry> { it.date }
                .thenByDescending { it.lastTimestamp }
        )
        .take(limit)
}
