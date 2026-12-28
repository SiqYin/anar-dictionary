package com.siqyin.anardictionary.ui.screens

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.siqyin.anardictionary.BuildConfig
import com.siqyin.anardictionary.R
import com.siqyin.anardictionary.data.prefs.AppLanguage
import com.siqyin.anardictionary.data.prefs.ThemeMode
import com.siqyin.anardictionary.data.prefs.UserPreferences
import com.siqyin.anardictionary.data.prefs.UyghurDisplayMode
import com.siqyin.anardictionary.ui.components.AnimatedPillSelector
import java.text.NumberFormat

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    totalDbEntries: Int,
    isCheckingUpdate: Boolean,
    onBack: () -> Unit,
    onSetUyghurDisplayMode: (UyghurDisplayMode) -> Unit,
    onSetAppLanguage: (AppLanguage) -> Unit,
    onSetShowPronunciation: (Boolean) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSaveTranslateConfig: (apiBase: String, model: String, apiKey: String) -> Unit,
    onCheckForUpdate: () -> Unit,
    onNotify: (String) -> Unit,
) {
    var apiBase by remember(prefs.translateApiBaseUrl) { mutableStateOf(prefs.translateApiBaseUrl) }
    var model by remember(prefs.translateModel) { mutableStateOf(prefs.translateModel) }
    var apiKey by remember(prefs.translateApiKey) { mutableStateOf(prefs.translateApiKey) }
    val savedMsg = stringResource(R.string.saved)
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val keyboardInstalled = remember(context) {
        context.packageManager.getLaunchIntentForPackage("com.siqyin.uyghurkeyboard") != null
    }

    val displayModes = remember {
        listOf(UyghurDisplayMode.BOTH, UyghurDisplayMode.ARABIC_ONLY, UyghurDisplayMode.LATIN_ONLY)
    }
    val themeModes = remember { listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK) }

    val displayBothLabel = stringResource(R.string.display_both)
    val displayArLabel = stringResource(R.string.display_arabic_only)
    val displayLaLabel = stringResource(R.string.display_latin_only)
    val themeSysLabel = stringResource(R.string.theme_system)
    val themeLightLabel = stringResource(R.string.theme_light)
    val themeDarkLabel = stringResource(R.string.theme_dark)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1. Uyghur Display Mode
            SettingsSectionCard(title = stringResource(R.string.settings_uyghur_display)) {
                val shortAr = stringResource(R.string.ug_script_arabic)
                val shortLa = stringResource(R.string.ug_script_latin)
                AnimatedPillSelector(
                    items = displayModes,
                    selectedIndex = displayModes.indexOf(prefs.uyghurDisplayMode),
                    labelOf = {
                        when (it) {
                            UyghurDisplayMode.BOTH -> "$shortAr+$shortLa"
                            UyghurDisplayMode.ARABIC_ONLY -> shortAr
                            UyghurDisplayMode.LATIN_ONLY -> shortLa
                        }
                    },
                    onSelect = { _, mode -> onSetUyghurDisplayMode(mode) },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (prefs.uyghurDisplayMode) {
                        UyghurDisplayMode.BOTH -> displayBothLabel
                        UyghurDisplayMode.ARABIC_ONLY -> displayArLabel
                        UyghurDisplayMode.LATIN_ONLY -> displayLaLabel
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // 2. App Language (6 languages + Follow System)
            SettingsSectionCard(title = stringResource(R.string.settings_app_language)) {
                val langOptions = listOf(
                    AppLanguage.SYSTEM to R.string.app_lang_system,
                    AppLanguage.ZH_HANS to R.string.app_lang_zh_hans,
                    AppLanguage.ZH_HANT to R.string.app_lang_zh_hant,
                    AppLanguage.EN to R.string.app_lang_en,
                    AppLanguage.JA to R.string.app_lang_ja,
                    AppLanguage.UG to R.string.app_lang_ug,
                    AppLanguage.UG_LATN to R.string.app_lang_ug_latn,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    langOptions.forEach { (lang, labelRes) ->
                        FilterChip(
                            selected = prefs.appLanguage == lang,
                            onClick = { onSetAppLanguage(lang) },
                            shape = RoundedCornerShape(999.dp),
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
            }

            // 3. Theme, Dynamic Color & Pronunciation
            SettingsSectionCard(title = stringResource(R.string.settings_theme)) {
                AnimatedPillSelector(
                    items = themeModes,
                    selectedIndex = themeModes.indexOf(prefs.themeMode),
                    labelOf = {
                        when (it) {
                            ThemeMode.SYSTEM -> themeSysLabel
                            ThemeMode.LIGHT -> themeLightLabel
                            ThemeMode.DARK -> themeDarkLabel
                        }
                    },
                    onSelect = { _, mode -> onSetThemeMode(mode) },
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetDynamicColor(!prefs.useDynamicColor) }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.settings_dynamic_color),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = prefs.useDynamicColor,
                            onCheckedChange = onSetDynamicColor,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSetShowPronunciation(!prefs.showPronunciation) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.settings_pronunciation),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = prefs.showPronunciation,
                        onCheckedChange = onSetShowPronunciation,
                    )
                }
            }

            // 4. Index-Translate API Settings
            SettingsSectionCard(title = stringResource(R.string.settings_translate_section)) {
                Text(
                    text = stringResource(R.string.settings_model),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    UserPreferences.AVAILABLE_MODELS.forEach { m ->
                        FilterChip(
                            selected = model == m,
                            onClick = { model = m },
                            shape = RoundedCornerShape(999.dp),
                            label = { Text(m.removePrefix("Index-Translate-")) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiBase,
                    onValueChange = { apiBase = it },
                    label = { Text(stringResource(R.string.settings_api_base)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text(stringResource(R.string.settings_api_key)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveTranslateConfig(apiBase, model, apiKey)
                        onNotify(savedMsg)
                    },
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.save))
                }
            }

            // 5. Anar Ecosystem (companion app linkage)
            SettingsSectionCard(title = stringResource(R.string.ecosystem_section_title)) {
                Text(
                    text = stringResource(R.string.ecosystem_motto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.ecosystem_keyboard_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.ecosystem_keyboard_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            val launch = context.packageManager.getLaunchIntentForPackage("com.siqyin.uyghurkeyboard")
                            if (launch != null) {
                                runCatching { context.startActivity(launch) }
                            } else {
                                uriHandler.openUri("https://github.com/SiqYin/uyghur-keyboard/releases/latest")
                            }
                        },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1.3f),
                    ) {
                        Text(
                            text = stringResource(
                                if (keyboardInstalled) R.string.ecosystem_open_keyboard else R.string.ecosystem_download_keyboard,
                            ),
                        )
                    }
                    FilledTonalButton(
                        onClick = { uriHandler.openUri("https://github.com/SiqYin/uyghur-keyboard") },
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(0.9f),
                    ) {
                        Text(stringResource(R.string.ecosystem_github))
                    }
                }
            }

            // 6. About & Open-Source Credits
            SettingsSectionCard(title = stringResource(R.string.settings_about_section)) {
                if (totalDbEntries > 0) {
                    val formatted = remember(totalDbEntries) {
                        NumberFormat.getIntegerInstance().format(totalDbEntries)
                    }
                    Text(
                        text = stringResource(R.string.settings_db_stats, formatted),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(
                    text = stringResource(R.string.settings_credits),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            uriHandler.openUri("https://github.com/SiqYin/anar-dictionary/releases/latest")
                        }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} · GitHub Releases",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // 6. Manual Check for Updates button (always placed at the very bottom, ignores skipped version)
            FilledTonalButton(
                onClick = onCheckForUpdate,
                enabled = !isCheckingUpdate,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                if (isCheckingUpdate) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.checking_update))
                } else {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.check_update),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
