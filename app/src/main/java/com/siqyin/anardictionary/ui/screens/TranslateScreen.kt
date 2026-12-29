package com.siqyin.anardictionary.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqyin.anardictionary.R
import com.siqyin.anardictionary.core.tts.SpeechUiState
import com.siqyin.anardictionary.core.uyghur.AffixGuide
import com.siqyin.anardictionary.core.uyghur.MorphemePart
import com.siqyin.anardictionary.core.uyghur.MorphemeRole
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter
import com.siqyin.anardictionary.data.prefs.UyghurDisplayMode
import com.siqyin.anardictionary.data.repository.DictEntry
import com.siqyin.anardictionary.data.repository.TranslationAnalysisResult
import com.siqyin.anardictionary.data.repository.TranslationWordAnalysis
import com.siqyin.anardictionary.data.repository.WordTokenLookup
import com.siqyin.anardictionary.data.translate.ChineseVariant
import com.siqyin.anardictionary.data.translate.InputLang
import com.siqyin.anardictionary.data.translate.OutputLang
import com.siqyin.anardictionary.data.translate.TranslateLanguageState
import com.siqyin.anardictionary.data.translate.TranslationResult
import com.siqyin.anardictionary.data.translate.UyghurScript
import com.siqyin.anardictionary.ui.components.AffixGrammarPopover
import com.siqyin.anardictionary.ui.components.AnimatedPillSelector
import com.siqyin.anardictionary.ui.components.MiniWordPopupDialog
import com.siqyin.anardictionary.ui.components.MorphemeColoredRow
import com.siqyin.anardictionary.ui.components.SpeakIconButton
import com.siqyin.anardictionary.ui.components.morphemeColor
import com.siqyin.anardictionary.ui.components.morphemeContainerColor
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun TranslateScreen(
    state: TranslateLanguageState,
    inputText: String,
    isTranslating: Boolean,
    result: TranslationResult?,
    errorMessage: String?,
    modelName: String,
    uyghurDisplayMode: UyghurDisplayMode,
    useTraditionalChinese: Boolean,
    localeTag: String,
    analysisResult: TranslationAnalysisResult?,
    isAnalyzing: Boolean,
    aiSyntaxNote: String?,
    isLoadingAiSyntax: Boolean,
    aiSyntaxError: String?,
    onSelectInputLang: (InputLang) -> Unit,
    onSelectOutputLang: (OutputLang) -> Unit,
    onSelectOutputUgScript: (UyghurScript) -> Unit,
    onSelectOutputZhVariant: (ChineseVariant) -> Unit,
    onSwap: () -> Unit,
    onInputChange: (String) -> Unit,
    onTranslate: () -> Unit,
    onAnalyzeTranslation: () -> Unit,
    onClearAnalysis: () -> Unit,
    onGenerateAiSyntax: () -> Unit,
    onLookupToken: suspend (String) -> WordTokenLookup,
    onOpenAffixGuide: (AffixGuide) -> Unit,
    onJumpToDictionaryEntry: (DictEntry) -> Unit,
    speechState: SpeechUiState,
    onSpeakUyghur: (text: String, itemKey: String) -> Unit,
    onSpeakSystem: (text: String, locale: Locale, itemKey: String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val copiedMsg = stringResource(R.string.copied)
    var swapAngle by remember { mutableFloatStateOf(0f) }
    val animatedAngle by animateFloatAsState(
        targetValue = swapAngle,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "translate_swap_rotation",
    )

    var activeAffix by remember { mutableStateOf<MorphemePart?>(null) }
    var activeWordPopup by remember { mutableStateOf<WordTokenLookup?>(null) }

    val inputLangs = remember { listOf(InputLang.EN, InputLang.ZH, InputLang.JA, InputLang.UG) }
    val outputLangs = remember { listOf(OutputLang.EN, OutputLang.ZH, OutputLang.JA, OutputLang.UG) }
    val ugScripts = remember { listOf(UyghurScript.ARABIC, UyghurScript.LATIN) }
    val zhVariants = remember { listOf(ChineseVariant.SIMPLIFIED, ChineseVariant.TRADITIONAL) }

    val enLabel = stringResource(R.string.lang_en)
    val zhLabel = stringResource(R.string.lang_zh)
    val jaLabel = stringResource(R.string.lang_ja)
    val ugLabel = stringResource(R.string.lang_ug)
    val arScriptLabel = stringResource(R.string.ug_script_arabic)
    val laScriptLabel = stringResource(R.string.ug_script_latin)
    val zhHansLabel = stringResource(R.string.lang_zh_hans)
    val zhHantLabel = stringResource(R.string.lang_zh_hant)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.translate_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(999.dp),
            ) {
                Text(
                    text = (result?.model ?: modelName).removePrefix("Index-Translate-"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Full-width Input Language Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.input_language),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (inputText.isNotBlank()) {
                        SpeakIconButton(
                            itemKey = "tr_input",
                            speechState = speechState,
                            onClick = {
                                when (state.inputLang) {
                                    InputLang.UG -> onSpeakUyghur(inputText, "tr_input")
                                    InputLang.EN -> onSpeakSystem(inputText, Locale.US, "tr_input")
                                    InputLang.ZH -> onSpeakSystem(
                                        inputText,
                                        if (useTraditionalChinese) Locale.TRADITIONAL_CHINESE else Locale.SIMPLIFIED_CHINESE,
                                        "tr_input",
                                    )
                                    InputLang.JA -> onSpeakSystem(inputText, Locale.JAPANESE, "tr_input")
                                }
                            },
                            contentDescription = stringResource(R.string.tts_speak),
                            iconSize = 18,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                AnimatedPillSelector(
                    items = inputLangs,
                    selectedIndex = inputLangs.indexOf(state.inputLang),
                    labelOf = {
                        when (it) {
                            InputLang.EN -> enLabel
                            InputLang.ZH -> zhLabel
                            InputLang.JA -> jaLabel
                            InputLang.UG -> ugLabel
                        }
                    },
                    onSelect = { _, lang -> onSelectInputLang(lang) },
                )
                AnimatedVisibility(
                    visible = state.inputLang == InputLang.ZH,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Text(
                        text = stringResource(R.string.lang_zh_auto_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AnimatedVisibility(
                    visible = state.inputLang == InputLang.UG,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    Text(
                        text = stringResource(R.string.lang_ug_auto_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Centered rotating swap button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            FilledTonalIconButton(
                onClick = {
                    swapAngle += 180f
                    onSwap()
                },
                shape = CircleShape,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.SwapVert,
                    contentDescription = stringResource(R.string.swap),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.rotate(animatedAngle),
                )
            }
        }

        // Full-width Output Language Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.output_language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary,
                )
                AnimatedPillSelector(
                    items = outputLangs,
                    selectedIndex = outputLangs.indexOf(state.outputLang),
                    labelOf = {
                        when (it) {
                            OutputLang.EN -> enLabel
                            OutputLang.ZH -> zhLabel
                            OutputLang.JA -> jaLabel
                            OutputLang.UG -> ugLabel
                        }
                    },
                    onSelect = { _, lang -> onSelectOutputLang(lang) },
                )
                AnimatedVisibility(
                    visible = state.showOutputChineseVariant,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    AnimatedPillSelector(
                        items = zhVariants,
                        selectedIndex = zhVariants.indexOf(state.outputChineseVariant),
                        labelOf = {
                            if (it == ChineseVariant.SIMPLIFIED) zhHansLabel else zhHantLabel
                        },
                        onSelect = { _, variant -> onSelectOutputZhVariant(variant) },
                    )
                }
                AnimatedVisibility(
                    visible = state.showOutputUyghurScript,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    AnimatedPillSelector(
                        items = ugScripts,
                        selectedIndex = ugScripts.indexOf(state.outputUyghurScript),
                        labelOf = {
                            if (it == UyghurScript.ARABIC) arScriptLabel else laScriptLabel
                        },
                        onSelect = { _, script -> onSelectOutputUgScript(script) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.translate_constraint_note),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        val inputIsRtl = state.inputLang == InputLang.UG &&
            UyghurScriptConverter.isArabicDominant(inputText)
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp),
            placeholder = { Text(stringResource(R.string.translate_input_hint)) },
            shape = RoundedCornerShape(20.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = if (inputIsRtl) 18.sp else 16.sp,
                textDirection = if (inputIsRtl) TextDirection.Rtl else TextDirection.Ltr,
            ),
            trailingIcon = {
                if (inputText.isNotEmpty()) {
                    IconButton(onClick = { onInputChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear))
                    }
                }
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onTranslate,
            enabled = inputText.isNotBlank() && !isTranslating,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(999.dp),
        ) {
            if (isTranslating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.translating))
            } else {
                Icon(Icons.Outlined.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.translate_button), fontWeight = FontWeight.Bold)
            }
        }

        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            errorMessage?.let { err ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Text(
                        text = stringResource(R.string.translate_error_prefix, err),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = result != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            result?.let { res ->
                val outIsRtl = state.outputLang == OutputLang.UG && state.outputUyghurScript == UyghurScript.ARABIC
                val canAnalyze = state.outputLang == OutputLang.UG && !res.uyghurArabic.isNullOrBlank()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.translate_result_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SpeakIconButton(
                                    itemKey = "tr_output",
                                    speechState = speechState,
                                    onClick = {
                                        when (state.outputLang) {
                                            OutputLang.UG -> onSpeakUyghur(res.uyghurArabic ?: res.displayText, "tr_output")
                                            OutputLang.EN -> onSpeakSystem(res.displayText, Locale.US, "tr_output")
                                            OutputLang.ZH -> onSpeakSystem(
                                                res.displayText,
                                                if (state.outputChineseVariant == ChineseVariant.TRADITIONAL) {
                                                    Locale.TRADITIONAL_CHINESE
                                                } else {
                                                    Locale.SIMPLIFIED_CHINESE
                                                },
                                                "tr_output",
                                            )
                                            OutputLang.JA -> onSpeakSystem(res.displayText, Locale.JAPANESE, "tr_output")
                                        }
                                    },
                                    contentDescription = stringResource(R.string.tts_speak),
                                    iconSize = 20,
                                )
                                TextButton(onClick = {
                                    clipboard.setText(AnnotatedString(res.displayText))
                                    onNotify(copiedMsg)
                                }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.copy))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (outIsRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Text(
                                text = res.displayText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = if (outIsRtl) 20.sp else 17.sp,
                                    textDirection = if (outIsRtl) TextDirection.Rtl else TextDirection.Ltr,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        if (res.uyghurArabic != null && res.uyghurLatin != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val altText = if (outIsRtl) res.uyghurLatin else res.uyghurArabic
                            val altIsRtl = !outIsRtl
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (altIsRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Text(
                                    text = altText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDirection = if (altIsRtl) TextDirection.Rtl else TextDirection.Ltr,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (canAnalyze) {
                            Spacer(modifier = Modifier.height(12.dp))
                            FilledTonalButton(
                                onClick = {
                                    if (analysisResult != null) onClearAnalysis() else onAnalyzeTranslation()
                                },
                                enabled = !isAnalyzing,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                when {
                                    isAnalyzing -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.translate_analyzing))
                                    }
                                    analysisResult != null -> {
                                        Icon(
                                            imageVector = Icons.Outlined.ExpandLess,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.translate_analyze_hide),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    else -> {
                                        Icon(
                                            imageVector = Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.translate_analyze_button),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detailed color-coded morphological & lexical analysis panel
        AnimatedVisibility(
            visible = analysisResult != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            analysisResult?.let { analysis ->
                TranslationAnalysisCard(
                    analysis = analysis,
                    outputScript = state.outputUyghurScript,
                    displayMode = uyghurDisplayMode,
                    localeTag = localeTag,
                    aiSyntaxNote = aiSyntaxNote,
                    isLoadingAiSyntax = isLoadingAiSyntax,
                    aiSyntaxError = aiSyntaxError,
                    onAffixClick = { activeAffix = it },
                    onWordClick = { word ->
                        scope.launch {
                            activeWordPopup = onLookupToken(word.cleanArabic)
                        }
                    },
                    onGenerateAiSyntax = onGenerateAiSyntax,
                    speechState = speechState,
                    onSpeakUyghur = onSpeakUyghur,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.translate_network_hint),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
    }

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
                onJumpToDictionaryEntry(target)
            },
        )
    }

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranslationAnalysisCard(
    analysis: TranslationAnalysisResult,
    outputScript: UyghurScript,
    displayMode: UyghurDisplayMode,
    localeTag: String,
    aiSyntaxNote: String?,
    isLoadingAiSyntax: Boolean,
    aiSyntaxError: String?,
    onAffixClick: (MorphemePart) -> Unit,
    onWordClick: (TranslationWordAnalysis) -> Unit,
    onGenerateAiSyntax: () -> Unit,
    speechState: SpeechUiState,
    onSpeakUyghur: (text: String, itemKey: String) -> Unit,
) {
    val isOverviewRtl = outputScript == UyghurScript.ARABIC
    val presentRoles = remember(analysis.words) {
        buildList {
            add(MorphemeRole.STEM)
            analysis.words
                .flatMap { it.parts }
                .map { it.role }
                .filter { it != MorphemeRole.STEM }
                .distinct()
                .forEach { add(it) }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.translate_analysis_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (analysis.words.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "${analysis.words.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (analysis.words.isEmpty()) {
                Text(
                    text = stringResource(R.string.translate_analysis_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                return@Column
            }

            Text(
                text = stringResource(R.string.translate_analysis_tap_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // 1. Full Sentence Color-Coded Overview
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.translate_analysis_sentence_overview),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (isOverviewRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            analysis.words.forEach { word ->
                                ColorCodedSentenceWordChip(
                                    word = word,
                                    isRtl = isOverviewRtl,
                                    onClick = { onWordClick(word) },
                                )
                            }
                        }
                    }

                    // Dynamic color legend showing only roles present in this sentence
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        presentRoles.forEach { role ->
                            RoleLegendPill(role = role)
                        }
                    }
                }
            }

            // 2. Word-by-word detailed cards
            analysis.words.forEach { word ->
                AnalyzedWordCard(
                    word = word,
                    displayMode = displayMode,
                    localeTag = localeTag,
                    speechState = speechState,
                    onSpeak = { onSpeakUyghur(word.cleanArabic, "tr_w_${word.index}_${word.cleanArabic}") },
                    onAffixClick = onAffixClick,
                    onWordClick = { onWordClick(word) },
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

            // 3. Optional AI whole-sentence syntax note
            aiSyntaxNote?.let { note ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.translate_analysis_ai_syntax),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            aiSyntaxError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            if (aiSyntaxNote == null) {
                FilledTonalButton(
                    onClick = onGenerateAiSyntax,
                    enabled = !isLoadingAiSyntax,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (isLoadingAiSyntax) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.translate_analysis_ai_loading))
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.translate_analysis_ai_syntax))
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorCodedSentenceWordChip(
    word: TranslationWordAnalysis,
    isRtl: Boolean,
    onClick: () -> Unit,
) {
    val stemColor = MaterialTheme.colorScheme.primary
    val lastSuffixRole = word.parts.lastOrNull { it.role != MorphemeRole.STEM }?.role
    val bgColor = if (lastSuffixRole != null) {
        morphemeContainerColor(lastSuffixRole).copy(alpha = 0.28f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (lastSuffixRole != null) {
        morphemeColor(lastSuffixRole).copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    }

    val styled = buildAnnotatedString {
        word.parts.forEach { p ->
            val piece = if (isRtl) p.arabic else p.latin.removePrefix("-")
            val c = if (p.role == MorphemeRole.STEM) stemColor else morphemeColor(p.role)
            withStyle(
                SpanStyle(
                    color = c,
                    fontWeight = if (p.role == MorphemeRole.STEM) FontWeight.SemiBold else FontWeight.Bold,
                )
            ) {
                append(piece)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Text(
            text = styled,
            fontSize = if (isRtl) 19.sp else 15.sp,
            style = MaterialTheme.typography.titleMedium.copy(
                textDirection = if (isRtl) TextDirection.Rtl else TextDirection.Ltr,
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun RoleLegendPill(role: MorphemeRole) {
    val fg = if (role == MorphemeRole.STEM) MaterialTheme.colorScheme.primary else morphemeColor(role)
    val bg = if (role == MorphemeRole.STEM) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        morphemeContainerColor(role).copy(alpha = 0.48f)
    }
    val label = stringResource(
        when (role) {
            MorphemeRole.STEM -> R.string.translate_analysis_role_stem
            MorphemeRole.CASE -> R.string.affix_role_case
            MorphemeRole.PLURAL -> R.string.affix_role_plural
            MorphemeRole.POSSESSIVE -> R.string.affix_role_possessive
            MorphemeRole.TENSE -> R.string.affix_role_tense
            MorphemeRole.NEGATION -> R.string.affix_role_negation
            MorphemeRole.PARTICIPLE -> R.string.affix_role_participle
            MorphemeRole.PERSON -> R.string.affix_role_person
            MorphemeRole.DERIVATIONAL -> R.string.affix_role_derivational
        }
    )

    Surface(shape = RoundedCornerShape(999.dp), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(fg),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = fg,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AnalyzedWordCard(
    word: TranslationWordAnalysis,
    displayMode: UyghurDisplayMode,
    localeTag: String,
    speechState: SpeechUiState,
    onSpeak: () -> Unit,
    onAffixClick: (MorphemePart) -> Unit,
    onWordClick: () -> Unit,
) {
    val posLabel = localizedAnalysisPosLabel(word.pos)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header row: index + word + POS + lookup button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onWordClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "${word.index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (displayMode != UyghurDisplayMode.LATIN_ONLY) {
                            Text(
                                text = word.cleanArabic,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 19.sp,
                                    textDirection = TextDirection.Rtl,
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (displayMode != UyghurDisplayMode.ARABIC_ONLY) {
                            Text(
                                text = word.cleanLatin,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDirection = TextDirection.Ltr,
                                ),
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (posLabel.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = posLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    SpeakIconButton(
                        itemKey = "tr_w_${word.index}_${word.cleanArabic}",
                        speechState = speechState,
                        onClick = onSpeak,
                        contentDescription = stringResource(R.string.tts_speak),
                        iconSize = 17,
                        modifier = Modifier.size(30.dp),
                    )
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // Gloss & IPA row
            if (word.gloss.isNotBlank() || word.secondaryGloss.isNotBlank() || word.ipa.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (word.gloss.isNotBlank()) {
                        Text(
                            text = word.gloss,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDirection = if (localeTag == "ug") TextDirection.Rtl else TextDirection.Content,
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        if (word.secondaryGloss.isNotBlank() && word.secondaryGloss != word.gloss) {
                            Text(
                                text = word.secondaryGloss,
                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        if (word.ipa.isNotBlank()) {
                            Text(
                                text = word.ipa,
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Color-coded morpheme chips + root & affix detail rows
            if (word.parts.size > 1) {
                MorphemeColoredRow(
                    parts = word.parts,
                    displayMode = displayMode,
                    onAffixClick = onAffixClick,
                    compact = true,
                )

                // Root / lemma line
                val rootText = when (displayMode) {
                    UyghurDisplayMode.ARABIC_ONLY -> word.lemmaArabic
                    UyghurDisplayMode.LATIN_ONLY -> word.lemmaLatin
                    UyghurDisplayMode.BOTH -> "${word.lemmaArabic} (${word.lemmaLatin})"
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                    Text(
                        text = "${stringResource(R.string.translate_analysis_root_label)}: $rootText",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                // Detailed colored strip per suffix
                word.affixDetails.forEach { d ->
                    val fg = morphemeColor(d.part.role)
                    val bg = morphemeContainerColor(d.part.role).copy(alpha = 0.34f)
                    val badgeText = when (displayMode) {
                        UyghurDisplayMode.ARABIC_ONLY -> "−${d.part.arabic}"
                        UyghurDisplayMode.LATIN_ONLY -> d.part.latin
                        UyghurDisplayMode.BOTH -> "−${d.part.arabic} (${d.part.latin})"
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = fg.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { onAffixClick(d.part) },
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(fg),
                                )
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = fg,
                                )
                                Text(
                                    text = d.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (d.detail.isNotBlank()) {
                                Text(
                                    text = d.detail,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        textDirection = if (localeTag == "ug") TextDirection.Rtl else TextDirection.Content,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Text(
                        text = stringResource(R.string.translate_analysis_base_word),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun localizedAnalysisPosLabel(pos: String): String = when (pos) {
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
