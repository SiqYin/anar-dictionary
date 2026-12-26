package com.siqyin.anardictionary.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.siqyin.anardictionary.data.translate.TranslateLanguageState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class UyghurDisplayMode(val code: String) {
    BOTH("both"),
    ARABIC_ONLY("arabic"),
    LATIN_ONLY("latin");

    companion object {
        fun fromCode(code: String?): UyghurDisplayMode =
            entries.firstOrNull { it.code == code } ?: BOTH
    }
}

enum class AppLanguage(val tag: String) {
    SYSTEM("system"),
    ZH_HANS("zh-Hans"),
    ZH_HANT("zh-Hant"),
    EN("en"),
    JA("ja"),
    UG("ug"),
    UG_LATN("ug-Latn");

    companion object {
        fun fromTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.tag == tag } ?: SYSTEM
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String?): ThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

data class UserPreferences(
    val uyghurDisplayMode: UyghurDisplayMode = UyghurDisplayMode.BOTH,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val showPronunciation: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val skippedUpdateVersion: String = "",
    val translateApiBaseUrl: String = DEFAULT_INDEX_TRANSLATE_BASE,
    val translateModel: String = DEFAULT_INDEX_TRANSLATE_MODEL,
    val translateApiKey: String = "",
    val translateLanguageState: TranslateLanguageState = TranslateLanguageState(),
) {
    companion object {
        const val DEFAULT_INDEX_TRANSLATE_BASE = "https://index-translate.bilibili.com/v1"
        const val DEFAULT_INDEX_TRANSLATE_MODEL = "Index-Translate-2B"
        val AVAILABLE_MODELS = listOf(
            "Index-Translate-2B",
            "Index-Translate-9B",
            "Index-Translate-35B-A3B",
        )
    }
}

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "anar_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val UYGHUR_DISPLAY = stringPreferencesKey("uyghur_display_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val SHOW_PRONUNCIATION = booleanPreferencesKey("show_pronunciation")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val SKIPPED_UPDATE = stringPreferencesKey("skipped_update_version")
        val TRANSLATE_API_BASE = stringPreferencesKey("translate_api_base")
        val TRANSLATE_MODEL = stringPreferencesKey("translate_model")
        val TRANSLATE_API_KEY = stringPreferencesKey("translate_api_key")
        val TRANSLATE_INPUT_LANG = stringPreferencesKey("translate_input_lang")
        val TRANSLATE_OUTPUT_LANG = stringPreferencesKey("translate_output_lang")
        val TRANSLATE_OUTPUT_UG_SCRIPT = stringPreferencesKey("translate_output_ug_script")
        val TRANSLATE_OUTPUT_ZH_VARIANT = stringPreferencesKey("translate_output_zh_variant")
        val TRANSLATE_LAST_NON_UG_LANG = stringPreferencesKey("translate_last_non_ug_lang")
    }

    val preferences: Flow<UserPreferences> = context.userDataStore.data.map { prefs ->
        UserPreferences(
            uyghurDisplayMode = UyghurDisplayMode.fromCode(prefs[Keys.UYGHUR_DISPLAY]),
            appLanguage = AppLanguage.fromTag(prefs[Keys.APP_LANGUAGE]),
            showPronunciation = prefs[Keys.SHOW_PRONUNCIATION] ?: true,
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE]),
            useDynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            skippedUpdateVersion = prefs[Keys.SKIPPED_UPDATE].orEmpty(),
            translateApiBaseUrl = prefs[Keys.TRANSLATE_API_BASE]
                ?.takeIf { it.isNotBlank() }
                ?: UserPreferences.DEFAULT_INDEX_TRANSLATE_BASE,
            translateModel = prefs[Keys.TRANSLATE_MODEL]
                ?.takeIf { it.isNotBlank() }
                ?: UserPreferences.DEFAULT_INDEX_TRANSLATE_MODEL,
            translateApiKey = prefs[Keys.TRANSLATE_API_KEY].orEmpty(),
            translateLanguageState = TranslateLanguageState.restore(
                inputLangName = prefs[Keys.TRANSLATE_INPUT_LANG],
                outputLangName = prefs[Keys.TRANSLATE_OUTPUT_LANG],
                outputUyghurScriptName = prefs[Keys.TRANSLATE_OUTPUT_UG_SCRIPT],
                outputChineseVariantName = prefs[Keys.TRANSLATE_OUTPUT_ZH_VARIANT],
                lastNonUgLang = prefs[Keys.TRANSLATE_LAST_NON_UG_LANG],
            ),
        )
    }

    suspend fun setUyghurDisplayMode(mode: UyghurDisplayMode) {
        context.userDataStore.edit { it[Keys.UYGHUR_DISPLAY] = mode.code }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.userDataStore.edit { it[Keys.APP_LANGUAGE] = language.tag }
    }

    suspend fun setShowPronunciation(show: Boolean) {
        context.userDataStore.edit { it[Keys.SHOW_PRONUNCIATION] = show }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.userDataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.userDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setSkippedUpdateVersion(versionTag: String) {
        context.userDataStore.edit { it[Keys.SKIPPED_UPDATE] = versionTag.trim() }
    }

    suspend fun setTranslateConfig(apiBase: String, model: String, apiKey: String) {
        context.userDataStore.edit {
            it[Keys.TRANSLATE_API_BASE] = apiBase.trim().trimEnd('/')
                .ifEmpty { UserPreferences.DEFAULT_INDEX_TRANSLATE_BASE }
            it[Keys.TRANSLATE_MODEL] = model.trim()
                .ifEmpty { UserPreferences.DEFAULT_INDEX_TRANSLATE_MODEL }
            it[Keys.TRANSLATE_API_KEY] = apiKey.trim()
        }
    }

    suspend fun setTranslateLanguageState(state: TranslateLanguageState) {
        context.userDataStore.edit {
            it[Keys.TRANSLATE_INPUT_LANG] = state.inputLang.name
            it[Keys.TRANSLATE_OUTPUT_LANG] = state.outputLang.name
            it[Keys.TRANSLATE_OUTPUT_UG_SCRIPT] = state.outputUyghurScript.name
            it[Keys.TRANSLATE_OUTPUT_ZH_VARIANT] = state.outputChineseVariant.name
            it[Keys.TRANSLATE_LAST_NON_UG_LANG] = state.lastNonUgLang
        }
    }
}
