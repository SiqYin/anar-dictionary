package com.siqyin.anardictionary.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqyin.anardictionary.R
import com.siqyin.anardictionary.core.tts.SpeechUiState
import com.siqyin.anardictionary.core.uyghur.AffixGuide
import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.core.uyghur.MorphAnalysis
import com.siqyin.anardictionary.core.uyghur.MorphemePart
import com.siqyin.anardictionary.core.uyghur.MorphemeRole
import com.siqyin.anardictionary.core.uyghur.UyghurMorphology
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter
import com.siqyin.anardictionary.data.db.DbInitState
import com.siqyin.anardictionary.data.prefs.UyghurDisplayMode
import com.siqyin.anardictionary.data.repository.DictEntry
import com.siqyin.anardictionary.data.repository.EntryMorphologyState
import com.siqyin.anardictionary.data.repository.LiteralTokenGloss
import com.siqyin.anardictionary.data.repository.MorphSearchMatch
import com.siqyin.anardictionary.data.repository.SearchResponse
import com.siqyin.anardictionary.data.repository.WordTokenLookup
import com.siqyin.anardictionary.ui.WithAppLocale
import com.siqyin.anardictionary.ui.components.AffixGrammarPopover
import com.siqyin.anardictionary.ui.components.MiniWordPopupDialog
import com.siqyin.anardictionary.ui.components.MorphemeColoredRow
import com.siqyin.anardictionary.ui.components.SpeakIconButton
import com.siqyin.anardictionary.ui.components.morphemeColor
import com.siqyin.anardictionary.ui.components.morphemeContainerColor
import kotlinx.coroutines.launch
import java.text.NumberFormat

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DictionaryScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    dbInitState: DbInitState,
    searchResponse: SearchResponse,
    isSearching: Boolean,
    uyghurDisplayMode: UyghurDisplayMode,
    showPronunciation: Boolean,
    useTraditionalChinese: Boolean,
    localeTag: String,
    favoriteIds: Set<Long>,
    favorites: List<DictEntry>,
    viewedHistory: List<DictEntry>,
    history: List<String>,
    onToggleFavorite: (DictEntry) -> Unit,
    onRecordViewedEntry: (DictEntry) -> Unit,
    onClearViewedHistory: () -> Unit,
    onClearHistory: () -> Unit,
    onSendToConverter: (String) -> Unit,
    onSendToTranslate: (String, Boolean) -> Unit,
    onLoadCulturalNote: suspend (noteKey: String, localeTag: String) -> String?,
    onLookupToken: suspend (token: String) -> WordTokenLookup,
    onBuildLiteralBreakdown: suspend (ugPhrase: String, localeTag: String) -> List<LiteralTokenGloss>,
    onEnrichJapaneseLiteralBreakdown: suspend (List<LiteralTokenGloss>) -> List<LiteralTokenGloss>,
    onAnalyzePhraseTokens: suspend (ugPhrase: String) -> Map<String, MorphAnalysis?>,
    onInspectEntryMorphology: suspend (DictEntry) -> EntryMorphologyState,
    onGetCachedAiExplanation: suspend (entryId: Long, localeTag: String) -> String?,
    onGenerateAiExplanation: suspend (entry: DictEntry, literalSummary: String, localeTag: String) -> Result<String>,
    onOpenAffixGuide: (AffixGuide) -> Unit,
    onOpenGrammarGuide: () -> Unit,
    speechState: SpeechUiState,
    onSpeakUyghur: (text: String, itemKey: String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    // 0 = Search, 1 = Bookmarks, 2 = Viewed Entry History
    var activePanel by remember { mutableIntStateOf(0) }
    var selectedEntry by remember { mutableStateOf<DictEntry?>(null) }
    var activeAffix by remember { mutableStateOf<MorphemePart?>(null) }
    var activeWordPopup by remember { mutableStateOf<WordTokenLookup?>(null) }
    val copiedMsg = stringResource(R.string.copied)

    fun openEntry(entry: DictEntry) {
        selectedEntry = entry
        onRecordViewedEntry(entry)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Search input bar
        OutlinedTextField(
            value = query,
            onValueChange = {
                activePanel = 0
                onQueryChange(it)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.search_hint), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(999.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmitQuery(query) }),
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick toggle chips (Bookmarks + Viewed History) + status badge
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = activePanel == 1,
                onClick = { activePanel = if (activePanel == 1) 0 else 1 },
                shape = RoundedCornerShape(999.dp),
                label = { Text("${stringResource(R.string.bookmarks)} (${favorites.size})") },
                leadingIcon = {
                    Icon(
                        imageVector = if (activePanel == 1) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )

            FilterChip(
                selected = activePanel == 2,
                onClick = { activePanel = if (activePanel == 2) 0 else 2 },
                shape = RoundedCornerShape(999.dp),
                label = { Text("${stringResource(R.string.viewed_history)} (${viewedHistory.size})") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )

            AssistChip(
                onClick = onOpenGrammarGuide,
                shape = RoundedCornerShape(999.dp),
                label = { Text(stringResource(R.string.grammar_guide_chip)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )

            if (query.isNotBlank() && activePanel == 0) {
                val scriptLabel = when (searchResponse.detectedScript) {
                    DetectedScript.CHINESE -> stringResource(R.string.script_chinese)
                    DetectedScript.UYGHUR_ARABIC -> stringResource(R.string.script_uy_arabic)
                    DetectedScript.UYGHUR_LATIN -> stringResource(R.string.script_uy_latin)
                    DetectedScript.MIXED_OR_OTHER -> ""
                }
                if (scriptLabel.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.align(Alignment.CenterVertically),
                    ) {
                        Text(
                            text = scriptLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            } else if (dbInitState is DbInitState.Ready && activePanel == 0) {
                val formatted = remember(dbInitState.totalEntries) {
                    NumberFormat.getIntegerInstance().format(dbInitState.totalEntries)
                }
                Text(
                    text = stringResource(R.string.db_ready_count, formatted),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
        }

        // First-launch DB extraction progress bar
        when (dbInitState) {
            is DbInitState.Extracting -> {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val pct = (dbInitState.progress * 100).toInt().coerceIn(0, 100)
                        Text(
                            text = stringResource(R.string.db_extracting, pct),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { dbInitState.progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            is DbInitState.Error -> {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = dbInitState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            else -> Unit
        }

        AnimatedVisibility(visible = isSearching) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        // Affix suggestion bubble: strictly placed below Bookmarks/History chips and above results
        AnimatedVisibility(
            visible = activePanel == 0 && query.isNotBlank() && searchResponse.affixSuggestions.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                searchResponse.affixSuggestions.forEach { guide ->
                    AffixSuggestionBubble(
                        guide = guide,
                        localeTag = localeTag,
                        onClick = { onOpenAffixGuide(guide) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when {
            activePanel == 1 -> {
                if (favorites.isEmpty()) {
                    EmptyCenteredText(stringResource(R.string.empty_favorites))
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                    ) {
                        items(favorites, key = { "fav_${it.id}" }) { entry ->
                            DictEntryCard(
                                entry = entry,
                                displayMode = uyghurDisplayMode,
                                showPronunciation = showPronunciation,
                                useTraditionalChinese = useTraditionalChinese,
                                isFavorite = true,
                                speechState = speechState,
                                speakKey = "fav_${entry.id}",
                                onSpeak = { onSpeakUyghur(entry.ug, "fav_${entry.id}") },
                                onToggleFavorite = { onToggleFavorite(entry) },
                                onClick = { openEntry(entry) },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }
            }

            activePanel == 2 -> {
                if (viewedHistory.isEmpty()) {
                    EmptyCenteredText(stringResource(R.string.empty_viewed_history))
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.viewed_history),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = onClearViewedHistory) {
                                Text(stringResource(R.string.clear_history))
                            }
                        }
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                        ) {
                            items(viewedHistory, key = { "hist_${it.id}" }) { entry ->
                                DictEntryCard(
                                    entry = entry,
                                    displayMode = uyghurDisplayMode,
                                    showPronunciation = showPronunciation,
                                    useTraditionalChinese = useTraditionalChinese,
                                    isFavorite = entry.id in favoriteIds,
                                    speechState = speechState,
                                    speakKey = "hist_${entry.id}",
                                    onSpeak = { onSpeakUyghur(entry.ug, "hist_${entry.id}") },
                                    onToggleFavorite = { onToggleFavorite(entry) },
                                    onClick = { openEntry(entry) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }
                }
            }

            query.isBlank() -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (history.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.history),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = onClearHistory) {
                                Text(stringResource(R.string.clear_history))
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            history.forEach { item ->
                                SuggestionChip(
                                    onClick = { onQueryChange(item) },
                                    shape = RoundedCornerShape(999.dp),
                                    label = { Text(item) },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    EmptyCenteredText(stringResource(R.string.empty_state_prompt))
                }
            }

            searchResponse.entries.isEmpty() && searchResponse.affixSuggestions.isEmpty() && !isSearching -> {
                EmptyCenteredText(stringResource(R.string.no_results))
            }

            searchResponse.entries.isEmpty() && !isSearching -> {
                Spacer(modifier = Modifier.height(8.dp))
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    // Morph-match banner when inflected query hit a base lemma
                    val morphMatch = searchResponse.morphMatch
                    if (morphMatch != null) {
                        item(key = "morph_match_banner") {
                            MorphMatchBanner(
                                match = morphMatch,
                                displayMode = uyghurDisplayMode,
                                onAffixClick = { activeAffix = it },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }

                    items(searchResponse.entries, key = { it.id }) { entry ->
                        DictEntryCard(
                            entry = entry,
                            displayMode = uyghurDisplayMode,
                            showPronunciation = showPronunciation,
                            useTraditionalChinese = useTraditionalChinese,
                            isFavorite = entry.id in favoriteIds,
                            speechState = speechState,
                            speakKey = "res_${entry.id}",
                            onSpeak = { onSpeakUyghur(entry.ug, "res_${entry.id}") },
                            onToggleFavorite = { onToggleFavorite(entry) },
                            onClick = {
                                onSubmitQuery(query)
                                openEntry(entry)
                            },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }

    // Entry Detail Bottom Sheet
    val detail = selectedEntry
    if (detail != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedEntry = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            WithAppLocale {
                EntryDetailSheet(
                    entry = detail,
                    displayMode = uyghurDisplayMode,
                    useTraditionalChinese = useTraditionalChinese,
                    localeTag = localeTag,
                    isFavorite = detail.id in favoriteIds,
                    onToggleFavorite = { onToggleFavorite(detail) },
                    onCopy = { txt ->
                        clipboard.setText(AnnotatedString(txt))
                        onNotify(copiedMsg)
                    },
                    onSendToConverter = {
                        selectedEntry = null
                        onSendToConverter(detail.ug)
                    },
                    onSendToTranslate = {
                        selectedEntry = null
                        val text = if (detail.dir == 0) detail.ug else {
                            if (useTraditionalChinese) detail.zhTc else detail.zhSc
                        }
                        onSendToTranslate(text, detail.dir == 0)
                    },
                    onAffixClick = { activeAffix = it },
                    onWordTokenClick = { token ->
                        scope.launch {
                            activeWordPopup = onLookupToken(token)
                        }
                    },
                    onLoadCulturalNote = onLoadCulturalNote,
                    onBuildLiteralBreakdown = onBuildLiteralBreakdown,
                    onEnrichJapaneseLiteralBreakdown = onEnrichJapaneseLiteralBreakdown,
                    onAnalyzePhraseTokens = onAnalyzePhraseTokens,
                    onInspectEntryMorphology = onInspectEntryMorphology,
                    onGetCachedAiExplanation = onGetCachedAiExplanation,
                    onGenerateAiExplanation = onGenerateAiExplanation,
                    speechState = speechState,
                    onSpeakUyghur = onSpeakUyghur,
                )
            }
        }
    }

    // Mini word popup for tapped tokens inside multi-word entries
    val wordPopup = activeWordPopup
    if (wordPopup != null) {
        MiniWordPopupDialog(
            lookup = wordPopup,
            displayMode = uyghurDisplayMode,
            useTraditionalChinese = useTraditionalChinese,
            localeTag = localeTag,
            onDismiss = { activeWordPopup = null },
            onAffixClick = { activeAffix = it },
            onOpenEntry = { target ->
                activeWordPopup = null
                openEntry(target)
            },
        )
    }

    // Affix grammar explanation popover
    val affix = activeAffix
    if (affix != null) {
        AffixGrammarPopover(
            part = affix,
            localeTag = localeTag,
            onDismiss = { activeAffix = null },
            onOpenFullGuide = { guide ->
                activeAffix = null
                onOpenAffixGuide(guide)
            },
        )
    }
}

@Composable
private fun AffixSuggestionBubble(
    guide: AffixGuide,
    localeTag: String,
    onClick: () -> Unit,
) {
    val fg = morphemeColor(guide.role)
    val bg = morphemeContainerColor(guide.role)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = fg.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp),
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.affix_suggestion_prompt, guide.shortNameFor(localeTag)),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun MorphMatchBanner(
    match: MorphSearchMatch,
    displayMode: UyghurDisplayMode,
    onAffixClick: (MorphemePart) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = stringResource(R.string.morph_banner_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            MorphemeColoredRow(
                parts = match.parts,
                displayMode = displayMode,
                onAffixClick = onAffixClick,
                compact = true,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp),
                )
                if (displayMode != UyghurDisplayMode.LATIN_ONLY) {
                    Text(
                        text = match.lemmaArabic,
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (displayMode != UyghurDisplayMode.ARABIC_ONLY) {
                    Text(
                        text = match.lemmaLatin,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Text(
                text = stringResource(R.string.morph_tap_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
            )
        }
    }
}

@Composable
private fun EmptyCenteredText(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DictEntryCard(
    entry: DictEntry,
    displayMode: UyghurDisplayMode,
    showPronunciation: Boolean,
    useTraditionalChinese: Boolean,
    isFavorite: Boolean,
    speechState: SpeechUiState,
    speakKey: String,
    onSpeak: () -> Unit,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val zhHead = if (useTraditionalChinese) entry.zhTc else entry.zhSc
    val zhBody = if (entry.dir == 0) {
        if (useTraditionalChinese) entry.bodyTc else entry.bodySc
    } else {
        entry.bodySc
    }
    val starScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.18f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "fav_bounce",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (entry.dir == 0) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    ) {
                        Text(
                            text = if (entry.dir == 0) stringResource(R.string.dir_uy_zh) else stringResource(R.string.dir_zh_uy),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (entry.dir == 0) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    val ugPosLabel = localizedPosLabel(entry.pos)
                    if (ugPosLabel.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        ) {
                            Text(
                                text = "${stringResource(R.string.pos_ug_prefix)}·$ugPosLabel",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    val zhPosLabel = localizedPosLabel(entry.zhPos)
                    if (zhPosLabel.isNotEmpty() && zhPosLabel != ugPosLabel) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        ) {
                            Text(
                                text = "${stringResource(R.string.pos_zh_prefix)}·$zhPosLabel",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    entry.tags.take(2).forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (entry.noteKey.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(15.dp).align(Alignment.CenterVertically),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (entry.dir == 0) {
                    UyghurDisplayBlock(entry, displayMode, large = true)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = zhBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = zhHead,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (entry.pinyin.isNotEmpty() && showPronunciation) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = entry.pinyin,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    UyghurDisplayBlock(entry, displayMode, large = false)
                }

                if (entry.en.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = entry.en,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                        color = MaterialTheme.colorScheme.tertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (showPronunciation && entry.ipa.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${entry.ipa}  ·  ${entry.syllables}",
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(36.dp).scale(starScale),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SpeakIconButton(
                    itemKey = speakKey,
                    speechState = speechState,
                    onClick = onSpeak,
                    contentDescription = stringResource(R.string.tts_speak),
                    iconSize = 18,
                )
            }
        }
    }
}

@Composable
private fun UyghurDisplayBlock(
    entry: DictEntry,
    displayMode: UyghurDisplayMode,
    large: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (displayMode != UyghurDisplayMode.LATIN_ONLY) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = entry.ug,
                    style = (if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium).copy(
                        fontSize = if (large) 20.sp else 17.sp,
                        textDirection = TextDirection.Rtl,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (displayMode != UyghurDisplayMode.ARABIC_ONLY) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = entry.uly,
                    style = (if (large) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium).copy(
                        textDirection = TextDirection.Ltr,
                    ),
                    color = if (displayMode == UyghurDisplayMode.LATIN_ONLY) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EntryDetailSheet(
    entry: DictEntry,
    displayMode: UyghurDisplayMode,
    useTraditionalChinese: Boolean,
    localeTag: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCopy: (String) -> Unit,
    onSendToConverter: () -> Unit,
    onSendToTranslate: () -> Unit,
    onAffixClick: (MorphemePart) -> Unit,
    onWordTokenClick: (String) -> Unit,
    onLoadCulturalNote: suspend (noteKey: String, localeTag: String) -> String?,
    onBuildLiteralBreakdown: suspend (ugPhrase: String, localeTag: String) -> List<LiteralTokenGloss>,
    onEnrichJapaneseLiteralBreakdown: suspend (List<LiteralTokenGloss>) -> List<LiteralTokenGloss>,
    onAnalyzePhraseTokens: suspend (ugPhrase: String) -> Map<String, MorphAnalysis?>,
    onInspectEntryMorphology: suspend (DictEntry) -> EntryMorphologyState,
    onGetCachedAiExplanation: suspend (entryId: Long, localeTag: String) -> String?,
    onGenerateAiExplanation: suspend (entry: DictEntry, literalSummary: String, localeTag: String) -> Result<String>,
    speechState: SpeechUiState,
    onSpeakUyghur: (text: String, itemKey: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val zhHead = if (useTraditionalChinese) entry.zhTc else entry.zhSc
    val zhBody = if (entry.dir == 0) {
        if (useTraditionalChinese) entry.bodyTc else entry.bodySc
    } else {
        entry.bodySc
    }

    val rawTokens = remember(entry.ug) {
        entry.ug.split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val isMultiWord = rawTokens.size > 1
    val showInsightCard = entry.noteKey.isNotEmpty() || isMultiWord ||
        entry.pos in setOf("idiom", "proverb", "phrase", "gloss") || entry.tags.isNotEmpty()

    var tokenAnalyses by remember(entry.id) { mutableStateOf<Map<String, MorphAnalysis?>>(emptyMap()) }
    var morphState by remember(entry.id) { mutableStateOf<EntryMorphologyState?>(null) }
    val paradigm = remember(entry.ug, entry.pos, morphState) {
        val ms = morphState ?: return@remember null
        if (isMultiWord) {
            null
        } else if (ms.isInflectedSurface && ms.resolvedLemma != null) {
            UyghurMorphology.generateParadigm(
                rawUg = ms.resolvedLemma,
                pos = ms.resolvedLemmaPos,
                possHint = ms.resolvedPossHint,
                isVerifiedBaseRoot = ms.isVerifiedBaseRoot,
            )
        } else {
            UyghurMorphology.generateParadigm(
                rawUg = entry.ug,
                pos = entry.pos,
                possHint = ms.resolvedPossHint,
                isVerifiedBaseRoot = ms.isVerifiedBaseRoot,
            )
        }
    }

    var insightExpanded by remember(entry.id) { mutableStateOf(entry.noteKey.isNotEmpty()) }
    var inflectionExpanded by remember(entry.id) { mutableStateOf(false) }
    var culturalNote by remember(entry.id, localeTag) { mutableStateOf<String?>(null) }
    var literalBreakdown by remember(entry.id, localeTag) { mutableStateOf<List<LiteralTokenGloss>>(emptyList()) }
    var aiExplanation by remember(entry.id, localeTag) { mutableStateOf<String?>(null) }
    var isLoadingAi by remember(entry.id, localeTag) { mutableStateOf(false) }
    var aiError by remember(entry.id, localeTag) { mutableStateOf<String?>(null) }

    LaunchedEffect(entry.id, localeTag) {
        if (entry.noteKey.isNotEmpty()) {
            culturalNote = onLoadCulturalNote(entry.noteKey, localeTag)
        }
        if (isMultiWord) {
            tokenAnalyses = onAnalyzePhraseTokens(entry.ug)
            val initial = onBuildLiteralBreakdown(entry.ug, localeTag)
            literalBreakdown = initial
            if (localeTag == "ja" && initial.any { it.needsOnlineJa }) {
                literalBreakdown = onEnrichJapaneseLiteralBreakdown(initial)
            }
        } else {
            morphState = onInspectEntryMorphology(entry)
        }
        aiExplanation = onGetCachedAiExplanation(entry.id, localeTag)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header + bookmark
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = zhHead,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (entry.pinyin.isNotEmpty()) {
                    Text(
                        text = entry.pinyin,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isFavorite) stringResource(R.string.remove_bookmark) else stringResource(R.string.add_bookmark),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Dual POS (Uyghur + Chinese) & tag badges
        val ugPosLabel = localizedPosLabel(entry.pos)
        val zhPosLabel = localizedPosLabel(entry.zhPos)
        if (ugPosLabel.isNotEmpty() || zhPosLabel.isNotEmpty() || entry.tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (ugPosLabel.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "${stringResource(R.string.pos_ug_prefix)}·$ugPosLabel",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
                if (zhPosLabel.isNotEmpty()) {
                    Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            text = "${stringResource(R.string.pos_zh_prefix)}·$zhPosLabel",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
                entry.tags.forEach { t ->
                    Surface(shape = RoundedCornerShape(999.dp), color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)) {
                        Text(
                            text = t,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }

        // Inflected-surface warning card (when entry itself is already suffixed, never double-inflect!)
        val inflectedMs = morphState
        if (inflectedMs != null && inflectedMs.isInflectedSurface && inflectedMs.resolvedLemma != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.inflected_form_banner),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    inflectedMs.analysis?.let { a ->
                        if (a.parts.size > 1) {
                            MorphemeColoredRow(
                                parts = a.parts,
                                displayMode = displayMode,
                                onAffixClick = onAffixClick,
                                compact = true,
                            )
                        }
                    }
                    SuggestionChip(
                        onClick = { onWordTokenClick(inflectedMs.resolvedLemma) },
                        shape = RoundedCornerShape(999.dp),
                        label = {
                            Text(
                                text = stringResource(R.string.inflected_base_lemma, inflectedMs.resolvedLemma),
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

        // Traditional Uyghur (or interactive hyperlinked multi-word chips!)
        if (isMultiWord) {
            Text(
                text = stringResource(R.string.word_links_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (displayMode != UyghurDisplayMode.LATIN_ONLY) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rawTokens.forEach { tok ->
                            val clean = tok.trim().trim('،', ',', '؛', ';', '؟', '?', '.', '!', '(', ')', '（', '）', '«', '»', '"', '\'', '—', '-', '：', ':')
                            HyperlinkedWordChip(
                                tokenArabic = tok,
                                analysis = tokenAnalyses[clean],
                                isRtl = true,
                                onClick = { onWordTokenClick(tok) },
                            )
                        }
                    }
                }
            }
            if (displayMode != UyghurDisplayMode.ARABIC_ONLY) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rawTokens.forEach { tok ->
                            val clean = tok.trim().trim('،', ',', '؛', ';', '؟', '?', '.', '!', '(', ')', '（', '）', '«', '»', '"', '\'', '—', '-', '：', ':')
                            HyperlinkedWordChip(
                                tokenArabic = tok,
                                analysis = tokenAnalyses[clean],
                                isRtl = false,
                                onClick = { onWordTokenClick(tok) },
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = stringResource(R.string.traditional_uyghur),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = entry.ug,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 24.sp,
                        textDirection = TextDirection.Rtl,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = stringResource(R.string.latin_uyghur),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = entry.uly,
                    style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }

        // Pronunciation card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.pronunciation_label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${stringResource(R.string.ipa_label)}: ${entry.ipa}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                    )
                    Text(
                        text = "${stringResource(R.string.syllables_label)}: ${entry.syllables}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { onSpeakUyghur(entry.ug, "detail_${entry.id}") },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    SpeakIconButton(
                        itemKey = "detail_${entry.id}",
                        speechState = speechState,
                        onClick = { onSpeakUyghur(entry.ug, "detail_${entry.id}") },
                        contentDescription = stringResource(R.string.tts_speak),
                        iconSize = 18,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.tts_speak), fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Definition
        Text(
            text = stringResource(R.string.definition_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = zhBody,
            style = MaterialTheme.typography.bodyMedium,
        )

        if (entry.en.isNotBlank()) {
            Text(
                text = stringResource(R.string.english_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = entry.en,
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Medium,
            )
        }

        // Collapsible "Why does it mean this?" Cultural & Literal Insight Card
        if (showInsightCard) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { insightExpanded = !insightExpanded }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.cultural_note_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Icon(
                            imageVector = if (insightExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                        )
                    }

                    AnimatedVisibility(
                        visible = insightExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            culturalNote?.let { note ->
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            if (literalBreakdown.isNotEmpty()) {
                                Text(
                                    text = stringResource(R.string.literal_breakdown_title),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                literalBreakdown.forEach { tok ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onWordTokenClick(tok.tokenArabic) }
                                            .padding(vertical = 4.dp, horizontal = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = if (tok.gloss.isNotBlank()) tok.gloss else "—",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    textDirection = if (localeTag == "ug") TextDirection.Rtl else TextDirection.Content,
                                                ),
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            val tokenDisplay = when (displayMode) {
                                                UyghurDisplayMode.ARABIC_ONLY -> tok.tokenArabic
                                                UyghurDisplayMode.LATIN_ONLY -> tok.tokenLatin
                                                UyghurDisplayMode.BOTH -> "${tok.tokenArabic} (${tok.tokenLatin})"
                                            }
                                            Text(
                                                text = tokenDisplay,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    textDirection = if (displayMode == UyghurDisplayMode.ARABIC_ONLY) {
                                                        TextDirection.Rtl
                                                    } else {
                                                        TextDirection.Ltr
                                                    },
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        val a = tok.analysis
                                        if (a != null && a.parts.size > 1) {
                                            MorphemeColoredRow(
                                                parts = a.parts,
                                                displayMode = displayMode,
                                                onAffixClick = onAffixClick,
                                                compact = true,
                                            )
                                        }
                                    }
                                }
                            }

                            // AI Explanation (cached locally once generated)
                            aiExplanation?.let { exp ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                ) {
                                    Text(
                                        text = exp,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }

                            aiError?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }

                            if (aiExplanation == null) {
                                FilledTonalButton(
                                    onClick = {
                                        scope.launch {
                                            isLoadingAi = true
                                            aiError = null
                                            val summary = literalBreakdown.joinToString("; ") {
                                                "${it.tokenArabic}(${it.tokenLatin}): ${it.gloss}"
                                            }
                                            val res = onGenerateAiExplanation(entry, summary, localeTag)
                                            res.onSuccess { aiExplanation = it }
                                                .onFailure { aiError = it.message ?: it.javaClass.simpleName }
                                            isLoadingAi = false
                                        }
                                    },
                                    enabled = !isLoadingAi,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    if (isLoadingAi) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.ai_explain_loading))
                                    } else {
                                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.ai_explain_button))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Color-Coded Inflection / Conjugation Table
        if (paradigm != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inflectionExpanded = !inflectionExpanded }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            val tableTitle = if (morphState?.isInflectedSurface == true && morphState?.resolvedLemma != null) {
                                stringResource(R.string.inflection_table_for_lemma, morphState!!.resolvedLemma!!)
                            } else {
                                stringResource(R.string.inflection_table_title)
                            }
                            Text(
                                text = tableTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            if (paradigm.isIrregular) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                ) {
                                    Text(
                                        text = stringResource(R.string.inflection_irregular_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Icon(
                            imageVector = if (inflectionExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                        )
                    }

                    AnimatedVisibility(
                        visible = inflectionExpanded,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.morph_tap_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            paradigm.sections.forEach { section ->
                                Text(
                                    text = localizedSectionTitle(section.titleKey),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                section.forms.forEach { form ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = localizedFormLabel(form.labelKey),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.width(72.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            MorphemeColoredRow(
                                                parts = form.parts,
                                                displayMode = displayMode,
                                                onAffixClick = onAffixClick,
                                                compact = true,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            SpeakIconButton(
                                                itemKey = "infl_${entry.id}_${form.labelKey}",
                                                speechState = speechState,
                                                onClick = { onSpeakUyghur(form.arabic, "infl_${entry.id}_${form.labelKey}") },
                                                contentDescription = stringResource(R.string.tts_speak),
                                                iconSize = 16,
                                                modifier = Modifier.size(30.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                horizontalAlignment = Alignment.End,
                                            ) {
                                                InflectionCopyPill(
                                                    label = stringResource(R.string.ug_script_arabic),
                                                    contentDescription = stringResource(R.string.copy_arabic),
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    onClick = { onCopy(form.arabic) },
                                                )
                                                InflectionCopyPill(
                                                    label = stringResource(R.string.ug_script_latin),
                                                    contentDescription = stringResource(R.string.copy_latin),
                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    onClick = { onCopy(form.latin) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AssistChip(
                onClick = { onCopy(entry.ug) },
                shape = RoundedCornerShape(999.dp),
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp)) },
                label = { Text(stringResource(R.string.copy_arabic)) },
            )
            AssistChip(
                onClick = { onCopy(entry.uly) },
                shape = RoundedCornerShape(999.dp),
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp)) },
                label = { Text(stringResource(R.string.copy_latin)) },
            )
            AssistChip(
                onClick = { onCopy(zhBody) },
                shape = RoundedCornerShape(999.dp),
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp)) },
                label = { Text(stringResource(R.string.copy_meaning)) },
            )
            if (entry.en.isNotBlank()) {
                AssistChip(
                    onClick = { onCopy(entry.en) },
                    shape = RoundedCornerShape(999.dp),
                    leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp)) },
                    label = { Text(stringResource(R.string.copy_english)) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onSendToConverter,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.SwapHoriz, null, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.send_to_converter))
            }
            OutlinedButton(
                onClick = onSendToTranslate,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.Translate, null, Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.send_to_translate))
            }
        }
    }
}

@Composable
private fun InflectionCopyPill(
    label: String,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 11.sp,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Clickable word chip inside a multi-word entry. Receives ONLY lexicon-verified
 * morphological analysis from `DictionaryRepository` — never slices base roots!
 */
@Composable
private fun HyperlinkedWordChip(
    tokenArabic: String,
    analysis: MorphAnalysis?,
    isRtl: Boolean,
    onClick: () -> Unit,
) {
    val stemColor = MaterialTheme.colorScheme.primary
    val suffixColor = morphemeColor(analysis?.parts?.lastOrNull()?.role ?: MorphemeRole.CASE)
    val bgColor = if (analysis != null && analysis.parts.size > 1) {
        morphemeContainerColor(analysis.parts.lastOrNull()?.role ?: MorphemeRole.CASE).copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    }

    val text = buildAnnotatedString {
        if (analysis != null && analysis.parts.size > 1) {
            analysis.parts.forEach { p ->
                val partText = if (isRtl) p.arabic else p.latin.removePrefix("-")
                val c = if (p.role == MorphemeRole.STEM) stemColor else morphemeColor(p.role)
                withStyle(
                    SpanStyle(
                        color = c,
                        fontWeight = if (p.role == MorphemeRole.STEM) FontWeight.SemiBold else FontWeight.Bold,
                    )
                ) {
                    append(partText)
                }
            }
        } else {
            val disp = if (isRtl) tokenArabic else UyghurScriptConverter.arabicToLatin(tokenArabic)
            withStyle(SpanStyle(color = stemColor, fontWeight = FontWeight.SemiBold)) {
                append(disp)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = (if (analysis != null && analysis.parts.size > 1) suffixColor else stemColor).copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick),
    ) {
        Text(
            text = text,
            fontSize = if (isRtl) 20.sp else 15.sp,
            style = MaterialTheme.typography.titleMedium.copy(
                textDirection = if (isRtl) TextDirection.Rtl else TextDirection.Ltr,
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun localizedPosLabel(pos: String): String = when (pos) {
    "noun" -> stringResource(R.string.pos_noun)
    "propn" -> stringResource(R.string.pos_propn)
    "verb" -> stringResource(R.string.pos_verb)
    "adj" -> stringResource(R.string.pos_adj)
    "adv" -> stringResource(R.string.pos_adv)
    "num" -> stringResource(R.string.pos_num)
    "clf" -> stringResource(R.string.pos_clf)
    "pronoun" -> stringResource(R.string.pos_pronoun)
    "prep" -> stringResource(R.string.pos_prep)
    "postp" -> stringResource(R.string.pos_postp)
    "conj" -> stringResource(R.string.pos_conj)
    "particle" -> stringResource(R.string.pos_particle)
    "interjection" -> stringResource(R.string.pos_interjection)
    "onomatopoeia" -> stringResource(R.string.pos_onomatopoeia)
    "affix" -> stringResource(R.string.pos_affix)
    "idiom" -> stringResource(R.string.pos_idiom)
    "proverb" -> stringResource(R.string.pos_proverb)
    "phrase" -> stringResource(R.string.pos_phrase)
    "gloss" -> stringResource(R.string.pos_gloss)
    else -> ""
}

@Composable
private fun localizedSectionTitle(key: String): String = when (key) {
    "cases" -> stringResource(R.string.section_cases)
    "plural" -> stringResource(R.string.section_plural)
    "possessive" -> stringResource(R.string.section_possessive)
    "verb_present" -> stringResource(R.string.section_verb_present)
    "verb_past" -> stringResource(R.string.section_verb_past)
    "verb_other" -> stringResource(R.string.section_verb_other)
    else -> key
}

@Composable
private fun localizedFormLabel(key: String): String = when (key) {
    "nom" -> stringResource(R.string.form_nom)
    "gen" -> stringResource(R.string.form_gen)
    "acc" -> stringResource(R.string.form_acc)
    "dat" -> stringResource(R.string.form_dat)
    "loc" -> stringResource(R.string.form_loc)
    "abl" -> stringResource(R.string.form_abl)
    "plural" -> stringResource(R.string.form_plural)
    "pl_gen" -> stringResource(R.string.form_pl_gen)
    "pl_loc" -> stringResource(R.string.form_pl_loc)
    "poss_1sg" -> stringResource(R.string.form_poss_1sg)
    "poss_2sg" -> stringResource(R.string.form_poss_2sg)
    "poss_3" -> stringResource(R.string.form_poss_3)
    "poss_1pl" -> stringResource(R.string.form_poss_1pl)
    "v_pres_1sg" -> stringResource(R.string.form_v_pres_1sg)
    "v_pres_2sg" -> stringResource(R.string.form_v_pres_2sg)
    "v_pres_3" -> stringResource(R.string.form_v_pres_3)
    "v_pres_1pl" -> stringResource(R.string.form_v_pres_1pl)
    "v_past_1sg" -> stringResource(R.string.form_v_past_1sg)
    "v_past_2sg" -> stringResource(R.string.form_v_past_2sg)
    "v_past_3" -> stringResource(R.string.form_v_past_3)
    "v_past_1pl" -> stringResource(R.string.form_v_past_1pl)
    "v_cont_1sg" -> stringResource(R.string.form_v_cont_1sg)
    "v_neg_1sg" -> stringResource(R.string.form_v_neg_1sg)
    "v_neg_past" -> stringResource(R.string.form_v_neg_past)
    "v_part" -> stringResource(R.string.form_v_part)
    "v_vn" -> stringResource(R.string.form_v_vn)
    else -> key
}
