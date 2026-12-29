package com.siqyin.anardictionary

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.siqyin.anardictionary.core.tts.AnarSpeechController
import com.siqyin.anardictionary.core.tts.UyghurTtsModelManager
import com.siqyin.anardictionary.core.tts.VoicePackState
import com.siqyin.anardictionary.core.uyghur.AffixGuide
import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.data.db.DbInitState
import com.siqyin.anardictionary.data.prefs.ThemeMode
import com.siqyin.anardictionary.data.prefs.UserPreferences
import com.siqyin.anardictionary.data.repository.DictEntry
import com.siqyin.anardictionary.data.repository.SearchResponse
import com.siqyin.anardictionary.data.repository.TranslationAnalysisResult
import com.siqyin.anardictionary.data.translate.InputLang
import com.siqyin.anardictionary.data.translate.OutputLang
import com.siqyin.anardictionary.data.translate.TranslateLanguageState
import com.siqyin.anardictionary.data.translate.TranslationResult
import com.siqyin.anardictionary.data.translate.UyghurScript
import com.siqyin.anardictionary.data.update.SemVerComparator
import com.siqyin.anardictionary.data.update.UpdateInfo
import com.siqyin.anardictionary.ui.AppLocaleState
import com.siqyin.anardictionary.ui.LocalAppLocaleState
import com.siqyin.anardictionary.ui.LocaleHelper
import com.siqyin.anardictionary.ui.WithAppLocale
import com.siqyin.anardictionary.ui.components.UpdateAvailableDialog
import com.siqyin.anardictionary.ui.components.VoicePackDownloadBanner
import com.siqyin.anardictionary.ui.components.VoicePackDownloadPromptDialog
import com.siqyin.anardictionary.ui.screens.AffixDetailScreen
import com.siqyin.anardictionary.ui.screens.ConverterScreen
import com.siqyin.anardictionary.ui.screens.DictionaryScreen
import com.siqyin.anardictionary.ui.screens.GrammarGuideScreen
import com.siqyin.anardictionary.ui.screens.SettingsScreen
import com.siqyin.anardictionary.ui.screens.TranslateScreen
import com.siqyin.anardictionary.ui.theme.AnarDictionaryTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val importVoiceLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            (application as AnarApplication).ttsModelManager.importLocalModel(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AnarApplication

        setContent {
            val prefs by app.preferencesRepository.preferences.collectAsState(initial = UserPreferences())
            val resolvedLocale = remember(prefs.appLanguage) { LocaleHelper.resolve(prefs.appLanguage) }
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, resolvedLocale) {
                LocaleHelper.wrapContext(baseContext, resolvedLocale)
            }
            val localizedConfig = remember(localizedContext) {
                Configuration(localizedContext.resources.configuration)
            }
            val layoutDirection = if (resolvedLocale.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val appLocaleState = remember(resolvedLocale, localizedContext, localizedConfig, layoutDirection) {
                AppLocaleState(
                    resolved = resolvedLocale,
                    context = localizedContext,
                    configuration = localizedConfig,
                    layoutDirection = layoutDirection,
                )
            }
            val darkTheme = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                )
            }

            CompositionLocalProvider(
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalAppLocaleState provides appLocaleState,
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig,
                LocalLayoutDirection provides layoutDirection,
            ) {
                AnarDictionaryTheme(
                    darkTheme = darkTheme,
                    dynamicColor = prefs.useDynamicColor,
                ) {
                    AnarRootApp(
                        app = app,
                        prefs = prefs,
                        useTraditionalChinese = resolvedLocale.isTraditionalChinese,
                        localeTag = resolvedLocale.tag,
                        onRequestImportVoicePack = {
                            runCatching { importVoiceLauncher.launch(arrayOf("*/*")) }
                        },
                    )
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        (application as AnarApplication).speechController.stop()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnarRootApp(
    app: AnarApplication,
    prefs: UserPreferences,
    useTraditionalChinese: Boolean,
    localeTag: String,
    onRequestImportVoicePack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // 3 primary screens: 0 = Dictionary, 1 = Converter, 2 = Translate
    var currentTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var showGrammarGuide by remember { mutableStateOf(false) }
    var activeAffixGuide by remember { mutableStateOf<AffixGuide?>(null) }
    var showThemeMenu by remember { mutableStateOf(false) }

    BackHandler(enabled = showSettings || activeAffixGuide != null || showGrammarGuide) {
        when {
            showSettings -> showSettings = false
            activeAffixGuide != null -> activeAffixGuide = null
            showGrammarGuide -> showGrammarGuide = false
        }
    }

    // Update checker state
    var pendingUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var isCheckingUpdate by remember { mutableStateOf(false) }

    // Offline Uyghur TTS & system TTS state
    val speechState by app.speechController.speechState.collectAsState()
    val voicePackState by app.speechController.voicePackState.collectAsState()
    var showVoicePackPrompt by remember { mutableStateOf(false) }
    var pendingSpeakAfterDownload by remember { mutableStateOf<Pair<String, String>?>(null) }
    var dismissedBannerError by remember { mutableStateOf(false) }
    var previousVoicePackState by remember { mutableStateOf<VoicePackState?>(null) }
    val ttsInstallDoneMsg = stringResource(R.string.tts_install_done)

    val handleSpeakUyghur: (String, String) -> Unit = { text, key ->
        val started = app.speechController.speakUyghur(text, key)
        if (!started) {
            pendingSpeakAfterDownload = text to key
            showVoicePackPrompt = true
        }
    }

    LaunchedEffect(voicePackState) {
        val prev = previousVoicePackState
        previousVoicePackState = voicePackState
        if (voicePackState is VoicePackState.Downloading ||
            voicePackState is VoicePackState.Verifying ||
            voicePackState is VoicePackState.Importing
        ) {
            dismissedBannerError = false
        }
        val wasActive = prev is VoicePackState.Downloading ||
            prev is VoicePackState.Verifying ||
            prev is VoicePackState.Importing
        if (wasActive && voicePackState is VoicePackState.Installed) {
            snackbarHostState.showSnackbar(ttsInstallDoneMsg)
            val pending = pendingSpeakAfterDownload
            pendingSpeakAfterDownload = null
            if (pending != null) {
                app.speechController.speakUyghur(pending.first, pending.second)
            }
        }
    }

    // Dictionary state
    val dbInitState by app.dictionaryRepository.dbInitState.collectAsState()
    var dictQuery by remember { mutableStateOf("") }
    var searchResponse by remember {
        mutableStateOf(SearchResponse("", DetectedScript.MIXED_OR_OTHER, "", emptyList()))
    }
    var isSearching by remember { mutableStateOf(false) }
    var favoriteIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var favorites by remember { mutableStateOf<List<DictEntry>>(emptyList()) }
    var viewedHistory by remember { mutableStateOf<List<DictEntry>>(emptyList()) }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchJob by remember { mutableStateOf<Job?>(null) }

    // Converter state
    var converterInput by remember { mutableStateOf("") }

    // Translate state (persisted in DataStore; enforces invariant: at least one language is Uyghur)
    val translateLangState = prefs.translateLanguageState
    var translateInput by remember { mutableStateOf("") }
    var isTranslating by remember { mutableStateOf(false) }
    var translateResult by remember { mutableStateOf<TranslationResult?>(null) }
    var translateError by remember { mutableStateOf<String?>(null) }
    var translateAnalysis by remember { mutableStateOf<TranslationAnalysisResult?>(null) }
    var isAnalyzingTranslation by remember { mutableStateOf(false) }
    var translateAiSyntax by remember { mutableStateOf<String?>(null) }
    var isLoadingAiSyntax by remember { mutableStateOf(false) }
    var aiSyntaxError by remember { mutableStateOf<String?>(null) }

    fun updateTranslateLangState(next: TranslateLanguageState) {
        scope.launch { app.preferencesRepository.setTranslateLanguageState(next) }
    }

    fun clearTranslateAnalysis() {
        translateAnalysis = null
        translateAiSyntax = null
        aiSyntaxError = null
        isAnalyzingTranslation = false
        isLoadingAiSyntax = false
    }

    suspend fun runTranslateAnalysis(uyghurArabic: String, tag: String) {
        isAnalyzingTranslation = true
        val initial = runCatching {
            app.dictionaryRepository.analyzeUyghurTranslation(uyghurArabic, tag)
        }.getOrNull()
        translateAnalysis = initial
        isAnalyzingTranslation = false

        if (tag == "ja" && initial != null && initial.words.any { it.needsOnlineJa }) {
            val missing = initial.words.filter { it.needsOnlineJa }
                .map { Triple(it.lemmaArabic, it.sourceZhSc, it.sourceEn) }
                .distinctBy { it.first }
            val translated = app.translateClient.translateLiteralTokensToJapanese(
                tokens = missing,
                apiBaseUrl = prefs.translateApiBaseUrl,
                model = prefs.translateModel,
                apiKey = prefs.translateApiKey,
            ).getOrNull().orEmpty()
            if (translated.isNotEmpty()) {
                app.dictionaryRepository.saveCachedJaTokenGlosses(translated)
                if (translateAnalysis?.sourceArabic == initial.sourceArabic) {
                    translateAnalysis = initial.copy(
                        words = initial.words.map { w ->
                            val ja = translated[w.lemmaArabic] ?: translated[w.cleanArabic]
                            if (!ja.isNullOrBlank()) w.copy(gloss = ja, needsOnlineJa = false) else w
                        }
                    )
                }
            }
        }
    }

    // Re-run analysis automatically when UI language changes while analysis panel is open
    LaunchedEffect(localeTag) {
        val activeArabic = translateAnalysis?.sourceArabic
        if (!activeArabic.isNullOrBlank()) {
            translateAiSyntax = null
            aiSyntaxError = null
            runTranslateAnalysis(activeArabic, localeTag)
        }
    }

    // Initialize DB, favorites, search history, and silent startup update check
    LaunchedEffect(Unit) {
        scope.launch {
            runCatching { app.dictionaryRepository.initialize() }
            favoriteIds = app.dictionaryRepository.getFavoriteIds()
            favorites = app.dictionaryRepository.getFavorites()
            viewedHistory = app.dictionaryRepository.getViewedHistory()
            history = app.dictionaryRepository.getHistory()
        }
        scope.launch {
            val savedPrefs = runCatching { app.preferencesRepository.preferences.first() }.getOrNull()
                ?: return@launch
            val result = app.appUpdateChecker.checkLatest(BuildConfig.VERSION_NAME)
            val info = result.getOrNull() ?: return@launch
            if (SemVerComparator.shouldPrompt(info.tagName, BuildConfig.VERSION_NAME, savedPrefs.skippedUpdateVersion)) {
                pendingUpdate = info
            }
        }
    }

    fun triggerSearch(q: String) {
        searchJob?.cancel()
        if (q.isBlank()) {
            isSearching = false
            searchResponse = SearchResponse("", DetectedScript.MIXED_OR_OTHER, "", emptyList())
            return
        }
        searchJob = scope.launch {
            isSearching = true
            delay(180)
            val res = runCatching { app.dictionaryRepository.search(q) }.getOrNull()
            if (res != null) {
                searchResponse = res
            }
            isSearching = false
        }
    }

    fun showToast(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val upToDateMsg = stringResource(R.string.up_to_date, "v${BuildConfig.VERSION_NAME}")

    fun openReleaseUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val overlayKey = when {
        showSettings -> 3
        activeAffixGuide != null -> 2
        showGrammarGuide -> 1
        else -> 0
    }

    AnimatedContent(
        targetState = overlayKey,
        transitionSpec = {
            if (targetState > initialState) {
                (slideInHorizontally(tween(260)) { it / 3 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(180)))
            } else {
                (slideInHorizontally(tween(260)) { -it / 4 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(220)) { it / 3 } + fadeOut(tween(180)))
            }
        },
        label = "settings_transition",
    ) { screenState ->
        if (screenState == 2 && activeAffixGuide != null) {
            AffixDetailScreen(
                guide = activeAffixGuide!!,
                displayMode = prefs.uyghurDisplayMode,
                localeTag = localeTag,
                onBack = { activeAffixGuide = null },
                onNotify = ::showToast,
            )
        } else if (screenState == 1) {
            GrammarGuideScreen(
                displayMode = prefs.uyghurDisplayMode,
                localeTag = localeTag,
                onBack = { showGrammarGuide = false },
                onOpenAffixGuide = { activeAffixGuide = it },
                onNotify = ::showToast,
            )
        } else if (screenState == 3) {
            SettingsScreen(
                prefs = prefs,
                totalDbEntries = (dbInitState as? DbInitState.Ready)?.totalEntries ?: 0,
                isCheckingUpdate = isCheckingUpdate,
                onBack = { showSettings = false },
                onSetUyghurDisplayMode = { mode ->
                    scope.launch { app.preferencesRepository.setUyghurDisplayMode(mode) }
                },
                onSetAppLanguage = { lang ->
                    scope.launch { app.preferencesRepository.setAppLanguage(lang) }
                },
                onSetShowPronunciation = { show ->
                    scope.launch { app.preferencesRepository.setShowPronunciation(show) }
                },
                onSetDynamicColor = { enabled ->
                    scope.launch { app.preferencesRepository.setUseDynamicColor(enabled) }
                },
                onSetThemeMode = { mode ->
                    scope.launch { app.preferencesRepository.setThemeMode(mode) }
                },
                onSaveTranslateConfig = { base, model, key ->
                    scope.launch { app.preferencesRepository.setTranslateConfig(base, model, key) }
                },
                onCheckForUpdate = {
                    scope.launch {
                        isCheckingUpdate = true
                        val res = app.appUpdateChecker.checkLatest(BuildConfig.VERSION_NAME)
                        isCheckingUpdate = false
                        res.onSuccess { info ->
                            if (info != null) {
                                // Manual check intentionally ignores skippedUpdateVersion
                                pendingUpdate = info
                            } else {
                                showToast(upToDateMsg)
                            }
                        }.onFailure { err ->
                            val msg = err.message ?: err.javaClass.simpleName
                            showToast(context.getString(R.string.update_check_failed, msg))
                        }
                    }
                },
                voicePackState = voicePackState,
                speechState = speechState,
                onDownloadVoicePack = {
                    dismissedBannerError = false
                    app.ttsModelManager.startDownload()
                },
                onCancelVoicePackDownload = { app.ttsModelManager.cancelDownload() },
                onRequestImportVoicePack = onRequestImportVoicePack,
                onDeleteVoicePack = { app.ttsModelManager.deleteModel() },
                onTestVoicePack = {
                    app.speechController.speakUyghur(
                        AnarSpeechController.TEST_SAMPLE_TEXT,
                        "settings_tts_test",
                    )
                },
                onNotify = ::showToast,
            )
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        actions = {
                            Box {
                                IconButton(onClick = { showThemeMenu = true }) {
                                    Icon(
                                        imageVector = when (prefs.themeMode) {
                                            ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                                            ThemeMode.LIGHT -> Icons.Outlined.LightMode
                                            ThemeMode.DARK -> Icons.Outlined.DarkMode
                                        },
                                        contentDescription = stringResource(R.string.settings_theme),
                                    )
                                }
                                DropdownMenu(
                                    expanded = showThemeMenu,
                                    onDismissRequest = { showThemeMenu = false },
                                ) {
                                    WithAppLocale {
                                        listOf(
                                            Triple(ThemeMode.SYSTEM, R.string.theme_system, Icons.Outlined.BrightnessAuto),
                                            Triple(ThemeMode.LIGHT, R.string.theme_light, Icons.Outlined.LightMode),
                                            Triple(ThemeMode.DARK, R.string.theme_dark, Icons.Outlined.DarkMode),
                                        ).forEach { (mode, labelRes, icon) ->
                                            DropdownMenuItem(
                                                text = { Text(stringResource(labelRes)) },
                                                leadingIcon = { Icon(icon, contentDescription = null) },
                                                trailingIcon = {
                                                    if (prefs.themeMode == mode) {
                                                        Icon(Icons.Default.Check, contentDescription = null)
                                                    }
                                                },
                                                onClick = {
                                                    showThemeMenu = false
                                                    scope.launch { app.preferencesRepository.setThemeMode(mode) }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                            IconButton(onClick = { showSettings = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = stringResource(R.string.settings_title),
                                )
                            }
                        },
                    )
                },
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            icon = { Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_dictionary)) },
                        )
                        NavigationBarItem(
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 },
                            icon = { Icon(Icons.Outlined.SwapHoriz, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_converter)) },
                        )
                        NavigationBarItem(
                            selected = currentTab == 2,
                            onClick = { currentTab = 2 },
                            icon = { Icon(Icons.Outlined.Translate, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_translate)) },
                        )
                    }
                },
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    VoicePackDownloadBanner(
                        state = voicePackState,
                        dismissError = dismissedBannerError,
                        onCancel = { app.ttsModelManager.cancelDownload() },
                        onRetry = {
                            dismissedBannerError = false
                            app.ttsModelManager.startDownload()
                        },
                        onDismissError = { dismissedBannerError = true },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(tween(240)) { it / 5 * dir } + fadeIn(tween(200))) togetherWith
                                (slideOutHorizontally(tween(200)) { -it / 6 * dir } + fadeOut(tween(150)))
                        },
                        label = "tab_transition",
                    ) { tab ->
                        when (tab) {
                            0 -> DictionaryScreen(
                                query = dictQuery,
                                onQueryChange = {
                                    dictQuery = it
                                    triggerSearch(it)
                                },
                                onSubmitQuery = { q ->
                                    if (q.isNotBlank()) {
                                        scope.launch {
                                            app.dictionaryRepository.addHistory(q)
                                            history = app.dictionaryRepository.getHistory()
                                        }
                                        triggerSearch(q)
                                    }
                                },
                                dbInitState = dbInitState,
                                searchResponse = searchResponse,
                                isSearching = isSearching,
                                uyghurDisplayMode = prefs.uyghurDisplayMode,
                                showPronunciation = prefs.showPronunciation,
                                useTraditionalChinese = useTraditionalChinese,
                                localeTag = localeTag,
                                favoriteIds = favoriteIds,
                                favorites = favorites,
                                viewedHistory = viewedHistory,
                                history = history,
                                onToggleFavorite = { entry ->
                                    scope.launch {
                                        app.dictionaryRepository.toggleFavorite(entry)
                                        favoriteIds = app.dictionaryRepository.getFavoriteIds()
                                        favorites = app.dictionaryRepository.getFavorites()
                                    }
                                },
                                onRecordViewedEntry = { entry ->
                                    scope.launch {
                                        app.dictionaryRepository.recordViewedEntry(entry)
                                        viewedHistory = app.dictionaryRepository.getViewedHistory()
                                    }
                                },
                                onClearViewedHistory = {
                                    scope.launch {
                                        app.dictionaryRepository.clearViewedHistory()
                                        viewedHistory = emptyList()
                                    }
                                },
                                onClearHistory = {
                                    scope.launch {
                                        app.dictionaryRepository.clearHistory()
                                        history = emptyList()
                                    }
                                },
                                onSendToConverter = { text ->
                                    converterInput = text
                                    currentTab = 1
                                },
                                onSendToTranslate = { text, isUyghurInput ->
                                    translateInput = text
                                    translateResult = null
                                    translateError = null
                                    clearTranslateAnalysis()
                                    val nextLangState = if (isUyghurInput) {
                                        translateLangState.selectInput(InputLang.UG).selectOutput(OutputLang.ZH)
                                    } else {
                                        translateLangState.selectInput(InputLang.ZH).selectOutput(OutputLang.UG)
                                    }
                                    updateTranslateLangState(nextLangState)
                                    currentTab = 2
                                },
                                onLoadCulturalNote = { key, tag ->
                                    app.dictionaryRepository.getCulturalNote(key, tag)
                                },
                                onLookupToken = { tok ->
                                    app.dictionaryRepository.lookupWordToken(tok)
                                },
                                onBuildLiteralBreakdown = { phrase, tag ->
                                    app.dictionaryRepository.buildLiteralBreakdown(phrase, tag)
                                },
                                onEnrichJapaneseLiteralBreakdown = { items ->
                                    val missing = items.filter { it.needsOnlineJa }
                                    if (missing.isEmpty()) {
                                        items
                                    } else {
                                        val requestTokens = missing.map {
                                            Triple(it.lemmaArabic, it.sourceZhSc, it.sourceEn)
                                        }.distinctBy { it.first }
                                        val translated = app.translateClient.translateLiteralTokensToJapanese(
                                            tokens = requestTokens,
                                            apiBaseUrl = prefs.translateApiBaseUrl,
                                            model = prefs.translateModel,
                                            apiKey = prefs.translateApiKey,
                                        ).getOrNull().orEmpty()
                                        if (translated.isNotEmpty()) {
                                            app.dictionaryRepository.saveCachedJaTokenGlosses(translated)
                                            items.map { item ->
                                                val ja = translated[item.lemmaArabic] ?: translated[item.tokenArabic]
                                                if (!ja.isNullOrBlank()) {
                                                    item.copy(gloss = ja, needsOnlineJa = false)
                                                } else {
                                                    item
                                                }
                                            }
                                        } else {
                                            items
                                        }
                                    }
                                },
                                onAnalyzePhraseTokens = { phrase ->
                                    app.dictionaryRepository.analyzePhraseTokens(phrase)
                                },
                                onInspectEntryMorphology = { entry ->
                                    app.dictionaryRepository.inspectEntryMorphology(entry)
                                },
                                onGetCachedAiExplanation = { id, tag ->
                                    app.dictionaryRepository.getCachedAiExplanation(id, tag)
                                },
                                onGenerateAiExplanation = { entry, literalSummary, tag ->
                                    val zh = if (useTraditionalChinese) entry.zhTc else entry.zhSc
                                    val body = if (useTraditionalChinese) entry.bodyTc else entry.bodySc
                                    val res = app.translateClient.explainCulturalEntry(
                                        ug = entry.ug,
                                        uly = entry.uly,
                                        zh = zh,
                                        body = body,
                                        literalBreakdown = literalSummary,
                                        uiLocaleTag = tag,
                                        apiBaseUrl = prefs.translateApiBaseUrl,
                                        model = prefs.translateModel,
                                        apiKey = prefs.translateApiKey,
                                    )
                                    res.onSuccess { text ->
                                        app.dictionaryRepository.saveAiExplanation(entry.id, tag, text)
                                    }
                                    res
                                },
                                onOpenAffixGuide = { guide -> activeAffixGuide = guide },
                                onOpenGrammarGuide = { showGrammarGuide = true },
                                speechState = speechState,
                                onSpeakUyghur = handleSpeakUyghur,
                                onNotify = ::showToast,
                            )

                            1 -> ConverterScreen(
                                inputText = converterInput,
                                onInputChange = { converterInput = it },
                                onNotify = ::showToast,
                            )

                            2 -> TranslateScreen(
                                state = translateLangState,
                                inputText = translateInput,
                                isTranslating = isTranslating,
                                result = translateResult,
                                errorMessage = translateError,
                                modelName = prefs.translateModel,
                                uyghurDisplayMode = prefs.uyghurDisplayMode,
                                useTraditionalChinese = useTraditionalChinese,
                                localeTag = localeTag,
                                analysisResult = translateAnalysis,
                                isAnalyzing = isAnalyzingTranslation,
                                aiSyntaxNote = translateAiSyntax,
                                isLoadingAiSyntax = isLoadingAiSyntax,
                                aiSyntaxError = aiSyntaxError,
                                onSelectInputLang = { lang ->
                                    updateTranslateLangState(translateLangState.selectInput(lang))
                                    clearTranslateAnalysis()
                                },
                                onSelectOutputLang = { lang ->
                                    updateTranslateLangState(translateLangState.selectOutput(lang))
                                    if (lang != OutputLang.UG) {
                                        clearTranslateAnalysis()
                                    }
                                },
                                onSelectOutputUgScript = { script ->
                                    updateTranslateLangState(translateLangState.setOutputUyghurScript(script))
                                    val current = translateResult
                                    if (current != null && current.uyghurArabic != null && current.uyghurLatin != null) {
                                        translateResult = current.copy(
                                            displayText = if (script == UyghurScript.ARABIC) {
                                                current.uyghurArabic
                                            } else {
                                                current.uyghurLatin
                                            }
                                        )
                                    }
                                },
                                onSelectOutputZhVariant = { variant ->
                                    updateTranslateLangState(translateLangState.setOutputChineseVariant(variant))
                                },
                                onSwap = {
                                    updateTranslateLangState(translateLangState.swap())
                                    clearTranslateAnalysis()
                                },
                                onInputChange = {
                                    translateInput = it
                                    if (it.isBlank()) {
                                        clearTranslateAnalysis()
                                    }
                                },
                                onTranslate = {
                                    scope.launch {
                                        isTranslating = true
                                        translateError = null
                                        clearTranslateAnalysis()
                                        val res = app.translateClient.translate(
                                            rawText = translateInput,
                                            state = translateLangState,
                                            apiBaseUrl = prefs.translateApiBaseUrl,
                                            model = prefs.translateModel,
                                            apiKey = prefs.translateApiKey,
                                        )
                                        res.onSuccess {
                                            translateResult = it
                                        }.onFailure { err ->
                                            translateError = err.message ?: err.javaClass.simpleName
                                        }
                                        isTranslating = false
                                    }
                                },
                                onAnalyzeTranslation = {
                                    val arabic = translateResult?.uyghurArabic ?: return@TranslateScreen
                                    scope.launch {
                                        translateAiSyntax = null
                                        aiSyntaxError = null
                                        runTranslateAnalysis(arabic, localeTag)
                                    }
                                },
                                onClearAnalysis = { clearTranslateAnalysis() },
                                onGenerateAiSyntax = {
                                    val res = translateResult ?: return@TranslateScreen
                                    val ar = res.uyghurArabic ?: return@TranslateScreen
                                    val lat = res.uyghurLatin ?: return@TranslateScreen
                                    scope.launch {
                                        isLoadingAiSyntax = true
                                        aiSyntaxError = null
                                        val aiRes = app.translateClient.explainUyghurSentence(
                                            sourceText = translateInput,
                                            uyghurArabic = ar,
                                            uyghurLatin = lat,
                                            uiLocaleTag = localeTag,
                                            apiBaseUrl = prefs.translateApiBaseUrl,
                                            model = prefs.translateModel,
                                            apiKey = prefs.translateApiKey,
                                        )
                                        aiRes.onSuccess { translateAiSyntax = it }
                                            .onFailure { aiSyntaxError = it.message ?: it.javaClass.simpleName }
                                        isLoadingAiSyntax = false
                                    }
                                },
                                onLookupToken = { tok ->
                                    app.dictionaryRepository.lookupWordToken(tok)
                                },
                                onOpenAffixGuide = { guide -> activeAffixGuide = guide },
                                onJumpToDictionaryEntry = { entry ->
                                    dictQuery = entry.ug
                                    triggerSearch(entry.ug)
                                    currentTab = 0
                                },
                                speechState = speechState,
                                onSpeakUyghur = handleSpeakUyghur,
                                onSpeakSystem = { text, locale, key ->
                                    app.speechController.speakSystemText(text, locale, key)
                                },
                                onNotify = ::showToast,
                            )
                        }
                    }
                    }
                }
            }
        }
    }

    // Update Available Dialog (startup automatic or manual check)
    val update = pendingUpdate
    if (update != null) {
        UpdateAvailableDialog(
            info = update,
            onUpdateNow = {
                pendingUpdate = null
                openReleaseUrl(update.htmlUrl)
            },
            onSkipThisVersion = {
                val tag = update.tagName
                pendingUpdate = null
                scope.launch {
                    app.preferencesRepository.setSkippedUpdateVersion(tag)
                }
            },
        )
    }

    if (showVoicePackPrompt) {
        val sizeMb = if (UyghurTtsModelManager.EXPECTED_MODEL_SIZE > 0L) {
            String.format(java.util.Locale.US, "%.0f MB", UyghurTtsModelManager.EXPECTED_MODEL_SIZE / (1024.0 * 1024.0))
        } else {
            "~140 MB"
        }
        VoicePackDownloadPromptDialog(
            modelSizeLabel = sizeMb,
            onDownloadNow = {
                showVoicePackPrompt = false
                dismissedBannerError = false
                app.ttsModelManager.startDownload()
            },
            onDismiss = {
                showVoicePackPrompt = false
                pendingSpeakAfterDownload = null
            },
        )
    }
}
