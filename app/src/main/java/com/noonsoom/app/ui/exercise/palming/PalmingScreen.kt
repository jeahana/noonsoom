package com.noonsoom.app.ui.exercise.palming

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
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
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

private enum class PalmingPhase { INTRO, WARM_HANDS, INHALE, EXHALE, DONE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PalmingScreen(
    onBack: () -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val warmSec = 5
    val breathCycles = 5 // 5회 × (4초 들숨 + 4초 날숨) = 40초, 총 45초
    val totalDurationSec = warmSec + breathCycles * 8

    var phase by remember { mutableStateOf(PalmingPhase.INTRO) }
    var runId by remember { mutableIntStateOf(0) }
    var remainingSec by remember { mutableIntStateOf(totalDurationSec) }
    var currentCycle by remember { mutableIntStateOf(0) }
    val ringAnim = remember { Animatable(0.65f) }

    val isRunning = phase == PalmingPhase.WARM_HANDS || phase == PalmingPhase.INHALE || phase == PalmingPhase.EXHALE
    val isDarkRest = phase == PalmingPhase.INHALE || phase == PalmingPhase.EXHALE

    val view = LocalView.current
    DisposableEffect(view, isRunning) {
        view.keepScreenOn = isRunning
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(runId) {
        if (runId == 0) return@LaunchedEffect
        remainingSec = totalDurationSec
        currentCycle = 0
        ringAnim.snapTo(0.65f)

        // 1단계: 5초 양손 비비기
        phase = PalmingPhase.WARM_HANDS
        viewModel.haptic.pulseSingle()
        viewModel.sound.playSoftLowCue()
        repeat(warmSec) {
            delay(1000L)
            remainingSec = (remainingSec - 1).coerceAtLeast(0)
        }

        // 2단계: 암실 호흡 5회 (들숨 4초 / 날숨 4초)
        for (cycle in 1..breathCycles) {
            currentCycle = cycle
            phase = PalmingPhase.INHALE
            viewModel.haptic.pulseSingle()
            viewModel.sound.playSoftLowCue()
            ringAnim.animateTo(1.0f, tween(4000, easing = LinearEasing))
            remainingSec = (remainingSec - 4).coerceAtLeast(0)

            phase = PalmingPhase.EXHALE
            viewModel.haptic.pulseSingle()
            viewModel.sound.playSoftHighCue()
            ringAnim.animateTo(0.65f, tween(4000, easing = LinearEasing))
            remainingSec = (remainingSec - 4).coerceAtLeast(0)
        }

        phase = PalmingPhase.DONE
        viewModel.haptic.pulseComplete()
        viewModel.sound.playCompleteCue()
        viewModel.saveSession(
            type = ExerciseType.PALMING,
            durationSeconds = totalDurationSec,
            primaryMetric = 100f,
            detailJson = """{"cycles":$breathCycles}"""
        )
    }

    val containerBg = if (isDarkRest) Color(0xFF050807) else MaterialTheme.colorScheme.background

    Scaffold(
        containerColor = containerBg,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.ex_palming_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = containerBg
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.common_back))
                    }
                }
            )
        }
    ) { padding ->
        when (phase) {
            PalmingPhase.INTRO -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 컨셉 2: 3개 가로 미니 패널 플랫 인물 일러스트
                    PalmingConcept2Illustration(modifier = Modifier.fillMaxWidth())

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GuideStepRow("1", stringResource(R.string.palming_step_1))
                        GuideStepRow("2", stringResource(R.string.palming_step_2))
                        GuideStepRow("3", stringResource(R.string.palming_step_3))
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            phase = PalmingPhase.WARM_HANDS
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

            PalmingPhase.DONE -> {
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
                                text = stringResource(R.string.palming_done_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.palming_done_sub),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = {
                                        phase = PalmingPhase.WARM_HANDS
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
                val ringColor = MaterialTheme.colorScheme.primary
                val progress = ((totalDurationSec - remainingSec).toFloat() / totalDurationSec).coerceIn(0f, 1f)
                val statusLabel = when (phase) {
                    PalmingPhase.WARM_HANDS -> stringResource(R.string.palming_phase_warm)
                    PalmingPhase.INHALE -> stringResource(R.string.palming_phase_inhale)
                    PalmingPhase.EXHALE -> stringResource(R.string.palming_phase_exhale)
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
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Box(
                        modifier = Modifier.size(220.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxR = size.minDimension / 2f
                            val alpha = if (isDarkRest) 0.14f else 0.24f
                            drawCircle(color = ringColor.copy(alpha = alpha), radius = maxR * ringAnim.value)
                            drawCircle(color = ringColor.copy(alpha = alpha * 1.6f), radius = maxR * (ringAnim.value * 0.65f))
                        }
                        Text(
                            text = stringResource(R.string.unit_sec, remainingSec),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = if (isDarkRest) 0.55f else 0.9f)
                        )
                    }

                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = if (isDarkRest) 0.65f else 0.95f),
                        textAlign = TextAlign.Center
                    )

                    if (currentCycle > 0) {
                        Text(
                            text = stringResource(R.string.breathe_cycle, currentCycle, breathCycles),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PalmingConcept2Illustration(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PalmingMiniPanel(
            drawableRes = R.drawable.ill_palming_step1,
            label = stringResource(R.string.palming_card_1),
            labelColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f)
        )
        PalmingMiniPanel(
            drawableRes = R.drawable.ill_palming_step2,
            label = stringResource(R.string.palming_card_2),
            labelColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        PalmingMiniPanel(
            drawableRes = R.drawable.ill_palming_step3,
            label = stringResource(R.string.palming_card_3),
            labelColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PalmingMiniPanel(
    drawableRes: Int,
    label: String,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(210.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = labelColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GuideStepRow(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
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
