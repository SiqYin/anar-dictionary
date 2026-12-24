package com.siqyin.anardictionary.core.uyghur

data class LocalizedBlock(
    val title: Map<String, String>,
    val body: Map<String, String>,
) {
    fun titleFor(localeTag: String): String = title[localeTag] ?: title["en"] ?: ""
    fun bodyFor(localeTag: String): String = body[localeTag] ?: body["en"] ?: ""
}

data class VowelIExample(
    val arabic: String,
    val latin: String,
    val realization: String,
    val gloss: Map<String, String>,
) {
    fun glossFor(localeTag: String): String = gloss[localeTag] ?: gloss["en"] ?: ""
}

data class VowelIRule(
    val id: String,
    val phoneticTag: String,
    val title: Map<String, String>,
    val explanation: Map<String, String>,
    val examples: List<VowelIExample>,
) {
    fun titleFor(localeTag: String): String = title[localeTag] ?: title["en"] ?: id
    fun explanationFor(localeTag: String): String = explanation[localeTag] ?: explanation["en"] ?: ""
}

data class VowelRowGroup(
    val id: String,
    val label: Map<String, String>,
    val detail: Map<String, String>,
    val vowels: List<Pair<String, String>>, // (Arabic, Latin/IPA)
) {
    fun labelFor(localeTag: String): String = label[localeTag] ?: label["en"] ?: id
    fun detailFor(localeTag: String): String = detail[localeTag] ?: detail["en"] ?: ""
}

data class HarmonyRuleCard(
    val id: String,
    val badge: String,
    val title: Map<String, String>,
    val explanation: Map<String, String>,
    val examples: List<Triple<String, String, Map<String, String>>>, // (ar, lat, gloss)
) {
    fun titleFor(localeTag: String): String = title[localeTag] ?: title["en"] ?: id
    fun explanationFor(localeTag: String): String = explanation[localeTag] ?: explanation["en"] ?: ""
}

data class SuffixOrderSlot(
    val order: Int,
    val role: MorphemeRole,
    val label: Map<String, String>,
    val examples: String,
) {
    fun labelFor(localeTag: String): String = label[localeTag] ?: label["en"] ?: ""
}

data class InteractiveOrderExample(
    val wordArabic: String,
    val wordLatin: String,
    val gloss: Map<String, String>,
    val parts: List<MorphemePart>,
) {
    fun glossFor(localeTag: String): String = gloss[localeTag] ?: gloss["en"] ?: ""
}

data class AffixCatalogGroup(
    val id: String,
    val title: Map<String, String>,
    val affixIds: List<String>,
) {
    fun titleFor(localeTag: String): String = title[localeTag] ?: title["en"] ?: id
}

/**
 * Rich 6-language reference content for the Uyghur Grammar & Phonology Guide screen.
 * Keys: `zh-Hans`, `zh-Hant`, `en`, `ja`, `ug`, `ug-Latn`.
 */
object UyghurGrammarGuideData {

    private fun m6(
        zhHans: String,
        zhHant: String,
        en: String,
        ja: String,
        ug: String,
        ugLatn: String,
    ): Map<String, String> = mapOf(
        "zh-Hans" to zhHans,
        "zh-Hant" to zhHant,
        "en" to en,
        "ja" to ja,
        "ug" to ug,
        "ug-Latn" to ugLatn,
    )

    // ───────────────────── TAB 1: VOWEL i (“先合并，再分化”) ─────────────────────

    val VOWEL_I_INTRO = LocalizedBlock(
        title = m6(
            "核心结论：先合并，再分化（不同于土耳其语 İ / I）",
            "核心結論：先合併，再分化（不同於土耳其語 İ / I）",
            "Core Fact: Merger First, Then Allophonic Split (Unlike Turkish İ / I)",
            "核心：先に合流し、後に異音分化（トルコ語の İ / I とは本質的に異なる）",
            "يادرولۇق پاكىت: ئالدى بىلەن قوشۇلۇپ، كېيىن شەرتلىك ئۆزگەرگەن",
            "Yadroluq pakit: aldi bilen qoshulup, kéyin shertlik özgergen",
        ),
        body = m6(
            "在土耳其语（İ /i/ 与 I /ɯ/）、哈萨克语（і /ɪ/ 与 ы /ə/）等多数突厥语中，前高不圆唇元音与后高不圆唇元音至今仍是两套独立音位，书写上也分为不同字母，不能混用。\n\n但现代标准维吾尔语的发展路径完全不同：它先经历了古突厥语 *i 与 *ï 的彻底合并，形成了单一中性高元音音位 /i/（传统维文统一写作 ى，拉丁维文统一写作 i）；随后在现代口语中，这个单一音位又在邻近辅音（尤其是小舌音 ق/غ/خ 与软腭/硬腭音 ك/گ/ي）、全词元音环境、重音与清化等条件下，重新分化出 [i]、[ɪ]、[ɨ]/[ɯ]、[i̥] 等不同的实际音值。\n\n因此，维吾尔语的 [i] 与 [ɨ]/[ɯ] 本质上是「先合并、再分化」的条件音位变体（受声学连续谱支配），绝不是土耳其语那种一一对应的独立字母/音位对立。实验声学研究（如 McCollum 2021、Mayer et al. 2022）也证实：即便在触发不同后/前舌后缀的纯 ى 词根（如 تىل / يىل / ئىش / بىر）中，词根元音本身并不存在稳定的隐性二元音位对立。因此本词典保持宽式音位 /i/，不强行模仿土耳其语做机械二分染色，而是通过以下 7 条实用规则帮助您判断实际口语发音。",
            "在土耳其語（İ /i/ 與 I /ɯ/）、哈薩克語（і /ɪ/ 與 ы /ə/）等多數突厥語中，前高不圓唇母音與後高不圓唇母音至今仍是兩套獨立音位，書寫上也分為不同字母，不能混用。\n\n但現代標準維吾爾語的發展路徑完全不同：它先經歷了古突厥語 *i 與 *ï 的徹底合併，形成了單一中性高母音音位 /i/（傳統維文統一寫作 ى，拉丁維文統一寫作 i）；隨後在現代口語中，這個單一音位又在鄰近子音（尤其是小舌音 ق/غ/خ 與軟顎/硬顎音 ك/گ/ي）、全詞母音環境、重音與清化等條件下，重新分化出 [i]、[ɪ]、[ɨ]/[ɯ]、[i̥] 等不同的實際音值。\n\n因此，維吾爾語的 [i] 與 [ɨ]/[ɯ] 本質上是「先合併、再分化」的條件音位變體（受聲學連續譜支配），絕不是土耳其語那種一一對應的獨立字母／音位對立。實驗聲學研究（如 McCollum 2021、Mayer et al. 2022）也證實：即便在觸發不同後／前舌後綴的純 ى 詞根中，詞根母音本身並不存在穩定的隱性二元音位對立。因此本詞典保持寬式音位 /i/，不強行模仿土耳其語做機械二分染色，而是透過以下 7 條實用規則協助您判斷實際口語發音。",
            "Unlike Turkish (which retains two distinct phonemes and letters, İ /i/ vs. I /ɯ/) or Kazakh (і vs. ы), Modern Standard Uyghur followed a fundamentally different historical path: it FIRST merged Proto-Turkic *i and *ï into a SINGLE neutral phoneme /i/ (always written ى in Arabic script and i in ULY), and THEN re-differentiated phonetic realizations ([i], [ɪ], [ɨ]/[ɯ], devoiced [i̥]) conditionally in modern speech depending on adjacent consonants (uvulars vs. velars/palatals), surrounding vowels, stress, and dialect.\n\nCrucially, acoustic experiments (McCollum 2021; Mayer et al. 2022) show NO covert binary contrast inside neutral-only /i/ stems such as til, yil, ish, or bir. That is why this dictionary keeps broad phonemic /i/ instead of forcing an inaccurate Turkish-style binary color split, and provides the 7 practical guidelines below to judge real spoken pronunciation.",
            "トルコ語（İ /i/ と I /ɯ/）やカザフ語（і と ы）など多くのテュルク諸語とは異なり、現代標準ウイグル語はまったく異なる歴史的変化をたどりました。まず古テュルク語の *i と *ï が単一の中性音素 /i/（伝統文字 ى、ラテン文字 i）へと完全に「合流」し、その後に現代の話し言葉で隣接子音（口蓋垂音 ق/غ/خ や軟口蓋・硬口蓋音 ك/گ/ي）、母音環境、強勢、無声化などの条件によって [i]・[ɪ]・[ɨ]/[ɯ]・[i̥] のような異音へと再び「分化」したのです。\n\n音響実験研究（McCollum 2021、Mayer et al. 2022）でも、تىل/يىل/ئىش/بىر のような中性 ى のみの語幹に隠れた二項音素対立はないことが示されています。したがって本辞典は誤った機械的二分ラベルを避けて広義の音素 /i/ を維持し、以下の7つの実践ルールで実際の発音判断を解説します。",
            "تۈركچە (İ / I) ياكى قازاقچە (і / ы) قاتارلىق كۆپىنچە تۈركىي تىللارغا ئوخشىمايدىغان ھالدا، ھازىرقى زامان ئۇيغۇر ئەدەبىي تىلىدا قەدىمكى تۈركىي تىلدىكى ئىككى «i» تاۋۇشى ئالدى بىلەن بىر پۈتۈن بىرلىك فونېما /i/ (ئەنئەنىۋى يېزىقتا «ى»، لاتىن يېزىقىدا «i») غا قوشۇلۇپ كەتكەن؛ ئاندىن كېيىن ئەتراپتىكى ئۈزۈك تاۋۇشلار، سوزۇق تاۋۇش مۇھىتى ۋە ئۇرغۇ تەسىرىدە قايتىدىن [i]، [ɪ]، [ɨ]/[ɯ]، [i̥] قاتارلىق شەرتلىك ئۆزگىرىش (فونېما ۋارىيانتلىرى) ھاسىل قىلغان.\n\nشۇڭا بۇ مۇستەقىل ئىككى فونېما ئەمەس، بەلكى «ئالدى بىلەن قوشۇلۇش، كېيىن شەرتلىك بۆلۈنۈش» ھادىسىسىدۇر.",
            "Türkche (İ / I) yaki Qazaqche (і / ы) qatarliq köpinche Türkiy tillargha oxshimaydighan halda, hazirqi zaman Uyghur edebiy tilida qedimki Türkiy tildiki ikki «i» tawushi aldi bilen bir pütün birlik fonéma /i/ (en’eniwi yéziqta «ى», Latin yéziqida «i») gha qoshulup ketken; andin kéyin etraptiki üzük tawushlar, sozuq tawush muhiti we urghu tesiride qaytidin [i], [ɪ], [ɨ]/[ɯ], [i̥] qatarliq shertlik özgirish (fonéma wariyantliri) hasil qilghan.\n\nShunga bu musteqil ikki fonéma emes, belki «aldi bilen qoshulush, kéyin shertlik bölünüsh» hadisisidur.",
        ),
    )

