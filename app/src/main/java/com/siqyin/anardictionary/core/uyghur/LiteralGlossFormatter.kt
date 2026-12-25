package com.siqyin.anardictionary.core.uyghur

/**
 * Formats per-token word-by-word literal breakdown glosses for all 6 UI languages:
 * `zh-Hans`, `zh-Hant`, `en`, `ja`, `ug`, `ug-Latn`.
 *
 * Ensures non-Chinese UI locales never get hardcoded Simplified Chinese glosses.
 */
object LiteralGlossFormatter {

    data class Result(
        val gloss: String,
        val needsOnlineJa: Boolean = false,
    )

    private val POS_UG = mapOf(
        "noun" to "ئىسىم",
        "propn" to "خاس ئىسىم",
        "verb" to "پېئىل",
        "adj" to "سۈپەت",
        "adv" to "رەۋىش",
        "num" to "سان",
        "clf" to "مىقدار",
        "pronoun" to "ئالماش",
        "prep" to "تىركەلمە",
        "postp" to "تىركەلمە",
        "conj" to "باغلىغۇچى",
        "particle" to "يۈكلىمە",
        "interjection" to "ئىملىق",
        "onomatopoeia" to "تەقلىد",
        "affix" to "قوشۇمچە",
        "idiom" to "ئىدىئوم",
        "proverb" to "ماقال",
        "phrase" to "بىرىكمە",
        "gloss" to "ئىزاھات",
    )

    private val POS_UG_LATN = mapOf(
        "noun" to "Isim",
        "propn" to "Xas isim",
        "verb" to "Pé'il",
        "adj" to "Süpet",
        "adv" to "Rewish",
        "num" to "San",
        "clf" to "Miqdar",
        "pronoun" to "Almash",
        "prep" to "Tirkelme",
        "postp" to "Tirkelme",
        "conj" to "Baghlighuchi",
        "particle" to "Yüklime",
        "interjection" to "Imliq",
        "onomatopoeia" to "Teqlid",
        "affix" to "Qoshumche",
        "idiom" to "Idiom",
        "proverb" to "Maqal",
        "phrase" to "Birikme",
        "gloss" to "Izahat",
    )

    private val POS_EN = mapOf(
        "noun" to "Noun",
        "propn" to "Proper noun",
        "verb" to "Verb",
        "adj" to "Adjective",
        "adv" to "Adverb",
        "num" to "Numeral",
        "clf" to "Classifier",
        "pronoun" to "Pronoun",
        "prep" to "Preposition",
        "postp" to "Postposition",
        "conj" to "Conjunction",
        "particle" to "Particle",
        "interjection" to "Interjection",
        "onomatopoeia" to "Onomatopoeia",
        "affix" to "Affix",
        "idiom" to "Idiom",
        "proverb" to "Proverb",
        "phrase" to "Phrase",
        "gloss" to "Gloss",
    )

    private val POS_JA = mapOf(
        "noun" to "名詞",
        "propn" to "固有名詞",
        "verb" to "動詞",
        "adj" to "形容詞",
        "adv" to "副詞",
        "num" to "数詞",
        "clf" to "助数詞",
        "pronoun" to "代名詞",
        "prep" to "前置詞",
        "postp" to "後置詞",
        "conj" to "接続詞",
        "particle" to "助詞",
        "interjection" to "間投詞",
        "onomatopoeia" to "擬音語",
        "affix" to "接辞",
        "idiom" to "成句",
        "proverb" to "ことわざ",
        "phrase" to "句",
        "gloss" to "注釈",
    )

