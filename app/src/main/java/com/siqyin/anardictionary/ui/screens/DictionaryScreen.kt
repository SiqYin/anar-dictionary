package com.siqyin.anardictionary.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqyin.anardictionary.R
import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.data.db.DbInitState
import com.siqyin.anardictionary.data.prefs.UyghurDisplayMode
import com.siqyin.anardictionary.data.repository.DictEntry
import com.siqyin.anardictionary.data.repository.SearchResponse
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
    favoriteIds: Set<Long>,
    favorites: List<DictEntry>,
    history: List<String>,
    onToggleFavorite: (DictEntry) -> Unit,
    onClearHistory: () -> Unit,
    onSendToConverter: (String) -> Unit,
    onSendToTranslate: (String, Boolean) -> Unit,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var showBookmarks by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<DictEntry?>(null) }
    val copiedMsg = stringResource(R.string.copied)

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
                showBookmarks = false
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
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmitQuery(query) }),
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick toggle chips + status badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = showBookmarks,
                    onClick = { showBookmarks = !showBookmarks },
                    label = { Text("${stringResource(R.string.bookmarks)} (${favorites.size})") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (showBookmarks) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }

            if (query.isNotBlank()) {
                val scriptLabel = when (searchResponse.detectedScript) {
                    DetectedScript.CHINESE -> stringResource(R.string.script_chinese)
                    DetectedScript.UYGHUR_ARABIC -> stringResource(R.string.script_uy_arabic)
                    DetectedScript.UYGHUR_LATIN -> stringResource(R.string.script_uy_latin)
                    DetectedScript.MIXED_OR_OTHER -> ""
                }
                if (scriptLabel.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = scriptLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            } else if (dbInitState is DbInitState.Ready) {
                val formatted = remember(dbInitState.totalEntries) {
                    NumberFormat.getIntegerInstance().format(dbInitState.totalEntries)
                }
                Text(
                    text = stringResource(R.string.db_ready_count, formatted),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // First-launch DB extraction progress bar
        when (dbInitState) {
            is DbInitState.Extracting -> {
                Spacer(modifier = Modifier.height(12.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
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

        if (isSearching) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        when {
            showBookmarks -> {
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
                                onToggleFavorite = { onToggleFavorite(entry) },
                                onClick = { selectedEntry = entry },
                            )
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
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            history.forEach { item ->
                                SuggestionChip(
                                    onClick = { onQueryChange(item) },
                                    label = { Text(item) },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    EmptyCenteredText(stringResource(R.string.empty_state_prompt))
                }
            }

            searchResponse.entries.isEmpty() && !isSearching -> {
                EmptyCenteredText(stringResource(R.string.no_results))
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(searchResponse.entries, key = { it.id }) { entry ->
                        DictEntryCard(
                            entry = entry,
                            displayMode = uyghurDisplayMode,
                            showPronunciation = showPronunciation,
                            useTraditionalChinese = useTraditionalChinese,
                            isFavorite = entry.id in favoriteIds,
                            onToggleFavorite = { onToggleFavorite(entry) },
                            onClick = {
                                onSubmitQuery(query)
                                selectedEntry = entry
                            },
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
        ) {
            EntryDetailSheet(
                entry = detail,
                displayMode = uyghurDisplayMode,
                useTraditionalChinese = useTraditionalChinese,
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

@Composable
private fun DictEntryCard(
    entry: DictEntry,
    displayMode: UyghurDisplayMode,
    showPronunciation: Boolean,
    useTraditionalChinese: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    val zhHead = if (useTraditionalChinese) entry.zhTc else entry.zhSc
    val zhBody = if (entry.dir == 0) {
        if (useTraditionalChinese) entry.bodyTc else entry.bodySc
    } else {
        entry.bodySc
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Direction tag
                    Surface(
                        color = if (entry.dir == 0) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                        shape = RoundedCornerShape(6.dp),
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
                    Spacer(modifier = Modifier.height(6.dp))

                    // Primary Uyghur forms honoring displayMode setting
                    if (displayMode == UyghurDisplayMode.BOTH || displayMode == UyghurDisplayMode.ARABIC_ONLY) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = entry.ug,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 21.sp,
                                    textDirection = TextDirection.Rtl,
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (displayMode == UyghurDisplayMode.BOTH || displayMode == UyghurDisplayMode.LATIN_ONLY) {
                        Text(
                            text = entry.uly,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (showPronunciation && entry.ipa.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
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

                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = zhHead,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (entry.pinyin.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = entry.pinyin,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (entry.dir == 0 && zhBody.isNotBlank() && zhBody != zhHead) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = zhBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCopy: (String) -> Unit,
    onSendToConverter: () -> Unit,
    onSendToTranslate: () -> Unit,
) {
    val zhHead = if (useTraditionalChinese) entry.zhTc else entry.zhSc
    val zhBody = if (entry.dir == 0) {
        if (useTraditionalChinese) entry.bodyTc else entry.bodySc
    } else {
        entry.bodySc
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
    ) {
        // Detail always shows BOTH Traditional Uyghur and Latin ULY (per requirement #4)
        Text(
            text = stringResource(R.string.traditional_uyghur),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = entry.ug,
                style = MaterialTheme.typography.headlineMedium.copy(
                    textDirection = TextDirection.Rtl,
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.latin_uyghur),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = entry.uly,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = stringResource(R.string.pronunciation_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.ipa_label)}: ${entry.ipa}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "${stringResource(R.string.syllables_label)}: ${entry.syllables}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.definition_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = zhHead,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        if (entry.pinyin.isNotBlank()) {
            Text(
                text = entry.pinyin,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (zhBody.isNotBlank() && zhBody != zhHead) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = zhBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AssistChip(
                onClick = onToggleFavorite,
                label = {
                    Text(if (isFavorite) stringResource(R.string.remove_bookmark) else stringResource(R.string.add_bookmark))
                },
                leadingIcon = {
                    Icon(
                        if (isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
            AssistChip(
                onClick = { onCopy(entry.ug) },
                label = { Text(stringResource(R.string.copy_arabic)) },
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
            AssistChip(
                onClick = { onCopy(entry.uly) },
                label = { Text(stringResource(R.string.copy_latin)) },
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
            AssistChip(
                onClick = { onCopy(if (entry.dir == 0) zhBody else zhHead) },
                label = { Text(stringResource(R.string.copy_meaning)) },
                leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onSendToConverter, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.send_to_converter))
            }
            OutlinedButton(onClick = onSendToTranslate, modifier = Modifier.weight(1f)) {
                Icon(Icons.Outlined.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.send_to_translate))
            }
        }
    }
}
