package com.siqyin.anardictionary.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqyin.anardictionary.R
import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.core.uyghur.UyghurPhonetics
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter

@Composable
fun ConverterScreen(
    inputText: String,
    onInputChange: (String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val copiedMsg = stringResource(R.string.copied)

    val detected = remember(inputText) { UyghurScriptConverter.detectScript(inputText) }
    val isArabicInput = detected == DetectedScript.UYGHUR_ARABIC

    val outputText = remember(inputText, isArabicInput) {
        if (inputText.isBlank()) {
            ""
        } else if (isArabicInput) {
            UyghurScriptConverter.arabicToLatin(inputText)
        } else {
            UyghurScriptConverter.latinToArabic(inputText)
        }
    }

    val arabicForIpa = if (isArabicInput) inputText else outputText
    val ipa = remember(arabicForIpa) {
        if (arabicForIpa.isBlank()) "" else UyghurPhonetics.toIpa(arabicForIpa)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = stringResource(R.string.converter_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Direction badge
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(10.dp),
        ) {
            Text(
                text = if (isArabicInput) {
                    stringResource(R.string.converter_dir_ar_to_la)
                } else {
                    stringResource(R.string.converter_dir_la_to_ar)
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input box
        OutlinedTextField(
            value = inputText,
            onValueChange = onInputChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            placeholder = { Text(stringResource(R.string.converter_input_hint)) },
            shape = RoundedCornerShape(14.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 18.sp,
                textDirection = if (isArabicInput) TextDirection.Rtl else TextDirection.Ltr,
            ),
            trailingIcon = {
                if (inputText.isNotEmpty()) {
                    IconButton(onClick = { onInputChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear))
                    }
                }
            },
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Quick helper keys for ULY diacritics + Paste/Swap
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("é", "ö", "ü", "’").forEach { ch ->
                    AssistChip(
                        onClick = { onInputChange(inputText + ch) },
                        label = { Text(ch, fontWeight = FontWeight.Bold) },
                    )
                }
            }
            TextButton(onClick = {
                clipboard.getText()?.text?.let { onInputChange(it) }
            }) {
                Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.paste))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Swap button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            OutlinedButton(
                onClick = { if (outputText.isNotEmpty()) onInputChange(outputText) },
                enabled = outputText.isNotEmpty(),
            ) {
                Icon(Icons.Outlined.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.swap))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Converted result card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.converter_output_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (outputText.isNotEmpty()) {
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(outputText))
                            onNotify(copiedMsg)
                        }) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.copy))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                if (outputText.isEmpty()) {
                    Text(
                        text = stringResource(R.string.converter_empty_output),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val outputIsArabic = !isArabicInput
                    CompositionLocalProvider(
                        LocalLayoutDirection provides if (outputIsArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
                    ) {
                        Text(
                            text = outputText,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = if (outputIsArabic) 24.sp else 20.sp,
                                textDirection = if (outputIsArabic) TextDirection.Rtl else TextDirection.Ltr,
                            ),
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (ipa.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${stringResource(R.string.ipa_label)}: $ipa",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
