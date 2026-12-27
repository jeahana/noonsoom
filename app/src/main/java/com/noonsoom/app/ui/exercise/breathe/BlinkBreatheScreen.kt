package com.noonsoom.app.ui.exercise.breathe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.common.nameRes
import com.noonsoom.app.ui.exercise.ExerciseSessionViewModel
import com.noonsoom.app.ui.overlay.AnimalCharacterCanvas
import kotlinx.coroutines.delay

private enum class BreathePhase { READY, CLOSE, OPEN, DONE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlinkBreatheScreen(
    onBack: () -> Unit,
    viewModel: ExerciseSessionViewModel = hiltViewModel()
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val character = config.animalCharacter
    val durationSec = config.breatheDurationSeconds
    val totalCycles = (durationSec / 4).coerceAtLeast(1)
    var currentCycle by remember { mutableIntStateOf(0) }
    var breathePhase by remember { mutableStateOf(BreathePhase.READY) }

    val blinkAnim = remember { Animatable(0f) }
    val ringAnim = remember { Animatable(0.72f) }
    val isDone = breathePhase == BreathePhase.DONE

    // 운동 진행 중 화면 자동 꺼짐 방지
    val view = LocalView.current
    DisposableEffect(view, isDone) {
        view.keepScreenOn = !isDone
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(durationSec) {
        breathePhase = BreathePhase.READY
        delay(800L)
        for (cycle in 1..totalCycles) {
            currentCycle = cycle
            breathePhase = BreathePhase.CLOSE
            // 눈 감기: 부드러운 낮은 톤 + 짧은 진동
            viewModel.haptic.pulseSingle()
            viewModel.sound.playSoftLowCue()
            blinkAnim.animateTo(1f, tween(300, easing = LinearEasing))
            ringAnim.animateTo(1.0f, tween(1700, easing = LinearEasing))

            breathePhase = BreathePhase.OPEN
            // 눈 뜨기: 부드러운 높은 톤 + 짧은 진동
            viewModel.haptic.pulseSingle()
            viewModel.sound.playSoftHighCue()
            blinkAnim.animateTo(0f, tween(300, easing = LinearEasing))
            ringAnim.animateTo(0.72f, tween(1700, easing = LinearEasing))
        }
        breathePhase = BreathePhase.DONE
        viewModel.haptic.pulseComplete()
        viewModel.sound.playCompleteCue()
        viewModel.saveSession(
            type = ExerciseType.BLINK_BREATHE,
            durationSeconds = durationSec,
            primaryMetric = 100f,
            detailJson = """{"character":"${character.name}","cycles":$totalCycles}"""
        )
    }

    val guideText = when (breathePhase) {
        BreathePhase.READY -> stringResource(R.string.breathe_ready)
        BreathePhase.CLOSE -> stringResource(R.string.breathe_close)
        BreathePhase.OPEN -> stringResource(R.string.breathe_open)
        BreathePhase.DONE -> stringResource(R.string.breathe_done, durationSec)
    }
    val ringColor = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("${stringResource(R.string.ex_breathe_title)} (${stringResource(R.string.unit_sec, durationSec)})")
                },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            LinearProgressIndicator(
                progress = { (currentCycle.toFloat() / totalCycles).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            // 배경 호흡 링 + 동물 캐릭터
            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxRadius = size.minDimension / 2f
                    val outerRadius = maxRadius * ringAnim.value
                    val innerRadius = maxRadius * (0.58f + (ringAnim.value - 0.72f) * 0.6f)
                    drawCircle(
                        color = ringColor.copy(alpha = 0.12f),
                        radius = outerRadius
                    )
                    drawCircle(
                        color = ringColor.copy(alpha = 0.22f),
                        radius = innerRadius
                    )
                }
                AnimalCharacterCanvas(
                    character = character,
                    blinkProgress = blinkAnim.value,
                    size = 164.dp
                )
            }

            Text(
                text = guideText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isDone) {
                    stringResource(R.string.breathe_done_sub, stringResource(character.nameRes()))
                } else {
                    stringResource(R.string.breathe_cycle, currentCycle, totalCycles)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.weight(1f))

            if (isDone) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.breathe_saved))
                    }
                }
                Button(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape
                ) {
                    Text(stringResource(R.string.common_done_back), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
