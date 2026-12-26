package com.noonsoom.app.ui.overlay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noonsoom.app.R
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.OverlayEdge
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)

private const val BLINK_SWITCH_THRESHOLD = 0.72f

private data class CharacterBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
}

private fun characterBounds(character: AnimalCharacter): CharacterBounds = when (character) {
    AnimalCharacter.BEAR -> CharacterBounds(23f, 26f, 113f, 77f)
    AnimalCharacter.CAT -> CharacterBounds(9f, 25f, 127f, 68f)
    AnimalCharacter.RABBIT -> CharacterBounds(16f, 24f, 120f, 66f)
    AnimalCharacter.DOG -> CharacterBounds(27f, 16f, 109f, 69f)
    AnimalCharacter.FOX -> CharacterBounds(17f, 27f, 119f, 75f)
    AnimalCharacter.PENGUIN -> CharacterBounds(21f, 18f, 115f, 65f)
    AnimalCharacter.CHICK -> CharacterBounds(13f, 30f, 123f, 64f)
    AnimalCharacter.OWL -> CharacterBounds(21f, 21f, 115f, 65f)
    AnimalCharacter.PANDA -> CharacterBounds(20f, 25f, 116f, 68f)
}

private val InkDark = Color(0xFF232726)
private val PenguinInk = Color(0xFF1F262E)
private val HaloWhite = Color.White

/**
 * 가장자리에서 스르륵 등장 -> 2회 깜박임 -> 퇴장 시퀀스를 수행하는 오버레이 뷰.
 */
@Composable
fun BlinkOverlayView(
    character: AnimalCharacter,
    edge: OverlayEdge,
    blinkCount: Int = 2,
    scale: Float,
    alpha: Float,
    isSoftNudge: Boolean,
    onFinished: () -> Unit
) {
    val slideProgress = remember { Animatable(0f) } // 0 = 화면 밖, 1 = 등장 완료
    val blinkProgress = remember { Animatable(0f) } // 0 = 눈 뜸, 1 = 눈 감음

    LaunchedEffect(Unit) {
        // 1. 등장 (0.5초)
        slideProgress.animateTo(1f, tween(durationMillis = 500, easing = EaseOutCubic))
        delay(350L)

        // 2. 설정된 횟수만큼 천천히 깜박임 (감기 0.15초 -> 유지 0.25초 -> 뜨기 0.2초)
        repeat(blinkCount.coerceIn(1, 10)) {
            blinkProgress.animateTo(1f, tween(durationMillis = 150, easing = LinearEasing))
            delay(250L)
            blinkProgress.animateTo(0f, tween(durationMillis = 200, easing = EaseOutCubic))
            delay(450L)
        }

        if (isSoftNudge) {
            // 20분 소프트 넛지 시 잠시 더 머무름
            delay(1400L)
        } else {
            delay(200L)
        }

        // 3. 퇴장 (0.5초)
        slideProgress.animateTo(0f, tween(durationMillis = 500, easing = EaseOutCubic))
        onFinished()
    }

    val bounds = characterBounds(character)
    // 캐릭터 실제 바운딩 박스 비율에 정확히 맞춰 상하좌우 불필요한 투명 여백 제거
    val dpPerUnit = (104f / 116f) * scale
    val overlayWidth = (bounds.width * dpPerUnit).dp
    val overlayHeight = (bounds.height * dpPerUnit).dp
    val hiddenDistance = (1f - slideProgress.value) * (320f * scale)
    val (offsetX, offsetY) = when (edge) {
        OverlayEdge.LEFT -> -hiddenDistance to 0f
        OverlayEdge.RIGHT -> hiddenDistance to 0f
        OverlayEdge.TOP -> 0f to -hiddenDistance
        OverlayEdge.BOTTOM -> 0f to hiddenDistance
        OverlayEdge.RANDOM -> hiddenDistance to 0f
    }
    val horizontalAlignment = when (edge) {
        OverlayEdge.LEFT -> Alignment.Start
        OverlayEdge.RIGHT -> Alignment.End
        else -> Alignment.CenterHorizontally
    }

    Column(
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .alpha(alpha)
    ) {
        if (isSoftNudge && edge == OverlayEdge.BOTTOM) {
            SoftNudgeBadge()
        }
        AnimalCharacterCanvas(
            character = character,
            blinkProgress = blinkProgress.value,
            modifier = Modifier.size(width = overlayWidth, height = overlayHeight)
        )
        if (isSoftNudge && edge != OverlayEdge.BOTTOM) {
            SoftNudgeBadge()
        }
    }
}

