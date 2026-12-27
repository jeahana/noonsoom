package com.noonsoom.app.core.model

data class BlinkConfig(
    val isServiceEnabled: Boolean = true,
    val isTwentyRuleEnabled: Boolean = true,
    val blinkIntervalMinutes: Int = 5,
    val blinkCount: Int = 2,
    val nudgeIntervalMinutes: Int = 20,
    val overlayEdge: OverlayEdge = OverlayEdge.TOP,
    val overlayVerticalPosition: Float = 0.45f,
    val overlayScale: Float = 1.0f,
    val overlayAlpha: Float = 1.0f,
    val twentyRestAlpha: Float = 0.8f,
    val overlayPaddingTopDp: Int = 0,
    val overlayPaddingBottomDp: Int = 0,
    val overlayPaddingLeftDp: Int = 5,
    val overlayPaddingRightDp: Int = 5,
    val animalCharacter: AnimalCharacter = AnimalCharacter.CAT,
    val gracePeriodSeconds: Int = 30,
    val dndEnabled: Boolean = false,
    val dndStartMinutes: Int = 23 * 60, // 23:00
    val dndEndMinutes: Int = 7 * 60,    // 07:00
    val onboardingCompleted: Boolean = false,
    val focusShiftSets: Int = 8,
    val pursuitDurationSeconds: Int = 40,
    val breatheDurationSeconds: Int = 60,
    val dailyExerciseGoal: Int = 5,
    val dailyCareScoreGoal: Int = 80,
    val comboPursuitPatterns: Set<PursuitPattern> = PursuitPattern.basePatterns.toSet(),
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val themeColor: AppThemeColor = AppThemeColor.SAGE,
    val exerciseThemeMode: AppThemeMode = AppThemeMode.DARK,
    val isProUnlocked: Boolean = false
) {
    fun isWithinDnd(currentMinutesOfDay: Int): Boolean {
        if (!dndEnabled) return false
        return if (dndStartMinutes <= dndEndMinutes) {
            currentMinutesOfDay in dndStartMinutes until dndEndMinutes
        } else {
            currentMinutesOfDay >= dndStartMinutes || currentMinutesOfDay < dndEndMinutes
        }
    }
}