    /**
     * Curated high-frequency offline Japanese glossary for instant 0ms breakdowns
     * of common idioms, proverbs, and compound phrases.
     * Note: "阿那礼" / "ئانار" in Japanese is strictly "アナール" (never "アナル").
     */
    val CORE_JA_GLOSSARY: Map<String, String> = mapOf(
        // Numbers
        "بىر" to "一・一つ",
        "بىرى" to "一つ・その一つ",
        "بىرىنچى" to "第一",
        "ئىككى" to "二",
        "ئۈچ" to "三",
        "تۆت" to "四",
        "بەش" to "五",
        "ئالتە" to "六",
        "يەتتە" to "七",
        "سەككىز" to "八",
        "توققۇز" to "九",
        "ئون" to "十",
        "يىگىرمە" to "二十",
        "ئوتتۇز" to "三十",
        "قىرىق" to "四十",
        "ئەللىك" to "五十",
        "يۈز" to "百・顔",
        "مىڭ" to "千",
        "تۈمەن" to "一万",
        "نۆل" to "ゼロ",
        "يېرىم" to "半分",
        // Classical elements & core idioms
        "ئاناسىر" to "要素・元素（五行）",
        "سۇ" to "水",
        "ئوت" to "火・草",
        "تۇپراق" to "土・大地",
        "ياغاچ" to "木・木材",
        "تۆمۈر" to "鉄",
        "ئالتۇن" to "金・黄金",
        "كۈمۈش" to "銀",
        "مىس" to "銅",
        "تاش" to "石",
        "قۇم" to "砂",
        "ھاۋا" to "空気・天気",
        "نۇر" to "光",
        "ئىسسىق" to "暑い・熱い",
        "سوغۇق" to "寒い・冷たい",
        "قۇرۇق" to "乾いた・空の",
        "ھۆل" to "湿った・濡れた",
        // Nature & cosmos
        "ئاسمان" to "空・天",
        "يەر" to "地面・土地・地球",
        "كۈن" to "日・太陽",
        "ئاي" to "月",
        "يۇلتۇز" to "星",
        "بۇلۇت" to "雲",
        "شامال" to "風",
        "يامغۇر" to "雨",
        "قار" to "雪",
        "مۇز" to "氷",
        "تاغ" to "山",
        "دەريا" to "川",
        "كۆل" to "湖",
        "دېڭىز" to "海",
        "دالا" to "平原・野",
        "ئورمان" to "森",
        "باغ" to "庭園・果樹園",
        "گۈل" to "花",
        "دەرەخ" to "木・樹木",
        "ئوتلاپ" to "草地",
        "ئۇرۇق" to "種・親族",
        "يوپۇرماق" to "葉",
        "يىلتىز" to "根",
        "مېۋە" to "果物",
        "ئانار" to "ザクロ（アナール）",
        "ئالما" to "リンゴ",
        "ئۈزۈم" to "ブドウ",
        "قوغۇن" to "メロン",
        "نان" to "ナン（パン）",
        "چاي" to "茶",
        "ئاش" to "食事・プロフ",
        "گۆش" to "肉",
        "تۇز" to "塩",
        "شېكەر" to "砂糖",
        "ماي" to "油・脂",
        "سۈت" to "牛乳",
        // Time
        "ۋاقىت" to "時間・時",
        "زامان" to "時代・時制",
        "يىل" to "年",
        "ھەپتە" to "週",
        "سائەت" to "時間・時計",
        "مىنۇت" to "分",
        "كېچە" to "夜",
        "كۈندۈز" to "昼",
        "ئەتىگەن" to "朝",
        "چۈش" to "正午・夢",
        "كەچ" to "夕方・遅い",
        "بۈگۈن" to "今日",
        "ئەتە" to "明日",
        "تۈنۈگۈن" to "昨日",
        "ھازىر" to "今・現在",
        "بۇرۇن" to "以前・鼻",
        "كېيىن" to "後で・後",
        "ئەتىياز" to "春",
        "ياز" to "夏",
        "كۈز" to "秋",
        "قىش" to "冬",
        // People, family & body
        "ئادەم" to "人・人間",
        "كىشى" to "人・人物",
        "خەلق" to "人々・民族",
        "ئەر" to "男・夫",
        "ئايال" to "女・妻",
        "بالا" to "子ども",
        "ئوغۇل" to "息子・男の子",
        "قىز" to "娘・女の子",
        "ئاتا" to "父",
        "ئانا" to "母",
        "ئاكا" to "兄",
        "ئىنى" to "弟",
        "ئاچا" to "姉",
        "سىڭىل" to "妹",
        "دوست" to "友達・友人",
        "دۈشمەن" to "敵",
        "مۇئەللىم" to "教師・先生",
        "ئوقۇغۇچى" to "学生",
        "باش" to "頭・始め",
        "كۆز" to "目",
        "قۇلاق" to "耳",
        "ئېغىز" to "口",
        "تىل" to "言語・舌",
        "قول" to "手・腕",
        "پۇت" to "足",
        "يۈرەك" to "心臓・心",
        "كۆڭۈل" to "心・気持ち",
        "ئىچ" to "中・内側",
        "قان" to "血",
        "جان" to "命・魂",
        "تەن" to "体・身体",
        "ئەقىل" to "知恵・理性",
        "ئىلىم" to "学問・知識",
        "بىلىم" to "知識",
        "ئىسىم" to "名前・名詞",
        "سۆز" to "言葉・単語",
        "ھەرىپ" to "文字",
        "ئەدەبىيات" to "文学",
        "تارىخ" to "歴史",
        // Daily life & objects
        "ئۆي" to "家・部屋",
        "ئىشىك" to "戸・ドア",
        "دېرىزە" to "窓",
        "يول" to "道・方法",
        "شەھەر" to "都市・街",
        "يېزا" to "村・農村",
        "ۋەتەن" to "祖国",
        "دۆلەت" to "国・国家",
        "مەكتەپ" to "学校",
        "كىتاب" to "本・書物",
        "قەلەم" to "ペン",
        "قەغەز" to "紙",
        "ئىش" to "仕事・事",
        "پۇل" to "お金",
        "باھا" to "価格・価値",
        "كىرىم" to "収入",
        "چىقىم" to "支出",
        "قوشۇمچە" to "追加・接尾辞",
        "تەركىب" to "成分・構成",
        "تۈر" to "種類・型",
        "خىل" to "種類",
        "نەرسە" to "もの・物事",
        "ماشىنا" to "車・機械",
        "تېلېفون" to "電話",
        "ھايات" to "人生・生命",
        "ئۆلۈم" to "死",
        "مۇھەببەت" to "愛",
        "خۇشاللىق" to "喜び",
        "قايغۇ" to "悲しみ",
        "تىنچلىق" to "平和",
        "ئەركىنلىك" to "自由",
        "ھەقىقەت" to "真実",
        "مەنا" to "意味",
        "سەۋەب" to "理由・原因",
        "نەتىجە" to "結果",
        "تەبىئەت" to "自然",
        "دۇنيا" to "世界",
        "ئالەم" to "宇宙",
        "مەدەنىيەت" to "文化",
        "سەنئەت" to "芸術",
        "قانۇن" to "法律・規則",
        "كۈچ" to "力",
        "ئىشەنچ" to "信頼・信念",
        "ئۈمىد" to "希望",
        // Colors
        "ئاق" to "白",
        "قارا" to "黒",
        "قىزىل" to "赤",
        "كۆك" to "青・空",
        "يېشىل" to "緑",
        "سېرىق" to "黄",
        // Common adjectives
        "ياخشى" to "良い",
        "يامان" to "悪い",
        "چوڭ" to "大きい",
        "كىچىك" to "小さい",
        "ئۇزۇن" to "長い",
        "قىسقا" to "短い",
        "ئېگىز" to "高い",
        "پەس" to "低い",
        "يېڭى" to "新しい",
        "كونا" to "古い",
        "ئاسان" to "簡単・易しい",
        "قىيىن" to "難しい",
        "تېز" to "速い",
        "ئاستا" to "遅い・ゆっくり",
        "كۆپ" to "多い",
        "ئاز" to "少ない",
        "پۈتۈن" to "全体の・全部",
        "ھەممە" to "すべて",
        "ھەر" to "各・毎",
        "باشقا" to "他の・別の",
        "ئوخشاش" to "同じ・似ている",
        "گۈزەل" to "美しい",
        "چىرايلىق" to "きれい・美しい",
        "ئەقىللىق" to "賢い",
        "كۈچلۈك" to "強い",
        "ئاجىز" to "弱い",
        "ساغلام" to "健康な",
        "پاكىز" to "清潔な",
        "توغرا" to "正しい",
        "خاتا" to "間違い",
        "ئېنىق" to "明確な",
        "مول" to "豊かな",
        "بوش" to "空の・緩い",
        "تولۇق" to "完全な・満ちた",
        "يىراق" to "遠い",
        "يېقىن" to "近い",
        "كەڭ" to "広い",
        "تار" to "狭い",
        "ئېغىر" to "重い",
        "يېنىك" to "軽い",
        "تاتلىق" to "甘い",
        "ئاچچىق" to "苦い・辛い",
        "چوڭقۇر" to "深い",
        // Pronouns, determiners, postpositions & particles
        "مەن" to "私",
        "سەن" to "君・あなた",
        "سىز" to "あなた（敬称）",
        "ئۇ" to "彼・彼女・あれ",
        "بىز" to "私たち",
        "سىلەر" to "あなたたち",
        "ئۇلار" to "彼ら",
        "بۇ" to "これ・この",
        "شۇ" to "それ・その",
        "كىم" to "誰",
        "نېمە" to "何",
        "قەيەر" to "どこ",
        "قاچان" to "いつ",
        "قانداق" to "どのように",
        "نېمىشقا" to "なぜ",
        "ئۆز" to "自分・自身",
        "ۋە" to "そして・と",
        "بىلەن" to "と・で（手段）",
        "ئۈچۈن" to "〜のために",
        "تەرەپ" to "側・方向",
        "ئۈستى" to "上",
        "ئاستى" to "下",
        "ئالدى" to "前",
        "ئارقا" to "後ろ",
        "ئارا" to "間",
        "يوق" to "ない・無い",
        "بار" to "ある・いる",
        "ئەمەس" to "〜ではない",
        "بەك" to "とても",
        "ئەڭ" to "最も",
        "تېخى" to "まだ・さらに",
        "يەنە" to "また・再び",
        "پەقەت" to "ただ・〜だけ",
        "ئەگەر" to "もし",
        "چۈنكى" to "なぜなら",
        "بىراق" to "しかし",
        "ئەمما" to "しかし",
        "ياكى" to "または",
        "ھەم" to "〜もまた",
        // Common verbs
        "قىلماق" to "する",
        "بولماق" to "なる・ある",
        "ئەتمەك" to "する・行う",
        "بەرمەك" to "与える・あげる",
        "ئالماق" to "取る・買う",
        "كەلمەك" to "来る",
        "بارماق" to "行く",
        "كەتمەك" to "去る・行く",
        "كىرمەك" to "入る",
        "چىقماق" to "出る",
        "ئۆتمەك" to "通る・過ぎる",
        "تۇرماق" to "立つ・住む",
        "ئولتۇرماق" to "座る",
        "ياتماق" to "横になる",
        "ئۇخلىماق" to "眠る",
        "كۆرمەك" to "見る",
        "ئاڭلىماق" to "聞く",
        "بىلمەك" to "知る",
        "چۈشەنمەك" to "理解する",
        "ئويلىماق" to "考える・思う",
        "دېمەك" to "言う",
        "سۆزلىمەك" to "話す",
        "ئېيتماق" to "言う・歌う",
        "سورىماق" to "尋ねる",
        "يېمەك" to "食べる",
        "ئىچمەك" to "飲む",
        "ئوقۇماق" to "読む・学ぶ",
        "يازماق" to "書く",
        "ئۆگەنمەك" to "学ぶ",
        "ئۆگەتمەك" to "教える",
        "ئىشلىمەك" to "働く・使う",
        "ياشىماق" to "生きる・暮らす",
        "تېپىلماق" to "見つかる",
        "تاپماق" to "見つける",
        "ئاچماق" to "開ける",
        "ياپماق" to "閉じる",
        "بۇزماق" to "壊す",
        "توزىماق" to "古びる",
        "كۈلمەك" to "笑う",
        "يىغلىماق" to "泣く",
        "سۆيمەك" to "愛する",
        "ئوينىماق" to "遊ぶ",
        "يۈگۈرمەك" to "走る",
        "ماڭماق" to "歩く",
        "ئۇچماق" to "飛ぶ",
        "قويماق" to "置く",
        "تۇتماق" to "持つ・捕まえる",
        "ئەۋەتمەك" to "送る",
        "ئۆسمەك" to "育つ・伸びる",
        "تۇغۇلماق" to "生まれる",
        "ئۆلمەك" to "死ぬ",
    )

