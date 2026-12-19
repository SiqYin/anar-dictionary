package com.siqyin.anardictionary.ui.screens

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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.siqyin.anardictionary.data.translate.ChineseVariant
import com.siqyin.anardictionary.data.translate.InputLang
import com.siqyin.anardictionary.data.translate.OutputLang
import com.siqyin.anardictionary.data.translate.TranslateLanguageState
import com.siqyin.anardictionary.data.translate.TranslationResult
import com.siqyin.anardictionary.data.translate.UyghurScript

@OptIn(ExperimentalLayoutApi::class)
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
    onSelectInputUgScript: (UyghurScript) -> Unit,
    onSelectOutputUgScript: (UyghurScript) -> Unit,
    onSelectOutputZhVariant: (ChineseVariant) -> Unit,
    onSwap: () -> Unit,
    onInputChange: (String) -> Unit,
    onTranslate: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val copiedMsg = stringResource(R.string.copied)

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
            )
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    text = modelName.removePrefix("Index-Translate-"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Two-column language selector enforcing: at least one language MUST be Uyghur
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    // Column 1: Input Language
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.input_language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FilterChip(
                                selected = state.inputLang == InputLang.EN,
                                onClick = { onSelectInputLang(InputLang.EN) },
                                label = { Text(stringResource(R.string.lang_en)) },
                            )
                            FilterChip(
                                selected = state.inputLang == InputLang.ZH,
                                onClick = { onSelectInputLang(InputLang.ZH) },
                                label = { Text(stringResource(R.string.lang_zh)) },
                            )
                            FilterChip(
                                selected = state.inputLang == InputLang.UG,
                                onClick = { onSelectInputLang(InputLang.UG) },
                                label = { Text(stringResource(R.string.lang_ug)) },
                            )
                        }
                        if (state.inputLang == InputLang.ZH) {
                            Text(
                                text = stringResource(R.string.lang_zh_auto_hint),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (state.showInputUyghurScript) {
                            Spacer(modifier = Modifier.height(4.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = state.inputUyghurScript == UyghurScript.ARABIC,
                                    onClick = { onSelectInputUgScript(UyghurScript.ARABIC) },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                                    label = { Text(stringResource(R.string.ug_script_arabic), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                )
                                SegmentedButton(
                                    selected = state.inputUyghurScript == UyghurScript.LATIN,
                                    onClick = { onSelectInputUgScript(UyghurScript.LATIN) },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                                    label = { Text(stringResource(R.string.ug_script_latin), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                )
                            }
                        }
                    }

                    // Swap Button
                    IconButton(
                        onClick = onSwap,
                        modifier = Modifier
                            .padding(top = 18.dp, start = 4.dp, end = 4.dp)
                            .size(40.dp),
                    ) {
                        Icon(
                            Icons.Outlined.SwapHoriz,
                            contentDescription = stringResource(R.string.swap),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }

                    // Column 2: Output Language
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.output_language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FilterChip(
                                selected = state.outputLang == OutputLang.EN,
                                onClick = { onSelectOutputLang(OutputLang.EN) },
                                label = { Text(stringResource(R.string.lang_en)) },
                            )
                            FilterChip(
                                selected = state.outputLang == OutputLang.ZH,
                                onClick = { onSelectOutputLang(OutputLang.ZH) },
                                label = { Text(stringResource(R.string.lang_zh)) },
                            )
                            FilterChip(
                                selected = state.outputLang == OutputLang.UG,
                                onClick = { onSelectOutputLang(OutputLang.UG) },
                                label = { Text(stringResource(R.string.lang_ug)) },
                            )
                        }
                        if (state.showOutputChineseVariant) {
                            Spacer(modifier = Modifier.height(4.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = state.outputChineseVariant == ChineseVariant.SIMPLIFIED,
                                    onClick = { onSelectOutputZhVariant(ChineseVariant.SIMPLIFIED) },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                                    label = { Text(stringResource(R.string.lang_zh_hans), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                )
                                SegmentedButton(
                                    selected = state.outputChineseVariant == ChineseVariant.TRADITIONAL,
                                    onClick = { onSelectOutputZhVariant(ChineseVariant.TRADITIONAL) },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                                    label = { Text(stringResource(R.string.lang_zh_hant), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                )
                            }
                        }
                        if (state.showOutputUyghurScript) {
                            Spacer(modifier = Modifier.height(4.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                SegmentedButton(
                                    selected = state.outputUyghurScript == UyghurScript.ARABIC,
                                    onClick = { onSelectOutputUgScript(UyghurScript.ARABIC) },
                                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                                    label = { Text(stringResource(R.string.ug_script_arabic), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                )
                                SegmentedButton(
                                    selected = state.outputUyghurScript == UyghurScript.LATIN,
                                    onClick = { onSelectOutputUgScript(UyghurScript.LATIN) },
                                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                                    label = { Text(stringResource(R.string.ug_script_latin), style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.translate_constraint_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Input box
        val inputIsUgArabic = state.inputLang == InputLang.UG && state.inputUyghurScript == UyghurScript.ARABIC
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp),
            placeholder = { Text(stringResource(R.string.translate_input_hint)) },
            shape = RoundedCornerShape(14.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 17.sp,
                textDirection = if (inputIsUgArabic) TextDirection.Rtl else TextDirection.Ltr,
            ),
            trailingIcon = {
                if (inputText.isNotEmpty()) {
                    IconButton(onClick = { onInputChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear))
                    }
                }
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onTranslate,
            enabled = inputText.isNotBlank() && !isTranslating,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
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
                Text(stringResource(R.string.translate_button))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (errorMessage != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.translate_error_prefix, errorMessage),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (result != null) {
            val outputDisplay = if (state.outputLang == OutputLang.UG && result.uyghurArabic != null && result.uyghurLatin != null) {
                if (state.outputUyghurScript == UyghurScript.ARABIC) result.uyghurArabic else result.uyghurLatin
            } else {
                result.displayText
            }
            val outputIsArabic = state.outputLang == OutputLang.UG && state.outputUyghurScript == UyghurScript.ARABIC

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(outputDisplay))
                            onNotify(copiedMsg)
                        }) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.copy))
                        }
                    }

                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (outputIsArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Text(
                            text = outputDisplay,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (outputIsArabic) 22.sp else 18.sp,
                                textDirection = if (outputIsArabic) TextDirection.Rtl else TextDirection.Ltr,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        } else {
            Text(
                text = stringResource(R.string.translate_network_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
