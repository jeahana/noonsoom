package com.noonsoom.app.ui.common

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import com.noonsoom.app.core.model.AppLanguage
import java.util.Locale

fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

fun AppLanguage.resolveLocale(): Locale {
    if (languageTag.isEmpty()) return Locale.getDefault()
    return Locale.forLanguageTag(languageTag)
}

fun Context.createLocalizedContext(language: AppLanguage): Context {
    if (language == AppLanguage.SYSTEM) return this
    val locale = language.resolveLocale()
    val config = Configuration(resources.configuration).apply {
        setLocale(locale)
        setLocales(LocaleList(locale))
        setLayoutDirection(locale)
    }
    return createConfigurationContext(config)
}

fun applyAppLocale(context: Context, language: AppLanguage) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val localeManager = context.getSystemService(LocaleManager::class.java)
        localeManager?.applicationLocales = if (language.languageTag.isEmpty()) {
            LocaleList.getEmptyLocaleList()
        } else {
            LocaleList.forLanguageTags(language.languageTag)
        }
    }
}