    fun format(
        localeTag: String,
        tokenArabic: String,
        tokenLatin: String,
        lemmaArabic: String,
        zhSc: String,
        zhTc: String,
        en: String,
        pos: String,
        analysis: MorphAnalysis?,
        cachedJaGloss: String? = null,
    ): Result {
        val normLemma = lemmaArabic.ifBlank { tokenArabic }
        val lemmaLatin = UyghurScriptConverter.arabicToLatin(normLemma)
        val suffixes = analysis?.parts?.filter { it.role != MorphemeRole.STEM }.orEmpty()

        return when (localeTag) {
            "zh-Hant" -> {
                val base = trimClean(zhTc.ifBlank { zhSc }, 32)
                if (base.isNotEmpty()) {
                    Result(base)
                } else if (suffixes.isNotEmpty()) {
                    val sDesc = suffixes.joinToString(" + ") { shortAffixTitle(it.tagId, "zh-Hant") }
                    Result("詞幹: $normLemma + $sDesc")
                } else {
                    Result("")
                }
            }
            "en" -> {
                val cleanEn = trimClean(en, 48)
                if (cleanEn.isNotEmpty()) {
                    Result(cleanEn)
                } else if (suffixes.isNotEmpty()) {
                    val sDesc = suffixes.joinToString(" + ") { shortAffixTitle(it.tagId, "en") }
                    Result("$lemmaLatin ($sDesc)")
                } else {
                    Result(POS_EN[pos].orEmpty().ifBlank { trimClean(zhSc, 28) })
                }
            }
            "ja" -> {
                val core = CORE_JA_GLOSSARY[tokenArabic] ?: CORE_JA_GLOSSARY[normLemma]
                if (core != null) {
                    return Result(core, needsOnlineJa = false)
                }
                val cached = cachedJaGloss?.trim().orEmpty()
                if (cached.isNotEmpty()) {
                    return Result(cached, needsOnlineJa = false)
                }
                val hasTranslatableSource = zhSc.isNotBlank() || en.isNotBlank()
                val fallback = trimClean(en, 44).ifBlank { POS_JA[pos].orEmpty() }
                Result(fallback, needsOnlineJa = hasTranslatableSource)
            }
            "ug" -> {
                val posLabel = POS_UG[pos]
                if (suffixes.isNotEmpty()) {
                    val sDesc = suffixes.joinToString(" + ") { shortAffixTitle(it.tagId, "ug") }
                    val prefix = if (posLabel != null) "$posLabel · " else ""
                    Result("${prefix}تۈپ سۆز: $normLemma + $sDesc")
                } else if (posLabel != null) {
                    Result("$posLabel · تۈپ سۆز")
                } else {
                    Result("تۈپ سۆز")
                }
            }
            "ug-Latn" -> {
                val posLabel = POS_UG_LATN[pos]
                if (suffixes.isNotEmpty()) {
                    val sDesc = suffixes.joinToString(" + ") { shortAffixTitle(it.tagId, "ug-Latn") }
                    val prefix = if (posLabel != null) "$posLabel · " else ""
                    Result("${prefix}Tüp söz: $lemmaLatin + $sDesc")
                } else if (posLabel != null) {
                    Result("$posLabel · Tüp söz")
                } else {
                    Result("Tüp söz")
                }
            }
            else -> {
                // zh-Hans (default)
                val base = trimClean(zhSc, 32)
                if (base.isNotEmpty()) {
                    Result(base)
                } else if (suffixes.isNotEmpty()) {
                    val sDesc = suffixes.joinToString(" + ") { shortAffixTitle(it.tagId, "zh-Hans") }
                    Result("词干: $normLemma + $sDesc")
                } else {
                    Result("")
                }
            }
        }
    }