    val VOWEL_I_RULES: List<VowelIRule> = listOf(
        VowelIRule(
            id = "uvular_backing",
            phoneticTag = "[ɨ / ɯ]",
            title = m6(
                "规则 1：紧邻小舌音 ق / غ / خ → 明显后移（最可靠）",
                "規則 1：緊鄰小舌音 ق / غ / خ → 明顯後移（最可靠）",
                "Rule 1: Adjacent to Uvulars q / gh / x → Strongly Backed (Most Reliable)",
                "規則 1：口蓋垂音 ق / غ / خ に隣接 → 明確に後寄り（最も確実）",
                "1-قائىدە: «ق / غ / خ» تاۋۇشلىرى يېنىدا → ئارقىغا سۈرۈلىدۇ",
                "1-qa’ide: «q / gh / x» tawushliri yénida → arqigha sürülidu",
            ),
            explanation = m6(
                "这是判断维吾尔语 ى 实际音值最可靠的物理规则。小舌清塞音 ق (q)、小舌浊擦音 غ (gh) 与小舌清擦音 خ (x) 要求舌根强烈后缩，会显著拉低紧邻元音的第二共振峰（F2），使 ى 听起来明显接近后/央闭不圆唇元音 [ɨ] 或 [ɯ]（近似土耳其语不加点的 ı）。无论是紧跟在这些辅音之后，还是位于其之前，都会受到后移同化。",
                "這是判斷維吾爾語 ى 實際音值最可靠的物理規則。小舌清塞音 ق (q)、小舌濁擦音 غ (gh) 與小舌清擦音 خ (x) 要求舌根強烈後縮，會顯著拉低緊鄰母音的第二共振峰（F2），使 ى 聽起來明顯接近後／央閉不圓唇母音 [ɨ] 或 [ɯ]（近似土耳其語不加點的 ı）。",
                "The single most reliable physical cue. Uvular consonants q (ق), gh (غ), and x (خ) pull the tongue body strongly backward, lowering F2 of adjacent /i/ toward [ɨ] or [ɯ] (sounding close to Turkish dotless ı), both before and after the uvular.",
                "最も確実な物理的規則です。口蓋垂音 ق (q)・غ (gh)・خ (x) は舌根を強く後ろへ引くため、前後に隣接する ى の第2フォルマント(F2)を下げ、[ɨ] や [ɯ]（トルコ語の点なし ı に近い音）に聞こえます。",
                "چوڭقۇر تىل تۈۋى تاۋۇشلىرى (ق، غ، خ) تىلنى ئارقىغا تارتىدىغان بولغاچقا، يېنىدىكى «ى» تاۋۇشى ئېنىقلا [ɨ] ياكى [ɯ] غا مايىل تەلەپپۇز قىلىنىدۇ.",
                "Chongqur til tüwi tawushliri (q, gh, x) tilni arqigha tartidighan bolghachqa, yénidiki «i» tawushi éniqla [ɨ] yaki [ɯ] gha mayil teleppuz qilinidu.",
            ),
            examples = listOf(
                VowelIExample("قىز", "qiz", "[qɨz / qɯz]", m6("女孩", "女孩", "girl", "少女", "قىز", "qiz")),
                VowelIExample("قىش", "qish", "[qɨʃ / qɯʃ]", m6("冬天", "冬天", "winter", "冬", "قىش", "qish")),
                VowelIExample("خىزمەت", "xizmet", "[χɨzmɛt]", m6("工作", "工作", "work / service", "仕事", "خىزمەت", "xizmet")),
                VowelIExample("ئاقىل", "aqil", "[ɑqɨl / ɑqɯl]", m6("聪明/智慧", "聰明／智慧", "wise", "賢い", "ئاقىل", "aqil")),
            ),
        ),
        VowelIRule(
            id = "velar_palatal_front",
            phoneticTag = "[i / ɪ]",
            title = m6(
                "规则 2：紧邻软腭/硬腭音 ك / گ / ي → 靠前清亮",
                "規則 2：緊鄰軟顎／硬顎音 ك / گ / ي → 靠前清亮",
                "Rule 2: Adjacent to Velars / Palatals k / g / y → Fronted",
                "規則 2：軟口蓋・硬口蓋音 ك / گ / ي に隣接 → 前寄りで明るい音",
                "2-قائىدە: «ك / گ / ي» تاۋۇشلىرى يېنىدا → ئالدىغا مايىل",
                "2-qa’ide: «k / g / y» tawushliri yénida → aldigha mayil",
            ),
            explanation = m6(
                "软腭音 ك (k)、گ (g) 与硬腭近音 ي (y) 的发音部位靠前，会抬高 ى 的 F2 共振峰，使其呈现典型的前高/次高音值 [i] 或 [ɪ]（接近土耳其语加点的 İ）。注意少数借词（如 كىنو、ياكى）及中性词根 يىل 因多音节或外来语来源，实际口音可能略有摇摆。",
                "軟顎音 ك (k)、گ (g) 與硬顎近音 ي (y) 的發音部位靠前，會抬高 ى 的 F2 共振峰，使其呈現典型的前高／次高音值 [i] 或 [ɪ]（接近土耳其語加點的 İ）。",
                "Front velars k (ك), g (گ), and the palatal glide y (ي) raise F2, keeping adjacent /i/ fronted as [i] or [ɪ] (close to Turkish dotted İ). Note that some loanwords (kino) or neutral stems (yil) may vary across speakers.",
                "軟口蓋音 ك (k)・گ (g) と硬口蓋接近音 ي (y) は前寄りの調音のため、隣接する ى は明るい前寄りの [i]・[ɪ] になりやすくなります。",
                "«ك، گ، ي» تاۋۇشلىرى ئالدى تىلدا تەلەپپۇز قىلىنغانلىقتىن، يېنىدىكى «ى» تاۋۇشى ئىنچىكە [i] ياكى [ɪ] غا مايىل بولىدۇ.",
                "«k, g, y» tawushliri aldi tilda teleppuz qilin’ghanliqtin, yénidiki «i» tawushi inchike [i] yaki [ɪ] gha mayil bolidu.",
            ),
            examples = listOf(
                VowelIExample("كىم", "kim", "[kʰim / kʰɪm]", m6("谁", "誰", "who", "誰", "كىم", "kim")),
                VowelIExample("كىرمەك", "kirmek", "[kʰɪrmɛk]", m6("进入", "進入", "to enter", "入る", "كىرمەك", "kirmek")),
                VowelIExample("بىلىم", "bilim", "[bɪlɪm]", m6("知识", "知識", "knowledge", "知識", "بىلىم", "bilim")),
                VowelIExample("يېڭى", "yéngi", "[jeŋi]", m6("新的", "新的", "new", "新しい", "يېڭى", "yéngi")),
            ),
        ),
        VowelIRule(
            id = "vowel_harmony_context",
            phoneticTag = "[ɨ] vs [i]",
            title = m6(
                "规则 3：受词内其他元音（前后和谐环境）牵引",
                "規則 3：受詞內其他母音（前後和諧環境）牽引",
                "Rule 3: Pulled by Surrounding Back vs. Front Vowels",
                "規則 3：語内の他の母音（前後調和環境）に引き寄せられる",
                "3-قائىدە: سۆزدىكى باشقا سوزۇق تاۋۇشلارنىڭ تەسىرى",
                "3-qa’ide: sözdiki bashqa sozuq tawushlarning tesiri",
            ),
            explanation = m6(
                "当 ى 不紧挨小舌音或软腭音时，要观察整个词的主元音属于后舌还是前舌：\n• 若词干含后舌元音 ا (a)、و (o)、ۇ (u)，词内及后缀中的 ى 往往被拉向央后音 [ɨ] / [ɯ]（如 بالىلار、تاشلىق、دوستىم）。\n• 若词干含前舌元音 ە (e)、ۆ (ö)、ۈ (ü)、ې (é)，词内及后缀中的 ى 往往保持偏前音 [i] / [ɪ]（如 ئۆيى、كۈنى、گۈزەللىك）。",
                "當 ى 不緊挨小舌音或軟顎音時，要觀察整個詞的主母音屬於後舌還是前舌：\n• 若詞幹含後舌母音 ا/و/ۇ，ى 往往偏央後 [ɨ]/[ɯ]。\n• 若詞幹含前舌母音 ە/ۆ/ۈ/ې，ى 往往偏前 [i]/[ɪ]。",
                "When not directly beside a uvular or velar, look at the word's dominant vowels:\n• Back-vowel stems (a, o, u) pull /i/ toward central-back [ɨ] / [ɯ] (balilar, tashliq, dostim).\n• Front-vowel stems (e, ö, ü, é) keep /i/ fronted as [i] / [ɪ] (öyi, küni, güzellik).",
                "口蓋垂音・軟口蓋音が隣にない場合は、語幹全体の母音を見ます。\n• 後舌母音語幹 (a / o / u) の中では中央〜後寄り [ɨ]/[ɯ] になりやすい（例：بالىلار、تاشلىق）。\n• 前舌母音語幹 (e / ö / ü / é) の中では前寄り [i]/[ɪ] を保ちやすい（例：ئۆيى、كۈنى）。",
                "قېلىن سوزۇق تاۋۇشلۇق (ا، و، ۇ) سۆزلەردە «ى» ئارقىغا مايىل [ɨ]/[ɯ]؛ ئىنچىكە سوزۇق تاۋۇشلۇق (ە، ۆ، ۈ، ې) سۆزلەردە ئالدىغا مايىل [i]/[ɪ] بولىدۇ.",
                "Qélin sozuq tawushluq (a, o, u) sözlerde «i» arqigha mayil [ɨ]/[ɯ]; inchike sozuq tawushluq (e, ö, ü, é) sözlerde aldigha mayil [i]/[ɪ] bolidu.",
            ),
            examples = listOf(
                VowelIExample("بالىلار", "balilar", "[bɑlɨlɑr]", m6("孩子们（后舌环境）", "孩子們（後舌環境）", "children (back context)", "子どもたち（後舌）", "بالىلار", "balilar")),
                VowelIExample("دوستىم", "dostim", "[dostɨm]", m6("我的朋友（后舌环境）", "我的朋友（後舌環境）", "my friend (back context)", "私の友（後舌）", "دوستىم", "dostim")),
                VowelIExample("ئۆيى", "öyi", "[øji]", m6("他的家（前舌环境）", "他的家（前舌環境）", "his/her home (front context)", "彼の家（前舌）", "ئۆيى", "öyi")),
                VowelIExample("كۈنى", "küni", "[kʰyni]", m6("那一天（前舌环境）", "那一天（前舌環境）", "its day (front context)", "その日（前舌）", "كۈنى", "küni")),
            ),
        ),
        VowelIRule(
            id = "syllable_lateral",
            phoneticTag = "[ɪ / ɨ]",
            title = m6(
                "规则 4：闭音节与边音 ل / 颤音 ر 带来的央化微调",
                "規則 4：閉音節與邊音 ل / 顫音 ر 帶來的央化微調",
                "Rule 4: Closed Syllables, Lateral l, and Rhotic r Centralization",
                "規則 4：閉音節や側面音 ل・ふるえ音 ر による中舌化",
                "4-قائىدە: يېپىق بوغۇم ۋە «ل / ر» تاۋۇشلىرىنىڭ تەسىرى",
                "4-qa’ide: yépiq boghum we «l / r» tawushlirining tesiri",
            ),
            explanation = m6(
                "在闭音节中，尤其是后面紧跟软腭化边音 ل (l) 或颤音 ر (r) 时，ى 会自然变得略松弛、略央化（常落入 [ɪ] 与 [ɨ] 之间的连续区域）。这正是同一个词（如 تىل、بىر）在不同学者的窄式标音中既可能被记成 [tɪl]/[tɨl]，也可能被记成 [tɯl]（WikiPron 就是一例）的声学原因。",
                "在閉音節中，尤其是後面緊跟邊音 ل (l) 或顫音 ر (r) 時，ى 會自然變得略鬆弛、略央化（常落入 [ɪ] 與 [ɨ] 之間的連續區域）。",
                "In closed syllables—especially before dark/velarized lateral l (ل) or rhotic r (ر)—/i/ relaxes and centralizes along the [ɪ]–[ɨ]–[ɯ] continuum. That explains why narrow transcriptions of words like til or bir differ across linguists and dialects.",
                "閉音節、特に側面音 ل やふるえ音 ر の前では、母音がやや弛緩・中舌化します。تىل や بىر の狭義表記が研究者や方言によって [ɪ] / [ɨ] / [ɯ] と揺れる理由はここにあります。",
                "يېپىق بوغۇمدا، بولۇپمۇ «ل، ر» تاۋۇشلىرى ئالدىدا «ى» سەل بوشاپ ئوتتۇرىغا (مەركىزىيلەشكەن [ɪ]/[ɨ]) سۈرۈلىدۇ.",
                "Yépiq boghumda, bolupmu «l, r» tawushliri aldida «i» sel boshap otturigha (merkiziyleshken [ɪ]/[ɨ]) sürülidu.",
            ),
            examples = listOf(
                VowelIExample("تىل", "til", "[tʰɪl ~ tʰɨl ~ tʰɯl]", m6("语言/舌头", "語言／舌頭", "language / tongue", "言語・舌", "تىل", "til")),
                VowelIExample("بىر", "bir", "[bɪr ~ bɨr]", m6("一", "一", "one", "一", "بىر", "bir")),
                VowelIExample("يىل", "yil", "[jɪl ~ jɨl ~ jɯl]", m6("年", "年", "year", "年", "يىل", "yil")),
            ),
        ),
        VowelIRule(
            id = "voiceless_devoicing",
            phoneticTag = "[i̥ / ∅]",
            title = m6(
                "规则 5：非重读且夹在两个清辅音之间 → 清化或弱化",
                "規則 5：非重讀且夾在兩個清子音之間 → 清化或弱化",
                "Rule 5: Unstressed Between Two Voiceless Consonants → Devoicing",
                "規則 5：無声子音に挟まれた非強勢音節 → 無声化・弱化",
                "5-قائىدە: ئىككى جاراڭسىز تاۋۇش ئارىسىدىكى ئاجىزلىشىش",
                "5-qa’ide: ikki jarangsiz tawush arisidiki ajizlishish",
            ),
            explanation = m6(
                "现代维吾尔语重音大多落在词尾，词首或词中非重读的 ى 如果两侧都是清辅音（如 پ ت چ ك ق س ش خ ف），在自然快读口语里极易发生清化 [i̥]（甚至听起来像极短的轻气音，类似日语中「す/し」的元音无声化），而不是饱满地读出 [i] 或 [ɨ]。",
                "現代維吾爾語重音大多落在詞尾，非重讀的 ى 如果兩側都是清子音（پ ت چ ك ق س ش خ ف），在自然口語中極易清化 [i̥]（類似日語「し/す」的母音無聲化）。",
                "Because Uyghur stress usually falls on the final syllable, an unstressed /i/ flanked by two voiceless consonants (p, t, ch, k, q, s, sh, x, f) frequently devoices to [i̥] or weakens heavily in natural speech—very similar to vowel devoicing in Japanese (shi/su).",
                "ウイグル語は通常語末に強勢があるため、無声子音（پ ت چ ك ق س ش خ ف）に挟まれた非強勢の ى は、日本語の「し・す」のように無声化 [i̥] または強く弱化します。",
                "ئۇيغۇر تىلىدا ئۇرغۇ كۆپىنچە ئاخىرقى بوغۇمغا چۈشىدۇ؛ شۇڭا ئىككى جاراڭسىز ئۈزۈك تاۋۇش ئارىسىدىكى ئۇرغۇسىز «ى» ئاسانلا جاراڭسىزلىشىدۇ [i̥].",
                "Uyghur tilida urghu köpinche axirqi boghumgha chüshidu; shunga ikki jarangsiz üzük tawush arisidiki urghusiz «i» asanla jarangsizlishidu [i̥].",
            ),
            examples = listOf(
                VowelIExample("پىچاق", "pichaq", "[pʰi̥tʃɑq]", m6("刀", "刀", "knife", "ナイフ", "پىچاق", "pichaq")),
                VowelIExample("قىسقا", "qisqa", "[qɨ̥sqɑ]", m6("短的", "短的", "short", "短い", "قىسقا", "qisqa")),
                VowelIExample("تىكىش", "tikish", "[tʰi̥kɪʃ]", m6("缝纫", "縫紉", "sewing", "縫製", "تىكىش", "tikish")),
            ),
        ),
        VowelIRule(
            id = "neutral_roots_suffix",
            phoneticTag = "词典记忆",
            title = m6(
                "规则 6：纯 ى 中性词根的后缀归属须逐词记忆",
                "規則 6：純 ى 中性詞根的後綴歸屬須逐詞記憶",
                "Rule 6: Neutral-Only /i/ Roots & Suffix Harmony Must Be Learned Lexically",
                "規則 6：中性 ى のみの語幹が取る接尾辞は語ごとに覚える",
                "6-قائىدە: پەقەت «ى» بولغان سۆزلەرنىڭ قوشۇمچە تاللىشى",
                "6-qa’ide: peqet «i» bolghan sözlerning qoshumche tallishi",
            ),
            explanation = m6(
                "本词典数据库实测包含 408 个不含任何前后舌提示字母的纯 ى 单词（如 تىل、يىل、ئىش、بىر、بىز、تىز、جىم、دىل）。它们在触发与格/复数后缀时分化为两派：\n• 习惯接后舌后缀：يىل → يىلغا（年份）、ئىش → ئىشقا（工作）、تىل → تىلغا。\n• 习惯接前舌后缀：بىر → بىرگە（一起）、بىز → بىزگە（给我们）。\n注意：这反映的是历史遗留与词汇惯用，不能简单反推“词根里的 ى 一定读 [ɨ] 或一定读 [i]”，实际口语中依然主要看邻近辅音与地区口音。",
                "本詞典資料庫實測包含 408 個不含任何前後舌提示字母的純 ى 單詞。它們在觸發與格／複數後綴時分為兩派，反映的是歷史遺留與詞彙慣用，不能簡單反推詞根元音的絕對音值。",
                "Our dictionary audit found 408 single words with ONLY /i/ and no back/front cue letters (til, yil, ish, bir, biz, jim, dil, etc.). Some lexically select back suffixes (yil → yilgha, ish → ishqa), while others select front suffixes (bir → birge, biz → bizge). This suffix choice is a lexical property—not reliable proof of a Turkish-style [ɨ] vs [i] phoneme in the root.",
                "本辞典には前後手がかり文字を含まない純粋な ى のみの単語が 408 語あります。接尾辞の選択（後舌：ئىشقا / يىلغا、前舌：بىرگە / بىزگە）は歴史的・語彙的習慣であり、トルコ語の綴りから単純に音価を逆算することはできません。",
                "لۇغەتتە باشقا قېلىن/ئىنچىكە بەلگىسى بولمىغان 408 سۆز بار؛ ئۇلارنىڭ -غا/-قا ياكى -گە/-كە ئېلىشى ئادەت-ئەنئەنە بويىچە بولىدۇ.",
                "Lughette bashqa qélin/inchike belgisi bolmighan 408 söz bar; ularning -gha/-qa yaki -ge/-ke élishi adet-en’ene boyiche bolidu.",
            ),
            examples = listOf(
                VowelIExample("ئىشقا", "ishqa", "[ɪʃqɑ ~ ɨʃqɑ]", m6("去工作（惯用后舌 -قا）", "去工作（慣用後舌 -قا）", "to work (lexical back -qa)", "仕事へ（慣用の後舌 -قا）", "ئىشقا", "ishqa")),
                VowelIExample("يىلغا", "yilgha", "[jɪlʁɑ ~ jɯlʁɑ]", m6("到……年（惯用后舌 -غا）", "到……年（慣用後舌 -غا）", "for/to the year (back -gha)", "年へ（後舌 -غا）", "يىلغا", "yilgha")),
                VowelIExample("بىزگە", "bizge", "[bɪzgɛ]", m6("给我们（惯用前舌 -گە）", "給我們（慣用前舌 -گە）", "to us (front -ge)", "私たちに（前舌 -گە）", "بىزگە", "bizge")),
            ),
        ),
        VowelIRule(
            id = "loanwords",
            phoneticTag = "借词例外",
            title = m6(
                "规则 7：外来借词与混合词不完全遵守固有和谐",
                "規則 7：外來借詞與混合詞不完全遵守固有和諧",
                "Rule 7: Loanwords & Mixed Stems Do Not Follow Strict Native Harmony",
                "規則 7：借用語や混種語は固有の母音調和に従わない場合がある",
                "7-قائىدە: كىرمە سۆزلەر ۋە بىرىكمە سۆزلەر",
                "7-qa’ide: kirme sözler we birikme sözler",
            ),
            explanation = m6(
                "本词典数据库共检测到 9,861 个同时混有前舌与后舌线索字母的单词（多为俄语、汉语、阿拉伯语、波斯语借词或复合词，如 كىنو、كىلو、رىگا、ياكى、گوبى）。在这些词中，ى 的实际发音通常保持源语言的近似音值并受紧邻辅音局部影响，不会像固有突厥语单词那样整词同步和谐。",
                "本詞典資料庫共檢測到 9,861 個同時混有前舌與後舌線索字母的單詞（多為借詞或複合詞）。在這些詞中，ى 通常保留源語言近似音值並受緊鄰子音局部影響。",
                "Our audit found 9,861 single words combining both front and back cues (mostly Russian, Chinese, Arabic, or Persian loanwords and compounds such as kino, kilo, yaki, gobi). In these words, /i/ approximates the source pronunciation and local consonant context rather than harmonizing across the whole word.",
                "本辞典には前舌・後舌の手がかりが混在する単語が 9,861 語あります（多くはロシア語・中国語・アラビア語・ペルシア語などの借用語や複合語）。これらでは語全体の調和より原語の音や直近の子音が優先されます。",
                "لۇغەتتە قېلىن ۋە ئىنچىكە بەلگىلەر ئارىلاش كەلگەن 9,861 سۆز بار (كۆپىنچە كىرمە سۆزلەر). بۇلاردا «ى» كۆپىنچە ئەسلى مەنبە تىلدىكى تەلەپپۇزغا يېقىن بولىدۇ.",
                "Lughette qélin we inchike belgiler arilash kelgen 9,861 söz bar (köpinche kirme sözler). Bularda «i» köpinche esli menbe tildiki teleppuzgha yéqin bolidu.",
            ),
            examples = listOf(
                VowelIExample("كىنو", "kino", "[kʰino]", m6("电影（俄语借词）", "電影（俄語借詞）", "movie (Russian loanword)", "映画（ロシア語借用語）", "كىنو", "kino")),
                VowelIExample("كىلو", "kilo", "[kʰilo]", m6("公斤", "公斤", "kilogram", "キログラム", "كىلو", "kilo")),
                VowelIExample("ياكى", "yaki", "[jɑkʰi]", m6("或者（波斯语来源）", "或者（波斯語來源）", "or (Persian origin)", "または（ペルシア語由来）", "ياكى", "yaki")),
            ),
        ),
    )

