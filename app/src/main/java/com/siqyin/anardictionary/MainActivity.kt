package com.siqyin.anardictionary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Translate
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.data.db.DbInitState
import com.siqyin.anardictionary.data.prefs.ThemeMode
import com.siqyin.anardictionary.data.prefs.UserPreferences
import com.siqyin.anardictionary.data.repository.DictEntry
import com.siqyin.anardictionary.data.repository.SearchResponse
import com.siqyin.anardictionary.data.translate.InputLang
import com.siqyin.anardictionary.data.translate.OutputLang
import com.siqyin.anardictionary.data.translate.TranslateLanguageState
import com.siqyin.anardictionary.data.translate.TranslationResult
import com.siqyin.anardictionary.ui.LocaleHelper
import com.siqyin.anardictionary.ui.screens.ConverterScreen
import com.siqyin.anardictionary.ui.screens.DictionaryScreen
import com.siqyin.anardictionary.ui.screens.SettingsScreen
import com.siqyin.anardictionary.ui.screens.TranslateScreen
import com.siqyin.anardictionary.ui.theme.AnarDictionaryTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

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
            val layoutDirection = if (resolvedLocale.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val darkTheme = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalLayoutDirection provides layoutDirection,
            ) {
                AnarDictionaryTheme(darkTheme = darkTheme) {
                    AnarRootApp(
                        app = app,
                        prefs = prefs,
                        useTraditionalChinese = resolvedLocale.isTraditionalChinese,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnarRootApp(
    app: AnarApplication,
    prefs: UserPreferences,
    useTraditionalChinese: Boolean,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // 3 primary screens: 0 = Dictionary, 1 = Converter, 2 = Translate
    var currentTab by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }

    // Dictionary state
    val dbInitState by app.dictionaryRepository.dbInitState.collectAsState()
    var dictQuery by remember { mutableStateOf("") }
    var searchResponse by remember {
        mutableStateOf(SearchResponse("", DetectedScript.MIXED_OR_OTHER, "", emptyList()))
    }
    var isSearching by remember { mutableStateOf(false) }
    var favoriteIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var favorites by remember { mutableStateOf<List<DictEntry>>(emptyList()) }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var searchJob by remember { mutableStateOf<Job?>(null) }

    // Converter state
    var converterInput by remember { mutableStateOf("") }

    // Translate state (enforces invariant: at least one language is Uyghur)
    var translateLangState by remember { mutableStateOf(TranslateLanguageState()) }
    var translateInput by remember { mutableStateOf("") }
    var isTranslating by remember { mutableStateOf(false) }
    var translateResult by remember { mutableStateOf<TranslationResult?>(null) }
    var translateError by remember { mutableStateOf<String?>(null) }

    // Initialize DB, favorites, and search history on startup
    LaunchedEffect(Unit) {
        scope.launch {
            runCatching { app.dictionaryRepository.initialize() }
            favoriteIds = app.dictionaryRepository.getFavoriteIds()
            favorites = app.dictionaryRepository.getFavorites()
            history = app.dictionaryRepository.getHistory()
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

    if (showSettings) {
        SettingsScreen(
            prefs = prefs,
            totalDbEntries = (dbInitState as? DbInitState.Ready)?.totalEntries ?: 0,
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
            onSetThemeMode = { mode ->
                scope.launch { app.preferencesRepository.setThemeMode(mode) }
            },
            onSaveTranslateConfig = { base, model, key ->
                scope.launch { app.preferencesRepository.setTranslateConfig(base, model, key) }
            },
            onNotify = ::showToast,
        )
        return
    }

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
                    icon = { Icon(Icons.Outlined.MenuBook, contentDescription = null) },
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (currentTab) {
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
                    favoriteIds = favoriteIds,
                    favorites = favorites,
                    history = history,
                    onToggleFavorite = { entry ->
                        scope.launch {
                            app.dictionaryRepository.toggleFavorite(entry)
                            favoriteIds = app.dictionaryRepository.getFavoriteIds()
                            favorites = app.dictionaryRepository.getFavorites()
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
                        translateLangState = if (isUyghurInput) {
                            translateLangState.selectInput(InputLang.UG).selectOutput(OutputLang.ZH)
                        } else {
                            translateLangState.selectInput(InputLang.ZH).selectOutput(OutputLang.UG)
                        }
                        currentTab = 2
                    },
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
                    onSelectInputLang = { lang ->
                        translateLangState = translateLangState.selectInput(lang)
                    },
                    onSelectOutputLang = { lang ->
                        translateLangState = translateLangState.selectOutput(lang)
                    },
                    onSelectInputUgScript = { script ->
                        translateLangState = translateLangState.setInputUyghurScript(script)
                    },
                    onSelectOutputUgScript = { script ->
                        translateLangState = translateLangState.setOutputUyghurScript(script)
                    },
                    onSelectOutputZhVariant = { variant ->
                        translateLangState = translateLangState.setOutputChineseVariant(variant)
                    },
                    onSwap = {
                        translateLangState = translateLangState.swap()
                    },
                    onInputChange = { translateInput = it },
                    onTranslate = {
                        scope.launch {
                            isTranslating = true
                            translateError = null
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
                    onNotify = ::showToast,
                )
            }
        }
    }
}
