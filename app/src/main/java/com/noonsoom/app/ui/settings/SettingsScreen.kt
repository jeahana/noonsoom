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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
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
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noonsoom.app.R
import com.noonsoom.app.core.billing.BillingManager
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.AppLanguage
import com.noonsoom.app.core.model.AppThemeMode
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.ui.common.PermissionUtils
import com.noonsoom.app.ui.common.ProUpgradeDialog
import com.noonsoom.app.ui.common.applyAppLocale
import com.noonsoom.app.ui.common.findActivity
import com.noonsoom.app.ui.common.labelRes
import com.noonsoom.app.ui.common.nameRes
import com.noonsoom.app.ui.common.nativeLabel
import com.noonsoom.app.ui.overlay.AnimalCharacterCanvas

@OptIn(ExperimentalLayoutApi::class)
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
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = stringResource(R.string.set_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // 9종 동물 캐릭터 선택 (3x3 그리드)
        Text(
            text = stringResource(R.string.set_animals_title),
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
                    val isLocked = character.isProOnly && !config.isProUnlocked
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                if (isLocked) {
                                    showProDialog = true
                                } else {
                                    viewModel.setCharacter(character)
                                }
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .alpha(if (isLocked) 0.55f else 1f)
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
                                    text = stringResource(character.nameRes()),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                            if (isLocked) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Pro",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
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
            Text(stringResource(R.string.set_preview_btn), fontWeight = FontWeight.SemiBold)
        }

        // 깜박임 횟수
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.set_blink_count), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4, 5).forEach { count ->
                    FilterChip(
                        selected = config.blinkCount == count,
                        onClick = { viewModel.setBlinkCount(count) },
                        label = { Text(stringResource(R.string.unit_times, count)) }
                    )
                }
            }
        }

        // 등장 위치
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.set_overlay_edge), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OverlayEdge.entries.forEach { edge ->
                    FilterChip(
                        selected = config.overlayEdge == edge,
                        onClick = { viewModel.setOverlayEdge(edge) },
                        label = { Text(stringResource(edge.labelRes())) }
                    )
                }
            }
        }

        // 세로 위치 (위/아래 방향에서는 제외) / 크기 / 투명도 슬라이더
        if (config.overlayEdge != OverlayEdge.TOP && config.overlayEdge != OverlayEdge.BOTTOM) {
            SliderSettingItem(
                label = stringResource(R.string.set_vertical_pos, (config.overlayVerticalPosition * 100).toInt()),
                value = config.overlayVerticalPosition,
                range = 0.2f..0.8f,
                onValueChange = viewModel::setVerticalPosition
            )
        }
        // 캐릭터 크기 (70% ~ 500% + 프리셋)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.set_char_size), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${(config.overlayScale * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(1.0f, 2.0f, 3.0f, 4.0f, 5.0f).forEach { preset ->
                    FilterChip(
                        selected = abs(config.overlayScale - preset) < 0.01f,
                        onClick = { viewModel.setScale(preset) },
                        label = { Text("${(preset * 100).roundToInt()}%") }
                    )
                }
            }
            Slider(
                value = config.overlayScale,
                onValueChange = viewModel::setScale,
                valueRange = 0.7f..5.0f
            )
        }

        // 투명도 (40% ~ 100% + 프리셋)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.set_opacity), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${(config.overlayAlpha * 100).roundToInt()}%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(0.6f, 0.7f, 0.8f, 0.9f, 1.0f).forEach { preset ->
                    FilterChip(
                        selected = abs(config.overlayAlpha - preset) < 0.01f,
                        onClick = { viewModel.setAlpha(preset) },
                        label = { Text("${(preset * 100).roundToInt()}%") }
                    )
                }
            }
            Slider(
                value = config.overlayAlpha,
                onValueChange = viewModel::setAlpha,
                valueRange = 0.4f..1.0f
            )
        }

        // 깜박임 유도 주기
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.set_blink_interval), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = stringResource(R.string.unit_min, config.blinkIntervalMinutes),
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
                        label = { Text(stringResource(R.string.unit_min, min)) }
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
                Text(stringResource(R.string.unit_min, 1), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.unit_min, 10), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.unit_min, 20), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                        Text(stringResource(R.string.set_dnd_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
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

        // 화면 모드 & 언어 설정
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = config.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(stringResource(mode.labelRes())) }
                            )
                        }
                    }
                }

                val currentLangLabel = if (config.appLanguage == AppLanguage.SYSTEM) {
                    stringResource(R.string.lang_system)
                } else {
                    config.appLanguage.nativeLabel()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showLanguageDialog = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    Text(stringResource(R.string.set_battery_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = stringResource(if (isBatteryIgnored) R.string.set_battery_ok else R.string.set_battery_restricted),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isBatteryIgnored) {
                    OutlinedButton(onClick = {
                        context.startActivity(PermissionUtils.batteryOptimizationIntent(context))
                    }) {
                        Text(stringResource(R.string.set_battery_btn))
                    }
                }
            }
        }

        // 구매 및 정보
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
                Text(
                    text = stringResource(R.string.set_purchase_info_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                // EyeBreath Pro 상태 / 업그레이드
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !config.isProUnlocked) { showProDialog = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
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
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Pro",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // a. 구매 복원 (Restore Purchases)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !billingState.isProcessing) {
                            viewModel.restorePurchases()
                        }
                        .padding(vertical = 4.dp),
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

                // b. 개인정보처리방침
                val browserErrMsg = stringResource(R.string.set_browser_error)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(BillingManager.PRIVACY_POLICY_URL))
                                )
                            }.onFailure {
                                Toast.makeText(context, browserErrMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(vertical = 4.dp),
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

                // c. 앱 버전
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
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
                                .clip(RoundedCornerShape(10.dp))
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
                    text = stringResource(R.string.set_margin_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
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
                                text = stringResource(R.string.set_margin_selected, activeEdgeLabel),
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
                            text = stringResource(R.string.set_margin_flush),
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
                Text(stringResource(R.string.set_margin_reset))
            }

            Text(
                text = stringResource(R.string.set_margin_tip),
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