    // ───────────────────── TAB 2: VOWEL HARMONY & PHONOLOGY ─────────────────────

    val VOWEL_MATRIX: List<VowelRowGroup> = listOf(
        VowelRowGroup(
            id = "back",
            label = m6("后舌元音（阴性 / قېلىن）", "後舌母音（قېلىن）", "Back Vowels (qélin)", "後舌母音（قېلىن）", "قېلىن سوزۇق تاۋۇشلار", "Qélin sozuq tawushlar"),
            detail = m6("触发 -لار / -غا / -قا / -دا / -تا / -ماق / -غان / -لىق 等后舌变体；و / ۇ 为圆唇，触发 -ۇم / -ۇش / -ۇپ。", "觸發 -لار / -غا / -قا / -دا / -تا / -ماق 等後舌變體；و / ۇ 為圓唇。", "Trigger back suffixes (-lar/-gha/-qa/-da/-maq); o & u are rounded (-um/-ush/-up).", "-لار / -غا / -قا / -ماق などを選択。و / ۇ は円唇 (-ۇم/-ۇش)。", "«-لار/-غا/-قا/-ماق» قاتارلىق قېلىن قوشۇمچىلارنى تاللايدۇ.", "«-lar/-gha/-qa/-maq» qatarliq qélin qoshumchilarni tallaydu."),
            vowels = listOf("ا" to "a [ɑ]", "و" to "o [o] (●)", "ۇ" to "u [u] (●)"),
        ),
        VowelRowGroup(
            id = "front",
            label = m6("前舌元音（阳性 / ئىنچىكە）", "前舌母音（ئىنچىكە）", "Front Vowels (inchike)", "前舌母音（ئىنچىكە）", "ئىنچىكە سوزۇق تاۋۇشلار", "Inchike sozuq tawushlar"),
            detail = m6("触发 -لەر / -گە / -كە / -دە / -تە / -مەك / -گەن / -لىك 等前舌变体；ۆ / ۈ 为圆唇，触发 -ۈم / -ۈش / -ۈپ。", "觸發 -لەر / -گە / -كە / -دە / -تە / -مەك 等前舌變體；ۆ / ۈ 為圓唇。", "Trigger front suffixes (-ler/-ge/-ke/-de/-mek); ö & ü are rounded (-üm/-üsh/-üp).", "-لەر / -گە / -كە / -مەك などを選択。ۆ / ۈ は円唇 (-ۈم/-ۈش)。", "«-لەر/-گە/-كە/-مەك» قاتارلىق ئىنچىكە قوشۇمچىلارنى تاللايدۇ.", "«-ler/-ge/-ke/-mek» qatarliq inchike qoshumchilarni tallaydu."),
            vowels = listOf("ە" to "e [ɛ]", "ۆ" to "ö [ø] (●)", "ۈ" to "ü [y] (●)"),
        ),
        VowelRowGroup(
            id = "neutral",
            label = m6("中性元音（بىتەرەپ）", "中性母音（بىتەرەپ）", "Neutral Vowels (biterep)", "中性母音（بىتەرەپ）", "بىتەرەپ سوزۇق تاۋۇشلار", "Biterep sozuq tawushlar"),
            detail = m6("可与前舌或后舌元音共存；若词干仅含中性元音，则多依词源习惯与小舌/软腭辅音（ق/غ/خ vs ك/گ）决定后缀。", "可與前舌或後舌母音共存；若詞幹僅含中性母音，則多依詞源習慣與小舌／軟顎子音決定後綴。", "Can co-occur with either back or front stems; neutral-only stems rely on uvular/velar cues and lexical convention.", "前後どちらの母音とも共存可能。中性母音のみの語幹は子音や語彙慣習で決まります。", "قېلىن ۋە ئىنچىكە سۆزلەر بىلەن بىللە كېلەلەيدۇ.", "Qélin we inchike sözler bilen bille kéleleydu."),
            vowels = listOf("ې" to "é [e]", "ى" to "i [i ~ ɨ]"),
        ),
    )

