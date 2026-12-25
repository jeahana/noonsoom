package com.noonsoom.app.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.ui.common.PermissionUtils
import com.noonsoom.app.ui.overlay.AnimalCharacterCanvas

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isBatteryIgnored by remember {
        mutableStateOf(PermissionUtils.isIgnoringBatteryOptimizations(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isBatteryIgnored = PermissionUtils.isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "설정",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // 지금 눈 깜박임 미리보기 버튼
        Button(
            onClick = viewModel::previewOverlay,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.Rounded.Visibility, contentDescription = null)
            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
            Text("지금 눈 깜박임 미리보기", fontWeight = FontWeight.SemiBold)
        }

        // 9종 동물 캐릭터 선택 (3x3 그리드)
        Text(
            text = "동물 캐릭터 (9종)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        AnimalCharacter.entries.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { character ->
                    val selected = config.animalCharacter == character
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setCharacter(character) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimalCharacterCanvas(
                                character = character,
                                blinkProgress = 0f,
                                size = 56.dp
                            )
                            Text(
                                text = character.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 깜박임 주기
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("깜박임 유도 주기", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${config.blinkIntervalMinutes}분",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 5, 10).forEach { min ->
                    FilterChip(
                        selected = config.blinkIntervalMinutes == min,
                        onClick = { viewModel.setBlinkInterval(min) },
                        label = { Text("${min}분") }
                    )
                }
            }
            Slider(
                value = config.blinkIntervalMinutes.toFloat(),
                onValueChange = { viewModel.setBlinkInterval(it.roundToInt()) },
                valueRange = 1f..20f
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("1분", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("10분", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("20분", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // 등장 위치
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("오버레이 등장 방향", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OverlayEdge.entries.forEach { edge ->
                    FilterChip(
                        selected = config.overlayEdge == edge,
                        onClick = { viewModel.setOverlayEdge(edge) },
                        label = { Text(edge.displayName) }
                    )
                }
            }
        }

        // 세로 위치 (위/아래 방향에서는 제외) / 크기 / 투명도 슬라이더
        if (config.overlayEdge != OverlayEdge.TOP && config.overlayEdge != OverlayEdge.BOTTOM) {
            SliderSettingItem(
                label = "세로 위치 (${(config.overlayVerticalPosition * 100).toInt()}%)",
                value = config.overlayVerticalPosition,
                range = 0.2f..0.8f,
                onValueChange = viewModel::setVerticalPosition
            )
        }
        SliderSettingItem(
            label = "캐릭터 크기 (${(config.overlayScale * 100).toInt()}%)",
            value = config.overlayScale,
            range = 0.7f..2.0f,
            onValueChange = viewModel::setScale
        )
        SliderSettingItem(
            label = "투명도 (${(config.overlayAlpha * 100).toInt()}%)",
            value = config.overlayAlpha,
            range = 0.4f..1.0f,
            onValueChange = viewModel::setAlpha
        )

        // 상하좌우 가장자리 여백 (십자 박스 모델 컨트롤)
        OverlayMarginBoxModelCard(
            character = config.animalCharacter,
            initialEdge = config.overlayEdge,
            topDp = config.overlayPaddingTopDp,
            bottomDp = config.overlayPaddingBottomDp,
            leftDp = config.overlayPaddingLeftDp,
            rightDp = config.overlayPaddingRightDp,
            onTopChange = viewModel::setOverlayPaddingTop,
            onBottomChange = viewModel::setOverlayPaddingBottom,
            onLeftChange = viewModel::setOverlayPaddingLeft,
            onRightChange = viewModel::setOverlayPaddingRight,
            onReset = viewModel::resetOverlayPadding
        )

        // 방해 금지 시간대
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("방해 금지 시간대", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${formatMinutes(config.dndStartMinutes)} ~ ${formatMinutes(config.dndEndMinutes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = config.dndEnabled,
                        onCheckedChange = viewModel::setDndEnabled
                    )
                }
                if (config.dndEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "22:00~07:00" to (22 * 60 to 7 * 60),
                            "23:00~07:00" to (23 * 60 to 7 * 60),
                            "00:00~08:00" to (0 to 8 * 60)
                        ).forEach { (label, pair) ->
                            FilterChip(
                                selected = config.dndStartMinutes == pair.first && config.dndEndMinutes == pair.second,
                                onClick = { viewModel.setDndWindow(pair.first, pair.second) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        // 배터리 최적화 예외 상태 배지
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if (isBatteryIgnored) Icons.Rounded.CheckCircle else Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = if (isBatteryIgnored) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("배터리 제한 해제 상태", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (isBatteryIgnored) "해제됨 (백그라운드 안정 동작)" else "제한됨 (절전 시 타이머 중단 가능)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isBatteryIgnored) {
                    OutlinedButton(onClick = {
                        context.startActivity(PermissionUtils.batteryOptimizationIntent(context))
                    }) {
                        Text("설정")
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayMarginBoxModelCard(
    character: AnimalCharacter,
    initialEdge: OverlayEdge,
    topDp: Int,
    bottomDp: Int,
    leftDp: Int,
    rightDp: Int,
    onTopChange: (Int) -> Unit,
    onBottomChange: (Int) -> Unit,
    onLeftChange: (Int) -> Unit,
    onRightChange: (Int) -> Unit,
    onReset: () -> Unit
) {
    var selectedEdge by remember {
        mutableStateOf(
            if (initialEdge == OverlayEdge.RANDOM) OverlayEdge.LEFT else initialEdge
        )
    }

    val activeValue = when (selectedEdge) {
        OverlayEdge.TOP -> topDp
        OverlayEdge.BOTTOM -> bottomDp
        OverlayEdge.LEFT -> leftDp
        else -> rightDp
    }
    val activeLabel = when (selectedEdge) {
        OverlayEdge.TOP -> "위쪽 여백"
        OverlayEdge.BOTTOM -> "아래쪽 여백"
        OverlayEdge.LEFT -> "왼쪽 여백"
        else -> "오른쪽 여백"
    }
    val onActiveValueChange: (Int) -> Unit = { newValue ->
        when (selectedEdge) {
            OverlayEdge.TOP -> onTopChange(newValue)
            OverlayEdge.BOTTOM -> onBottomChange(newValue)
            OverlayEdge.LEFT -> onLeftChange(newValue)
            else -> onRightChange(newValue)
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "방향별 여백 설정",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "상하좌우 값 중 하나를 눌러 간격을 조절하세요",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 십자(+) 박스 모델 다이어그램
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MarginEdgePill(
                    direction = "위쪽",
                    dpValue = topDp,
                    selected = selectedEdge == OverlayEdge.TOP,
                    onClick = { selectedEdge = OverlayEdge.TOP }
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(10.dp)
                        .background(if (selectedEdge == OverlayEdge.TOP) primaryColor else outlineColor)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    MarginEdgePill(
                        direction = "왼쪽",
                        dpValue = leftDp,
                        selected = selectedEdge == OverlayEdge.LEFT,
                        onClick = { selectedEdge = OverlayEdge.LEFT }
                    )
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(2.dp)
                            .background(if (selectedEdge == OverlayEdge.LEFT) primaryColor else outlineColor)
                    )

                    // 중앙 미니 폰 프레임 + 캐릭터 미리보기
                    Box(
                        modifier = Modifier.size(width = 86.dp, height = 118.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val bezelInset = 3.dp.toPx()
                            val screenInset = 7.dp.toPx()
                            val guideInset = 13.dp.toPx()

                            // 폰 외곽 베젤
                            drawRoundRect(
                                color = onSurfaceColor.copy(alpha = 0.85f),
                                topLeft = Offset(bezelInset, bezelInset),
                                size = Size(size.width - bezelInset * 2, size.height - bezelInset * 2),
                                cornerRadius = CornerRadius(14.dp.toPx())
                            )
                            // 폰 화면 내부
                            drawRoundRect(
                                color = surfaceColor,
                                topLeft = Offset(screenInset, screenInset),
                                size = Size(size.width - screenInset * 2, size.height - screenInset * 2),
                                cornerRadius = CornerRadius(10.dp.toPx())
                            )
                            // 상단 스피커/노치 바
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = Offset(size.width * 0.36f, screenInset + 3.dp.toPx()),
                                size = Size(size.width * 0.28f, 3.dp.toPx()),
                                cornerRadius = CornerRadius(2.dp.toPx())
                            )
                            // 점선 인셋 가이드
                            val guideLeft = guideInset
                            val guideTop = guideInset + 4.dp.toPx()
                            val guideRight = size.width - guideInset
                            val guideBottom = size.height - guideInset
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = Offset(guideLeft, guideTop),
                                size = Size(guideRight - guideLeft, guideBottom - guideTop),
                                cornerRadius = CornerRadius(6.dp.toPx()),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                                )
                            )
                            // 선택된 가장자리 강조선
                            val strokePx = 2.8.dp.toPx()
                            when (selectedEdge) {
                                OverlayEdge.TOP -> drawLine(
                                    color = primaryColor,
                                    start = Offset(guideLeft, guideTop),
                                    end = Offset(guideRight, guideTop),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                                OverlayEdge.BOTTOM -> drawLine(
                                    color = primaryColor,
                                    start = Offset(guideLeft, guideBottom),
                                    end = Offset(guideRight, guideBottom),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                                OverlayEdge.LEFT -> drawLine(
                                    color = primaryColor,
                                    start = Offset(guideLeft, guideTop),
                                    end = Offset(guideLeft, guideBottom),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                                else -> drawLine(
                                    color = primaryColor,
                                    start = Offset(guideRight, guideTop),
                                    end = Offset(guideRight, guideBottom),
                                    strokeWidth = strokePx,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        AnimalCharacterCanvas(
                            character = character,
                            blinkProgress = 0f,
                            modifier = Modifier.size(width = 46.dp, height = 28.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(2.dp)
                            .background(if (selectedEdge == OverlayEdge.RIGHT) primaryColor else outlineColor)
                    )
                    MarginEdgePill(
                        direction = "오른쪽",
                        dpValue = rightDp,
                        selected = selectedEdge == OverlayEdge.RIGHT,
                        onClick = { selectedEdge = OverlayEdge.RIGHT }
                    )
                }

                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(10.dp)
                        .background(if (selectedEdge == OverlayEdge.BOTTOM) primaryColor else outlineColor)
                )
                MarginEdgePill(
                    direction = "아래쪽",
                    dpValue = bottomDp,
                    selected = selectedEdge == OverlayEdge.BOTTOM,
                    onClick = { selectedEdge = OverlayEdge.BOTTOM }
                )
            }

            // 공유 슬라이더 영역
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor)
                            )
                            Text(
                                text = "선택됨: $activeLabel",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${activeValue} dp",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                    }

                    Slider(
                        value = activeValue.toFloat(),
                        onValueChange = { onActiveValueChange(it.roundToInt()) },
                        valueRange = 0f..64f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "0dp (밀착)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "32dp",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "64dp",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 기본값 복원 버튼
            FilledTonalButton(
                onClick = onReset,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("기본값 복원 (0 · 0 · 5 · 5)")
            }

            Text(
                text = "좌우 여백 5dp 이상 권장 · 뒤로가기 제스처 간섭 최소화",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MarginEdgePill(
    direction: String,
    dpValue: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = direction,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = "${dpValue}dp",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}

@Composable
private fun SliderSettingItem(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}

private fun formatMinutes(totalMinutes: Int): String {
    val h = (totalMinutes / 60) % 24
    val m = totalMinutes % 60
    return "%02d:%02d".format(h, m)
}
