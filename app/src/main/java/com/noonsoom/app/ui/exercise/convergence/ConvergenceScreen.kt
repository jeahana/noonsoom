package com.noonsoom.app.ui.exercise.convergence

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.exercise.ExerciseSessionViewModel
import kotlinx.coroutines.delay

private enum class ConvergencePhase { INTRO, PULL_IN, HOLD, PUSH_OUT, DONE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvergenceScreen(
    onBack: () -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val totalSets = 5 // 5세트 × (당기기 4초 + 유지 2초 + 밀기 4초) = 50초
    val totalDurationSec = totalSets * 10

    var phase by remember { mutableStateOf(ConvergencePhase.INTRO) }
    var runId by remember { mutableIntStateOf(0) }
    var currentSet by remember { mutableIntStateOf(0) }
    val scaleAnim = remember { Animatable(0.45f) } // 0.45(멀리) <-> 1.0(가까이)

    val isRunning = phase == ConvergencePhase.PULL_IN || phase == ConvergencePhase.HOLD || phase == ConvergencePhase.PUSH_OUT

    val view = LocalView.current
    DisposableEffect(view, isRunning) {
        view.keepScreenOn = isRunning
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(runId) {
        if (runId == 0) return@LaunchedEffect
        scaleAnim.snapTo(0.45f)
        for (set in 1..totalSets) {
            currentSet = set
            // 1. 천천히 코앞으로 당기기 (4초)
            phase = ConvergencePhase.PULL_IN
            viewModel.haptic.pulseSingle()
            viewModel.sound.playSoftLowCue()
            scaleAnim.animateTo(1.0f, tween(4000, easing = LinearEasing))

            // 2. 초점 유지 (2초)
            phase = ConvergencePhase.HOLD
            viewModel.haptic.pulseSingle()
            delay(2000L)

            // 3. 팔 길이만큼 멀리 밀기 (4초)
            phase = ConvergencePhase.PUSH_OUT
            viewModel.haptic.pulseSingle()
            viewModel.sound.playSoftHighCue()
            scaleAnim.animateTo(0.45f, tween(4000, easing = LinearEasing))
        }

        phase = ConvergencePhase.DONE
        viewModel.haptic.pulseComplete()
        viewModel.sound.playCompleteCue()
        viewModel.saveSession(
            type = ExerciseType.CONVERGENCE,
            durationSeconds = totalDurationSec,
            primaryMetric = 100f,
            detailJson = """{"sets":$totalSets}"""
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ex_convergence_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { padding ->
        when (phase) {
            ConvergencePhase.INTRO -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 수정된 컨셉 1: 팔밍과 통일된 3개 가로 미니 패널 플랫 인물 일러스트
                    ConvergenceConcept1Illustration(modifier = Modifier.fillMaxWidth())

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ConvergenceStepRow("1", stringResource(R.string.convergence_step_1))
                        ConvergenceStepRow("2", stringResource(R.string.convergence_step_2))
                        ConvergenceStepRow("3", stringResource(R.string.convergence_step_3))
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            currentSet = 1
                            phase = ConvergencePhase.PULL_IN
                            runId++
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = CircleShape
                    ) {
                        Text(stringResource(R.string.common_start), fontWeight = FontWeight.Bold)
                    }
                }
            }

            ConvergencePhase.DONE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.convergence_done_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.convergence_done_sub),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = {
                                        currentSet = 1
                                        phase = ConvergencePhase.PULL_IN
                                        runId++
                                    },
                                    shape = CircleShape
                                ) {
                                    Text(stringResource(R.string.common_retry))
                                }
                                Button(onClick = onBack, shape = CircleShape) {
                                    Text(stringResource(R.string.common_exit))
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val primary = MaterialTheme.colorScheme.primary
                val accent = MaterialTheme.colorScheme.tertiary
                val statusLabel = when (phase) {
                    ConvergencePhase.PULL_IN -> stringResource(R.string.convergence_phase_pull)
                    ConvergencePhase.HOLD -> stringResource(R.string.convergence_phase_hold)
                    ConvergencePhase.PUSH_OUT -> stringResource(R.string.convergence_phase_push)
                    else -> ""
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { (currentSet.toFloat() / totalSets).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = stringResource(R.string.breathe_cycle, currentSet.coerceAtLeast(1), totalSets),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = primary
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // 중앙 고대비 폭주 초점 타깃 (거리감에 맞춰 외곽 링 확장/축소)
                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val outerR = (size.minDimension / 2f) * scaleAnim.value
                            drawCircle(color = primary.copy(alpha = 0.16f), radius = outerR, center = center)
                            drawCircle(
                                color = primary,
                                radius = outerR * 0.65f,
                                center = center,
                                style = Stroke(width = 5f)
                            )
                            // 중앙 고정 초점 십자 + 점
                            drawLine(
                                color = accent,
                                start = Offset(center.x - 18f, center.y),
                                end = Offset(center.x + 18f, center.y),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = accent,
                                start = Offset(center.x, center.y - 18f),
                                end = Offset(center.x, center.y + 18f),
                                strokeWidth = 4f,
                                cap = StrokeCap.Round
                            )
                            drawCircle(color = accent, radius = 8f, center = center)
                        }
                    }

                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ConvergenceConcept1Illustration(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ConvergenceMiniPanel(
            drawableRes = R.drawable.ill_convergence_step1,
            topBadge = stringResource(R.string.convergence_badge_1),
            bottomLabel = stringResource(R.string.convergence_card_1),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        ConvergenceMiniPanel(
            drawableRes = R.drawable.ill_convergence_step2,
            topBadge = stringResource(R.string.convergence_badge_2),
            bottomLabel = stringResource(R.string.convergence_card_2),
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
        ConvergenceMiniPanel(
            drawableRes = R.drawable.ill_convergence_step3,
            topBadge = stringResource(R.string.convergence_badge_3),
            bottomLabel = stringResource(R.string.convergence_card_3),
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ConvergenceMiniPanel(
    drawableRes: Int,
    topBadge: String,
    bottomLabel: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(216.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = topBadge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1
            )
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = bottomLabel,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            Text(
                text = bottomLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ConvergenceStepRow(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