    val HARMONY_RULES: List<HarmonyRuleCard> = listOf(
        HarmonyRuleCard(
            id = "back_front",
            badge = "2 型",
            title = m6("前后元音和谐（两变体尾缀）", "前後母音和諧（兩變體尾綴）", "Front / Back Harmony (2-Way Suffixes)", "前後母音調和（2形態接尾辞）", "قېلىن-ئىنچىكە ئاھاڭداشلىق (2 شەكىل)", "Qélin-inchike ahangdashliq (2 shekil)"),
            explanation = m6(
                "复数 (-لار/-لەر)、不定式 (-ماق/-مەك)、条件式 (-سا/-سە)、动词否定 (-ما/-مە)、动词化 (-لا/-لە) 等只看词干最后一个非中性元音是后舌 (ا و ۇ) 还是前舌 (ە ۆ ۈ)。",
                "複數 (-لار/-لەر)、不定式 (-ماق/-مەك)、條件式 (-سا/-سە) 等只看詞幹最後一個非中性母音是後舌還是前舌。",
                "Plural (-lar/-ler), infinitive (-maq/-mek), conditional (-sa/-se), negation (-ma/-me), and verbalizer (-la/-le) alternate strictly between back and front forms.",
                "複数 (-لار/-لەر)・不定詞 (-ماق/-مەك)・条件 (-سا/-سە) などは語幹の前舌・後舌のみで2通りに分かれます。",
                "كۆپلۈك، ھەرىكەت نامى، شەرت مەيلى قاتارلىقلار قېلىن/ئىنچىكە سوزۇق تاۋۇشقا قاراپ 2 شەكىلدە كېلىدۇ.",
                "Köplük, hereket nami, shert meyli qatarliqlar qélin/inchike sozuq tawushqa qarap 2 shekilde kélidu.",
            ),
            examples = listOf(
                Triple("ئانار + لار → ئانارلار", "anar + lar → anarlar", m6("后舌：石榴们", "後舌：石榴們", "back: pomegranates", "後舌：ザクロ（複数）", "ئانارلار", "anarlar")),
                Triple("ئۆي + لەر → ئۆيلەر", "öy + ler → öyler", m6("前舌：房屋们", "前舌：房屋們", "front: houses", "前舌：家々", "ئۆيلەر", "öyler")),
            ),
        ),
        HarmonyRuleCard(
            id = "rounding",
            badge = "3 型",
            title = m6("圆唇元音和谐（连接元音 ى / ۇ / ۈ）", "圓唇母音和諧（連接母音 ى / ۇ / ۈ）", "Rounding Harmony (Linking Vowel i / u / ü)", "円唇母音調和（連結母音 ى / ۇ / ۈ）", "لەۋلىشىش ئاھاڭداشلىقى (ى / ۇ / ۈ)", "Lewlishish ahangdashliqi (i / u / ü)"),
            explanation = m6(
                "领属 (-ىم/-ۇم/-ۈم、-ىڭ/-ۇڭ/-ۈڭ、-ىمىز/-ۇمىز/-ۈمىز)、动名词 (-ىش/-ۇش/-ۈش)、副动词 (-ىپ/-ۇپ/-ۈپ)、被动 (-ىل/-ۇل/-ۈل) 等以高元音开头的尾缀，在辅音结尾词干后受圆唇性影响：展唇用 ى，后圆唇 (و/ۇ) 用 ۇ，前圆唇 (ۆ/ۈ) 用 ۈ。",
                "領屬、動名詞 (-ىش/-ۇش/-ۈش)、副動詞 (-ىپ/-ۇپ/-ۈپ) 等尾綴在子音結尾詞幹後受圓唇性影響：展唇用 ى，後圓唇用 ۇ，前圓唇用 ۈ。",
                "High-vowel suffixes (possessive, verbal noun -ish/-ush/-üsh, converb -ip/-up/-üp, passive -il/-ul/-ül) show 3-way rounding harmony after consonant-final stems.",
                "所有・動名詞・副動詞などの高母音接尾辞は、子音末語幹の後で非円唇 ى・後舌円唇 ۇ・前舌円唇 ۈ の3通りになります。",
                "لەۋلەشمىگەندە ى، قېلىن لەۋلەشكەندە ۇ، ئىنچىكە لەۋلەشكەندە ۈ ئىشلىتىلىدۇ.",
                "Lewleshmigende i, qélin lewleshkende u, inchike lewleshkende ü ishlitilidu.",
            ),
            examples = listOf(
                Triple("دوست + ۇم → دوستۇم", "dost + um → dostum", m6("后圆唇：我的朋友", "後圓唇：我的朋友", "back rounded: my friend", "後舌円唇：私の友", "دوستۇم", "dostum")),
                Triple("ئۆي + ۈم → ئۆيۈم", "öy + üm → öyüm", m6("前圆唇：我的家", "前圓唇：我的家", "front rounded: my home", "前舌円唇：私の家", "ئۆيۈم", "öyüm")),
                Triple("ئىسم + ىم → ئىسمىم", "ism + im → ismim", m6("展唇：我的名字", "展唇：我的名字", "unrounded: my name", "非円唇：私の名", "ئىسمىم", "ismim")),
            ),
        ),
        HarmonyRuleCard(
            id = "voicing_4way",
            badge = "4 型",
            title = m6("辅音清浊同化与四变体矩阵", "子音清濁同化與四變體矩陣", "Voicing Assimilation & 4-Way Suffixes", "無声化同化と4形態マトリクス", "جاراڭلىق/جاراڭسىز ماسلىشىش (4 شەكىل)", "Jarangliq/jarangsiz maslishish (4 shekil)"),
            explanation = m6(
                "维吾尔语的 10 个清辅音为：پ (p)、ت (t)、چ (ch)、خ (x)、س (s)、ش (sh)、ف (f)、ق (q)、ك (k)、ھ (h)。词尾是这 10 个清辅音之一时，后续尾缀首辅音发生清化：غ→ق、گ→ك、د→ت。\n因此与格 (-غا/-گە/-قا/-كە)、限格 (-غىچە/-گىچە/-قىچە/-كىچە)、过去分词 (-غان/-گەن/-قان/-كەن)、属性 (-لىق/-لىك/-لۇق/-لۈك) 都有 4 种规范变体；位格 (-دا/-دە/-تا/-تە)、从格 (-دىن/-تىن)、过去时 (-دى/-تى) 则按清浊交替。",
                "維吾爾語的 10 個清子音為：پ ت چ خ س ش ف ق ك ھ。詞尾是清子音時，後續尾綴首子音清化：غ→ق、گ→ك、د→ت。",
                "When a stem ends in any of the 10 voiceless consonants (p, t, ch, x, s, sh, f, q, k, h), suffix-initial gh/g/d devoices to q/k/t. This creates 4-way paradigms like dative (-gha/-ge/-qa/-ke) and past participle (-ghan/-gen/-qan/-ken).",
                "10個の無声子音 (پ ت چ خ س ش ف ق ك ھ) の後ろでは接尾辞頭子音が無声化します (غ→ق, گ→ك, د→ت)。これにより与格や過去分詞は4形態になります。",
                "10 جاراڭسىز ئۈزۈك تاۋۇش (پ، ت، چ، خ، س، ش، ف، ق، ك، ھ) كەينىدە غ→ق، گ→ك، د→ت غا ئۆزگىرىدۇ.",
                "10 jarangsiz üzük tawush (p, t, ch, x, s, sh, f, q, k, h) keynide gh→q, g→k, d→t gha özgiridu.",
            ),
            examples = listOf(
                Triple("بازارغا / مەكتەپكە", "bazargha / mektepke", m6("浊/清 + 后/前", "濁／清 + 後／前", "voiced back / voiceless front", "有声後舌／無声前舌", "بازارغا / مەكتەپكە", "bazargha / mektepke")),
                Triple("ئۆيدە / تاشتا", "öyde / tashta", m6("位格清浊交替", "位格清濁交替", "locative voicing alternation", "位格の無声化交替", "ئۆيدە / تاشتا", "öyde / tashta")),
            ),
        ),
        HarmonyRuleCard(
            id = "raising",
            badge = "抬高律",
            title = m6("维吾尔语特有的元音抬高（Umlaut / 弱化）", "維吾爾語特有的母音抬高（Umlaut／弱化）", "Uyghur Vowel Raising (Umlaut & Weakening)", "ウイグル語特有の母音上昇・弱化", "ئۇيغۇر تىلىدىكى سوزۇق تاۋۇش ئاجىزلىشىش", "Uyghur tilidiki sozuq tawush ajizlishish"),
            explanation = m6(
                "这是现代维吾尔语极具辨识度的语音规则：\n1. 单音节词根中的 ا / ە 在接 ى/ۇ/ۈ 类尾缀时抬高为 ې（如 باش → بېشى，خەت → خېتى，يەر → يېرى，كەل → كېلىمەن）。\n2. 多音节词词尾开音节的 ا / ە 在接尾缀时弱化抬高为 ى（如 بالا → بالىسى，ئانا → ئانىسى，كىتابلار → كىتابلىرىم，كەلمە → كەلمىدى）。",
                "1. 單音節詞根中的 ا / ە 接 ى/ۇ/ۈ 類尾綴時抬高為 ې。\n2. 多音節詞詞尾開音節的 ا / ە 在接尾綴時弱化抬高為 ى。",
                "A hallmark of Modern Uyghur:\n1. Monosyllabic a/e raises to é before high-vowel suffixes (bash → béshi, xet → xéti, kel → kélimen).\n2. Final open-syllable a/e raises/weakens to i when suffixed (bala → balisi, kitablar → kitablirim, kelme → kelmidi).",
                "現代ウイグル語の特徴的な規則です：\n1. 単音節語幹の a/e が ى 等の前で ې に上昇（باش→بېشى、كەل→كېلىمەن）。\n2. 開音節末の a/e が接尾辞の前で ى に上昇・弱化（بالا→بالىسى、كىتابلار→كىتابلىرىم）。",
                "بىر بوغۇملۇق سۆزلەردىكى «ا/ە» بەزىدە «ې» غا؛ ئوچۇق بوغۇمدىكى «ا/ە» «ى» غا كۆتۈرۈلىدۇ.",
                "Bir boghumluq sözlerdiki «a/e» bezide «é» gha; ochuq boghumdiki «a/e» «i» gha kötürülidu.",
            ),
            examples = listOf(
                Triple("باش + ى → بېشى", "bash + i → béshi", m6("他的头", "他的頭", "his/her head", "頭", "بېشى", "béshi")),
                Triple("بالا + سى → بالىسى", "bala + si → balisi", m6("他的孩子", "他的孩子", "his/her child", "その子", "بالىسى", "balisi")),
                Triple("كىتابلار + ىم → كىتابلىرىم", "kitablar + im → kitablirim", m6("我的书们", "我的書們", "my books", "私の本たち", "كىتابلىرىم", "kitablirim")),
            ),
        ),
        HarmonyRuleCard(
            id = "syncope_voicing",
            badge = "脱落/浊化",
            title = m6("窄元音脱落与词尾辅音浊化", "窄母音脫落與詞尾子音濁化", "Narrow Vowel Syncope & Intervocalic Voicing", "狭母音脱落・語末子音の有声化", "سوزۇق تاۋۇش چۈشۈپ قېلىش ۋە جاراڭلىقلىشىش", "Sozuq tawush chüshüp qélish we jarangliqlishish"),
            explanation = m6(
                "部分双音节词在接以元音开头的领属尾缀时，第二音节的非重读窄元音 ى 脱落（如 ئاغىز → ئاغزى，ئىسىم → ئىسمى，ۋاقىت → ۋاقتى）。同时，少数词尾清塞音 پ/ق/ك 在元音前会浊化为 ب/غ/گ（如 كىتاپ → كىتابىم）。",
                "部分雙音節詞接母音開頭領屬尾綴時，第二音節的 ى 脫落（ئاغىز → ئاغزى）；少數詞尾 پ/ق/ك 在母音前濁化為 ب/غ/گ。",
                "Certain disyllabic stems drop the second-syllable /i/ before vowel-initial possessives (aghiz → aghzi, isim → ismi, waqit → waqti), and final voiceless stops may voice between vowels (kitap → kitabim).",
                "一部の2音節語では母音始まりの所有接尾辞の前で第2音節の ى が脱落します（ئاغىز→ئاغزى、ئىسىم→ئىسمى）。",
                "بەزى ئىككى بوغۇملۇق سۆزلەردە «ى» چۈشۈپ قالىدۇ (ئاغىز→ئاغزى، ۋاقىت→ۋاقتى).",
                "Bezi ikki boghumluq sözlerde «i» chüshüp qalidu (aghiz→aghzi, waqit→waqti).",
            ),
            examples = listOf(
                Triple("ئاغىز + ى → ئاغزى", "aghiz + i → aghzi", m6("他的嘴", "他的嘴", "his/her mouth", "口", "ئاغزى", "aghzi")),
                Triple("ۋاقىت + ى → ۋاقتى", "waqit + i → waqti", m6("他的时间", "他的時間", "his/her time", "時間", "ۋاقتى", "waqti")),
                Triple("ئىسىم + ىم → ئىسمىم", "isim + im → ismim", m6("我的名字", "我的名字", "my name", "私の名前", "ئىسمىم", "ismim")),
            ),
        ),
    )