@Composable
private fun SoftNudgeBadge() {
    Box(
        modifier = Modifier
            .background(
                color = Color(0xE61B262C),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = stringResource(R.string.overlay_soft_nudge),
            color = Color(0xFFEAF6F6),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * 9종 동물 캐릭터(베어, 냥이, 토끼, 멍이, 여우, 펭귄, 병아리, 부엉이, 판다)
 * 플로팅 미니멀 눈·코 스타일 Compose Canvas 뷰 (viewBox 136x94 기준).
 * blinkProgress: 0f(완전히 뜸) ~ 1f(완전히 감음)
 */
@Composable
fun AnimalCharacterCanvas(
    character: AnimalCharacter,
    blinkProgress: Float,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val canvasModifier = if (modifier == Modifier) Modifier.size(size) else modifier
    val bounds = characterBounds(character)
    Canvas(modifier = canvasModifier) {
        val scale = minOf(this.size.width / bounds.width, this.size.height / bounds.height)
        val dx = (this.size.width - bounds.width * scale) / 2f
        val dy = (this.size.height - bounds.height * scale) / 2f
        val clampedBlink = blinkProgress.coerceIn(0f, 1f)

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -bounds.left, top = -bounds.top)
        }) {
            when (character) {
                AnimalCharacter.BEAR -> drawBear(clampedBlink)
                AnimalCharacter.CAT -> drawCat(clampedBlink)
                AnimalCharacter.RABBIT -> drawRabbit(clampedBlink)
                AnimalCharacter.DOG -> drawDog(clampedBlink)
                AnimalCharacter.FOX -> drawFox(clampedBlink)
                AnimalCharacter.PENGUIN -> drawPenguin(clampedBlink)
                AnimalCharacter.CHICK -> drawChick(clampedBlink)
                AnimalCharacter.OWL -> drawOwl(clampedBlink)
                AnimalCharacter.PANDA -> drawPanda(clampedBlink)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 1. 베어 (Bear)
// ---------------------------------------------------------------------------
private fun DrawScope.drawBear(blink: Float) {
    if (blink >= BLINK_SWITCH_THRESHOLD) {
        drawHaloArc(27f, 42f, 31f, 35.5f, 45f, 35.5f, 49f, 42f)
        drawHaloArc(87f, 42f, 91f, 35.5f, 105f, 35.5f, 109f, 42f)
    } else {
        val openScaleY = openEyeScaleY(blink)
        drawRoundEyeWithHalo(cx = 38f, cy = 40f, r = 10.5f, scaleY = openScaleY, hl1 = Offset(34.5f, 36f), r1 = 3.4f, hl2 = Offset(41f, 43.5f), r2 = 1.4f)
        drawRoundEyeWithHalo(cx = 98f, cy = 40f, r = 10.5f, scaleY = openScaleY, hl1 = Offset(94.5f, 36f), r1 = 3.4f, hl2 = Offset(101f, 43.5f), r2 = 1.4f)
    }

    // 둥근 갈색 코
    val nosePath = Path().apply {
        moveTo(59f, 56f)
        cubicTo(59f, 52.5f, 62.5f, 51f, 68f, 51f)
        cubicTo(73.5f, 51f, 77f, 52.5f, 77f, 56f)
        cubicTo(77f, 60f, 72f, 63.5f, 68f, 63.5f)
        cubicTo(64f, 63.5f, 59f, 60f, 59f, 56f)
        close()
    }
    drawFilledPathWithHalo(nosePath, fillColor = Color(0xFF543D34), haloWidth = 4.5f)
    drawOval(
        color = HaloWhite.copy(alpha = 0.65f),
        topLeft = Offset(65.5f - 2.4f, 54.2f - 1.1f),
        size = Size(4.8f, 2.2f)
    )

    // 주둥이 곡선 (ㅅ / ω)
    val mouthPath = Path().apply {
        moveTo(68f, 63.5f)
        lineTo(68f, 68f)
        moveTo(59f, 71f)
        cubicTo(61.5f, 74f, 66.5f, 73.5f, 68f, 69.5f)
        cubicTo(69.5f, 73.5f, 74.5f, 74f, 77f, 71f)
    }
    drawStrokedPathWithHalo(mouthPath, color = InkDark, strokeWidth = 2.3f, haloWidth = 5.5f)
}

// ---------------------------------------------------------------------------
// 2. 냥이 (Cat)
// ---------------------------------------------------------------------------
private fun DrawScope.drawCat(blink: Float) {
    if (blink >= BLINK_SWITCH_THRESHOLD) {
        drawHaloArc(29f, 45f, 34f, 53f, 51f, 53f, 57f, 45f)
        drawStrokedPathWithHalo(
            Path().apply { moveTo(29f, 45f); lineTo(23f, 41f) },
            color = InkDark, strokeWidth = 2.4f, haloWidth = 5.2f
        )
        drawHaloArc(79f, 45f, 85f, 53f, 102f, 53f, 107f, 45f)
        drawStrokedPathWithHalo(
            Path().apply { moveTo(107f, 45f); lineTo(113f, 41f) },
            color = InkDark, strokeWidth = 2.4f, haloWidth = 5.2f
        )
    } else {
        val openScaleY = openEyeScaleY(blink)
        // 왼쪽 눈
        withTransform({ scale(1f, openScaleY, pivot = Offset(43.5f, 44f)) }) {
            val leftEye = Path().apply {
                moveTo(28f, 45f)
                cubicTo(28f, 34f, 36f, 28f, 45f, 28f)
                cubicTo(54f, 28f, 59f, 35f, 59f, 45f)
                cubicTo(59f, 54f, 53f, 60f, 44f, 60f)
                cubicTo(35f, 60f, 28f, 54f, 28f, 45f)
                close()
            }
            drawFilledPathWithHalo(leftEye, fillColor = InkDark, haloWidth = 6f)
            drawStrokedPathWithHalo(
                Path().apply { moveTo(27f, 36f); lineTo(21f, 32f) },
                color = InkDark, strokeWidth = 2.6f, haloWidth = 5.2f
            )
            drawCircle(HaloWhite, 4.2f, Offset(38f, 39f))
            drawCircle(HaloWhite.copy(alpha = 0.85f), 1.8f, Offset(48f, 49f))
        }
        // 오른쪽 눈
        withTransform({ scale(1f, openScaleY, pivot = Offset(92.5f, 44f)) }) {
            val rightEye = Path().apply {
                moveTo(108f, 45f)
                cubicTo(108f, 34f, 100f, 28f, 91f, 28f)
                cubicTo(82f, 28f, 77f, 35f, 77f, 45f)
                cubicTo(77f, 54f, 83f, 60f, 92f, 60f)
                cubicTo(101f, 60f, 108f, 54f, 108f, 45f)
                close()
            }
            drawFilledPathWithHalo(rightEye, fillColor = InkDark, haloWidth = 6f)
            drawStrokedPathWithHalo(
                Path().apply { moveTo(109f, 36f); lineTo(115f, 32f) },
                color = InkDark, strokeWidth = 2.6f, haloWidth = 5.2f
            )
            drawCircle(HaloWhite, 4.2f, Offset(88f, 39f))
            drawCircle(HaloWhite.copy(alpha = 0.85f), 1.8f, Offset(98f, 49f))
        }
    }

    // 작은 분홍 삼각 코
    val nose = Path().apply {
        moveTo(63f, 59f)
        lineTo(73f, 59f)
        lineTo(68f, 65.5f)
        close()
    }
    drawFilledPathWithHalo(nose, fillColor = Color(0xFFF08377), haloWidth = 4f)

    // 수염 4가닥
    val whiskers = Path().apply {
        moveTo(11f, 49f); lineTo(21f, 51f)
        moveTo(12f, 57f); lineTo(21f, 57f)
        moveTo(125f, 49f); lineTo(115f, 51f)
        moveTo(124f, 57f); lineTo(115f, 57f)
    }
    drawStrokedPathWithHalo(whiskers, color = Color(0xFF5A635F), strokeWidth = 2f, haloWidth = 4.2f)
}

// ---------------------------------------------------------------------------
// 3. 토끼 (Rabbit)
// ---------------------------------------------------------------------------
private fun DrawScope.drawRabbit(blink: Float) {
    val isClosed = blink >= BLINK_SWITCH_THRESHOLD
    val cheekColor = if (isClosed) Color(0xFFFFA4B8).copy(alpha = 0.75f) else Color(0xFFFFB0C0).copy(alpha = 0.65f)
    val cheekRx = if (isClosed) 9.5f else 9f
    val cheekRy = if (isClosed) 5.5f else 5f
    drawOval(cheekColor, Offset(26f - cheekRx, 58f - cheekRy), Size(cheekRx * 2f, cheekRy * 2f))
    drawOval(cheekColor, Offset(110f - cheekRx, 58f - cheekRy), Size(cheekRx * 2f, cheekRy * 2f))

    if (isClosed) {
        drawHaloArc(33f, 46f, 37f, 38f, 52f, 38f, 56f, 46f)
        drawHaloArc(80f, 46f, 84f, 38f, 99f, 38f, 103f, 46f)
    } else {
        val openScaleY = openEyeScaleY(blink)
        drawOvalEyeWithHalo(cx = 45f, cy = 43f, rx = 13.5f, ry = 16f, scaleY = openScaleY, hl1 = Offset(40.5f, 36.5f), r1 = 4.5f, hl2 = Offset(49.5f, 48.5f), r2 = 2f)
        drawOvalEyeWithHalo(cx = 91f, cy = 43f, rx = 13.5f, ry = 16f, scaleY = openScaleY, hl1 = Offset(86.5f, 36.5f), r1 = 4.5f, hl2 = Offset(95.5f, 48.5f), r2 = 2f)
    }

    // 작은 분홍 타원 코
    drawOvalWithHalo(cx = 68f, cy = 60f, rx = 4.8f, ry = 3.5f, fillColor = Color(0xFFFF8FA3), haloWidth = 4f)
}

// ---------------------------------------------------------------------------
// 4. 멍이 (Dog)
// ---------------------------------------------------------------------------
private fun DrawScope.drawDog(blink: Float) {
    // 귀여운 눈썹 점
    withTransform({ rotate(-12f, pivot = Offset(43f, 22f)) }) {
        drawOvalWithHalo(cx = 43f, cy = 22f, rx = 5.5f, ry = 3.5f, fillColor = Color(0xFFD99862), haloWidth = 4f)
    }
    withTransform({ rotate(12f, pivot = Offset(93f, 22f)) }) {
        drawOvalWithHalo(cx = 93f, cy = 22f, rx = 5.5f, ry = 3.5f, fillColor = Color(0xFFD99862), haloWidth = 4f)
    }

    if (blink >= BLINK_SWITCH_THRESHOLD) {
        drawHaloArc(31f, 46f, 35.5f, 38.5f, 50.5f, 38.5f, 55f, 46f)
        drawHaloArc(81f, 46f, 85.5f, 38.5f, 100.5f, 38.5f, 105f, 46f)
    } else {
        val openScaleY = openEyeScaleY(blink)
        drawRoundEyeWithHalo(cx = 43f, cy = 45f, r = 12.5f, scaleY = openScaleY, hl1 = Offset(39f, 40f), r1 = 4.2f, hl2 = Offset(47f, 49f), r2 = 1.8f)
        drawRoundEyeWithHalo(cx = 93f, cy = 45f, r = 12.5f, scaleY = openScaleY, hl1 = Offset(89f, 40f), r1 = 4.2f, hl2 = Offset(97f, 49f), r2 = 1.8f)
    }

    // 버튼 코
    drawOvalWithHalo(cx = 68f, cy = 61f, rx = 7.5f, ry = 5.5f, fillColor = Color(0xFF3B322F), haloWidth = 4.5f)
    drawOval(
        color = HaloWhite.copy(alpha = 0.7f),
        topLeft = Offset(65.5f - 2.2f, 59f - 1f),
        size = Size(4.4f, 2f)
    )
}

// ---------------------------------------------------------------------------
// 5. 여우 (Fox)
// ---------------------------------------------------------------------------
private fun DrawScope.drawFox(blink: Float) {
    if (blink >= BLINK_SWITCH_THRESHOLD) {
        drawHaloArc(26f, 42f, 34f, 36f, 46f, 38f, 54f, 45f)
        drawStrokedPathWithHalo(
            Path().apply { moveTo(26f, 42f); lineTo(20f, 39f) },
            color = InkDark, strokeWidth = 2.4f, haloWidth = 5.2f
        )
        drawHaloArc(110f, 42f, 102f, 36f, 90f, 38f, 82f, 45f)
        drawStrokedPathWithHalo(
            Path().apply { moveTo(110f, 42f); lineTo(116f, 39f) },
            color = InkDark, strokeWidth = 2.4f, haloWidth = 5.2f
        )
    } else {
        val openScaleY = openEyeScaleY(blink)
        withTransform({ scale(1f, openScaleY, pivot = Offset(40f, 42f)) }) {
            val leftEye = Path().apply {
                moveTo(27f, 38f)
                cubicTo(29f, 31f, 38f, 29f, 47f, 33f)
                cubicTo(54f, 36f, 56f, 44f, 53f, 49f)
                cubicTo(50f, 54f, 41f, 55f, 34f, 51f)
                cubicTo(28f, 48f, 26f, 43f, 27f, 38f)
                close()
            }
            drawFilledPathWithHalo(leftEye, fillColor = InkDark, haloWidth = 6f)
            drawStrokedPathWithHalo(
                Path().apply { moveTo(27f, 37f); lineTo(20f, 32f) },
                color = InkDark, strokeWidth = 2.6f, haloWidth = 5.2f
            )
            drawCircle(HaloWhite, 3.6f, Offset(36f, 39f))
            drawCircle(HaloWhite.copy(alpha = 0.85f), 1.5f, Offset(45f, 46f))
        }
        withTransform({ scale(1f, openScaleY, pivot = Offset(96f, 42f)) }) {
            val rightEye = Path().apply {
                moveTo(109f, 38f)
                cubicTo(107f, 31f, 98f, 29f, 89f, 33f)
                cubicTo(82f, 36f, 80f, 44f, 83f, 49f)
                cubicTo(86f, 54f, 95f, 55f, 102f, 51f)
                cubicTo(108f, 48f, 110f, 43f, 109f, 38f)
                close()
            }
            drawFilledPathWithHalo(rightEye, fillColor = InkDark, haloWidth = 6f)
            drawStrokedPathWithHalo(
                Path().apply { moveTo(109f, 37f); lineTo(116f, 32f) },
                color = InkDark, strokeWidth = 2.6f, haloWidth = 5.2f
            )
            drawCircle(HaloWhite, 3.6f, Offset(91f, 39f))
            drawCircle(HaloWhite.copy(alpha = 0.85f), 1.5f, Offset(100f, 46f))
        }
    }

    // 뾰족한 작은 코
    val nose = Path().apply {
        moveTo(62.5f, 58f)
        lineTo(73.5f, 58f)
        lineTo(68f, 65f)
        close()
    }
    drawFilledPathWithHalo(nose, fillColor = Color(0xFF2C282B), haloWidth = 4.2f)

    // 여우 미소
    val smile = Path().apply {
        moveTo(58f, 69f)
        cubicTo(61.5f, 72.5f, 66f, 71.5f, 68f, 68f)
        cubicTo(70f, 71.5f, 74.5f, 72.5f, 78f, 69f)
    }
    drawStrokedPathWithHalo(smile, color = InkDark, strokeWidth = 2.2f, haloWidth = 5f)
}

// ---------------------------------------------------------------------------
// 6. 펭귄 (Penguin — 수정된 작은 살구빛 새 부리)
// ---------------------------------------------------------------------------
private fun DrawScope.drawPenguin(blink: Float) {
    // 슬레이트 네이비 깃털 눈썹 포인트
    val leftBrow = Path().apply {
        moveTo(24f, 27f)
        cubicTo(29f, 21f, 39f, 20f, 46f, 23f)
    }
    val rightBrow = Path().apply {
        moveTo(112f, 27f)
        cubicTo(107f, 21f, 97f, 20f, 90f, 23f)
    }
    drawStrokedPathWithHalo(leftBrow, color = Color(0xFF42556B), strokeWidth = 2.6f, haloWidth = 5.5f)
    drawStrokedPathWithHalo(rightBrow, color = Color(0xFF42556B), strokeWidth = 2.6f, haloWidth = 5.5f)

    if (blink >= BLINK_SWITCH_THRESHOLD) {
        drawHaloArc(25f, 41f, 29f, 47.5f, 43f, 47.5f, 47f, 41f, strokeColor = PenguinInk)
        drawHaloArc(89f, 41f, 93f, 47.5f, 107f, 47.5f, 111f, 41f, strokeColor = PenguinInk)
    } else {
        val openScaleY = openEyeScaleY(blink)
        drawRoundEyeWithHalo(cx = 36f, cy = 40f, r = 10.5f, scaleY = openScaleY, fillColor = PenguinInk, hl1 = Offset(32.5f, 36f), r1 = 3.5f, hl2 = Offset(39f, 43.5f), r2 = 1.5f)
        drawRoundEyeWithHalo(cx = 100f, cy = 40f, r = 10.5f, scaleY = openScaleY, fillColor = PenguinInk, hl1 = Offset(96.5f, 36f), r1 = 3.5f, hl2 = Offset(103f, 43.5f), r2 = 1.5f)
    }

    // 차분한 살구/허니피치 톤의 작은 새 부리
    val beak = Path().apply {
        moveTo(59f, 53f)
        cubicTo(59f, 50f, 63f, 48.5f, 68f, 48.5f)
        cubicTo(73f, 48.5f, 77f, 50f, 77f, 53f)
        cubicTo(77f, 56.5f, 72f, 62.5f, 68f, 62.5f)
        cubicTo(64f, 62.5f, 59f, 56.5f, 59f, 53f)
        close()
    }
    drawFilledPathWithHalo(beak, fillColor = Color(0xFFE5A87E), haloWidth = 4.5f)

    val lowerBeak = Path().apply {
        moveTo(60.8f, 55f)
        cubicTo(63.5f, 57.5f, 72.5f, 57.5f, 75.2f, 55f)
        cubicTo(73f, 59f, 70.2f, 61.6f, 68f, 61.6f)
        cubicTo(65.8f, 61.6f, 63f, 59f, 60.8f, 55f)
        close()
    }
    drawPath(lowerBeak, Color(0xFFD18E63))

    val beakSplit = Path().apply {
        moveTo(60f, 54f)
        cubicTo(63.5f, 57f, 72.5f, 57f, 76f, 54f)
    }
    drawPath(beakSplit, Color(0xFF9E633D), style = Stroke(width = 1.6f, cap = StrokeCap.Round))

    withTransform({ rotate(-8f, pivot = Offset(65.5f, 51.2f)) }) {
        drawOval(
            color = HaloWhite.copy(alpha = 0.65f),
            topLeft = Offset(65.5f - 2.4f, 51.2f - 1f),
            size = Size(4.8f, 2f)
        )
    }
}

// ---------------------------------------------------------------------------
// 7. 병아리 (Chick)
// ---------------------------------------------------------------------------
private fun DrawScope.drawChick(blink: Float) {
    val isClosed = blink >= BLINK_SWITCH_THRESHOLD
    val cheekColor = if (isClosed) Color(0xFFFF9494).copy(alpha = 0.8f) else Color(0xFFFF9E9E).copy(alpha = 0.7f)
    val cheekRx = if (isClosed) 9f else 8.5f
    val cheekRy = if (isClosed) 5f else 4.8f
    drawOval(cheekColor, Offset(22f - cheekRx, 56f - cheekRy), Size(cheekRx * 2f, cheekRy * 2f))
    drawOval(cheekColor, Offset(114f - cheekRx, 56f - cheekRy), Size(cheekRx * 2f, cheekRy * 2f))

    if (isClosed) {
        drawHaloArc(32f, 44f, 35.5f, 38f, 47.5f, 38f, 51f, 44f)
        drawHaloArc(85f, 44f, 88.5f, 38f, 100.5f, 38f, 104f, 44f)
    } else {
        val openScaleY = openEyeScaleY(blink)
        drawRoundEyeWithHalo(cx = 42f, cy = 43f, r = 10f, scaleY = openScaleY, hl1 = Offset(38.5f, 39f), r1 = 3.4f)
        drawRoundEyeWithHalo(cx = 94f, cy = 43f, r = 10f, scaleY = openScaleY, hl1 = Offset(90.5f, 39f), r1 = 3.4f)
    }

    // 마름모 노란 부리
    val beak = Path().apply {
        moveTo(68f, 48f)
        lineTo(76f, 55f)
        lineTo(68f, 62f)
        lineTo(60f, 55f)
        close()
    }
    drawFilledPathWithHalo(beak, fillColor = Color(0xFFFFAA2B), haloWidth = 4.2f)
}

// ---------------------------------------------------------------------------
// 8. 부엉이 (Owl)
// ---------------------------------------------------------------------------
private fun DrawScope.drawOwl(blink: Float) {
    val isClosed = blink >= BLINK_SWITCH_THRESHOLD
    val openScaleY = openEyeScaleY(blink)

    for (cx in listOf(42f, 94f)) {
        // 호박색 큰 눈테 + 화이트 할로
        drawCircle(HaloWhite, radius = 18f + 3f, center = Offset(cx, 42f))
        drawCircle(Color(0xFFE8A838), radius = 18f, center = Offset(cx, 42f))

        if (isClosed) {
            val lid = Path().apply {
                moveTo(cx - 13f, 43f)
                cubicTo(cx - 8f, 48.5f, cx + 8f, 48.5f, cx + 13f, 43f)
            }
            drawPath(lid, InkDark, style = Stroke(width = 3.6f, cap = StrokeCap.Round))
        } else {
            withTransform({ scale(1f, openScaleY, pivot = Offset(cx, 42f)) }) {
                drawCircle(InkDark, radius = 10.5f, center = Offset(cx, 42f))
                drawCircle(HaloWhite, radius = 3.6f, center = Offset(cx - 4f, 38f))
                drawCircle(HaloWhite.copy(alpha = 0.85f), radius = 1.5f, center = Offset(cx + 3.5f, 45.5f))
            }
        }
    }

    // 작은 뾰족 부리
    val beak = Path().apply {
        moveTo(63f, 53f)
        lineTo(73f, 53f)
        lineTo(68f, 63f)
        close()
    }
    drawFilledPathWithHalo(beak, fillColor = Color(0xFFD9822B), haloWidth = 4.2f)
}

// ---------------------------------------------------------------------------
// 9. 판다 (Panda)
// ---------------------------------------------------------------------------
private fun DrawScope.drawPanda(blink: Float) {
    val isClosed = blink >= BLINK_SWITCH_THRESHOLD
    val openScaleY = openEyeScaleY(blink)
    val patchColor = Color(0xFF2B3036)

    // 왼쪽 기울어진 아이패치
    withTransform({ rotate(-22f, pivot = Offset(40f, 43f)) }) {
        drawOvalWithHalo(cx = 40f, cy = 43f, rx = 17f, ry = 13.5f, fillColor = patchColor, haloWidth = 5.5f)
    }
    if (isClosed) {
        val leftLid = Path().apply {
            moveTo(35f, 42f)
            cubicTo(38.5f, 46f, 47.5f, 46f, 51f, 42f)
        }
        drawPath(leftLid, HaloWhite, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
    } else {
        withTransform({ scale(1f, openScaleY, pivot = Offset(44f, 41f)) }) {
            drawCircle(HaloWhite, 6f, Offset(44f, 41f))
            drawCircle(Color(0xFF181B1E), 3.6f, Offset(44f, 41f))
            drawCircle(HaloWhite, 1.6f, Offset(42.5f, 39.2f))
        }
    }

    // 오른쪽 기울어진 아이패치
    withTransform({ rotate(22f, pivot = Offset(96f, 43f)) }) {
        drawOvalWithHalo(cx = 96f, cy = 43f, rx = 17f, ry = 13.5f, fillColor = patchColor, haloWidth = 5.5f)
    }
    if (isClosed) {
        val rightLid = Path().apply {
            moveTo(85f, 42f)
            cubicTo(88.5f, 46f, 97.5f, 46f, 101f, 42f)
        }
        drawPath(rightLid, HaloWhite, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
    } else {
        withTransform({ scale(1f, openScaleY, pivot = Offset(92f, 41f)) }) {
            drawCircle(HaloWhite, 6f, Offset(92f, 41f))
            drawCircle(Color(0xFF181B1E), 3.6f, Offset(92f, 41f))
            drawCircle(HaloWhite, 1.6f, Offset(90.5f, 39.2f))
        }
    }

    // 작은 둥근 코
    drawOvalWithHalo(cx = 68f, cy = 61f, rx = 6f, ry = 4.2f, fillColor = patchColor, haloWidth = 4.2f)
}

// ---------------------------------------------------------------------------
// 공통 드로잉 헬퍼
// ---------------------------------------------------------------------------
private fun openEyeScaleY(blink: Float): Float =
    (1f - (blink / BLINK_SWITCH_THRESHOLD)).coerceIn(0.12f, 1f)

private fun DrawScope.drawRoundEyeWithHalo(
    cx: Float,
    cy: Float,
    r: Float,
    scaleY: Float,
    fillColor: Color = InkDark,
    hl1: Offset,
    r1: Float,
    hl2: Offset? = null,
    r2: Float = 0f
) {
    withTransform({ scale(1f, scaleY, pivot = Offset(cx, cy)) }) {
        drawCircle(HaloWhite, radius = r + 3f, center = Offset(cx, cy))
        drawCircle(fillColor, radius = r, center = Offset(cx, cy))
        drawCircle(HaloWhite, radius = r1, center = hl1)
        if (hl2 != null && r2 > 0f) {
            drawCircle(HaloWhite.copy(alpha = 0.85f), radius = r2, center = hl2)
        }
    }
}

private fun DrawScope.drawOvalEyeWithHalo(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    scaleY: Float,
    hl1: Offset,
    r1: Float,
    hl2: Offset,
    r2: Float
) {
    withTransform({ scale(1f, scaleY, pivot = Offset(cx, cy)) }) {
        drawOvalWithHalo(cx, cy, rx, ry, fillColor = InkDark, haloWidth = 6f)
        drawCircle(HaloWhite, radius = r1, center = hl1)
        drawCircle(HaloWhite.copy(alpha = 0.85f), radius = r2, center = hl2)
    }
}

private fun DrawScope.drawOvalWithHalo(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    fillColor: Color,
    haloWidth: Float
) {
    val expand = haloWidth / 2f
    drawOval(
        color = HaloWhite,
        topLeft = Offset(cx - rx - expand, cy - ry - expand),
        size = Size((rx + expand) * 2f, (ry + expand) * 2f)
    )
    drawOval(
        color = fillColor,
        topLeft = Offset(cx - rx, cy - ry),
        size = Size(rx * 2f, ry * 2f)
    )
}

private fun DrawScope.drawFilledPathWithHalo(
    path: Path,
    fillColor: Color,
    haloWidth: Float
) {
    drawPath(
        path = path,
        color = HaloWhite,
        style = Stroke(width = haloWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(path = path, color = fillColor)
}

private fun DrawScope.drawStrokedPathWithHalo(
    path: Path,
    color: Color,
    strokeWidth: Float,
    haloWidth: Float
) {
    drawPath(
        path = path,
        color = HaloWhite,
        style = Stroke(width = haloWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawHaloArc(
    x0: Float,
    y0: Float,
    cx1: Float,
    cy1: Float,
    cx2: Float,
    cy2: Float,
    x1: Float,
    y1: Float,
    strokeColor: Color = InkDark
) {
    val path = Path().apply {
        moveTo(x0, y0)
        cubicTo(cx1, cy1, cx2, cy2, x1, y1)
    }
    drawStrokedPathWithHalo(path, color = strokeColor, strokeWidth = 3.6f, haloWidth = 8f)
}
