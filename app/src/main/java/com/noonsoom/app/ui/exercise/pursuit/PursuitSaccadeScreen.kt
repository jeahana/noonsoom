package com.noonsoom.app.ui.exercise.pursuit

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.core.model.PursuitPattern
import com.noonsoom.app.ui.common.descRes
import com.noonsoom.app.ui.common.findActivity
import com.noonsoom.app.ui.common.nameRes
import com.noonsoom.app.ui.exercise.ExerciseSessionViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun PursuitSaccadeScreen(
    onBack: () -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    // 가로 모드 전환 및 종료 시 원복
    DisposableEffect(activity) {
        val original = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = original
        }
    }

    val config by viewModel.config.collectAsStateWithLifecycle()
    val durationSec = config.pursuitDurationSeconds
    var selectedPattern by remember { mutableStateOf(PursuitPattern.LEMNISCATE) }
    var isRunning by remember { mutableStateOf(false) }
    var isDone by remember { mutableStateOf(false) }

    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var normX by remember { mutableFloatStateOf(0f) } // -1f .. 1f
    var normY by remember { mutableFloatStateOf(0f) } // -1f .. 1f
    var targetScale by remember { mutableFloatStateOf(1f) }

    // 순간 숫자 포착 상태
    var flashNumber by remember { mutableStateOf<Int?>(null) }
    var flashStartMs by remember { mutableLongStateOf(0L) }
    var nextFlashAtSec by remember { mutableFloatStateOf(3.5f) }
    var totalFlashes by remember { mutableIntStateOf(0) }
    var caughtFlashes by remember { mutableIntStateOf(0) }
    var reactionSumMs by remember { mutableLongStateOf(0L) }
    var lastJumpBucket by remember { mutableIntStateOf(-1) }

    LaunchedEffect(isRunning, selectedPattern) {
        if (!isRunning) return@LaunchedEffect
        isDone = false
        elapsedSec = 0f
        totalFlashes = 0
        caughtFlashes = 0
        reactionSumMs = 0L
        flashNumber = null
        nextFlashAtSec = 3.0f
        lastJumpBucket = -1

        val startNanos = withFrameNanos { it }
        while (isRunning) {
            val nowNanos = withFrameNanos { it }
            val t = (nowNanos - startNanos) / 1_000_000_000f
            elapsedSec = t

            if (t >= durationSec) {
                isRunning = false
                isDone = true
                val avgMs = if (caughtFlashes > 0) (reactionSumMs.toFloat() / caughtFlashes) else 0f
                val catchRate = if (totalFlashes > 0) (caughtFlashes * 100 / totalFlashes) else 100
                viewModel.haptic.pulseComplete()
                viewModel.sound.playCompleteCue()
                viewModel.saveSession(
                    type = ExerciseType.PURSUIT_SACCADE,
                    durationSeconds = durationSec,
                    primaryMetric = avgMs,
                    detailJson = """{"pattern":"${selectedPattern.name}","catchRate":$catchRate,"caught":$caughtFlashes,"total":$totalFlashes}"""
                )
                break
            }

            // 4종 궤적 수식
            when (selectedPattern) {
                PursuitPattern.LEMNISCATE -> {
                    val omega = t * 1.4f
                    normX = sin(omega)
                    normY = sin(omega) * cos(omega) * 1.6f
                    targetScale = 1f
                }
                PursuitPattern.LISSAJOUS -> {
                    val omega = t * 0.95f
                    normX = sin(3f * omega)
                    normY = sin(2f * omega)
                    targetScale = 1f
                }
                PursuitPattern.SPIRAL -> {
                    val r = 0.2f + 0.8f * (0.5f + 0.5f * sin(t * 0.8f))
                    val theta = t * 2.8f
                    normX = r * cos(theta)
                    normY = r * sin(theta)
                    targetScale = 0.7f + 0.6f * r
                }
                PursuitPattern.SACCADE -> {
                    val bucket = (t / 1.1f).toInt()
                    if (bucket != lastJumpBucket) {
                        lastJumpBucket = bucket
                        normX = Random.nextFloat() * 1.8f - 0.9f
                        normY = Random.nextFloat() * 1.6f - 0.8f
                    }
                    targetScale = 1f
                }
            }

            // 불규칙 순간 숫자 표시 (1~9, 1.1초 유지)
            if (flashNumber == null && t >= nextFlashAtSec && t < durationSec - 2f) {
                flashNumber = Random.nextInt(1, 10)
                flashStartMs = System.currentTimeMillis()
                totalFlashes++
                nextFlashAtSec = t + 3.2f + Random.nextFloat() * 3.0f
            } else if (flashNumber != null && System.currentTimeMillis() - flashStartMs > 1100L) {
                flashNumber = null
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
                        text = stringResource(R.string.pursuit_landscape_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = stringResource(R.string.pursuit_guide),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PursuitPattern.entries.forEach { pattern ->
                        FilterChip(
                            selected = selectedPattern == pattern,
                            onClick = { selectedPattern = pattern },
                            label = { Text(stringResource(pattern.nameRes())) }
                        )
                    }
                }
                Text(
                    text = stringResource(selectedPattern.descRes()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = { isRunning = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.pursuit_start_btn, durationSec))
                }
            }
        } else if (isDone) {
            val avgMs = if (caughtFlashes > 0) (reactionSumMs / caughtFlashes) else 0L
            val catchRate = if (totalFlashes > 0) (caughtFlashes * 100 / totalFlashes) else 100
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(stringResource(R.string.pursuit_done_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.pursuit_done_pattern, stringResource(selectedPattern.nameRes())))
                        Text(stringResource(R.string.pursuit_done_catch, catchRate, caughtFlashes, totalFlashes))
                        Text(stringResource(R.string.pursuit_done_reaction, avgMs))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = { isRunning = true }) { Text(stringResource(R.string.common_retry)) }
                            Button(onClick = onBack) { Text(stringResource(R.string.common_exit)) }
                        }
                    }
                }
            }
        } else {
            // 운동 실행 Canvas
            val targetColor = MaterialTheme.colorScheme.primary
            val ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (flashNumber != null) {
                            val reaction = (System.currentTimeMillis() - flashStartMs).coerceIn(50L, 2000L)
                            reactionSumMs += reaction
                            caughtFlashes++
                            flashNumber = null
                            viewModel.haptic.pulseSingle()
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val padX = size.width * 0.10f
                    val padY = size.height * 0.16f
                    val cx = size.width / 2f + normX * (size.width / 2f - padX)
                    val cy = size.height / 2f + normY * (size.height / 2f - padY)
                    val radius = 34f * targetScale

                    drawCircle(ringColor, radius = radius * 1.55f, center = Offset(cx, cy))
                    drawCircle(targetColor, radius = radius, center = Offset(cx, cy))

                    flashNumber?.let { num ->
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.BLACK
                            textSize = radius * 1.2f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isFakeBoldText = true
                            isAntiAlias = true
                        }
                        drawContext.canvas.nativeCanvas.drawText(
                            num.toString(),
                            cx,
                            cy - (paint.descent() + paint.ascent()) / 2f,
                            paint
                        )
                    }
                }

                // 상단 진행 정보 및 나가기 버튼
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
                        text = "${stringResource(selectedPattern.nameRes())} · ${stringResource(R.string.unit_sec, (durationSec - elapsedSec).toInt().coerceAtLeast(0))}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}