    // ───────────────────── TAB 3: AGGLUTINATIVE SUFFIX ORDER ─────────────────────

    val NOMINAL_SLOTS: List<SuffixOrderSlot> = listOf(
        SuffixOrderSlot(1, MorphemeRole.STEM, m6("词根", "詞根", "Stem", "語幹", "تۈپ سۆز", "Tüp söz"), "مەكتەپ / دوست"),
        SuffixOrderSlot(2, MorphemeRole.DERIVATIONAL, m6("构词后缀", "構詞後綴", "Derivational", "派生", "سۆز ياساش", "Söz yasash"), "-لىق / -چى / -سىز"),
        SuffixOrderSlot(3, MorphemeRole.PLURAL, m6("复数", "複數", "Plural", "複数", "كۆپلۈك", "Köplük"), "-لار / -لەر / -لىر-"),
        SuffixOrderSlot(4, MorphemeRole.POSSESSIVE, m6("领属", "領屬", "Possessive", "所有", "تەۋەلىك", "Tewelik"), "-ىم / -ىڭ / -ى / -ىمىز"),
        SuffixOrderSlot(5, MorphemeRole.CASE, m6("格位", "格位", "Case", "格", "كېلىش", "Kélish"), "-نىڭ / -نى / -غا / -دا / -دىن"),
        SuffixOrderSlot(6, MorphemeRole.PARTICIPLE, m6("定语/助词", "定語／助詞", "Adj. / Particle", "修飾・助詞", "سۈپەت / يۈكلىمە", "Süpet / yüklime"), "-دىكى / -چە / -مۇ"),
    )

