package com.siqyin.anardictionary.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siqyin.anardictionary.R
import com.siqyin.anardictionary.core.tts.SpeechUiState
import com.siqyin.anardictionary.core.tts.VoicePackError
import com.siqyin.anardictionary.core.tts.VoicePackState
import com.siqyin.anardictionary.core.uyghur.AffixGuide
import com.siqyin.anardictionary.core.uyghur.MorphemeGlossary
import com.siqyin.anardictionary.core.uyghur.MorphemePart
import com.siqyin.anardictionary.core.uyghur.MorphemeRole
import com.siqyin.anardictionary.core.uyghur.UyghurAffixCatalog
import com.siqyin.anardictionary.data.prefs.UyghurDisplayMode
import com.siqyin.anardictionary.data.repository.DictEntry
import com.siqyin.anardictionary.data.repository.WordTokenLookup
import com.siqyin.anardictionary.data.update.UpdateInfo
import com.siqyin.anardictionary.ui.WithAppLocale
import java.util.Locale

/**
 * Colorblind-friendly, high-contrast colors for Uyghur morpheme roles.
 */
@Composable
fun morphemeColor(role: MorphemeRole): Color {
    val isDark = isSystemInDarkTheme()
    return when (role) {
        MorphemeRole.STEM -> MaterialTheme.colorScheme.onSurface
        MorphemeRole.PLURAL -> if (isDark) Color(0xFF4FD1C5) else Color(0xFF00796B)
        MorphemeRole.POSSESSIVE -> if (isDark) Color(0xFFFFB74D) else Color(0xFFC76600)
        MorphemeRole.CASE -> if (isDark) Color(0xFFFF8A80) else Color(0xFFC62828)
        MorphemeRole.TENSE -> if (isDark) Color(0xFF82B1FF) else Color(0xFF1565C0)
        MorphemeRole.PERSON -> if (isDark) Color(0xFFCE93D8) else Color(0xFF6A1B9A)
        MorphemeRole.NEGATION -> if (isDark) Color(0xFFFF6E6E) else Color(0xFFB71C1C)
        MorphemeRole.PARTICIPLE -> if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
        MorphemeRole.DERIVATIONAL -> if (isDark) Color(0xFF90CAF9) else Color(0xFF0277BD)
    }
}

@Composable
fun morphemeContainerColor(role: MorphemeRole): Color {
    val base = morphemeColor(role)
    val isDark = isSystemInDarkTheme()
    return if (role == MorphemeRole.STEM) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.7f)
    } else {
        base.copy(alpha = if (isDark) 0.22f else 0.13f)
    }
}

/**
 * Material You Expressive sliding bubble pill selector.
 *
 * Uses `Modifier.offset(x = ...)` which Compose flips automatically in RTL locales,
 * keeping Traditional Uyghur (`ug`) labels crisp, centered, and never clipped.
 */
@Composable
fun <T> AnimatedPillSelector(
    items: List<T>,
    selectedIndex: Int,
    labelOf: (T) -> String,
    onSelect: (Int, T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (items.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val trackShape = RoundedCornerShape(999.dp)
    val pad = 4.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(trackShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(pad),
    ) {
        val slotWidth = maxWidth / items.size
        val pillOffset by animateDpAsState(
            targetValue = slotWidth * safeIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            label = "pill_offset",
        )

        // Sliding active bubble
        Box(
            modifier = Modifier
                .offset(x = pillOffset)
                .width(slotWidth)
                .fillMaxHeight()
                .shadow(elevation = 1.dp, shape = trackShape, clip = false)
                .clip(trackShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
        )

        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
            items.forEachIndexed { idx, item ->
                val isSelected = idx == safeIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(durationMillis = 180),
                    label = "pill_text_color",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(trackShape)
                        .clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(idx, item) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = labelOf(item),
                        color = textColor,
                        style = if (items.size >= 4) {
                            MaterialTheme.typography.labelMedium
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = if (items.size >= 4) 3.dp else 6.dp),
                    )
                }
            }
        }
    }
}

