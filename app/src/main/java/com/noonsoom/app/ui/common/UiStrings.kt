package com.noonsoom.app.ui.common

import androidx.annotation.StringRes
import com.noonsoom.app.R
import com.noonsoom.app.core.model.AnimalCharacter
import com.noonsoom.app.core.model.AppLanguage
import com.noonsoom.app.core.model.AppThemeMode
import com.noonsoom.app.core.model.ExerciseType
import com.noonsoom.app.core.model.OverlayEdge
import com.noonsoom.app.core.model.PursuitPattern

@StringRes
fun AnimalCharacter.nameRes(): Int = when (this) {
    AnimalCharacter.CAT -> R.string.animal_cat
    AnimalCharacter.RABBIT -> R.string.animal_rabbit
    AnimalCharacter.BEAR -> R.string.animal_bear
    AnimalCharacter.DOG -> R.string.animal_dog
    AnimalCharacter.FOX -> R.string.animal_fox
    AnimalCharacter.PENGUIN -> R.string.animal_penguin
    AnimalCharacter.CHICK -> R.string.animal_chick
    AnimalCharacter.OWL -> R.string.animal_owl
    AnimalCharacter.PANDA -> R.string.animal_panda
}

@StringRes
fun OverlayEdge.labelRes(): Int = when (this) {
    OverlayEdge.LEFT -> R.string.edge_left
    OverlayEdge.RIGHT -> R.string.edge_right
    OverlayEdge.TOP -> R.string.edge_top
    OverlayEdge.BOTTOM -> R.string.edge_bottom
    OverlayEdge.RANDOM -> R.string.edge_random
}

@StringRes
fun AppThemeMode.labelRes(): Int = when (this) {
    AppThemeMode.SYSTEM -> R.string.theme_system
    AppThemeMode.LIGHT -> R.string.theme_light
    AppThemeMode.DARK -> R.string.theme_dark
}

fun AppLanguage.nativeLabel(): String = when (this) {
    AppLanguage.SYSTEM -> displayName
    AppLanguage.KOREAN -> "한국어"
    AppLanguage.ENGLISH -> "English"
    AppLanguage.JAPANESE -> "日本語"
    AppLanguage.SPANISH -> "Español"
    AppLanguage.GERMAN -> "Deutsch"
    AppLanguage.FRENCH -> "Français"
    AppLanguage.PORTUGUESE -> "Português"
    AppLanguage.ITALIAN -> "Italiano"
    AppLanguage.CHINESE_SIMPLIFIED -> "简体中文"
    AppLanguage.CHINESE_TRADITIONAL -> "繁體中文"
    AppLanguage.ARABIC -> "العربية"
}

@StringRes
fun ExerciseType.titleRes(): Int = when (this) {
    ExerciseType.FOCUS_SHIFT -> R.string.ex_focus_title
    ExerciseType.PURSUIT_SACCADE -> R.string.ex_pursuit_title
    ExerciseType.BLINK_BREATHE -> R.string.ex_breathe_title
    ExerciseType.PALMING -> R.string.ex_palming_title
    ExerciseType.CONVERGENCE -> R.string.ex_convergence_title
}

@StringRes
fun ExerciseType.subtitleRes(): Int = when (this) {
    ExerciseType.FOCUS_SHIFT -> R.string.ex_focus_sub
    ExerciseType.PURSUIT_SACCADE -> R.string.ex_pursuit_sub
    ExerciseType.BLINK_BREATHE -> R.string.ex_breathe_sub
    ExerciseType.PALMING -> R.string.ex_palming_sub
    ExerciseType.CONVERGENCE -> R.string.ex_convergence_sub
}

@StringRes
fun ExerciseType.metricLabelRes(): Int = when (this) {
    ExerciseType.FOCUS_SHIFT -> R.string.ex_focus_metric
    ExerciseType.PURSUIT_SACCADE -> R.string.ex_breathe_metric
    ExerciseType.BLINK_BREATHE -> R.string.ex_breathe_metric
    ExerciseType.PALMING -> R.string.ex_breathe_metric
    ExerciseType.CONVERGENCE -> R.string.ex_breathe_metric
}

@StringRes
fun PursuitPattern.nameRes(): Int = when (this) {
    PursuitPattern.COMBO -> R.string.pattern_combo
    PursuitPattern.LEMNISCATE -> R.string.pattern_lemniscate
    PursuitPattern.LISSAJOUS -> R.string.pattern_lissajous
    PursuitPattern.SPIRAL -> R.string.pattern_spiral
    PursuitPattern.SACCADE -> R.string.pattern_saccade
}

@StringRes
fun PursuitPattern.descRes(): Int = when (this) {
    PursuitPattern.COMBO -> R.string.pattern_combo_desc
    PursuitPattern.LEMNISCATE -> R.string.pattern_lemniscate_desc
    PursuitPattern.LISSAJOUS -> R.string.pattern_lissajous_desc
    PursuitPattern.SPIRAL -> R.string.pattern_spiral_desc
    PursuitPattern.SACCADE -> R.string.pattern_saccade_desc
}