    val VERBAL_SLOTS: List<SuffixOrderSlot> = listOf(
        SuffixOrderSlot(1, MorphemeRole.STEM, m6("动词词干", "動詞詞幹", "Verb Stem", "動詞語幹", "پېئىل ئۆزىكى", "Pé’il öziki"), "ياز- / ئوقۇ- / كەل-"),
        SuffixOrderSlot(2, MorphemeRole.DERIVATIONAL, m6("语态", "語態", "Voice", "態", "دەرىجە", "Derije"), "-ىل / -ىن / -دۇر / -تۇر"),
        SuffixOrderSlot(3, MorphemeRole.NEGATION, m6("否定", "否定", "Negation", "否定", "ئىنكار", "Inkar"), "-ما / -مە / -مى"),
        SuffixOrderSlot(4, MorphemeRole.TENSE, m6("时态/分词/语气", "時態／分詞／語氣", "Tense / Mood", "時制・分詞・法", "زامان / مەيلى", "Zaman / meyli"), "-دى / -ۋاتى / -غان / -سا"),
        SuffixOrderSlot(5, MorphemeRole.PERSON, m6("人称谓语", "人稱謂語", "Person", "人称語尾", "شەخس", "Shexis"), "-مەن / -سەن / -دۇ / -مىز"),
        SuffixOrderSlot(6, MorphemeRole.PARTICIPLE, m6("疑问助词", "疑問助詞", "Question", "疑問助詞", "سوئال يۈكلىمە", "So’al yüklime"), "-مۇ"),
    )

