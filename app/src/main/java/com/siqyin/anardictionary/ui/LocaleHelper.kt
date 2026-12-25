package com.siqyin.anardictionary.ui

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.siqyin.anardictionary.data.prefs.AppLanguage
import java.util.Locale

enum class ResolvedLocale(val tag: String, val isTraditionalChinese: Boolean, val isRtl: Boolean) {
    ZH_HANS("zh-Hans", false, false),
    ZH_HANT("zh-Hant", true, false),
    EN("en", false, false),
    JA("ja", false, false),
    UG("ug", false, true),
    UG_LATN("ug-Latn", false, false),
}

data class AppLocaleState(
    val resolved: ResolvedLocale,
    val context: Context,
    val configuration: Configuration,
    val layoutDirection: LayoutDirection,
)

/**
 * Custom CompositionLocal that survives Android Dialog / Popup / ModalBottomSheet
 * window boundaries where `ProvideAndroidCompositionLocals` resets standard locals.
 */
val LocalAppLocaleState = compositionLocalOf<AppLocaleState?> { null }

@Composable
fun WithAppLocale(content: @Composable () -> Unit) {
    val state = LocalAppLocaleState.current
    if (state != null) {
        CompositionLocalProvider(
            LocalContext provides state.context,
            LocalConfiguration provides state.configuration,
            LocalLayoutDirection provides state.layoutDirection,
            content = content,
        )
    } else {
        content()
    }
}

object LocaleHelper {

    fun resolve(appLanguage: AppLanguage): ResolvedLocale {
        return when (appLanguage) {
            AppLanguage.ZH_HANS -> ResolvedLocale.ZH_HANS
            AppLanguage.ZH_HANT -> ResolvedLocale.ZH_HANT
            AppLanguage.EN -> ResolvedLocale.EN
            AppLanguage.JA -> ResolvedLocale.JA
            AppLanguage.UG -> ResolvedLocale.UG
            AppLanguage.UG_LATN -> ResolvedLocale.UG_LATN
            AppLanguage.SYSTEM -> {
                val sysLocales = Resources.getSystem().configuration.locales
                val primary = if (!sysLocales.isEmpty) sysLocales.get(0) else Locale.getDefault()
                classifySystemLocale(primary)
            }
        }
    }

    fun classifySystemLocale(locale: Locale?): ResolvedLocale {
        if (locale == null) return ResolvedLocale.EN
        val lang = locale.language.lowercase()
        val script = locale.script.lowercase()
        return when {
            lang == "ug" && script == "latn" -> ResolvedLocale.UG_LATN
            lang == "ug" -> ResolvedLocale.UG
            lang == "ja" -> ResolvedLocale.JA
            lang == "zh" -> {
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
        ResolvedLocale.JA -> Locale.JAPANESE
        ResolvedLocale.UG -> Locale.forLanguageTag("ug")
        ResolvedLocale.UG_LATN -> Locale.forLanguageTag("ug-Latn")
    }

    fun wrapConfiguration(base: Context, resolved: ResolvedLocale): Configuration {
        val locale = toJavaLocale(resolved)
        val config = Configuration(base.resources.configuration)
        config.setLocales(LocaleList(locale))
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return config
    }

    fun wrapContext(base: Context, resolved: ResolvedLocale): Context {
        val config = wrapConfiguration(base, resolved)
        return base.createConfigurationContext(config)
    }
}
