package com.noonsoom.app.core.model

enum class AnimalCharacter(
    val displayName: String,
    val description: String
) {
    BEAR("베어", "포근하고 듬직한 곰돌이"),
    CAT("냥이", "도도하고 나른한 고양이"),
    RABBIT("토끼", "초롱초롱한 귀요미 토끼"),
    DOG("멍이", "다정하고 순한 강아지"),
    FOX("여우", "살짝 웃는 영리한 여우"),
    PENGUIN("펭귄", "동글동글 차분한 펭귄"),
    CHICK("병아리", "작고 발랄한 노란 병아리"),
    OWL("부엉이", "지긋이 바라보는 부엉이"),
    PANDA("판다", "느긋하고 순둥한 판다");

    companion object {
        fun fromName(name: String?): AnimalCharacter =
            entries.firstOrNull { it.name == name } ?: CAT
    }
}
