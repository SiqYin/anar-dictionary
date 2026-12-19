package com.siqyin.anardictionary.ui

import android.content.Context
import android.content.res.Configuration
import androidx.core.os.LocaleListCompat
import com.siqyin.anardictionary.data.prefs.AppLanguage
import java.util.Locale

enum class ResolvedLocale(val tag: String, val isTraditionalChinese: Boolean, val isRtl: Boolean) {
    ZH_HANS("zh-Hans", false, false),
    ZH_HANT("zh-Hant", true, false),
    EN("en", false, false),
    UG("ug", false, true),
}

object LocaleHelper {

    fun resolve(appLanguage: AppLanguage): ResolvedLocale {
        return when (appLanguage) {
            AppLanguage.ZH_HANS -> ResolvedLocale.ZH_HANS
            AppLanguage.ZH_HANT -> ResolvedLocale.ZH_HANT
            AppLanguage.EN -> ResolvedLocale.EN
            AppLanguage.UG -> ResolvedLocale.UG
            AppLanguage.SYSTEM -> {
                val locales = LocaleListCompat.getAdjustedDefault()
                val primary = if (!locales.isEmpty) locales.get(0) else Locale.getDefault()
                classifySystemLocale(primary)
            }
        }
    }

    fun classifySystemLocale(locale: Locale?): ResolvedLocale {
        if (locale == null) return ResolvedLocale.EN
        val lang = locale.language.lowercase()
        return when {
            lang == "ug" -> ResolvedLocale.UG
            lang == "zh" -> {
                val script = locale.script.lowercase()
                val country = locale.country.uppercase()
                if (script == "hant" || country in setOf("TW", "HK", "MO")) {
                    ResolvedLocale.ZH_HANT
                } else {
                    ResolvedLocale.ZH_HANS
                }
            }
            else -> ResolvedLocale.EN
        }
    }

    fun toJavaLocale(resolved: ResolvedLocale): Locale = when (resolved) {
        ResolvedLocale.ZH_HANS -> Locale.forLanguageTag("zh-Hans-CN")
        ResolvedLocale.ZH_HANT -> Locale.forLanguageTag("zh-Hant-TW")
        ResolvedLocale.EN -> Locale.ENGLISH
        ResolvedLocale.UG -> Locale.forLanguageTag("ug")
    }

    fun wrapContext(base: Context, resolved: ResolvedLocale): Context {
        val locale = toJavaLocale(resolved)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