/**
 * Renders an analyzed Uyghur word as stem + color-coded clickable suffix chips.
 * Properly isolates Arabic script as RTL and Latin ULY as LTR.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MorphemeColoredRow(
    parts: List<MorphemePart>,
    displayMode: UyghurDisplayMode,
    onAffixClick: (MorphemePart) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp)) {
        if (displayMode != UyghurDisplayMode.LATIN_ONLY) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    parts.forEach { part ->
                        MorphemeChip(
                            text = if (part.role == MorphemeRole.STEM) part.arabic else "−${part.arabic}",
                            role = part.role,
                            isRtl = true,
                            compact = compact,
                            onClick = { onAffixClick(part) },
                        )
                    }
                }
            }
        }
        if (displayMode != UyghurDisplayMode.ARABIC_ONLY) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    parts.forEach { part ->
                        MorphemeChip(
                            text = part.latin,
                            role = part.role,
                            isRtl = false,
                            compact = compact,
                            onClick = { onAffixClick(part) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MorphemeChip(
    text: String,
    role: MorphemeRole,
    isRtl: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val fg = morphemeColor(role)
    val bg = morphemeContainerColor(role)
    val isAffix = role != MorphemeRole.STEM
    Surface(
        shape = RoundedCornerShape(if (compact) 8.dp else 10.dp),
        color = bg,
        modifier = Modifier
            .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
            .then(
                if (isAffix) {
                    Modifier.border(
                        width = 1.dp,
                        color = fg.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(if (compact) 8.dp else 10.dp),
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
    ) {
        Text(
            text = text,
            color = fg,
            style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
            fontSize = when {
                isRtl && compact -> 14.sp
                isRtl -> 17.sp
                compact -> 12.sp
                else -> 14.sp
            },
            fontWeight = if (isAffix) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 2.dp else 4.dp,
            ),
            maxLines = 1,
        )
    }
}

/**
 * Grammar explanation dialog opened when tapping any stem or suffix chip.
 */
