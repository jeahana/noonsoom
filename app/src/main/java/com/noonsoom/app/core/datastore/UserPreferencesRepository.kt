package com.noonsoom.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.AppLanguage
import com.noonsoom.app.core.model.AppThemeColor
import com.noonsoom.app.core.model.AppThemeMode
import com.noonsoom.app.core.model.BlinkConfig
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.core.model.PursuitPattern
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.noonsoomDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "noonsoom_preferences"
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val IS_SERVICE_ENABLED = booleanPreferencesKey("is_service_enabled")
        val IS_TWENTY_RULE_ENABLED = booleanPreferencesKey("is_twenty_rule_enabled")
        val BLINK_INTERVAL_MINUTES = intPreferencesKey("blink_interval_minutes")
        val BLINK_COUNT = intPreferencesKey("blink_count")
        val NUDGE_INTERVAL_MINUTES = intPreferencesKey("nudge_interval_minutes")
        val OVERLAY_EDGE = stringPreferencesKey("overlay_edge")
        val OVERLAY_VERTICAL_POSITION = floatPreferencesKey("overlay_vertical_position")
        val OVERLAY_SCALE = floatPreferencesKey("overlay_scale")
        val OVERLAY_ALPHA = floatPreferencesKey("overlay_alpha")
        val TWENTY_REST_ALPHA = floatPreferencesKey("twenty_rest_alpha")
        val OVERLAY_PADDING_TOP_DP = intPreferencesKey("overlay_padding_top_dp")
        val OVERLAY_PADDING_BOTTOM_DP = intPreferencesKey("overlay_padding_bottom_dp")
        val OVERLAY_PADDING_LEFT_DP = intPreferencesKey("overlay_padding_left_dp")
        val OVERLAY_PADDING_RIGHT_DP = intPreferencesKey("overlay_padding_right_dp")
        val ANIMAL_CHARACTER = stringPreferencesKey("animal_character")
        val GRACE_PERIOD_SECONDS = intPreferencesKey("grace_period_seconds")
        val DND_ENABLED = booleanPreferencesKey("dnd_enabled")
        val DND_START_MINUTES = intPreferencesKey("dnd_start_minutes")
        val DND_END_MINUTES = intPreferencesKey("dnd_end_minutes")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FOCUS_SHIFT_SETS = intPreferencesKey("focus_shift_sets")
        val PURSUIT_DURATION_SECONDS = intPreferencesKey("pursuit_duration_seconds")
        val BREATHE_DURATION_SECONDS = intPreferencesKey("breathe_duration_seconds")
        val DAILY_EXERCISE_GOAL = intPreferencesKey("daily_exercise_goal")
        val DAILY_CARE_SCORE_GOAL = intPreferencesKey("daily_care_score_goal")
        val COMBO_PURSUIT_PATTERNS = stringPreferencesKey("combo_pursuit_patterns")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_COLOR = stringPreferencesKey("theme_color")
        val EXERCISE_THEME_MODE = stringPreferencesKey("exercise_theme_mode")
        val IS_PRO_UNLOCKED = booleanPreferencesKey("is_pro_unlocked")
    }

    private val defaultOverlayScale: Float
        get() = if (context.resources.configuration.smallestScreenWidthDp >= 600) 2.0f else 1.0f

    val blinkConfigFlow: Flow<BlinkConfig> = context.noonsoomDataStore.data.map { prefs ->
        val isPro = prefs[Keys.IS_PRO_UNLOCKED] ?: false
        val savedCharacter = AnimalCharacter.fromName(prefs[Keys.ANIMAL_CHARACTER])
        val effectiveCharacter = if (!isPro && savedCharacter.isProOnly) AnimalCharacter.CAT else savedCharacter
        val effectiveBlinkCount = if (!isPro) 2 else (prefs[Keys.BLINK_COUNT] ?: 2).coerceIn(2, 5)
        val effectiveEdge = if (!isPro) OverlayEdge.TOP else OverlayEdge.fromName(prefs[Keys.OVERLAY_EDGE])
        val maxScale = if (isPro) 5.0f else 2.0f
        val effectiveScale = (prefs[Keys.OVERLAY_SCALE] ?: defaultOverlayScale).coerceIn(0.7f, maxScale)

        BlinkConfig(
            isServiceEnabled = prefs[Keys.IS_SERVICE_ENABLED] ?: true,
            isTwentyRuleEnabled = prefs[Keys.IS_TWENTY_RULE_ENABLED] ?: true,
            blinkIntervalMinutes = (prefs[Keys.BLINK_INTERVAL_MINUTES] ?: 5).coerceIn(1, 20),
            blinkCount = effectiveBlinkCount,
            nudgeIntervalMinutes = (prefs[Keys.NUDGE_INTERVAL_MINUTES] ?: 20).coerceIn(2, 60),
            overlayEdge = effectiveEdge,
            overlayVerticalPosition = (prefs[Keys.OVERLAY_VERTICAL_POSITION] ?: 0.45f).coerceIn(0.2f, 0.8f),
            overlayScale = effectiveScale,
            overlayAlpha = (prefs[Keys.OVERLAY_ALPHA] ?: 1.0f).coerceIn(0.4f, 1.0f),
            twentyRestAlpha = (prefs[Keys.TWENTY_REST_ALPHA] ?: 0.8f).coerceIn(0.4f, 1.0f),
            overlayPaddingTopDp = (prefs[Keys.OVERLAY_PADDING_TOP_DP] ?: 0).coerceIn(0, 64),
            overlayPaddingBottomDp = (prefs[Keys.OVERLAY_PADDING_BOTTOM_DP] ?: 0).coerceIn(0, 64),
            overlayPaddingLeftDp = (prefs[Keys.OVERLAY_PADDING_LEFT_DP] ?: 5).coerceIn(0, 64),
            overlayPaddingRightDp = (prefs[Keys.OVERLAY_PADDING_RIGHT_DP] ?: 5).coerceIn(0, 64),
            animalCharacter = effectiveCharacter,
            gracePeriodSeconds = prefs[Keys.GRACE_PERIOD_SECONDS] ?: 30,
            dndEnabled = prefs[Keys.DND_ENABLED] ?: false,
            dndStartMinutes = prefs[Keys.DND_START_MINUTES] ?: (23 * 60),
            dndEndMinutes = prefs[Keys.DND_END_MINUTES] ?: (7 * 60),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            focusShiftSets = (prefs[Keys.FOCUS_SHIFT_SETS] ?: 8).coerceIn(7, 10),
            pursuitDurationSeconds = (prefs[Keys.PURSUIT_DURATION_SECONDS] ?: 40).coerceIn(35, 55),
            breatheDurationSeconds = (prefs[Keys.BREATHE_DURATION_SECONDS] ?: 60).coerceIn(50, 80),
            dailyExerciseGoal = (prefs[Keys.DAILY_EXERCISE_GOAL] ?: 5).coerceIn(1, 20),
            dailyCareScoreGoal = (prefs[Keys.DAILY_CARE_SCORE_GOAL] ?: 80).coerceIn(50, 100),
            comboPursuitPatterns = PursuitPattern.parseComboSet(prefs[Keys.COMBO_PURSUIT_PATTERNS]),
            appLanguage = AppLanguage.fromName(prefs[Keys.APP_LANGUAGE]),
            themeMode = AppThemeMode.fromName(prefs[Keys.THEME_MODE]),
            themeColor = AppThemeColor.fromName(prefs[Keys.THEME_COLOR]),
            exerciseThemeMode = prefs[Keys.EXERCISE_THEME_MODE]?.let { AppThemeMode.fromName(it) } ?: AppThemeMode.DARK,
            isProUnlocked = isPro
        )
    }

    suspend fun setServiceEnabled(enabled: Boolean) {
        context.noonsoomDataStore.edit { it[Keys.IS_SERVICE_ENABLED] = enabled }
    }

    suspend fun setTwentyRuleEnabled(enabled: Boolean) {
        context.noonsoomDataStore.edit { it[Keys.IS_TWENTY_RULE_ENABLED] = enabled }
    }

    suspend fun setBlinkIntervalMinutes(minutes: Int) {
        context.noonsoomDataStore.edit { it[Keys.BLINK_INTERVAL_MINUTES] = minutes.coerceIn(1, 20) }
    }

    suspend fun setBlinkCount(count: Int) {
        context.noonsoomDataStore.edit { it[Keys.BLINK_COUNT] = count.coerceIn(2, 5) }
    }

    suspend fun setNudgeIntervalMinutes(minutes: Int) {
        context.noonsoomDataStore.edit { it[Keys.NUDGE_INTERVAL_MINUTES] = minutes.coerceIn(2, 60) }
    }

    suspend fun setOverlayEdge(edge: OverlayEdge) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_EDGE] = edge.name }
    }

    suspend fun setOverlayVerticalPosition(position: Float) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_VERTICAL_POSITION] = position.coerceIn(0.2f, 0.8f) }
    }

    suspend fun setOverlayScale(scale: Float) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_SCALE] = scale.coerceIn(0.7f, 5.0f) }
    }

    suspend fun setOverlayAlpha(alpha: Float) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_ALPHA] = alpha.coerceIn(0.4f, 1.0f) }
    }

    suspend fun setTwentyRestAlpha(alpha: Float) {
        context.noonsoomDataStore.edit { it[Keys.TWENTY_REST_ALPHA] = alpha.coerceIn(0.4f, 1.0f) }
    }

    suspend fun setOverlayPaddingTop(dp: Int) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_PADDING_TOP_DP] = dp.coerceIn(0, 64) }
    }

    suspend fun setOverlayPaddingBottom(dp: Int) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_PADDING_BOTTOM_DP] = dp.coerceIn(0, 64) }
    }

    suspend fun setOverlayPaddingLeft(dp: Int) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_PADDING_LEFT_DP] = dp.coerceIn(0, 64) }
    }

    suspend fun setOverlayPaddingRight(dp: Int) {
        context.noonsoomDataStore.edit { it[Keys.OVERLAY_PADDING_RIGHT_DP] = dp.coerceIn(0, 64) }
    }

    suspend fun resetOverlayPadding() {
        context.noonsoomDataStore.edit {
            it[Keys.OVERLAY_PADDING_TOP_DP] = 0
            it[Keys.OVERLAY_PADDING_BOTTOM_DP] = 0
            it[Keys.OVERLAY_PADDING_LEFT_DP] = 5
            it[Keys.OVERLAY_PADDING_RIGHT_DP] = 5
        }
    }

    suspend fun setAnimalCharacter(character: AnimalCharacter) {
        context.noonsoomDataStore.edit { it[Keys.ANIMAL_CHARACTER] = character.name }
    }

    suspend fun setGracePeriodSeconds(seconds: Int) {
        context.noonsoomDataStore.edit { it[Keys.GRACE_PERIOD_SECONDS] = seconds.coerceIn(5, 300) }
    }

    suspend fun setDndEnabled(enabled: Boolean) {
        context.noonsoomDataStore.edit { it[Keys.DND_ENABLED] = enabled }
    }

    suspend fun setDndWindow(startMinutes: Int, endMinutes: Int) {
        context.noonsoomDataStore.edit {
            it[Keys.DND_START_MINUTES] = startMinutes.coerceIn(0, 24 * 60 - 1)
            it[Keys.DND_END_MINUTES] = endMinutes.coerceIn(0, 24 * 60 - 1)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.noonsoomDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setFocusShiftSets(sets: Int) {
        context.noonsoomDataStore.edit { it[Keys.FOCUS_SHIFT_SETS] = sets.coerceIn(7, 10) }
    }

    suspend fun setPursuitDurationSeconds(seconds: Int) {
        context.noonsoomDataStore.edit { it[Keys.PURSUIT_DURATION_SECONDS] = seconds.coerceIn(35, 55) }
    }

    suspend fun setBreatheDurationSeconds(seconds: Int) {
        context.noonsoomDataStore.edit { it[Keys.BREATHE_DURATION_SECONDS] = seconds.coerceIn(50, 80) }
    }

    suspend fun setDailyExerciseGoal(goal: Int) {
        context.noonsoomDataStore.edit { it[Keys.DAILY_EXERCISE_GOAL] = goal.coerceIn(1, 20) }
    }

    suspend fun setDailyCareScoreGoal(goal: Int) {
        context.noonsoomDataStore.edit { it[Keys.DAILY_CARE_SCORE_GOAL] = goal.coerceIn(50, 100) }
    }

    suspend fun toggleComboPursuitPattern(pattern: PursuitPattern) {
        if (pattern !in PursuitPattern.basePatterns) return
        context.noonsoomDataStore.edit { prefs ->
            val current = PursuitPattern.parseComboSet(prefs[Keys.COMBO_PURSUIT_PATTERNS]).toMutableSet()
            if (pattern in current) {
                if (current.size > 1) {
                    current.remove(pattern)
                }
            } else {
                current.add(pattern)
            }
            prefs[Keys.COMBO_PURSUIT_PATTERNS] = PursuitPattern.basePatterns
                .filter { it in current }
                .joinToString(",") { it.name }
        }
    }

    suspend fun resetExerciseSettings() {
        context.noonsoomDataStore.edit {
            it[Keys.FOCUS_SHIFT_SETS] = 8
            it[Keys.PURSUIT_DURATION_SECONDS] = 40
            it[Keys.BREATHE_DURATION_SECONDS] = 60
            it[Keys.COMBO_PURSUIT_PATTERNS] = PursuitPattern.basePatterns.joinToString(",") { p -> p.name }
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.noonsoomDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.noonsoomDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setThemeColor(color: AppThemeColor) {
        context.noonsoomDataStore.edit { it[Keys.THEME_COLOR] = color.name }
    }

    suspend fun setExerciseThemeMode(mode: AppThemeMode) {
        context.noonsoomDataStore.edit { it[Keys.EXERCISE_THEME_MODE] = mode.name }
    }

    suspend fun setProUnlocked(unlocked: Boolean) {
        context.noonsoomDataStore.edit { it[Keys.IS_PRO_UNLOCKED] = unlocked }
    }
}
