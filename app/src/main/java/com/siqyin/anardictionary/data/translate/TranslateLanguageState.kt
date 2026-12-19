package com.siqyin.anardictionary.data.translate

/**
 * Input language options per spec:
 * - English
 * - Chinese (auto-accepts both Simplified and Traditional)
 * - Uyghur (user chooses Traditional Arabic or Latin ULY display)
 */
enum class InputLang {
    EN,
    ZH,
    UG,
}

/**
 * Output language options per spec:
 * - English
 * - Chinese (user additionally chooses Simplified or Traditional)
 * - Uyghur (user chooses Traditional Arabic or Latin ULY display)
 */
enum class OutputLang {
    EN,
    ZH,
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
 *   1. Two columns: Input language & Output language.
 *   2. At least one of Input and Output MUST be Uyghur (and the other non-Uyghur so translation is meaningful).
 *   3. Input options: EN, ZH (S/T unified), UG (Arabic/Latin script choice).
 *   4. Output options: EN, ZH (Simplified/Traditional choice), UG (Arabic/Latin script choice).
 */
data class TranslateLanguageState(
    val inputLang: InputLang = InputLang.ZH,
    val outputLang: OutputLang = OutputLang.UG,
    val inputUyghurScript: UyghurScript = UyghurScript.ARABIC,
    val outputUyghurScript: UyghurScript = UyghurScript.ARABIC,
    val outputChineseVariant: ChineseVariant = ChineseVariant.SIMPLIFIED,
    private val lastNonUgLang: String = "ZH",
) {
    init {
        require(inputLang == InputLang.UG || outputLang == OutputLang.UG) {
            "At least one language must be Uyghur"
        }
    }

    /** True when the user can choose Simplified vs Traditional (Output ZH only). */
    val showOutputChineseVariant: Boolean
        get() = outputLang == OutputLang.ZH

    /** True when the user can choose Arabic vs Latin Uyghur script on input. */
    val showInputUyghurScript: Boolean
        get() = inputLang == InputLang.UG

    /** True when the user can choose Arabic vs Latin Uyghur script on output. */
    val showOutputUyghurScript: Boolean
        get() = outputLang == OutputLang.UG

    fun selectInput(newInput: InputLang): TranslateLanguageState {
        return when (newInput) {
            InputLang.UG -> {
                val nextOut = if (outputLang == OutputLang.UG) {
                    if (lastNonUgLang == "EN") OutputLang.EN else OutputLang.ZH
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
        }
    }

    fun selectOutput(newOutput: OutputLang): TranslateLanguageState {
        return when (newOutput) {
            OutputLang.UG -> {
                val nextIn = if (inputLang == InputLang.UG) {
                    if (lastNonUgLang == "EN") InputLang.EN else InputLang.ZH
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
        }
    }

    fun swap(): TranslateLanguageState {
        val newIn = when (outputLang) {
            OutputLang.EN -> InputLang.EN
            OutputLang.ZH -> InputLang.ZH
            OutputLang.UG -> InputLang.UG
        }
        val newOut = when (inputLang) {
            InputLang.EN -> OutputLang.EN
            InputLang.ZH -> OutputLang.ZH
            InputLang.UG -> OutputLang.UG
        }
        return copy(
            inputLang = newIn,
            outputLang = newOut,
            inputUyghurScript = outputUyghurScript,
            outputUyghurScript = inputUyghurScript,
        )
    }

    fun setInputUyghurScript(script: UyghurScript): TranslateLanguageState =
        copy(inputUyghurScript = script)

    fun setOutputUyghurScript(script: UyghurScript): TranslateLanguageState =
        copy(outputUyghurScript = script)

    fun setOutputChineseVariant(variant: ChineseVariant): TranslateLanguageState =
        copy(outputChineseVariant = variant)
}