@Composable
fun AffixGrammarPopover(
    part: MorphemePart,
    localeTag: String,
    onDismiss: () -> Unit,
    onOpenFullGuide: ((AffixGuide) -> Unit)? = null,
) {
    val fg = morphemeColor(part.role)
    val bg = morphemeContainerColor(part.role)
    val title = remember(part.tagId, localeTag) { MorphemeGlossary.titleFor(part.tagId, localeTag) }
    val detail = remember(part.tagId, localeTag) { MorphemeGlossary.detailFor(part.tagId, localeTag) }
    val fullGuide = remember(part.tagId) { UyghurAffixCatalog.findById(part.tagId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        icon = {
            WithAppLocale {
                Surface(shape = CircleShape, color = bg) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.padding(10.dp).size(22.dp),
                    )
                }
            }
        },
        title = {
            WithAppLocale {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(shape = RoundedCornerShape(10.dp), color = bg) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (part.role == MorphemeRole.STEM) part.arabic else "−${part.arabic}",
                                color = fg,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Rtl),
                            )
                            Text(
                                text = part.latin,
                                color = fg,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
        text = {
            WithAppLocale {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        dismissButton = if (fullGuide != null && onOpenFullGuide != null) {
            {
                WithAppLocale {
                    TextButton(onClick = { onOpenFullGuide(fullGuide) }) {
                        Text(stringResource(R.string.affix_view_full_guide))
                    }
                }
            }
        } else {
            null
        },
        confirmButton = {
            WithAppLocale {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }
        },
    )
}

/**
 * Interactive mini dictionary popup shown when tapping an individual word inside a multi-word entry.
 */
@Composable
fun MiniWordPopupDialog(
    lookup: WordTokenLookup,
    displayMode: UyghurDisplayMode,
    useTraditionalChinese: Boolean,
    localeTag: String,
    onDismiss: () -> Unit,
    onAffixClick: (MorphemePart) -> Unit,
    onOpenEntry: (DictEntry) -> Unit,
) {
    val preferEnglish = localeTag == "en" || localeTag == "ja"
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        title = {
            WithAppLocale {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (displayMode != UyghurDisplayMode.LATIN_ONLY) {
                        Text(
                            text = lookup.cleanArabic,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Rtl),
                        )
                    }
                    if (displayMode != UyghurDisplayMode.ARABIC_ONLY) {
                        Text(
                            text = lookup.cleanLatin,
                            style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Ltr),
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        },
        text = {
            WithAppLocale {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val analysis = lookup.analysis
                    if (analysis != null && analysis.parts.size > 1) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.morph_tap_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                MorphemeColoredRow(
                                    parts = analysis.parts,
                                    displayMode = displayMode,
                                    onAffixClick = onAffixClick,
                                    compact = true,
                                )
                            }
                        }
                    }

                    if (lookup.entries.isEmpty()) {
                        Text(
                            text = stringResource(R.string.no_results),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        lookup.entries.take(5).forEachIndexed { idx, entry ->
                            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            val zhTitle = if (useTraditionalChinese) entry.zhTc else entry.zhSc
                            val bodyText = if (useTraditionalChinese) entry.bodyTc else entry.bodySc
                            val primaryTitle = if (preferEnglish && entry.en.isNotBlank()) entry.en else zhTitle
                            val secondaryLine = when {
                                preferEnglish && entry.en.isNotBlank() -> zhTitle
                                entry.en.isNotBlank() -> entry.en
                                bodyText.isNotBlank() && bodyText != zhTitle -> bodyText
                                else -> ""
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenEntry(entry) }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = primaryTitle,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            textDirection = if (preferEnglish && entry.en.isNotBlank()) TextDirection.Ltr else TextDirection.Content,
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = entry.ug,
                                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                if (secondaryLine.isNotBlank() && secondaryLine != primaryTitle) {
                                    Text(
                                        text = secondaryLine,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            textDirection = if (!preferEnglish && entry.en.isNotBlank()) TextDirection.Ltr else TextDirection.Content,
                                        ),
                                        color = if (entry.en.isNotBlank() && !preferEnglish) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            WithAppLocale {
                val first = lookup.entries.firstOrNull()
                if (first != null) {
                    TextButton(onClick = { onOpenEntry(first) }) {
                        Text(stringResource(R.string.lookup_full_entry))
                    }
                }
            }
        },
        dismissButton = {
            WithAppLocale {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }
        },
    )
}

/**
 * In-app update dialog triggered automatically on startup or manually from Settings.
 */
@Composable
fun UpdateAvailableDialog(
    info: UpdateInfo,
    onUpdateNow: () -> Unit,
    onSkipThisVersion: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onSkipThisVersion,
        shape = RoundedCornerShape(26.dp),
        icon = {
            WithAppLocale {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp).size(24.dp),
                    )
                }
            }
        },
        title = {
            WithAppLocale {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.update_available_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = info.tagName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        },
        text = {
            if (info.notes.isNotBlank()) {
                WithAppLocale {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(
                            text = info.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            WithAppLocale {
                Button(
                    onClick = onUpdateNow,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(stringResource(R.string.update_now))
                }
            }
        },
        dismissButton = {
            WithAppLocale {
                TextButton(onClick = onSkipThisVersion) {
                    Text(stringResource(R.string.update_skip))
                }
            }
        },
    )
}

/**
 * Compact speaker icon button that shows spinner while synthesizing and stop icon while playing.
 */
@Composable
fun SpeakIconButton(
    itemKey: String,
    speechState: SpeechUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    iconSize: Int = 20,
) {
    val isSynth = speechState is SpeechUiState.Synthesizing && speechState.itemKey == itemKey
    val isPlaying = speechState is SpeechUiState.Playing && speechState.itemKey == itemKey
    IconButton(
        onClick = onClick,
        modifier = modifier.size(36.dp),
    ) {
        when {
            isSynth -> CircularProgressIndicator(
                modifier = Modifier.size((iconSize - 2).dp),
                strokeWidth = 2.dp,
            )
            isPlaying -> Icon(
                imageVector = Icons.Outlined.StopCircle,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(iconSize.dp),
            )
            else -> Icon(
                imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(iconSize.dp),
            )
        }
    }
}

/**
 * Prompt dialog shown when user taps a Uyghur Speak button before downloading the voice pack.
 */
@Composable
fun VoicePackDownloadPromptDialog(
    modelSizeLabel: String,
    onDownloadNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(26.dp),
        icon = {
            WithAppLocale {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp).size(24.dp),
                    )
                }
            }
        },
        title = {
            WithAppLocale {
                Text(
                    text = stringResource(R.string.tts_prompt_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        },
        text = {
            WithAppLocale {
                Text(
                    text = stringResource(R.string.tts_prompt_message, modelSizeLabel),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            WithAppLocale {
                Button(
                    onClick = onDownloadNow,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(stringResource(R.string.tts_action_download_now))
                }
            }
        },
        dismissButton = {
            WithAppLocale {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.update_skip))
                }
            }
        },
    )
}

/**
 * In-app banner displaying live download / verification / import progress (or retryable error)
 * for the optional offline Uyghur TTS voice pack right inside the main app screens.
 */
@Composable
fun VoicePackDownloadBanner(
    state: VoicePackState,
    dismissError: Boolean,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visible = state is VoicePackState.Downloading ||
        state is VoicePackState.Verifying ||
        state is VoicePackState.Importing ||
        (state is VoicePackState.Error && !dismissError)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier,
    ) {
        val isError = state is VoicePackState.Error
        val containerColor = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        }
        val contentColor = if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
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
                            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = when (state) {
                                is VoicePackState.Downloading -> stringResource(R.string.tts_status_downloading)
                                VoicePackState.Verifying -> stringResource(R.string.tts_status_verifying)
                                VoicePackState.Importing -> stringResource(R.string.tts_status_importing)
                                is VoicePackState.Error -> stringResource(R.string.tts_status_error)
                                else -> ""
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = contentColor,
                        )
                    }

                    when (state) {
                        is VoicePackState.Downloading -> {
                            TextButton(onClick = onCancel) {
                                Text(stringResource(R.string.tts_action_cancel), color = contentColor)
                            }
                        }
                        is VoicePackState.Error -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                TextButton(onClick = onRetry) {
                                    Text(
                                        stringResource(
                                            if (state.resumableBytes > 0L) R.string.tts_action_resume else R.string.tts_action_retry,
                                        ),
                                        color = contentColor,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                TextButton(onClick = onDismissError) {
                                    Text(stringResource(R.string.close), color = contentColor)
                                }
                            }
                        }
                        else -> Unit
                    }
                }

                when (state) {
                    is VoicePackState.Downloading -> {
                        val total = state.totalBytes.coerceAtLeast(1L)
                        val progress = (state.downloadedBytes.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        val pct = (progress * 100f).toInt()
                        val dlMb = String.format(Locale.US, "%.1f MB", state.downloadedBytes / (1024.0 * 1024.0))
                        val totalMb = String.format(Locale.US, "%.1f MB", total / (1024.0 * 1024.0))
                        val speed = if (state.speedBytesPerSec > 0L) {
                            String.format(Locale.US, " · %.1f MB/s", state.speedBytesPerSec / (1024.0 * 1024.0))
                        } else {
                            ""
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = "$dlMb / $totalMb · $pct%$speed",
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.85f),
                        )
                    }
                    VoicePackState.Verifying -> {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = stringResource(R.string.tts_progress_verifying),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.85f),
                        )
                    }
                    VoicePackState.Importing -> {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = stringResource(R.string.tts_progress_importing),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.85f),
                        )
                    }
                    is VoicePackState.Error -> {
                        val errRes = when (state.reason) {
                            VoicePackError.NO_SPACE -> R.string.tts_error_no_space
                            VoicePackError.NETWORK -> R.string.tts_error_network
                            VoicePackError.VERIFY_FAILED -> R.string.tts_error_verify
                            VoicePackError.INVALID_FILE -> R.string.tts_error_invalid_file
                        }
                        Text(
                            text = stringResource(errRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = contentColor,
                        )
                    }
                    else -> Unit
                }
            }
        }
    }
}
