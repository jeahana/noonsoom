package com.noonsoom.app.core.model

enum class AppThemeColor(
    val lightSwatchHex: Long,
    val darkSwatchHex: Long
) {
    SAGE(0xFF005744, 0xFF88D5BC),
    OCEAN(0xFF165775, 0xFF8ACAE8),
    AMBER(0xFF8A5016, 0xFFF2BE85),
    LAVENDER(0xFF5A498A, 0xFFC9B9F5),
    STONE(0xFF424947, 0xFFBFC8C4);

    companion object {
        fun fromName(name: String?): AppThemeColor =
            entries.firstOrNull { it.name == name } ?: SAGE
    }
}