    val NOMINAL_EXAMPLES: List<InteractiveOrderExample> = listOf(
        InteractiveOrderExample(
            wordArabic = "مەكتەپلىرىمىزدىكى",
            wordLatin = "mekteplirimizdiki",
            gloss = m6(
                "“在我们（多所）学校里面的” — 词根 + 复数(抬高) + 1复领属 + 处所定语",
                "「在我們（多所）學校裡面的」— 詞根 + 複數(抬高) + 1複領屬 + 處所定語",
                "“located in our schools” — Stem + Plural (raised) + 1pl Possessive + Loc-Adj",
                "「私たちの学校にある」— 語幹＋複数(上昇形)＋1人称複数所有＋場所形容詞",
                "«بىزنىڭ مەكتەپلىرىمىزدە بار بولغان»",
                "«bizning mekteplirimizdiki»",
            ),
            parts = listOf(
                MorphemePart("مەكتەپ", "mektep", MorphemeRole.STEM, "stem"),
                MorphemePart("لىر", "-lir", MorphemeRole.PLURAL, "plural"),
                MorphemePart("ىمىز", "-imiz", MorphemeRole.POSSESSIVE, "poss_1pl"),
                MorphemePart("دىكى", "-diki", MorphemeRole.CASE, "case_locqual"),
            ),
        ),
        InteractiveOrderExample(
            wordArabic = "دوستلىرىمغا",
            wordLatin = "dostlirimgha",
            gloss = m6(
                "“给我的朋友们” — 词根 + 复数(抬高) + 1单领属 + 与格",
                "「給我的朋友們」— 詞根 + 複數(抬高) + 1單領屬 + 與格",
                "“to my friends” — Stem + Plural (raised) + 1sg Possessive + Dative",
                "「私の友だちへ」— 語幹＋複数(上昇形)＋1人称単数所有＋与格",
                "«مېنىڭ دوستلىرىمغا»",
                "«méning dostlirimgha»",
            ),
            parts = listOf(
                MorphemePart("دوست", "dost", MorphemeRole.STEM, "stem"),
                MorphemePart("لىر", "-lir", MorphemeRole.PLURAL, "plural"),
                MorphemePart("ىم", "-im", MorphemeRole.POSSESSIVE, "poss_1sg"),
                MorphemePart("غا", "-gha", MorphemeRole.CASE, "case_dat"),
            ),
        ),
    )

