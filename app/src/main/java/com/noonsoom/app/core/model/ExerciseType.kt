package com.noonsoom.app.core.model

enum class ExerciseType(
    val title: String,
    val subtitle: String,
    val durationLabel: String,
    val metricLabel: String,
    val metricUnit: String
) {
    FOCUS_SHIFT(
        title = "원근 교대 초점 훈련",
        subtitle = "근거리 란돌트 고리(C)와 원거리 응시를 교대해 모양체근을 이완합니다.",
        durationLabel = "약 3분",
        metricLabel = "정답률",
        metricUnit = "%"
    ),
    PURSUIT_SACCADE(
        title = "안구 추적·도약 운동",
        subtitle = "4종 궤적을 따라가며 외안근을 스트레칭합니다.",
        durationLabel = "40초",
        metricLabel = "완료율",
        metricUnit = "%"
    ),
    BLINK_BREATHE(
        title = "눈숨 스트레칭",
        subtitle = "동물 캐릭터와 함께 천천히 눈을 감고 뜨며 안구를 촉촉하게 쉬어줍니다.",
        durationLabel = "60초",
        metricLabel = "완료율",
        metricUnit = "%"
    ),
    PALMING(
        title = "팔밍 암실 휴식",
        subtitle = "따뜻한 손바닥으로 눈을 가볍게 덮어 빛을 차단하고 깊게 호흡하며 이완합니다.",
        durationLabel = "45초",
        metricLabel = "완료율",
        metricUnit = "%"
    ),
    CONVERGENCE(
        title = "근점 폭주 훈련",
        subtitle = "스마트폰을 천천히 당겼다 밀며 초점을 맞추는 양안 폭주 근육 훈련입니다.",
        durationLabel = "50초",
        metricLabel = "완료율",
        metricUnit = "%"
    );

    companion object {
        fun fromName(name: String?): ExerciseType =
            entries.firstOrNull { it.name == name } ?: BLINK_BREATHE
    }
}

enum class PursuitPattern(val displayName: String, val description: String) {
    COMBO("종합운동", "선택한 궤적 패턴을 순차적으로 수행"),
    LEMNISCATE("무한대 곡선 (∞)", "부드러운 8자 궤적 추적"),
    LISSAJOUS("리사주 궤적 (3:2)", "입체 교차 곡선 추적"),
    SPIRAL("원근 나선형", "크기가 변하는 나선 궤적"),
    SACCADE("고속 도약", "랜덤 위치로 빠른 시선 이동");

    companion object {
        val basePatterns: List<PursuitPattern> = listOf(LEMNISCATE, LISSAJOUS, SPIRAL, SACCADE)

        fun parseComboSet(raw: String?): Set<PursuitPattern> {
            if (raw.isNullOrBlank()) return basePatterns.toSet()
            val parsed = raw.split(",")
                .mapNotNull { token -> basePatterns.firstOrNull { it.name == token.trim() } }
                .toSet()
            return parsed.ifEmpty { basePatterns.toSet() }
        }
    }
}

enum class OverlayEdge(val displayName: String) {
    LEFT("왼쪽"),
    RIGHT("오른쪽"),
    TOP("위쪽"),
    BOTTOM("아래쪽"),
    RANDOM("랜덤");

    companion object {
        fun fromName(name: String?): OverlayEdge =
            entries.firstOrNull { it.name == name } ?: TOP
    }
}

enum class AppThemeMode(val displayName: String) {
    SYSTEM("시스템"),
    LIGHT("라이트"),
    DARK("다크");

    companion object {
        fun fromName(name: String?): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

enum class AppLanguage(val displayName: String, val languageTag: String) {
    SYSTEM("시스템 기본", ""),
    KOREAN("한국어", "ko"),
    ENGLISH("영어", "en"),
    JAPANESE("일본어", "ja"),
    SPANISH("스페인어", "es"),
    GERMAN("독일어", "de"),
    FRENCH("불어", "fr"),
    PORTUGUESE("포르투갈어", "pt"),
    ITALIAN("이탈리아어", "it"),
    CHINESE_SIMPLIFIED("중국어 간체", "zh-CN"),
    CHINESE_TRADITIONAL("중국어 번체", "zh-TW"),
    ARABIC("아랍어", "ar");

    companion object {
        fun fromName(name: String?): AppLanguage =
            entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}
