package com.noonsoom.app.ui.exercise.breathe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.ui.exercise.ExerciseSessionViewModel
import com.noonsoom.app.ui.overlay.AnimalCharacterCanvas
import kotlinx.coroutines.delay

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
    var guideText by remember { mutableStateOf("편안하게 숨을 내쉬며 준비하세요") }
    var isDone by remember { mutableStateOf(false) }

    val blinkAnim = remember { Animatable(0f) }

    LaunchedEffect(durationSec) {
        delay(800L)
        for (cycle in 1..totalCycles) {
            currentCycle = cycle
            // 눈 꼭 감기 (2초)
            guideText = "눈을 지그시 꼭 감으세요 (2초)"
            viewModel.haptic.pulseSingle()
            blinkAnim.animateTo(1f, tween(300, easing = LinearEasing))
            delay(1700L)

            // 힘 빼고 뜨기 (2초)
            guideText = "힘을 빼고 부드럽게 뜨세요 (2초)"
            blinkAnim.animateTo(0f, tween(300, easing = LinearEasing))
            delay(1700L)
        }
        isDone = true
        guideText = "${durationSec}초 눈숨 스트레칭 완료!"
        viewModel.haptic.pulseComplete()
        viewModel.sound.playCompleteCue()
        viewModel.saveSession(
            type = ExerciseType.BLINK_BREATHE,
            durationSeconds = durationSec,
            primaryMetric = 100f,
            detailJson = """{"character":"${character.name}","cycles":$totalCycles}"""
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("눈숨 스트레칭 (${durationSec}초)") },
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            LinearProgressIndicator(
                progress = { (currentCycle.toFloat() / totalCycles).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            AnimalCharacterCanvas(
                character = character,
                blinkProgress = blinkAnim.value,
                size = 180.dp
            )

            Text(
                text = guideText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = if (isDone) {
                    "${character.displayName}와 함께 눈이 한결 촉촉해졌어요."
                } else {
                    "반복 $currentCycle / $totalCycles"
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
                        Text("오늘의 눈운동 기록에 저장되었습니다.")
                    }
                }
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                    Text("돌아가기")
                }
            }
        }
    }
}
