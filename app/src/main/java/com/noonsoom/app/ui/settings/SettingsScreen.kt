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
import androidx.compose.foundation.layout.offset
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

        // 깜박임 횟수
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("눈 깜박임 횟수", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4, 5).forEach { count ->
                    FilterChip(
                        selected = config.blinkCount == count,
                        onClick = { viewModel.setBlinkCount(count) },
                        label = { Text("${count}회") }
                    )
                }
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

        // 깜박임 유도 주기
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

        // 상하좌우 가장자리 여백 (십자 박스 모델 컨트롤)
        OverlayMarginBoxModelCard(
            character = config.animalCharacter,
            initialEdge = config.overlayEdge,
            verticalPosition = config.overlayVerticalPosition,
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
    verticalPosition: Float,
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

    LaunchedEffect(initialEdge) {
        if (initialEdge != OverlayEdge.RANDOM) {
            selectedEdge = initialEdge
        }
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

                    // 중앙 미니 폰 프레임 (실제 기기 해상도·상태바·네비바·여백을 단일 축척으로 1:1 등비 축소)
                    val context = LocalContext.current
                    val metrics = context.resources.displayMetrics
                    val densityVal = metrics.density.coerceAtLeast(1f)
                    val realScreenW = (metrics.widthPixels / densityVal).coerceAtLeast(320f)
                    val realTotalH = (metrics.heightPixels / densityVal).coerceAtLeast(560f)

                    val statusBarResId = context.resources.getIdentifier("status_bar_height", "dimen", "android")
                    val statusBarDp = if (statusBarResId > 0) {
                        context.resources.getDimensionPixelSize(statusBarResId) / densityVal
                    } else {
                        28f
                    }
                    val navBarResId = context.resources.getIdentifier("navigation_bar_height", "dimen", "android")
                    val navBarDp = if (navBarResId > 0) {
                        context.resources.getDimensionPixelSize(navBarResId) / densityVal
                    } else {
                        24f
                    }

                    val screenInsetDp = 5f
                    val miniScreenW = 72f
                    // 가로·세로 동일한 단일 등비 축척 (1:1 비율 유지)
                    val uniformScale = miniScreenW / realScreenW
                    val miniScreenH = (realTotalH * uniformScale).coerceIn(110f, 176f)
                    val frameW = miniScreenW + screenInsetDp * 2f
                    val frameH = miniScreenH + screenInsetDp * 2f

                    val miniStatusBarDp = statusBarDp * uniformScale
                    val miniNavBarDp = navBarDp * uniformScale
                    val miniUsableH = (miniScreenH - miniStatusBarDp - miniNavBarDp).coerceAtLeast(40f)

                    // 실제 오버레이(BlinkOverlayManager)와 동일한 1:1 여백 크기 (64 -> 약 11.5dp)
                    val previewInsetDp = (activeValue * 0.18f).dp
                    val previewVerticalOffsetY = if (selectedEdge == OverlayEdge.LEFT || selectedEdge == OverlayEdge.RIGHT) {
                        ((verticalPosition - 0.5f) * miniUsableH * 0.7f).dp
                    } else {
                        0.dp
                    }

                    Box(
                        modifier = Modifier.size(width = frameW.dp, height = frameH.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val bezelInset = 2.dp.toPx()
                            val screenInset = screenInsetDp.dp.toPx()
                            val screenLeft = screenInset
                            val screenTop = screenInset
                            val screenRight = size.width - screenInset
                            val screenBottom = size.height - screenInset

                            val statusBarPx = miniStatusBarDp.dp.toPx()
                            val navBarPx = miniNavBarDp.dp.toPx()
                            val usableTop = screenTop + statusBarPx
                            val usableBottom = screenBottom - navBarPx
                            val usableW = screenRight - screenLeft
                            val activeInsetPx = previewInsetDp.toPx()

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
                                topLeft = Offset(screenLeft, screenTop),
                                size = Size(usableW, screenBottom - screenTop),
                                cornerRadius = CornerRadius(10.dp.toPx())
                            )
                            // 상단 상태바 영역 (펀치홀 포함)
                            drawRect(
                                color = outlineColor.copy(alpha = 0.28f),
                                topLeft = Offset(screenLeft, screenTop),
                                size = Size(usableW, statusBarPx)
                            )
                            drawCircle(
                                color = onSurfaceColor.copy(alpha = 0.65f),
                                radius = (statusBarPx * 0.24f).coerceAtLeast(1.8.dp.toPx()),
                                center = Offset(size.width / 2f, screenTop + statusBarPx * 0.5f)
                            )
                            // 하단 네비게이션바 영역
                            drawRect(
                                color = outlineColor.copy(alpha = 0.28f),
                                topLeft = Offset(screenLeft, usableBottom),
                                size = Size(usableW, navBarPx)
                            )
                            drawRoundRect(
                                color = outlineColor,
                                topLeft = Offset(size.width * 0.36f, usableBottom + navBarPx * 0.45f),
                                size = Size(size.width * 0.28f, 1.8.dp.toPx()),
                                cornerRadius = CornerRadius(2.dp.toPx())
                            )

                            // 점선 오버레이 표시 가능 영역 가이드 (상태바 아래 ~ 네비게이션바 위)
                            drawRect(
                                color = outlineColor.copy(alpha = 0.7f),
                                topLeft = Offset(screenLeft, usableTop),
                                size = Size(usableW, usableBottom - usableTop),
                                style = Stroke(
                                    width = 0.8.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                                )
                            )

                            // 선택된 방향의 실시간 여백 하이라이트 영역 + 경계선
                            val strokePx = 1.8.dp.toPx()
                            val highlightFill = primaryColor.copy(alpha = 0.28f)
                            when (selectedEdge) {
                                OverlayEdge.TOP -> {
                                    if (activeInsetPx > 0f) {
                                        drawRect(
                                            color = highlightFill,
                                            topLeft = Offset(screenLeft, usableTop),
                                            size = Size(usableW, activeInsetPx)
                                        )
                                    }
                                    val y = usableTop + activeInsetPx
                                    drawLine(
                                        color = primaryColor,
                                        start = Offset(screenLeft, y),
                                        end = Offset(screenRight, y),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                }
                                OverlayEdge.BOTTOM -> {
                                    val y = usableBottom - activeInsetPx
                                    if (activeInsetPx > 0f) {
                                        drawRect(
                                            color = highlightFill,
                                            topLeft = Offset(screenLeft, y),
                                            size = Size(usableW, activeInsetPx)
                                        )
                                    }
                                    drawLine(
                                        color = primaryColor,
                                        start = Offset(screenLeft, y),
                                        end = Offset(screenRight, y),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                }
                                OverlayEdge.LEFT -> {
                                    val x = screenLeft + activeInsetPx
                                    if (activeInsetPx > 0f) {
                                        drawRect(
                                            color = highlightFill,
                                            topLeft = Offset(screenLeft, usableTop),
                                            size = Size(activeInsetPx, usableBottom - usableTop)
                                        )
                                    }
                                    drawLine(
                                        color = primaryColor,
                                        start = Offset(x, usableTop),
                                        end = Offset(x, usableBottom),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                }
                                else -> {
                                    val x = screenRight - activeInsetPx
                                    if (activeInsetPx > 0f) {
                                        drawRect(
                                            color = highlightFill,
                                            topLeft = Offset(x, usableTop),
                                            size = Size(activeInsetPx, usableBottom - usableTop)
                                        )
                                    }
                                    drawLine(
                                        color = primaryColor,
                                        start = Offset(x, usableTop),
                                        end = Offset(x, usableBottom),
                                        strokeWidth = strokePx,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }

                        // 실제 오버레이 표시 영역(상태바 아래 ~ 네비게이션바 위) 기준 캐릭터 배치 (고정 크기)
                        val charAlignment = when (selectedEdge) {
                            OverlayEdge.TOP -> Alignment.TopCenter
                            OverlayEdge.BOTTOM -> Alignment.BottomCenter
                            OverlayEdge.LEFT -> Alignment.CenterStart
                            else -> Alignment.CenterEnd
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = screenInsetDp.dp,
                                    top = (screenInsetDp + miniStatusBarDp).dp,
                                    end = screenInsetDp.dp,
                                    bottom = (screenInsetDp + miniNavBarDp).dp
                                ),
                            contentAlignment = charAlignment
                        ) {
                            AnimalCharacterCanvas(
                                character = character,
                                blinkProgress = 0f,
                                modifier = Modifier
                                    .offset(y = previewVerticalOffsetY)
                                    .padding(
                                        top = if (selectedEdge == OverlayEdge.TOP) previewInsetDp else 0.dp,
                                        bottom = if (selectedEdge == OverlayEdge.BOTTOM) previewInsetDp else 0.dp,
                                        start = if (selectedEdge == OverlayEdge.LEFT) previewInsetDp else 0.dp,
                                        end = if (selectedEdge == OverlayEdge.RIGHT) previewInsetDp else 0.dp
                                    )
                                    .size(width = 28.dp, height = 16.dp)
                            )
                        }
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
