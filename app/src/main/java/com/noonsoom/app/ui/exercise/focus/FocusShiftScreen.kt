package com.noonsoom.app.ui.exercise.focus

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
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
    val totalSets = 6
    val phaseDurationSec = 15

    var currentSet by remember { mutableIntStateOf(1) }
    var phase by remember { mutableStateOf(FocusPhase.NEAR) }
    var remainingSec by remember { mutableIntStateOf(phaseDurationSec) }

    var targetDirection by remember { mutableStateOf(LandoltDirection.entries.random()) }
    var ringShownAtMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var totalAnswers by remember { mutableIntStateOf(0) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var totalResponseMs by remember { mutableLongStateOf(0L) }
    var saved by remember { mutableStateOf(false) }

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    fun submitAnswer(chosen: LandoltDirection) {
        if (phase != FocusPhase.NEAR) return
        val now = System.currentTimeMillis()
        totalAnswers++
        totalResponseMs += (now - ringShownAtMs).coerceIn(50L, 15000L)
        if (chosen == targetDirection) {
            correctAnswers++
            viewModel.haptic.pulseSingle()
        }
        val nextChoices = LandoltDirection.entries.filter { it != targetDirection }
        targetDirection = nextChoices[Random.nextInt(nextChoices.size)]
        ringShownAtMs = now
    }

    LaunchedEffect(currentSet, phase) {
        if (phase == FocusPhase.DONE) {
            if (!saved) {
                saved = true
                val accuracy = if (totalAnswers > 0) (correctAnswers * 100f / totalAnswers) else 100f
                val avgMs = if (totalAnswers > 0) (totalResponseMs / totalAnswers) else 0L
                viewModel.haptic.pulseComplete()
                viewModel.sound.playCompleteCue()
                viewModel.saveSession(
                    type = ExerciseType.FOCUS_SHIFT,
                    durationSeconds = totalSets * phaseDurationSec * 2,
                    primaryMetric = accuracy,
                    detailJson = """{"correct":$correctAnswers,"total":$totalAnswers,"avgResponseMs":$avgMs}"""
                )
            }
            return@LaunchedEffect
        }

        if (phase == FocusPhase.FAR) {
            viewModel.haptic.pulsePhaseTransition()
            viewModel.sound.playFarCue()
        } else {
            ringShownAtMs = System.currentTimeMillis()
            if (currentSet > 1) {
                viewModel.haptic.pulsePhaseTransition()
                viewModel.sound.playNearCue()
            }
        }

        remainingSec = phaseDurationSec
        while (remainingSec > 0) {
            delay(1000L)
            remainingSec--
        }

        if (phase == FocusPhase.NEAR) {
            phase = FocusPhase.FAR
        } else {
            if (currentSet < totalSets) {
                currentSet++
                phase = FocusPhase.NEAR
            } else {
                phase = FocusPhase.DONE
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("원근 교대 초점 훈련") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "뒤로")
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
                        Text("훈련 완료!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("정답률 $accuracy% ($correctAnswers / $totalAnswers)")
                        Text("평균 응답 시간 ${avgMs}ms", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("돌아가기")
                }
            } else {
                Text(
                    text = "세트 $currentSet / $totalSets · ${if (phase == FocusPhase.NEAR) "근거리 집중" else "원거리 휴식 (6m 이상)"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${remainingSec}초 남음",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                if (phase == FocusPhase.NEAR) {
                    Text(
                        text = "란돌트 고리(C)의 열린 방향을 스와이프하거나 버튼으로 선택하세요",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val ringColor = MaterialTheme.colorScheme.onBackground
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = {
                                        dragAccumX = 0f
                                        dragAccumY = 0f
                                    },
                                    onDrag = { _, dragAmount ->
                                        dragAccumX += dragAmount.x
                                        dragAccumY += dragAmount.y
                                    },
                                    onDragEnd = {
                                        val threshold = 40f
                                        if (abs(dragAccumX) > abs(dragAccumY) && abs(dragAccumX) > threshold) {
                                            submitAnswer(if (dragAccumX > 0) LandoltDirection.RIGHT else LandoltDirection.LEFT)
                                        } else if (abs(dragAccumY) > threshold) {
                                            submitAnswer(if (dragAccumY > 0) LandoltDirection.DOWN else LandoltDirection.UP)
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(160.dp)) {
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

                    // 4방향 패드
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FilledTonalIconButton(onClick = { submitAnswer(LandoltDirection.UP) }) {
                            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "위")
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(48.dp)) {
                            FilledTonalIconButton(onClick = { submitAnswer(LandoltDirection.LEFT) }) {
                                Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "왼쪽")
                            }
                            FilledTonalIconButton(onClick = { submitAnswer(LandoltDirection.RIGHT) }) {
                                Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "오른쪽")
                            }
                        }
                        FilledTonalIconButton(onClick = { submitAnswer(LandoltDirection.DOWN) }) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "아래")
                        }
                    }
                } else {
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
                                text = "멀리 6m 이상 바라보세요",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "화면을 보지 않으셔도 됩니다.\n진동과 소리가 울리면 다시 화면을 봐주세요.",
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
