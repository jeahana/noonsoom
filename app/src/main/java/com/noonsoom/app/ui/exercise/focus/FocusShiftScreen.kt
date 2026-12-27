package com.noonsoom.app.ui.exercise.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.exercise.ExerciseSessionViewModel
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private enum class LandoltDirection(val startAngleDeg: Float) {
    RIGHT(22f),
    DOWN(112f),
    LEFT(202f),
    UP(292f)
}

private enum class FocusPhase { NEAR, FAR, DONE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusShiftScreen(
    onBack: () -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val totalSets = config.focusShiftSets
    val nearHitsRequired = 2
    val farDurationSec = 5

    var currentSet by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(FocusPhase.NEAR) }
    var nearHitsInSet by remember { mutableIntStateOf(0) }
    var remainingSec by remember { mutableIntStateOf(farDurationSec) }

    var targetDirection by remember { mutableStateOf(LandoltDirection.entries.random()) }
    val sessionStartMs = remember { System.currentTimeMillis() }
    var ringShownAtMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var totalAnswers by remember { mutableIntStateOf(0) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var totalResponseMs by remember { mutableLongStateOf(0L) }
    var wrongHint by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    // 운동 진행 중 화면 자동 꺼짐 방지
    val view = LocalView.current
    DisposableEffect(view, phase) {
        view.keepScreenOn = phase != FocusPhase.DONE
        onDispose { view.keepScreenOn = false }
    }

    fun handleRingTap(tapOffset: Offset, boxWidth: Float, boxHeight: Float) {
        if (phase != FocusPhase.NEAR) return
        val dx = tapOffset.x - boxWidth / 2f
        val dy = tapOffset.y - boxHeight / 2f
        val chosen = if (abs(dx) >= abs(dy)) {
            if (dx >= 0f) LandoltDirection.RIGHT else LandoltDirection.LEFT
        } else {
            if (dy >= 0f) LandoltDirection.DOWN else LandoltDirection.UP
        }

        val now = System.currentTimeMillis()
        totalAnswers++
        totalResponseMs += (now - ringShownAtMs).coerceIn(50L, 15000L)

        if (chosen == targetDirection) {
            correctAnswers++
            wrongHint = false
            viewModel.haptic.pulseSingle()
            nearHitsInSet++
            if (nearHitsInSet >= nearHitsRequired) {
                phase = FocusPhase.FAR
            } else {
                val nextChoices = LandoltDirection.entries.filter { it != targetDirection }
                targetDirection = nextChoices[Random.nextInt(nextChoices.size)]
                ringShownAtMs = now
            }
        } else {
            wrongHint = true
        }
    }

    LaunchedEffect(currentSet, phase) {
        when (phase) {
            FocusPhase.DONE -> {
                if (!saved) {
                    saved = true
                    val accuracy = if (totalAnswers > 0) (correctAnswers * 100f / totalAnswers) else 100f
                    val avgMs = if (totalAnswers > 0) (totalResponseMs / totalAnswers) else 0L
                    val elapsedSec = ((System.currentTimeMillis() - sessionStartMs) / 1000L).toInt().coerceAtLeast(1)
                    viewModel.haptic.pulseComplete()
                    viewModel.sound.playCompleteCue()
                    viewModel.saveSession(
                        type = ExerciseType.FOCUS_SHIFT,
                        durationSeconds = elapsedSec,
                        primaryMetric = accuracy,
                        detailJson = """{"correct":$correctAnswers,"total":$totalAnswers,"avgResponseMs":$avgMs}"""
                    )
                }
            }

            FocusPhase.NEAR -> {
                nearHitsInSet = 0
                wrongHint = false
                ringShownAtMs = System.currentTimeMillis()
                if (currentSet > 1) {
                    val nextChoices = LandoltDirection.entries.filter { it != targetDirection }
                    targetDirection = nextChoices[Random.nextInt(nextChoices.size)]
                }
            }

            FocusPhase.FAR -> {
                viewModel.haptic.pulsePhaseTransition()
                viewModel.sound.playSoftLowCue()
                remainingSec = farDurationSec
                while (remainingSec > 0) {
                    delay(1000L)
                    remainingSec--
                }
                if (currentSet < totalSets) {
                    // 원거리 종료 시 부드러운 높은 톤 + 짧은 진동으로 화면 복귀 안내
                    viewModel.haptic.pulseSingle()
                    viewModel.sound.playSoftHighCue()
                    currentSet++
                    phase = FocusPhase.NEAR
                } else {
                    phase = FocusPhase.DONE
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ex_focus_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val totalSteps = totalSets * 2
            val completedSteps = ((currentSet - 1) * 2) + if (phase == FocusPhase.FAR) 1 else if (phase == FocusPhase.DONE) 2 else 0
            LinearProgressIndicator(
                progress = { (completedSteps.toFloat() / totalSteps).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )

            if (phase == FocusPhase.DONE) {
                val accuracy = if (totalAnswers > 0) (correctAnswers * 100f / totalAnswers).toInt() else 100
                val avgMs = if (totalAnswers > 0) (totalResponseMs / totalAnswers) else 0L
                Spacer(modifier = Modifier.weight(1f))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(stringResource(R.string.focus_done_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.focus_done_acc, accuracy, correctAnswers, totalAnswers))
                        Text(stringResource(R.string.focus_done_avg, avgMs), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.common_done_back))
                }
            } else {
                Text(
                    text = if (phase == FocusPhase.NEAR) {
                        stringResource(R.string.focus_set_near, currentSet, totalSets)
                    } else {
                        stringResource(R.string.focus_set_far, currentSet, totalSets)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (phase == FocusPhase.NEAR) {
                    Text(
                        text = if (wrongHint) {
                            stringResource(R.string.focus_tap_retry, nearHitsInSet + 1, nearHitsRequired)
                        } else {
                            stringResource(R.string.focus_tap_open, nearHitsInSet + 1, nearHitsRequired)
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (wrongHint) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.focus_tap_hint, nearHitsRequired, farDurationSec),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val ringColor = MaterialTheme.colorScheme.onBackground
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .pointerInput(targetDirection) {
                                detectTapGestures { offset ->
                                    handleRingTap(
                                        tapOffset = offset,
                                        boxWidth = size.width.toFloat(),
                                        boxHeight = size.height.toFloat()
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(180.dp)) {
                            val strokePx = size.minDimension * 0.16f
                            val inset = strokePx / 2f
                            drawArc(
                                color = ringColor,
                                startAngle = targetDirection.startAngleDeg,
                                sweepAngle = 316f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - strokePx, size.height - strokePx),
                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.focus_sec_left, remainingSec),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.focus_far_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.focus_far_desc),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