    val VERBAL_EXAMPLES: List<InteractiveOrderExample> = listOf(
        InteractiveOrderExample(
            wordArabic = "يېزىلمىدىمۇ",
            wordLatin = "yézilmidimu",
            gloss = m6(
                "“没有被写下吗？” — 词干(抬高) + 被动态 + 否定 + 过去时 + 疑问助词",
                "「沒有被寫下嗎？」— 詞幹(抬高) + 被動態 + 否定 + 過去時 + 疑問助詞",
                "“was it not written?” — Stem (raised) + Passive + Negation + Past + Question",
                "「書かれなかったのですか？」— 語幹(上昇形)＋受動態＋否定＋過去＋疑問",
                "«يېزىلغان ئەمەسمۇ؟»",
                "«yézilghan emesmu?»",
            ),
            parts = listOf(
                MorphemePart("يېز", "yéz", MorphemeRole.STEM, "stem"),
                MorphemePart("ىل", "-il", MorphemeRole.DERIVATIONAL, "voice_pass"),
                MorphemePart("مى", "-mi", MorphemeRole.NEGATION, "neg"),
                MorphemePart("دى", "-di", MorphemeRole.TENSE, "tense_past"),
                MorphemePart("مۇ", "-mu", MorphemeRole.PARTICIPLE, "particle_mu"),
            ),
        ),
        InteractiveOrderExample(
            wordArabic = "ئوقۇۋاتىمىز",
            wordLatin = "oquwatimiz",
            gloss = m6(
                "“我们正在读/学习” — 词干 + 现在进行时 + 1复谓语人称",
                "「我們正在讀／學習」— 詞幹 + 現在進行時 + 1複謂語人稱",
                "“we are reading / studying” — Stem + Continuous + 1pl Person",
                "「私たちは読んでいる／勉強している」— 語幹＋進行＋1人称複数",
                "«بىز ھازىر ئوقۇۋاتىمىز»",
                "«biz hazir oquwatimiz»",
            ),
            parts = listOf(
                MorphemePart("ئوقۇ", "oqu", MorphemeRole.STEM, "stem"),
                MorphemePart("ۋاتى", "-wati", MorphemeRole.TENSE, "tense_cont"),
                MorphemePart("مىز", "-miz", MorphemeRole.PERSON, "pers_1pl"),
            ),
        ),
    )

    val ORDER_GOLDEN_RULES: List<Map<String, String>> = listOf(
        m6(
            "名词黏着铁律：复数 → 领属 → 格位（绝对不可颠倒；如 دوست-لىر-ىم-غا，绝不能说 *دوست-غا-لىر-ىم）。",
            "名詞黏著鐵律：複數 → 領屬 → 格位（絕對不可顛倒）。",
            "Nominal iron rule: Plural → Possessive → Case (never reversed: dost-lir-im-gha).",
            "名詞の鉄則：複数 → 所有 → 格（逆転不可）。",
            "ئىسىم قوشۇمچە تەرتىپى: كۆپلۈك → تەۋەلىك → كېلىش.",
            "Isim qoshumche tertipi: köplük → tewelik → kélish.",
        ),
        m6(
            "构词后缀永远紧贴词根：构词 (-چى/-لىق/-سىز) 改变词义后再进入复数/领属/格位屈折。",
            "構詞後綴永遠緊貼詞根：改變詞義後再進入屈折變化。",
            "Derivational suffixes attach directly to the root before any inflectional endings.",
            "派生接尾辞は必ず語幹に直結し、その後で屈折接尾辞が続きます。",
            "سۆز ياسىغۇچى قوشۇمچىلار ئەڭ ئالدىدا تۈپ سۆزگە ئۇلىنىدۇ.",
            "Söz yasighuchi qoshumchilar eng aldida tüp sözge ulinidu.",
        ),
        m6(
            "动词黏着铁律：语态 (-ىل/-دۇر) → 否定 (-ما/-مە/-مى) → 时态/语气 (-دى/-ۋاتى/-غان/-سا) → 人称。",
            "動詞黏著鐵律：語態 → 否定 → 時態／語氣 → 人稱。",
            "Verbal iron rule: Voice → Negation → Tense/Mood → Person.",
            "動詞の鉄則：態 → 否定 → 時制・法 → 人称語尾。",
            "پېئىل قوشۇمچە تەرتىپى: دەرىجە → ئىنكار → زامان/مەيلى → شەخس.",
            "Pé’il qoshumche tertipi: derije → inkar → zaman/meyli → shexis.",
        ),
        m6(
            "疑问助词 -مۇ 通常置于句尾；但在固定礼貌问候及形容词谓语中可位于人称之前（如 ياخشى-مۇ-سىز 您好吗？）。",
            "疑問助詞 -مۇ 通常置於句尾；但在固定問候中可位於人稱之前（如 ياخشىمۇسىز）。",
            "The question particle -mu usually comes last, except before polite predicate endings like yaxshi-mu-siz (“how are you?”).",
            "疑問助詞 -مۇ は原則として末尾に置きますが、ياخشى-مۇ-سىز のように人称語尾の前に来る場合もあります。",
            "سوئال يۈكلىمىسى -مۇ ئادەتتە ئەڭ ئاخىرىدا، بەزىدە شەخستىن بۇرۇن كېلىدۇ (مەسىلەن: ياخشىمۇسىز).",
            "So’al yüklimisi -mu adette eng axirida, bezide shexistin burun kélidu (mesilen: yaxshimusiz).",
        ),
    )

    // ───────────────────── TAB 4: FULL AFFIX CATALOG GROUPS ─────────────────────

    val CATALOG_GROUPS: List<AffixCatalogGroup> = listOf(
        AffixCatalogGroup(
            id = "cases",
            title = m6("一、格位后缀（10 项）", "一、格位後綴（10 項）", "1. Case Suffixes (10)", "1. 格接尾辞（10）", "1. كېلىش قوشۇمچىلىرى (10)", "1. Kélish qoshumchiliri (10)"),
            affixIds = listOf("case_gen", "case_acc", "case_dat", "case_loc", "case_abl", "case_locqual", "case_lim", "case_sim", "case_equ", "case_rep"),
        ),
        AffixCatalogGroup(
            id = "number_poss",
            title = m6("二、复数与人称领属（6 项）", "二、複數與人稱領屬（6 項）", "2. Plural & Possessives (6)", "2. 複数・所有接尾辞（6）", "2. كۆپلۈك ۋە تەۋەلىك (6)", "2. Köplük we tewelik (6)"),
            affixIds = listOf("plural", "poss_1sg", "poss_2sg", "poss_3", "poss_1pl", "poss_2pl"),
        ),
        AffixCatalogGroup(
            id = "verbal",
            title = m6("三、动词变位、时态、语态与人称（12 项）", "三、動詞變位、時態、語態與人稱（12 項）", "3. Verbal Conjugation, Voice & Person (12)", "3. 動詞活用・時制・態・人称（12）", "3. پېئىل تۈرلىنىشى، زامان ۋە شەخس (12)", "3. Pé’il türlinishi, zaman we shexis (12)"),
            affixIds = listOf("infinitive", "verbal_noun", "neg", "tense_pres", "tense_past", "tense_cont", "part_past", "mood_cond", "converb_ip", "voice_pass", "voice_caus", "pers_pred"),
        ),
        AffixCatalogGroup(
            id = "deriv_particle",
            title = m6("四、构词后缀与疑问助词（6 项）", "四、構詞後綴與疑問助詞（6 項）", "4. Derivational Suffixes & Particle (6)", "4. 派生接尾辞・助詞（6）", "4. سۆز ياسىغۇچى ۋە يۈكلىمە (6)", "4. Söz yasighuchi we yüklime (6)"),
            affixIds = listOf("deriv_liq", "deriv_siz", "deriv_chi", "deriv_ghuchi", "deriv_la", "particle_mu"),
        ),
    )
}
