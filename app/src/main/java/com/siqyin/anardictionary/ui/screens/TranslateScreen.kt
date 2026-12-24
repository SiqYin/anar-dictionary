package com.siqyin.anardictionary.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqyin.anardictionary.R
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter
import com.siqyin.anardictionary.data.translate.ChineseVariant
import com.siqyin.anardictionary.data.translate.InputLang
import com.siqyin.anardictionary.data.translate.OutputLang
import com.siqyin.anardictionary.data.translate.TranslateLanguageState
import com.siqyin.anardictionary.data.translate.TranslationResult
import com.siqyin.anardictionary.data.translate.UyghurScript
import com.siqyin.anardictionary.ui.components.AnimatedPillSelector

@Composable
fun TranslateScreen(
    state: TranslateLanguageState,
    inputText: String,
    isTranslating: Boolean,
    result: TranslationResult?,
    errorMessage: String?,
    modelName: String,
    onSelectInputLang: (InputLang) -> Unit,
    onSelectOutputLang: (OutputLang) -> Unit,
    onSelectOutputUgScript: (UyghurScript) -> Unit,
    onSelectOutputZhVariant: (ChineseVariant) -> Unit,
    onSwap: () -> Unit,
    onInputChange: (String) -> Unit,
    onTranslate: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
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

        // Full-width Input Language Card (eliminates cramped RTL clipping completely!)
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
                    text = stringResource(R.string.input_language),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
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
                            TextButton(onClick = {
                                clipboard.setText(AnnotatedString(res.displayText))
                                onNotify(copiedMsg)
                            }) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.copy))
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
                    }
                }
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
}
