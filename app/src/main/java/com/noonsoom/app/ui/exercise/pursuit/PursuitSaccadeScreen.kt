package com.noonsoom.app.ui.exercise.pursuit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.core.model.PursuitPattern
import com.noonsoom.app.ui.common.OrganicPillChip
import com.noonsoom.app.ui.common.descRes
import com.noonsoom.app.ui.common.nameRes
import com.noonsoom.app.ui.exercise.ExerciseSessionViewModel
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class TrailPoint(val nx: Float, val ny: Float, val scale: Float)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PursuitSaccadeScreen(
    onBack: () -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val durationSec = config.pursuitDurationSeconds
    val comboOrder = remember(config.comboPursuitPatterns) {
        PursuitPattern.basePatterns.filter { it in config.comboPursuitPatterns }
            .ifEmpty { PursuitPattern.basePatterns }
    }

    var selectedPattern by remember { mutableStateOf(PursuitPattern.COMBO) }
    var activeSubPattern by remember { mutableStateOf(comboOrder.first()) }
    var isRunning by remember { mutableStateOf(false) }
    var isDone by remember { mutableStateOf(false) }

    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var normX by remember { mutableFloatStateOf(0f) } // -1f .. 1f
    var normY by remember { mutableFloatStateOf(0f) } // -1f .. 1f
    var targetScale by remember { mutableFloatStateOf(1f) }
    var lastJumpBucket by remember { mutableIntStateOf(-1) }
    val trail = remember { mutableStateListOf<TrailPoint>() }

    // 운동 진행 중 화면 자동 꺼짐 방지
    val view = LocalView.current
    DisposableEffect(view, isRunning) {
        view.keepScreenOn = isRunning
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(isRunning, selectedPattern, comboOrder) {
        if (!isRunning) return@LaunchedEffect
        isDone = false
        elapsedSec = 0f
        lastJumpBucket = -1
        trail.clear()

        val sequence = if (selectedPattern == PursuitPattern.COMBO) {
            comboOrder
        } else {
            listOf(selectedPattern)
        }
        val segmentSec = durationSec.toFloat() / sequence.size.coerceAtLeast(1)
        var lastSegmentIdx = 0
        var frameCounter = 0
        activeSubPattern = sequence.first()

        val startNanos = withFrameNanos { it }
        while (isRunning) {
            val nowNanos = withFrameNanos { it }
            val t = (nowNanos - startNanos) / 1_000_000_000f
            elapsedSec = t

            if (t >= durationSec) {
                isRunning = false
                isDone = true
                viewModel.haptic.pulseComplete()
                viewModel.sound.playCompleteCue()
                viewModel.saveSession(
                    type = ExerciseType.PURSUIT_SACCADE,
                    durationSeconds = durationSec,
                    primaryMetric = 100f,
                    detailJson = """{"pattern":"${selectedPattern.name}"}"""
                )
                break
            }

            val segIdx = (t / segmentSec).toInt().coerceIn(0, sequence.lastIndex)
            if (segIdx != lastSegmentIdx) {
                lastSegmentIdx = segIdx
                activeSubPattern = sequence[segIdx]
                trail.clear()
                lastJumpBucket = -1
                viewModel.haptic.pulseSingle()
            }
            val currentPattern = sequence[segIdx]
            val localT = t - segIdx * segmentSec

            // 4종 궤적 수식
            when (currentPattern) {
                PursuitPattern.LEMNISCATE -> {
                    val omega = localT * 1.4f
                    normX = sin(omega)
                    normY = sin(omega) * cos(omega) * 1.6f
                    targetScale = 1f
                }
                PursuitPattern.LISSAJOUS -> {
                    val omega = localT * 0.95f
                    normX = sin(3f * omega)
                    normY = sin(2f * omega)
                    targetScale = 1f
                }
                PursuitPattern.SPIRAL -> {
                    val r = 0.2f + 0.8f * (0.5f + 0.5f * sin(localT * 0.8f))
                    val theta = localT * 2.8f
                    normX = r * cos(theta)
                    normY = r * sin(theta)
                    targetScale = 0.7f + 0.6f * r
                }
                PursuitPattern.SACCADE -> {
                    val bucket = (localT / 1.1f).toInt()
                    if (bucket != lastJumpBucket) {
                        lastJumpBucket = bucket
                        trail.clear()
                        normX = Random.nextFloat() * 1.8f - 0.9f
                        normY = Random.nextFloat() * 1.6f - 0.8f
                    }
                    targetScale = 1f
                }
                PursuitPattern.COMBO -> Unit
            }

            // 부드러운 타깃 잔상(트레일) 기록 (2프레임 간격, 고속 도약 제외)
            frameCounter++
            if (currentPattern != PursuitPattern.SACCADE && frameCounter % 2 == 0) {
                trail.add(TrailPoint(normX, normY, targetScale))
                if (trail.size > 14) {
                    trail.removeAt(0)
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (!isRunning && !isDone) {
            // 모드 선택 화면
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                    Text(
                        text = stringResource(R.string.ex_pursuit_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(R.string.pursuit_guide),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PursuitPattern.entries.forEach { pattern ->
                        OrganicPillChip(
                            label = stringResource(pattern.nameRes()),
                            selected = selectedPattern == pattern,
                            onClick = { selectedPattern = pattern }
                        )
                    }
                }
                val comboSubtitle = if (selectedPattern == PursuitPattern.COMBO) {
                    comboOrder.map { stringResource(it.nameRes()) }.joinToString(" → ")
                } else {
                    stringResource(selectedPattern.descRes())
                }
                Text(
                    text = comboSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = { isRunning = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape
                ) {
                    Text(stringResource(R.string.pursuit_start_btn, durationSec), fontWeight = FontWeight.Bold)
                }
            }
        } else if (isDone) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.pursuit_done_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(stringResource(R.string.pursuit_done_pattern, stringResource(selectedPattern.nameRes())))
                        Text(stringResource(R.string.unit_sec, durationSec))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = { isRunning = true }, shape = CircleShape) {
                                Text(stringResource(R.string.common_retry))
                            }
                            Button(onClick = onBack, shape = CircleShape) {
                                Text(stringResource(R.string.common_exit))
                            }
                        }
                    }
                }
            }
        } else {
            // 운동 실행 Canvas (은은한 트레일 잔상 포함)
            val targetColor = MaterialTheme.colorScheme.primary
            val ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padX = size.width * 0.10f
                    val padY = size.height * 0.16f
                    val halfW = size.width / 2f - padX
                    val halfH = size.height / 2f - padY

                    // 은은한 잔상 트레일 렌더링
                    val trailCount = trail.size
                    trail.forEachIndexed { idx, pt ->
                        val ratio = (idx + 1).toFloat() / (trailCount + 1)
                        val tx = size.width / 2f + pt.nx * halfW
                        val ty = size.height / 2f + pt.ny * halfH
                        drawCircle(
                            color = targetColor.copy(alpha = 0.26f * ratio * ratio),
                            radius = 30f * pt.scale * (0.35f + 0.55f * ratio),
                            center = Offset(tx, ty)
                        )
                    }

                    val cx = size.width / 2f + normX * halfW
                    val cy = size.height / 2f + normY * halfH
                    val radius = 34f * targetScale

                    drawCircle(ringColor, radius = radius * 1.55f, center = Offset(cx, cy))
                    drawCircle(targetColor, radius = radius, center = Offset(cx, cy))
                }

                // 상단 진행 정보 및 나가기 버튼
                val headerLabel = if (selectedPattern == PursuitPattern.COMBO) {
                    "${stringResource(R.string.pattern_combo)} · ${stringResource(activeSubPattern.nameRes())}"
                } else {
                    stringResource(selectedPattern.nameRes())
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        isRunning = false
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_exit))
                    }
                    Text(
                        text = "$headerLabel · ${stringResource(R.string.unit_sec, (durationSec - elapsedSec).toInt().coerceAtLeast(0))}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}