    private fun shortAffixTitle(tagId: String, localeTag: String): String {
        val raw = MorphemeGlossary.titleFor(tagId, localeTag)
        // Keep concise title without trailing parenthetical variant list when very long
        return raw.substringBefore(" (").substringBefore("（").trim().ifBlank { raw }
    }

    internal fun trimClean(text: String, maxChars: Int): String {
        val normalized = text.replace(Regex("\\s+"), " ").trim()
        if (normalized.isEmpty() || normalized.length <= maxChars) return normalized
        val slice = normalized.substring(0, maxChars)
        val sepIdx = maxOf(
            slice.lastIndexOf(';'),
            slice.lastIndexOf('；'),
            slice.lastIndexOf(','),
            slice.lastIndexOf('，'),
        )
        if (sepIdx >= maxChars / 2) {
            return slice.substring(0, sepIdx).trim()
        }
        val spaceIdx = slice.lastIndexOf(' ')
        if (spaceIdx >= maxChars / 2) {
            return slice.substring(0, spaceIdx).trim()
        }
        return slice.trimEnd('.', '、', '，', ',', '；', ';', ' ')
    }

    /**
     * Parses numbered-line batch translations returned by Index-Translate-2B
     * (e.g. `1. 水`, `2、要素`, `3: 一つ`) mapped back to `expectedKeys`.
     */
    fun parseNumberedBatchTranslations(
        rawOutput: String,
        expectedKeys: List<String>,
    ): Map<String, String> {
        if (expectedKeys.isEmpty() || rawOutput.isBlank()) return emptyMap()
        val linePattern = Regex("^\\s*(\\d{1,3})\\s*[.、:：\\-)\\]]\\s*(.+?)\\s*$")
        val out = LinkedHashMap<String, String>()
        val nonEmptyLines = rawOutput.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        for (line in nonEmptyLines) {
            val match = linePattern.matchEntire(line) ?: continue
            val idx = (match.groupValues[1].toIntOrNull() ?: continue) - 1
            val value = match.groupValues[2].trim()
                .trim('"', '\'', '「', '」', '“', '”')
                .replace("アナル", "アナール")
            if (idx in expectedKeys.indices && value.isNotEmpty()) {
                out[expectedKeys[idx]] = value
            }
        }

        // Fallback if model omitted numbers and returned the exact line count
        if (out.isEmpty() && nonEmptyLines.size == expectedKeys.size) {
            for (i in expectedKeys.indices) {
                val value = nonEmptyLines[i]
                    .trim('"', '\'', '「', '」', '“', '”')
                    .replace("アナル", "アナール")
                if (value.isNotEmpty()) {
                    out[expectedKeys[i]] = value
                }
            }
        }
        return out
    }
}
