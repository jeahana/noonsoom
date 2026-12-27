package com.noonsoom.app.ui.settings

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.billing.BillingManager
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.AppLanguage
import com.noonsoom.app.core.model.AppThemeColor
import com.noonsoom.app.core.model.AppThemeMode
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.ui.common.OrganicCard
import com.noonsoom.app.ui.common.OrganicDivider
import com.noonsoom.app.ui.common.OrganicInfoHint
import com.noonsoom.app.ui.common.OrganicInlineStepper
import com.noonsoom.app.ui.common.OrganicScreenHeader
import com.noonsoom.app.ui.common.OrganicSegmentedCapsule
import com.noonsoom.app.ui.common.PermissionUtils
import com.noonsoom.app.ui.common.ProUpgradeDialog
import com.noonsoom.app.ui.common.applyAppLocale
import com.noonsoom.app.ui.common.findActivity
import com.noonsoom.app.ui.common.labelRes
import com.noonsoom.app.ui.common.nameRes
import com.noonsoom.app.ui.common.nativeLabel
import com.noonsoom.app.ui.overlay.AnimalCharacterCanvas
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val config by viewModel.config.collectAsStateWithLifecycle()
    val billingState by viewModel.billingState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDebuggable = remember(context) {
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
    val appVersionName = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")
    }

    var isBatteryIgnored by remember {
        mutableStateOf(PermissionUtils.isIgnoringBatteryOptimizations(context))
    }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showProDialog by remember { mutableStateOf(false) }

    LaunchedEffect(billingState.statusMessage) {
        val msg = billingState.statusMessage ?: return@LaunchedEffect
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        viewModel.clearBillingMessage()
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
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            OrganicScreenHeader(
                title = stringResource(R.string.set_title),
                trailing = if (config.isProUnlocked) {
                    {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "PRO",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                } else {
                    null
                }
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

        // 9종 동물 캐릭터 선택 (시안 4: 26dp 둥근 필-타일 + 체크/자물쇠 캡슐 배지 + 소프트 민트 미리보기 버튼)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.set_animals_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            val isDark = MaterialTheme.colorScheme.background.red < 0.2f
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AnimalCharacter.entries.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { character ->
                            val selected = config.animalCharacter == character
                            val isLocked = character.isProOnly && !config.isProUnlocked
                            val tileBg = when {
                                selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.85f else 0.72f)
                                isLocked -> if (isDark) {
                                    MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.72f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                }
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(86.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .clickable {
                                        if (isLocked) {
                                            showProDialog = true
                                        } else {
                                            viewModel.setCharacter(character)
                                        }
                                    },
                                shape = RoundedCornerShape(26.dp),
                                color = tileBg,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    }
                                )
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .alpha(if (isLocked) 0.65f else 1f)
                                            .padding(horizontal = 8.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        AnimalCharacterCanvas(
                                            character = character,
                                            blinkProgress = 0f,
                                            modifier = Modifier.size(width = 54.dp, height = 28.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = stringResource(character.nameRes()),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else if (isLocked) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 8.dp, end = 8.dp)
                                                .size(20.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    } else if (isLocked) {
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 8.dp, end = 8.dp),
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainer
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Lock,
                                                contentDescription = "Pro",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                                modifier = Modifier
                                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                                    .size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 소프트 민트 톤 풀 필 미리보기 버튼 (시안 4)
            FilledTonalButton(
                onClick = viewModel::previewOverlay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Icon(Icons.Outlined.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.set_preview_btn), fontWeight = FontWeight.Bold)
            }
        }

        // 카테고리 1: 눈 깜박임 (깜박임 횟수 ~ 깜박임 유도 주기)
        Text(
            text = stringResource(R.string.set_cat_blink),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        OrganicCard {
            // 1. 깜박임 횟수
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.set_blink_count),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                OrganicSegmentedCapsule(
                    options = listOf(2, 3, 4, 5),
                    selected = config.blinkCount,
                    labelProvider = { count -> stringResource(R.string.unit_times, count) },
                    lockedPredicate = { count -> !config.isProUnlocked && count > 2 },
                    onSelect = { count ->
                        if (!config.isProUnlocked && count > 2) {
                            showProDialog = true
                        } else {
                            viewModel.setBlinkCount(count)
                        }
                    }
                )
            }

            OrganicDivider()

            // 2. 오버레이 등장 방향
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.set_overlay_edge),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                OrganicSegmentedCapsule(
                    options = OverlayEdge.entries,
                    selected = config.overlayEdge,
                    labelProvider = { edge -> stringResource(edge.labelRes()) },
                    lockedPredicate = { edge -> !config.isProUnlocked && edge != OverlayEdge.TOP },
                    onSelect = { edge ->
                        if (!config.isProUnlocked && edge != OverlayEdge.TOP) {
                            showProDialog = true
                        } else {
                            viewModel.setOverlayEdge(edge)
                        }
                    }
                )
            }

            // 3. 세로 위치 (위/아래 방향 제외 — 인라인 스테퍼)
            if (config.overlayEdge != OverlayEdge.TOP && config.overlayEdge != OverlayEdge.BOTTOM) {
                OrganicDivider()
                val posPercent = (config.overlayVerticalPosition * 100).roundToInt()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_vertical_pos, posPercent),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = "$posPercent%",
                        canDecrement = config.overlayVerticalPosition > 0.21f,
                        canIncrement = config.overlayVerticalPosition < 0.79f,
                        onDecrement = {
                            viewModel.setVerticalPosition((config.overlayVerticalPosition - 0.05f).coerceIn(0.2f, 0.8f))
                        },
                        onIncrement = {
                            viewModel.setVerticalPosition((config.overlayVerticalPosition + 0.05f).coerceIn(0.2f, 0.8f))
                        }
                    )
                }
            }

            OrganicDivider()

            // 4. 캐릭터 크기 (인라인 스테퍼 + 빠른 프리셋 필)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val maxScale = if (config.isProUnlocked) 5.0f else 2.0f
                val scalePercent = (config.overlayScale * 100).roundToInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_char_size),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = "$scalePercent%",
                        canDecrement = config.overlayScale > 0.71f,
                        canIncrement = config.overlayScale < maxScale - 0.01f,
                        onDecrement = {
                            viewModel.setScale((config.overlayScale - 0.1f).coerceIn(0.7f, maxScale))
                        },
                        onIncrement = {
                            viewModel.setScale((config.overlayScale + 0.1f).coerceIn(0.7f, maxScale))
                        }
                    )
                }
                val scalePresets = listOf(1.0f, 2.0f, 3.0f, 4.0f, 5.0f)
                OrganicSegmentedCapsule(
                    options = scalePresets,
                    selected = scalePresets.firstOrNull { abs(config.overlayScale - it) < 0.01f },
                    labelProvider = { preset -> "${(preset * 100).roundToInt()}%" },
                    lockedPredicate = { preset -> !config.isProUnlocked && preset > 2.01f },
                    onSelect = { preset ->
                        if (!config.isProUnlocked && preset > 2.01f) {
                            showProDialog = true
                        } else {
                            viewModel.setScale(preset)
                        }
                    }
                )
            }

            OrganicDivider()

            // 5. 투명도 (인라인 스테퍼 + 빠른 프리셋 필)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val alphaPercent = (config.overlayAlpha * 100).roundToInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_opacity),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = "$alphaPercent%",
                        canDecrement = config.overlayAlpha > 0.41f,
                        canIncrement = config.overlayAlpha < 0.99f,
                        onDecrement = {
                            viewModel.setAlpha((config.overlayAlpha - 0.1f).coerceIn(0.4f, 1.0f))
                        },
                        onIncrement = {
                            viewModel.setAlpha((config.overlayAlpha + 0.1f).coerceIn(0.4f, 1.0f))
                        }
                    )
                }
                val alphaPresets = listOf(0.6f, 0.7f, 0.8f, 0.9f, 1.0f)
                OrganicSegmentedCapsule(
                    options = alphaPresets,
                    selected = alphaPresets.firstOrNull { abs(config.overlayAlpha - it) < 0.01f },
                    labelProvider = { preset -> "${(preset * 100).roundToInt()}%" },
                    onSelect = viewModel::setAlpha
                )
            }

            OrganicDivider()

            // 6. 깜박임 유도 주기 (인라인 스테퍼 + 빠른 프리셋 필)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_blink_interval),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = stringResource(R.string.unit_min, config.blinkIntervalMinutes),
                        canDecrement = config.blinkIntervalMinutes > 1,
                        canIncrement = config.blinkIntervalMinutes < 20,
                        onDecrement = {
                            viewModel.setBlinkInterval((config.blinkIntervalMinutes - 1).coerceIn(1, 20))
                        },
                        onIncrement = {
                            viewModel.setBlinkInterval((config.blinkIntervalMinutes + 1).coerceIn(1, 20))
                        }
                    )
                }
                val intervalPresets = listOf(2, 3, 5, 10)
                OrganicSegmentedCapsule(
                    options = intervalPresets,
                    selected = intervalPresets.firstOrNull { it == config.blinkIntervalMinutes },
                    labelProvider = { min -> stringResource(R.string.unit_min, min) },
                    onSelect = viewModel::setBlinkInterval
                )
            }
        }

        // 카테고리 2: 20-20-20 원거리 휴식 (투명도 + 휴식 주기)
        Text(
            text = stringResource(R.string.home_twenty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        OrganicCard {
            // 1. 투명도 (인라인 스테퍼 + 60~100% 프리셋)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val twentyAlphaPercent = (config.twentyRestAlpha * 100).roundToInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_opacity),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = "$twentyAlphaPercent%",
                        canDecrement = config.twentyRestAlpha > 0.41f,
                        canIncrement = config.twentyRestAlpha < 0.99f,
                        onDecrement = {
                            viewModel.setTwentyRestAlpha((config.twentyRestAlpha - 0.1f).coerceIn(0.4f, 1.0f))
                        },
                        onIncrement = {
                            viewModel.setTwentyRestAlpha((config.twentyRestAlpha + 0.1f).coerceIn(0.4f, 1.0f))
                        }
                    )
                }
                val alphaPresets = listOf(0.6f, 0.7f, 0.8f, 0.9f, 1.0f)
                OrganicSegmentedCapsule(
                    options = alphaPresets,
                    selected = alphaPresets.firstOrNull { abs(config.twentyRestAlpha - it) < 0.01f },
                    labelProvider = { preset -> "${(preset * 100).roundToInt()}%" },
                    onSelect = viewModel::setTwentyRestAlpha
                )
            }

            OrganicDivider()

            // 2. 휴식 주기 (인라인 스테퍼 + 2, 10, 20, 30분 프리셋)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_twenty_interval),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = stringResource(R.string.unit_min, config.nudgeIntervalMinutes),
                        canDecrement = config.nudgeIntervalMinutes > 2,
                        canIncrement = config.nudgeIntervalMinutes < 60,
                        onDecrement = {
                            viewModel.setNudgeInterval((config.nudgeIntervalMinutes - 1).coerceIn(2, 60))
                        },
                        onIncrement = {
                            viewModel.setNudgeInterval((config.nudgeIntervalMinutes + 1).coerceIn(2, 60))
                        }
                    )
                }
                val nudgePresets = listOf(20, 30, 40, 50, 60)
                OrganicSegmentedCapsule(
                    options = nudgePresets,
                    selected = nudgePresets.firstOrNull { it == config.nudgeIntervalMinutes },
                    labelProvider = { min -> stringResource(R.string.unit_min, min) },
                    onSelect = viewModel::setNudgeInterval
                )
            }
        }

        // 20초 원거리 휴식 미리보기 버튼
        FilledTonalButton(
            onClick = viewModel::previewTwentyRest,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = CircleShape,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.home_twenty_preview), fontWeight = FontWeight.Bold)
        }

        // 일별 눈운동 목표 횟수
        OrganicCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_daily_exercise_goal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = stringResource(R.string.unit_times, config.dailyExerciseGoal),
                        canDecrement = config.dailyExerciseGoal > 1,
                        canIncrement = config.dailyExerciseGoal < 20,
                        onDecrement = {
                            viewModel.setDailyExerciseGoal((config.dailyExerciseGoal - 1).coerceIn(1, 20))
                        },
                        onIncrement = {
                            viewModel.setDailyExerciseGoal((config.dailyExerciseGoal + 1).coerceIn(1, 20))
                        }
                    )
                }
                val goalPresets = listOf(3, 5, 7, 10)
                OrganicSegmentedCapsule(
                    options = goalPresets,
                    selected = goalPresets.firstOrNull { it == config.dailyExerciseGoal },
                    labelProvider = { count -> stringResource(R.string.unit_times, count) },
                    onSelect = viewModel::setDailyExerciseGoal
                )
            }

            OrganicDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.set_daily_care_goal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    OrganicInlineStepper(
                        valueText = "${config.dailyCareScoreGoal}%",
                        canDecrement = config.dailyCareScoreGoal > 50,
                        canIncrement = config.dailyCareScoreGoal < 100,
                        onDecrement = {
                            viewModel.setDailyCareScoreGoal((config.dailyCareScoreGoal - 5).coerceIn(50, 100))
                        },
                        onIncrement = {
                            viewModel.setDailyCareScoreGoal((config.dailyCareScoreGoal + 5).coerceIn(50, 100))
                        }
                    )
                }
                val careGoalPresets = listOf(70, 75, 80, 85, 90)
                OrganicSegmentedCapsule(
                    options = careGoalPresets,
                    selected = careGoalPresets.firstOrNull { it == config.dailyCareScoreGoal },
                    labelProvider = { score -> "$score%" },
                    onSelect = viewModel::setDailyCareScoreGoal
                )
            }
        }

        // 상하좌우 가장자리 여백 (십자 박스 모델 컨트롤 — 슬라이더 없는 스테퍼+프리셋 통일)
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
        OrganicCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.set_dnd_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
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
                    val dndOptions = listOf(
                        "22:00~07:00" to (22 * 60 to 7 * 60),
                        "23:00~07:00" to (23 * 60 to 7 * 60),
                        "00:00~08:00" to (0 to 8 * 60)
                    )
                    val currentPair = config.dndStartMinutes to config.dndEndMinutes
                    OrganicSegmentedCapsule(
                        options = dndOptions,
                        selected = dndOptions.firstOrNull { it.second == currentPair } ?: dndOptions[1],
                        labelProvider = { it.first },
                        onSelect = { (_, pair) -> viewModel.setDndWindow(pair.first, pair.second) }
                    )
                }
            }
        }

        // 화면 모드 & 언어 설정
        OrganicCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.set_theme_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OrganicSegmentedCapsule(
                    options = AppThemeMode.entries,
                    selected = config.themeMode,
                    labelProvider = { mode -> stringResource(mode.labelRes()) },
                    onSelect = viewModel::setThemeMode
                )
            }

            OrganicDivider()

            // 테마 색상 (눈이 편안한 5종 팔레트)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.set_theme_color_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                val isDarkPalette = MaterialTheme.colorScheme.background.red < 0.2f
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AppThemeColor.entries.forEach { palette ->
                        val selected = config.themeColor == palette
                        val swatchColor = androidx.compose.ui.graphics.Color(
                            if (isDarkPalette) palette.darkSwatchHex else palette.lightSwatchHex
                        )
                        val checkColor = if (isDarkPalette) {
                            androidx.compose.ui.graphics.Color(0xFF101413)
                        } else {
                            androidx.compose.ui.graphics.Color.White
                        }
                        val labelRes = when (palette) {
                            AppThemeColor.SAGE -> R.string.theme_color_sage
                            AppThemeColor.OCEAN -> R.string.theme_color_ocean
                            AppThemeColor.AMBER -> R.string.theme_color_amber
                            AppThemeColor.LAVENDER -> R.string.theme_color_lavender
                            AppThemeColor.STONE -> R.string.theme_color_stone
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.setThemeColor(palette) }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = swatchColor,
                                border = if (selected) {
                                    BorderStroke(2.5.dp, MaterialTheme.colorScheme.onSurface)
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                }
                            ) {
                                if (selected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = checkColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            OrganicDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.set_exercise_theme_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OrganicSegmentedCapsule(
                    options = AppThemeMode.entries,
                    selected = config.exerciseThemeMode,
                    labelProvider = { mode -> stringResource(mode.labelRes()) },
                    onSelect = viewModel::setExerciseThemeMode
                )
                OrganicInfoHint(
                    text = stringResource(R.string.set_exercise_theme_hint)
                )
            }

            OrganicDivider()

            val currentLangLabel = if (config.appLanguage == AppLanguage.SYSTEM) {
                stringResource(R.string.lang_system)
            } else {
                config.appLanguage.nativeLabel()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLanguageDialog = true }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.set_language_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = currentLangLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = stringResource(R.string.set_language_dialog_title),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 배터리 최적화 예외 상태 배지
        OrganicCard {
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
                    Text(
                        text = stringResource(R.string.set_battery_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(if (isBatteryIgnored) R.string.set_battery_ok else R.string.set_battery_restricted),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isBatteryIgnored) {
                    OutlinedButton(
                        onClick = {
                            context.startActivity(PermissionUtils.batteryOptimizationIntent(context))
                        },
                        shape = CircleShape
                    ) {
                        Text(stringResource(R.string.set_battery_btn))
                    }
                }
            }
        }

        // 구매 및 정보
        OrganicCard {
            Text(
                text = stringResource(R.string.set_purchase_info_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
            )

            // EyeBreath Pro 상태 / 업그레이드
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !config.isProUnlocked) { showProDialog = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "EyeBreath Pro",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(
                                if (config.isProUnlocked) R.string.set_pro_active_desc else R.string.set_pro_locked_desc
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (config.isProUnlocked) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Pro",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OrganicDivider()

            // 구매 복원
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !billingState.isProcessing) {
                        viewModel.restorePurchases()
                    }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(
                            if (billingState.isProcessing) R.string.set_restore_checking else R.string.set_restore_purchases
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OrganicDivider()

            // 개인정보처리방침
            val browserErrMsg = stringResource(R.string.set_browser_error)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(BillingManager.PRIVACY_POLICY_URL))
                            )
                        }.onFailure {
                            Toast.makeText(context, browserErrMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Policy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.set_privacy_policy),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OrganicDivider()

            // 앱 버전
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.set_app_version),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = "v$appVersionName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Debug 빌드 전용 Pro 상태 테스트 토글
            if (isDebuggable) {
                OrganicDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "[Debug] Pro 테스트 활성화",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Switch(
                        checked = config.isProUnlocked,
                        onCheckedChange = viewModel::setDebugProUnlocked
                    )
                }
            }
        }
        }
    }

    if (showProDialog) {
        ProUpgradeDialog(
            formattedPrice = billingState.formattedPrice,
            onPurchase = {
                showProDialog = false
                if (activity != null) {
                    viewModel.purchasePro(activity)
                }
            },
            onRestore = {
                showProDialog = false
                viewModel.restorePurchases()
            },
            onDismiss = { showProDialog = false }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.set_language_dialog_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    AppLanguage.entries.forEach { language ->
                        val itemLabel = if (language == AppLanguage.SYSTEM) {
                            stringResource(R.string.lang_system)
                        } else {
                            language.nativeLabel()
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.setAppLanguage(language)
                                    applyAppLocale(context, language)
                                    showLanguageDialog = false
                                }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = config.appLanguage == language,
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = itemLabel,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.common_close))
                }
            }
        )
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
    val activeEdgeLabel = stringResource(
        when (selectedEdge) {
            OverlayEdge.TOP -> R.string.edge_top
            OverlayEdge.BOTTOM -> R.string.edge_bottom
            OverlayEdge.LEFT -> R.string.edge_left
            else -> R.string.edge_right
        }
    )
    val onActiveValueChange: (Int) -> Unit = { newValue ->
        val clamped = newValue.coerceIn(0, 64)
        when (selectedEdge) {
            OverlayEdge.TOP -> onTopChange(clamped)
            OverlayEdge.BOTTOM -> onBottomChange(clamped)
            OverlayEdge.LEFT -> onLeftChange(clamped)
            else -> onRightChange(clamped)
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    OrganicCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.set_margin_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.set_margin_desc),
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
                    direction = stringResource(R.string.edge_top),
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
                        direction = stringResource(R.string.edge_left),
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
                    val uniformScale = miniScreenW / realScreenW
                    val miniScreenH = (realTotalH * uniformScale).coerceIn(110f, 176f)
                    val frameW = miniScreenW + screenInsetDp * 2f
                    val frameH = miniScreenH + screenInsetDp * 2f

                    val miniStatusBarDp = statusBarDp * uniformScale
                    val miniNavBarDp = navBarDp * uniformScale
                    val miniUsableH = (miniScreenH - miniStatusBarDp - miniNavBarDp).coerceAtLeast(40f)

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

                            drawRoundRect(
                                color = onSurfaceColor.copy(alpha = 0.85f),
                                topLeft = Offset(bezelInset, bezelInset),
                                size = Size(size.width - bezelInset * 2, size.height - bezelInset * 2),
                                cornerRadius = CornerRadius(14.dp.toPx())
                            )
                            drawRoundRect(
                                color = surfaceColor,
                                topLeft = Offset(screenLeft, screenTop),
                                size = Size(usableW, screenBottom - screenTop),
                                cornerRadius = CornerRadius(10.dp.toPx())
                            )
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
                            drawRect(
                                color = outlineColor.copy(alpha = 0.7f),
                                topLeft = Offset(screenLeft, usableTop),
                                size = Size(usableW, usableBottom - usableTop),
                                style = Stroke(
                                    width = 0.8.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
                                )
                            )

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
                                    drawLine(primaryColor, Offset(screenLeft, y), Offset(screenRight, y), strokePx, StrokeCap.Round)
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
                                    drawLine(primaryColor, Offset(screenLeft, y), Offset(screenRight, y), strokePx, StrokeCap.Round)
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
                                    drawLine(primaryColor, Offset(x, usableTop), Offset(x, usableBottom), strokePx, StrokeCap.Round)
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
                                    drawLine(primaryColor, Offset(x, usableTop), Offset(x, usableBottom), strokePx, StrokeCap.Round)
                                }
                            }
                        }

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
                        direction = stringResource(R.string.edge_right),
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
                    direction = stringResource(R.string.edge_bottom),
                    dpValue = bottomDp,
                    selected = selectedEdge == OverlayEdge.BOTTOM,
                    onClick = { selectedEdge = OverlayEdge.BOTTOM }
                )
            }

            // 슬라이더 대신 통일된 인라인 스테퍼(±5dp / ±1dp) + 세그먼트 캡슐 프리셋
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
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
                                text = stringResource(R.string.set_margin_selected, activeEdgeLabel),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${activeValue}dp",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor
                        )
                    }

                    OrganicInlineStepper(
                        valueText = "${activeValue}dp",
                        canDecrement = activeValue > 0,
                        canIncrement = activeValue < 64,
                        onDecrement = { onActiveValueChange(activeValue - 1) },
                        onIncrement = { onActiveValueChange(activeValue + 1) },
                        onCoarseDecrement = { onActiveValueChange(activeValue - 5) },
                        onCoarseIncrement = { onActiveValueChange(activeValue + 5) }
                    )

                    val marginPresets = listOf(0, 5, 16, 32, 64)
                    OrganicSegmentedCapsule(
                        options = marginPresets,
                        selected = marginPresets.firstOrNull { it == activeValue },
                        labelProvider = { preset -> "${preset}dp" },
                        onSelect = onActiveValueChange
                    )
                }
            }

            // 기본값 복원 버튼 (풀 필)
            FilledTonalButton(
                onClick = onReset,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = CircleShape,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.set_margin_reset), fontWeight = FontWeight.SemiBold)
            }

            OrganicInfoHint(
                text = stringResource(R.string.set_margin_tip)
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
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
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

private fun formatMinutes(totalMinutes: Int): String {
    val h = (totalMinutes / 60) % 24
    val m = totalMinutes % 60
    return "%02d:%02d".format(h, m)
}
