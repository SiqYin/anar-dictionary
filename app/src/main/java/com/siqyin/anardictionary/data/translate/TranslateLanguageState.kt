package com.siqyin.anardictionary.data.translate

/**
 * Input language options per spec:
 * - English
 * - Chinese (auto-accepts both Simplified and Traditional)
 * - Japanese
 * - Uyghur (auto-detects both Traditional Arabic and Latin ULY)
 */
enum class InputLang {
    EN,
    ZH,
    JA,
    UG,
}

/**
 * Output language options per spec:
 * - English
 * - Chinese (user additionally chooses Simplified or Traditional)
 * - Japanese
 * - Uyghur (user chooses Traditional Arabic or Latin ULY display)
 */
enum class OutputLang {
    EN,
    ZH,
    JA,
    UG,
}

enum class ChineseVariant {
    SIMPLIFIED,
    TRADITIONAL,
}

enum class UyghurScript {
    ARABIC,
    LATIN,
}

/**
 * Pure state machine enforcing the exact language selection rules for the Translate screen:
 *   1. Two sections: Input language & Output language.
 *   2. At least one of Input and Output MUST be Uyghur (and the other non-Uyghur so translation is meaningful).
 *   3. Input options: EN, ZH (S/T auto-accepted), JA, UG (Traditional/Latin auto-detected).
 *   4. Output options: EN, ZH (Simplified/Traditional choice), JA, UG (Arabic/Latin script choice).
 */
data class TranslateLanguageState(
    val inputLang: InputLang = InputLang.ZH,
    val outputLang: OutputLang = OutputLang.UG,
    val outputUyghurScript: UyghurScript = UyghurScript.ARABIC,
    val outputChineseVariant: ChineseVariant = ChineseVariant.SIMPLIFIED,
    val lastNonUgLang: String = "ZH",
) {
    init {
        require(inputLang == InputLang.UG || outputLang == OutputLang.UG) {
            "At least one language must be Uyghur"
        }
    }

    /** True when the user can choose Simplified vs Traditional (Output ZH only). */
    val showOutputChineseVariant: Boolean
        get() = outputLang == OutputLang.ZH

    /** True when the user can choose Arabic vs Latin Uyghur script on output. */
    val showOutputUyghurScript: Boolean
        get() = outputLang == OutputLang.UG

    fun selectInput(newInput: InputLang): TranslateLanguageState {
        return when (newInput) {
            InputLang.UG -> {
                val nextOut = if (outputLang == OutputLang.UG) {
                    when (lastNonUgLang) {
                        "EN" -> OutputLang.EN
                        "JA" -> OutputLang.JA
                        else -> OutputLang.ZH
                    }
                } else {
                    outputLang
                }
                copy(inputLang = InputLang.UG, outputLang = nextOut)
            }
            InputLang.EN -> copy(
                inputLang = InputLang.EN,
                outputLang = OutputLang.UG,
                lastNonUgLang = "EN",
            )
            InputLang.ZH -> copy(
                inputLang = InputLang.ZH,
                outputLang = OutputLang.UG,
                lastNonUgLang = "ZH",
            )
            InputLang.JA -> copy(
                inputLang = InputLang.JA,
                outputLang = OutputLang.UG,
                lastNonUgLang = "JA",
            )
        }
    }

    fun selectOutput(newOutput: OutputLang): TranslateLanguageState {
        return when (newOutput) {
            OutputLang.UG -> {
                val nextIn = if (inputLang == InputLang.UG) {
                    when (lastNonUgLang) {
                        "EN" -> InputLang.EN
                        "JA" -> InputLang.JA
                        else -> InputLang.ZH
                    }
                } else {
                    inputLang
                }
                copy(inputLang = nextIn, outputLang = OutputLang.UG)
            }
            OutputLang.EN -> copy(
                inputLang = InputLang.UG,
                outputLang = OutputLang.EN,
                lastNonUgLang = "EN",
            )
            OutputLang.ZH -> copy(
                inputLang = InputLang.UG,
                outputLang = OutputLang.ZH,
                lastNonUgLang = "ZH",
            )
            OutputLang.JA -> copy(
                inputLang = InputLang.UG,
                outputLang = OutputLang.JA,
                lastNonUgLang = "JA",
            )
        }
    }

    fun swap(): TranslateLanguageState {
        val newIn = when (outputLang) {
            OutputLang.EN -> InputLang.EN
            OutputLang.ZH -> InputLang.ZH
            OutputLang.JA -> InputLang.JA
            OutputLang.UG -> InputLang.UG
        }
        val newOut = when (inputLang) {
            InputLang.EN -> OutputLang.EN
            InputLang.ZH -> OutputLang.ZH
            InputLang.JA -> OutputLang.JA
            InputLang.UG -> OutputLang.UG
        }
        return copy(
            inputLang = newIn,
            outputLang = newOut,
            outputUyghurScript = outputUyghurScript,
            outputChineseVariant = outputChineseVariant,
        )
    }

    fun setOutputUyghurScript(script: UyghurScript): TranslateLanguageState =
        copy(outputUyghurScript = script)

    fun setOutputChineseVariant(variant: ChineseVariant): TranslateLanguageState =
        copy(outputChineseVariant = variant)

    companion object {
        fun restore(
            inputLangName: String?,
            outputLangName: String?,
            outputUyghurScriptName: String?,
            outputChineseVariantName: String?,
            lastNonUgLang: String?,
        ): TranslateLanguageState {
            val rawIn = InputLang.entries.firstOrNull { it.name == inputLangName } ?: InputLang.ZH
            val rawOut = OutputLang.entries.firstOrNull { it.name == outputLangName } ?: OutputLang.UG
            val script = UyghurScript.entries.firstOrNull { it.name == outputUyghurScriptName }
                ?: UyghurScript.ARABIC
            val zhVariant = ChineseVariant.entries.firstOrNull { it.name == outputChineseVariantName }
                ?: ChineseVariant.SIMPLIFIED
            val normalizedLast = when (lastNonUgLang) {
                "EN", "JA", "ZH" -> lastNonUgLang
                else -> when {
                    rawIn != InputLang.UG -> rawIn.name
                    rawOut != OutputLang.UG -> rawOut.name
                    else -> "ZH"
                }
            }

            return when {
                rawIn == InputLang.UG && rawOut == OutputLang.UG -> {
                    val fixedOut = when (normalizedLast) {
                        "EN" -> OutputLang.EN
                        "JA" -> OutputLang.JA
                        else -> OutputLang.ZH
                    }
                    TranslateLanguageState(
                        inputLang = InputLang.UG,
                        outputLang = fixedOut,
                        outputUyghurScript = script,
                        outputChineseVariant = zhVariant,
                        lastNonUgLang = normalizedLast,
                    )
                }
                rawIn != InputLang.UG && rawOut != OutputLang.UG -> {
                    TranslateLanguageState(
                        inputLang = rawIn,
                        outputLang = OutputLang.UG,
                        outputUyghurScript = script,
                        outputChineseVariant = zhVariant,
                        lastNonUgLang = rawIn.name,
                    )
                }
                else -> {
                    val effectiveLast = when {
                        rawIn != InputLang.UG -> rawIn.name
                        rawOut != OutputLang.UG -> rawOut.name
                        else -> normalizedLast
                    }
                    TranslateLanguageState(
                        inputLang = rawIn,
                        outputLang = rawOut,
                        outputUyghurScript = script,
                        outputChineseVariant = zhVariant,
                        lastNonUgLang = effectiveLast,
                    )
                }
            }
        }
    }
}
