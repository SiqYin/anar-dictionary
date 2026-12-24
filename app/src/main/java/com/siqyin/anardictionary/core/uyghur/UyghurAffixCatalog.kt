package com.siqyin.anardictionary.core.uyghur

/**
 * Single surface allomorph (variant) of a Uyghur grammatical affix,
 * paired with its phonological conditioning rule and a verified example.
 */
data class AffixVariantRule(
    val arabic: String,
    val latin: String,
    val condition: Map<String, String>,
    val exampleArabic: String,
    val exampleLatin: String,
    val exampleGloss: Map<String, String>,
) {
    fun conditionFor(localeTag: String): String =
        condition[localeTag] ?: condition["en"] ?: ""

    fun exampleGlossFor(localeTag: String): String =
        exampleGloss[localeTag] ?: exampleGloss["en"] ?: ""
}

/**
 * Complete 6-language reference guide for a Uyghur inflectional/derivational affix.
 * Keys across all maps: `zh-Hans`, `zh-Hant`, `en`, `ja`, `ug`, `ug-Latn`.
 */
data class AffixGuide(
    val id: String,
    val role: MorphemeRole,
    val shortName: Map<String, String>,
    val summary: Map<String, String>,
    val harmonyNote: Map<String, String>,
    val usageScenarios: Map<String, List<String>>,
    val variants: List<AffixVariantRule>,
    val arabicForms: List<String>,
    val latinForms: List<String>,
    val keywords: List<String>,
    val relatedTagIds: List<String> = emptyList(),
) {
    fun shortNameFor(localeTag: String): String =
        shortName[localeTag] ?: shortName["en"] ?: id

    fun summaryFor(localeTag: String): String =
        summary[localeTag] ?: summary["en"] ?: ""

    fun harmonyNoteFor(localeTag: String): String =
        harmonyNote[localeTag] ?: harmonyNote["en"] ?: ""

    fun usageScenariosFor(localeTag: String): List<String> =
        usageScenarios[localeTag] ?: usageScenarios["en"] ?: emptyList()
}

/**
 * Authentic catalog of 34 Modern Standard Uyghur grammatical affixes
 * covering nominal cases, number, possessives, verbal tense/mood/voice/person,
 * derivational suffixes, and question particles.
 */
object UyghurAffixCatalog {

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

    private fun l6(
        zhHans: List<String>,
        zhHant: List<String>,
        en: List<String>,
        ja: List<String>,
        ug: List<String>,
        ugLatn: List<String>,
    ): Map<String, List<String>> = mapOf(
        "zh-Hans" to zhHans,
        "zh-Hant" to zhHant,
        "en" to en,
        "ja" to ja,
        "ug" to ug,
        "ug-Latn" to ugLatn,
    )

    private fun v(
        ar: String,
        lat: String,
        cond: Map<String, String>,
        exAr: String,
        exLat: String,
        exGloss: Map<String, String>,
    ) = AffixVariantRule(ar, lat, cond, exAr, exLat, exGloss)

    val ALL_GUIDES: List<AffixGuide> = listOf(
        // ───────────────────── 1. CASES (10) ─────────────────────
        AffixGuide(
            id = "case_gen",
            role = MorphemeRole.CASE,
            shortName = m6(
                "属格 / 所有格 (-نىڭ)",
                "屬格／所有格 (-نىڭ)",
                "Genitive Case (-ning)",
                "属格・所有格 (-نىڭ)",
                "ئىگىلىك كېلىش (-نىڭ)",
                "Igilik kélish (-ning)",
            ),
            summary = m6(
                "表示所属、拥有或部分与整体关系（相当于“……的”）。代词 مەن/سەن 在属格中发生元音抬高变为 مېنىڭ/سېنىڭ。",
                "表示所屬、擁有或部分與整體關係（相當於「……的」）。代名詞 مەن/سەن 在屬格中發生母音抬高變為 مېنىڭ/سېنىڭ。",
                "Marks possession, ownership, or part-whole relationships (“of / 's”). Personal pronouns men/sen raise to méning/séning.",
                "所有・所属・部分と全体の関係（「〜の」）を表します。人称代名詞 مەن/سەن は مېنىڭ/سېنىڭ に変化します。",
                "ئىگىلىك، تەۋەلىك ياكى پۈتۈن-قىسىم مۇناسىۋىتىنى بىلدۈرىدۇ. «مەن/سەن» سۆزلىرى «مېنىڭ/سېنىڭ» بولۇپ ئۆزگىرىدۇ.",
                "Igilik, tewelik yaki pütün-qisim munasiwitini bildüridu. «men/sen» sözliri «méning/séning» bolup özgiridu.",
            ),
            harmonyNote = m6(
                "现代维吾尔语标准正字法中属格形式统一为 -نىڭ，不随词干元音前后或清浊发生变化；接在领属语后通常与被修饰名词的第三人称领属尾缀 -ى/-سى 搭配使用。",
                "現代維吾爾語標準正字法中屬格形式統一為 -نىڭ，不隨詞幹母音前後或清濁發生變化；接在領屬語後通常與被修飾名詞的第三人稱領屬尾綴 -ى/-سى 搭配使用。",
                "In Modern Standard Uyghur orthography, the genitive has a single invariant suffix -ning regardless of vowel harmony or voicing. It typically pairs with the 3rd-person possessive (-i/-si) on the head noun.",
                "現代標準ウイグル語の正書法では、属格は母音調和や有声・無声にかかわらず -نىڭ に統一されます。被修飾名詞には通常3人称所有接尾辞 (-ى/-سى) が伴います。",
                "ھازىرقى زامان ئۇيغۇر ئەدەبىي تىلىدا ئىگىلىك كېلىش قوشۇمچىسى ئاھاڭداشلىققا قارىماي بىر خىل -نىڭ شەكلىدە يېزىلىدۇ.",
                "Hazirqi zaman Uyghur edebiy tilida igilik kélish qoshumchisi ahangdashliqqa qarimay bir xil -ning sheklide yézilidu.",
            ),
            usageScenarios = l6(
                listOf("表达所属关系：مېنىڭ كىتابىم（我的书）", "表达整体与部分：بەش ئاناسىرنىڭ بىرى（五种元素之一）", "修饰名词短语的主语：ئۇنىڭ كەلگەنلىكى（他的到来）"),
                listOf("表達所屬關係：مېنىڭ كىتابىم（我的書）", "表達整體與部分：بەش ئاناسىرنىڭ بىرى（五種元素之一）", "修飾名詞短語的主語：ئۇنىڭ كەلگەنلىكى（他的到來）"),
                listOf("Possession: méning kitabim (my book)", "Part-whole relation: besh anasirning biri (one of the five elements)", "Subject of nominalized clauses: uning kelgenliki (his/her arrival)"),
                listOf("所有表現：مېنىڭ كىتابىم（私の本）", "部分と全体：بەش ئاناسىرنىڭ بىرى（五つの要素の一つ）", "名詞化節の主語：ئۇنىڭ كەلگەنلىكى（彼／彼女が来たこと）"),
                listOf("ئىگىلىك مۇناسىۋىتى: مېنىڭ كىتابىم", "قىسىم-پۈتۈن مۇناسىۋىتى: بەش ئاناسىرنىڭ بىرى", "ئىسىملاشقان جۈملىلەرنىڭ ئىگىسى: ئۇنىڭ كەلگەنلىكى"),
                listOf("Igilik munasiwiti: méning kitabim", "Qisim-pütün munasiwiti: besh anasirning biri", "Isimlashqan jümlelerning igisi: uning kelgenliki"),
            ),
            variants = listOf(
                v(
                    "-نىڭ", "-ning",
                    m6("接于所有名词及多数代词后（无元音和谐变体）", "接於所有名詞及多數代詞後（無母音和諧變體）", "Attaches to all nouns and most pronouns (invariant)", "すべての名詞・大部分の代名詞に接続（異形態なし）", "بارلىق ئىسىم ۋە كۆپىنچە ئالماشلارغا ئۇلىنىدۇ", "Barliq isim we köpinche almashlargha ulinidu"),
                    "ئانارنىڭ رەڭگى", "anarning renggi",
                    m6("石榴的颜色", "石榴的顏色", "the color of the pomegranate", "ザクロの色", "ئانارنىڭ رەڭگى", "anarning renggi"),
                ),
                v(
                    "مېنىڭ / سېنىڭ", "méning / séning",
                    m6("代词 مەن（我）、سەن（你）的特例：词根元音 ە 抬高为 ې", "代詞 مەن（我）、سەن（你）的特例：詞根母音 ە 抬高為 ې", "Irregular pronoun stems: men/sen raise e → é", "代名詞 مەن/سەن の例外：語幹母音 e → é に上昇", "«مەن، سەن» ئالماشلىرىدا «ە» تاۋۇشى «ې» غا ئۆزگىرىدۇ", "«men, sen» almashlirida «e» tawushi «é» gha özgiridu"),
                    "مېنىڭ ئۆيۈم", "méning öyüm",
                    m6("我的家", "我的家", "my home", "私の家", "مېنىڭ ئۆيۈم", "méning öyüm"),
                ),
            ),
            arabicForms = listOf("نىڭ"),
            latinForms = listOf("ning"),
            keywords = listOf("属格", "所有格", "領格", "领格", "屬格", "的", "genitive", "possessive case", "ئىگىلىك كېلىش", "ئىگىلىك", "igilik kelish", "igilik kélish", "所有"),
        ),
        AffixGuide(
            id = "case_acc",
            role = MorphemeRole.CASE,
            shortName = m6(
                "宾格 / 受格 (-نى)",
                "賓格／受格 (-نى)",
                "Accusative Case (-ni)",
                "対格 (-نى)",
                "چۈشۈم كېلىش (-نى)",
                "Chüshüm kélish (-ni)",
            ),
            summary = m6(
                "标记及物动词的特定/已知直接宾语（相当于汉语“把……”）。泛指宾语通常不加宾格尾缀。",
                "標記及物動詞的特定／已知直接受詞（相當於漢語「把……」）。泛指受詞通常不加賓格尾綴。",
                "Marks a definite or specific direct object of a transitive verb. Indefinite objects usually remain unmarked.",
                "他動詞の特定・既知の直接目的語（「〜を」）を示します。不特定の目的語には通常付きません。",
                "ئۆتۈملۈك پېئىلنىڭ ئېنىق بىۋاسىتە تولدۇرغۇچىسىنى كۆرسىتىدۇ.",
                "Ötümlük pé’ilning éniq biwasite toldurghuchisini körsitidu.",
            ),
            harmonyNote = m6(
                "标准形式统一为 -نى，不发生前后元音或清浊音变。第一、二人称单数代词同样发生元音抬高：مېنى（我）、سېنى（你）。",
                "標準形式統一為 -نى，不發生前後母音或清濁音變。第一、二人稱單數代詞同樣發生母音抬高：مېنى（我）、سېنى（你）。",
                "Invariant form -ni regardless of vowel harmony or consonant voicing. Singular pronouns men/sen raise to méni/séni.",
                "母音調和・無声化による変化はなく -نى に統一されます。代名詞 مەن/سەن は مېنى/سېنى になります。",
                "بىر خىل -نى شەكلىدە يېزىلىدۇ؛ «مەن/سەن» ئالماشلىرى «مېنى/سېنى» بولىدۇ.",
                "Bir xil -ni sheklide yézilidu; «men/sen» almashliri «méni/séni» bolidu.",
            ),
            usageScenarios = l6(
                listOf("特指宾语：بۇ كىتابنى ئوقۇدۇم（我读了这本书）", "专有名词/代词作宾语：مېنى چاقىردى（叫了我）", "带领属尾缀的宾语：ئۆيىمىزنى كۆردى（看见了我们的家）"),
                listOf("特指受詞：بۇ كىتابنى ئوقۇدۇم（我讀了這本書）", "專有名詞／代詞作受詞：مېنى چاقىردى（叫了我）", "帶領屬尾綴的受詞：ئۆيىمىزنى كۆردى（看見了我們的家）"),
                listOf("Definite objects: bu kitabni oqudum (I read this book)", "Pronouns & proper nouns: méni chaqirdi (called me)", "Possessed objects: öyimizni kördi (saw our home)"),
                listOf("特定の目的語：بۇ كىتابنى ئوقۇدۇم（この本を読んだ）", "代名詞・固有名詞：مېنى چاقىردى（私を呼んだ）", "所有形を持つ目的語：ئۆيىمىزنى كۆردى（私たちの家を見た）"),
                listOf("ئېنىق تولدۇرغۇچى: بۇ كىتابنى ئوقۇدۇم", "ئالماش ۋە خاس ئىسىملار: مېنى چاقىردى", "تەۋەلىكلىك تولدۇرغۇچى: ئۆيىمىزنى كۆردى"),
                listOf("Éniq toldurghuchi: bu kitabni oqudum", "Almash we xas isimlar: méni chaqirdi", "Teweliklik toldurghuchi: öyimizni kördi"),
            ),
            variants = listOf(
                v(
                    "-نى", "-ni",
                    m6("接于所有名词及多数代词后（统一形式）", "接於所有名詞及多數代詞後（統一形式）", "Attaches to all nouns and most pronouns (invariant)", "すべての名詞・大部分の代名詞に接続", "بارلىق ئىسىملارغا بىر خىل ئۇلىنىدۇ", "Barliq isimlargha bir xil ulinidu"),
                    "ئالمىنى يېدىم", "almini yédim",
                    m6("我吃了那个苹果", "我吃了那個蘋果", "I ate the apple", "そのリンゴを食べた", "ئالمىنى يېدىم", "almini yédim"),
                ),
                v(
                    "مېنى / سېنى", "méni / séni",
                    m6("人称代词 مەن/سەن 特例", "人稱代詞 مەن/سەن 特例", "Pronoun exception for men/sen", "人称代名詞 مەن/سەن の例外", "«مەن/سەن» ئالمىشىنىڭ ئالاھىدە شەكلى", "«men/sen» almishining alahide shekli"),
                    "سېنى ساقلاۋاتىمەن", "séni saqlawatimen",
                    m6("我正在等你", "我正在等你", "I am waiting for you", "あなたを待っています", "سېنى ساقلاۋاتىمەن", "séni saqlawatimen"),
                ),
            ),
            arabicForms = listOf("نى"),
            latinForms = listOf("ni"),
            keywords = listOf("宾格", "賓格", "受格", "对格", "對格", "accusative", "direct object", "چۈشۈم كېلىش", "چۈشۈم", "chushum kelish", "chüshüm kélish"),
        ),
        AffixGuide(
            id = "case_dat",
            role = MorphemeRole.CASE,
            shortName = m6(
                "与格 / 向格 (-غا / -گە / -قا / -كە)",
                "與格／向格 (-غا / -گە / -قا / -كە)",
                "Dative Case (-gha / -ge / -qa / -ke)",
                "与格・方向格 (-غا / -گە / -قا / -كە)",
                "يۆنىلىش كېلىش (-غا / -گە / -قا / -كە)",
                "Yönilish kélish (-gha / -ge / -qa / -ke)",
            ),
            summary = m6(
                "表示动作的方向、目的地、接收者或时间点（“向、到、往、给……”）。",
                "表示動作的方向、目的地、接收者或時間點（「向、到、往、給……」）。",
                "Indicates direction, destination, recipient, or target time (“to / toward / for”).",
                "動作の方向・目的地・受け手・時点（「〜へ、〜に」）を表します。",
                "ئىش-ھەرىكەتنىڭ يۆنىلىشى، مەنزىلى، ئوبيېكتى ياكى نىشانىنى بىلدۈرىدۇ.",
                "Ish-hereketning yönilishi, menzili, obyékti yaki nishanini bildüridu.",
            ),
            harmonyNote = m6(
                "同时遵守「元音前后和谐」与「辅音清浊同化」：后舌元音 (ا/و/ۇ) 选 -غا/-قا，前舌元音 (ە/ۆ/ۈ/ې) 选 -گە/-كە；词尾为浊辅音或元音时用 -غا/-گە，词尾为清辅音 (پ ت چ خ س ش ف ق ك ھ) 时清化为 -قا/-كە。特例：مەن → ماڭا，سەن → ساڭا，ئۇ → ئۇنىڭغا。",
                "同時遵守「母音前後和諧」與「子音清濁同化」：後舌母音 (ا/و/ۇ) 選 -غا/-قا，前舌母音 (ە/ۆ/ۈ/ې) 選 -گە/-كە；詞尾為濁子音或母音時用 -غا/-گە，詞尾為清子音 (پ ت چ خ س ش ف ق ك ھ) 時清化為 -قا/-كە。特例：مەن → ماڭا，سەن → ساڭا，ئۇ → ئۇنىڭغا。",
                "Follows both vowel harmony and voicing assimilation: back vowels take -gha/-qa, front vowels take -ge/-ke; voiced consonants/vowels take gh/g, voiceless consonants take q/k. Irregular pronouns: men → manga, sen → sanga, u → uninggha.",
                "母音調和と無声化の両方に従います。後舌母音は -غا/-قا、前舌母音は -گە/-كە。有声子音・母音後は -غا/-گە、無声子音後は -قا/-كە。例外：مەن→ماڭا、سەن→ساڭا、ئۇ→ئۇنىڭغا。",
                "سوزۇق تاۋۇش ئاھاڭداشلىقى ۋە ئۈزۈك تاۋۇشلارنىڭ جاراڭلىق/جاراڭسىز ماسلىشىشىغا بويسۇنىدۇ: قېلىن + جاراڭلىق → -غا، ئىنچىكە + جاراڭلىق → -گە، قېلىن + جاراڭسىز → -قا، ئىنچىكە + جاراڭسىز → -كە.",
                "Sozuq tawush ahangdashliqi we üzük tawushlarning jarangliq/jarangsiz maslishishigha boysunidu: qélin+jarangliq → -gha, inchike+jarangliq → -ge, qélin+jarangsiz → -qa, inchike+jarangsiz → -ke.",
            ),
            usageScenarios = l6(
                listOf("前往某地：مەكتەپكە باردىم（我去了学校）", "给予对象：ماڭا بەر（给我）", "表达目的/转化：ياخشىغا ياندى（向好的一面发展）"),
                listOf("前往某地：مەكتەپكە باردىم（我去了學校）", "給予對象：ماڭا بەر（給我）", "表達目的／轉化：ياخشىغا ياندى（向好的一面發展）"),
                listOf("Destination: mektepke bardim (I went to school)", "Recipient: manga ber (give it to me)", "Purpose/target state: ishqa kirishti (started work)"),
                listOf("移動先：مەكتەپكە باردىم（学校へ行った）", "受け手：ماڭا بەر（私にくれ）", "目的・到達：ئىشقا كىرىشتى（仕事に取りかかった）"),
                listOf("مەنزىل: مەكتەپكە باردىم", "قوبۇل قىلغۇچى: ماڭا بەر", "مەقسەت: ئىشقا كىرىشتى"),
                listOf("Menzil: mektepke bardim", "Qobul qilghuchi: manga ber", "Meqset: ishqa kirishti"),
            ),
            variants = listOf(
                v(
                    "-غا", "-gha",
                    m6("后舌元音词干 + 元音/浊辅音结尾", "後舌母音詞幹 + 母音／濁子音結尾", "Back-vowel stem ending in a vowel or voiced consonant", "後舌母音語幹＋母音または有声子音末", "قېلىن سوزۇق تاۋۇشلۇق، سوزۇق ياكى جاراڭلىق ئۈزۈك تاۋۇش بىلەن ئاياغلاشقان سۆز", "Qélin sozuq tawushluq, sozuq yaki jarangliq üzük tawush bilen ayaghlashqan söz"),
                    "بازارغا", "bazargha",
                    m6("去巴扎/市场", "去巴扎／市場", "to the bazaar / market", "市場へ", "بازارغا", "bazargha"),
                ),
                v(
                    "-گە", "-ge",
                    m6("前舌元音词干 + 元音/浊辅音结尾", "前舌母音詞幹 + 母音／濁子音結尾", "Front-vowel stem ending in a vowel or voiced consonant", "前舌母音語幹＋母音または有声子音末", "ئىنچىكە سوزۇق تاۋۇشلۇق، سوزۇق ياكى جاراڭلىق ئۈزۈك تاۋۇش بىلەن ئاياغلاشقان سۆز", "Inchike sozuq tawushluq, sozuq yaki jarangliq üzük tawush bilen ayaghlashqan söz"),
                    "ئۆيگە", "öyge",
                    m6("回家/到家里", "回家／到家裡", "to home", "家へ", "ئۆيگە", "öyge"),
                ),
                v(
                    "-قا", "-qa",
                    m6("后舌元音词干 + 清辅音 (پ ت چ خ س ش ف ق ك ھ) 结尾", "後舌母音詞幹 + 清子音 (پ ت چ خ س ش ف ق ك ھ) 結尾", "Back-vowel stem ending in a voiceless consonant", "後舌母音語幹＋無声子音末", "قېلىن سوزۇق تاۋۇشلۇق، جاراڭسىز ئۈزۈك تاۋۇش بىلەن ئاياغلاشقان سۆز", "Qélin sozuq tawushluq, jarangsiz üzük tawush bilen ayaghlashqan söz"),
                    "قىشقا", "qishqa",
                    m6("到冬天", "到冬天", "for/until winter", "冬に向けて", "قىشقا", "qishqa"),
                ),
                v(
                    "-كە", "-ke",
                    m6("前舌元音词干 + 清辅音 (پ ت چ خ س ش ف ق ك ھ) 结尾", "前舌母音詞幹 + 清子音 (پ ت چ خ س ش ف ق ك ھ) 結尾", "Front-vowel stem ending in a voiceless consonant", "前舌母音語幹＋無声子音末", "ئىنچىكە سوزۇق تاۋۇشلۇق، جاراڭسىز ئۈزۈك تاۋۇش بىلەن ئاياغلاشقان سۆز", "Inchike sozuq tawushluq, jarangsiz üzük tawush bilen ayaghlashqan söz"),
                    "مەكتەپكە", "mektepke",
                    m6("去学校", "去學校", "to school", "学校へ", "مەكتەپكە", "mektepke"),
                ),
            ),
            arabicForms = listOf("غا", "گە", "قا", "كە"),
            latinForms = listOf("gha", "ge", "qa", "ke"),
            keywords = listOf("与格", "與格", "向格", "方向格", "dative", "يۆنىلىش كېلىش", "يۆنىلىش", "yonilish kelish", "yönilish kélish"),
        ),
        AffixGuide(
            id = "case_loc",
            role = MorphemeRole.CASE,
            shortName = m6(
                "位格 / 处格 (-دا / -دە / -تا / -تە)",
                "位格／處格 (-دا / -دە / -تا / -تە)",
                "Locative Case (-da / -de / -ta / -te)",
                "位格・処格 (-دا / -دە / -تا / -تە)",
                "ئورۇن كېلىش (-دا / -دە / -تا / -تە)",
                "Orun kélish (-da / -de / -ta / -te)",
            ),
            summary = m6(
                "表示动作或事物所处的空间位置、时间点或方式（“在……里/上/时”）。",
                "表示動作或事物所處的空間位置、時間點或方式（「在……裡／上／時」）。",
                "Indicates location, time point, or state (“in / at / on”).",
                "場所・時間・状態（「〜で、〜に」）を表します。",
                "ئىش-ھەرىكەت ياكى نەرسىنىڭ ئورنى، ۋاقتى ياكى ھالىتىنى بىلدۈرىدۇ.",
                "Ish-hereket yaki nersining orni, waqti yaki halitini bildüridu.",
            ),
            harmonyNote = m6(
                "同时遵守元音前后和谐与清浊同化：后舌用 -دا/-تا，前舌用 -دە/-تە；浊辅音或元音后用 د，清辅音后清化为 ت。",
                "同時遵守母音前後和諧與清濁同化：後舌用 -دا/-تا，前舌用 -دە/-تە；濁子音或母音後用 د，清子音後清化為 ت。",
                "Back stems take -da/-ta, front stems take -de/-te; voiceless final consonants trigger devoicing to -ta/-te.",
                "後舌母音は -دا/-تا、前舌母音は -دە/-تە。無声子音末では -تا/-تە に無声化します。",
                "قېلىن سۆزلەرگە -دا/-تا، ئىنچىكە سۆزلەرگە -دە/-تە؛ جاراڭسىز ئۈزۈك تاۋۇش كەينىدە ت غا ئۆزگىرىدۇ.",
                "Qélin sözlerge -da/-ta, inchike sözlerge -de/-te; jarangsiz üzük tawush keynide t gha özgiridu.",
            ),
            usageScenarios = l6(
                listOf("位置：ئۆيدە ئولتۇرىدۇ（在家里坐着）", "时间：كۈزدە ئانار پىشىدۇ（秋天石榴成熟）", "工具/状态：ئۇيغۇرچىدا（用维吾尔语）"),
                listOf("位置：ئۆيدە ئولتۇرىدۇ（在家裡坐著）", "時間：كۈزدە ئانار پىشىدۇ（秋天石榴成熟）", "工具／狀態：ئۇيغۇرچىدا（用維吾爾語）"),
                listOf("Location: öyde olturidu (sits at home)", "Time: küzde anar pishidu (pomegranates ripen in autumn)", "State/medium: uyghurchida (in Uyghur)"),
                listOf("場所：ئۆيدە ئولتۇرىدۇ（家に座っている）", "時間：كۈزدە ئانار پىشىدۇ（秋にザクロが熟す）", "手段・状態：ئۇيغۇرچىدا（ウイグル語で）"),
                listOf("ئورۇن: ئۆيدە ئولتۇرىدۇ", "ۋاقىت: كۈزدە ئانار پىشىدۇ", "ھالەت: ئۇيغۇرچىدا"),
                listOf("Orun: öyde olturidu", "Waqit: küzde anar pishidu", "Halet: uyghurchida"),
            ),
            variants = listOf(
                v("-دا", "-da", m6("后舌元音 + 元音/浊辅音", "後舌母音 + 母音／濁子音", "Back vowel + vowel/voiced consonant", "後舌母音＋母音／有声子音", "قېلىن + سوزۇق/جاراڭلىق", "Qélin + sozuq/jarangliq"), "بازاردا", "bazarda", m6("在巴扎/市场里", "在巴扎／市場裡", "at the market", "市場で", "بازاردا", "bazarda")),
                v("-دە", "-de", m6("前舌元音 + 元音/浊辅音", "前舌母音 + 母音／濁子音", "Front vowel + vowel/voiced consonant", "前舌母音＋母音／有声子音", "ئىنچىكە + سوزۇق/جاراڭلىق", "Inchike + sozuq/jarangliq"), "ئۆيدە", "öyde", m6("在家里", "在家裡", "at home", "家で", "ئۆيدە", "öyde")),
                v("-تا", "-ta", m6("后舌元音 + 清辅音", "後舌母音 + 清子音", "Back vowel + voiceless consonant", "後舌母音＋無声子音", "قېلىن + جاراڭسىز", "Qélin + jarangsiz"), "تاشتا", "tashta", m6("在石头上", "在石頭上", "on the stone", "石の上で", "تاشتا", "tashta")),
                v("-تە", "-te", m6("前舌元音 + 清辅音", "前舌母音 + 清子音", "Front vowel + voiceless consonant", "前舌母音＋無声子音", "ئىنچىكە + جاراڭسىز", "Inchike + jarangsiz"), "مەكتەپتە", "mektepte", m6("在学校里", "在學校裡", "at school", "学校で", "مەكتەپتە", "mektepte")),
            ),
            arabicForms = listOf("دا", "دە", "تا", "تە"),
            latinForms = listOf("da", "de", "ta", "te"),
            keywords = listOf("位格", "处格", "處格", "locative", "ئورۇن كېلىش", "ئورۇن", "orun kelish", "orun kélish"),
        ),
        AffixGuide(
            id = "case_abl",
            role = MorphemeRole.CASE,
            shortName = m6(
                "从格 / 离格 (-دىن / -تىن)",
                "從格／離格 (-دىن / -تىن)",
                "Ablative Case (-din / -tin)",
                "奪格・離格 (-دىن / -تىن)",
                "چىقىش كېلىش (-دىن / -تىن)",
                "Chiqish kélish (-din / -tin)",
            ),
            summary = m6(
                "表示动作的起点、来源、材质或比较基准（“从……、由……、比……”）。",
                "表示動作的起點、來源、材質或比較基準（「從……、由……、比……」）。",
                "Marks origin, separation, material, or standard of comparison (“from / out of / than”).",
                "起点・由来・材料・比較の基準（「〜から、〜より」）を表します。",
                "ھەرىكەتنىڭ باشلىنىش نۇقتىسى، مەنبەسى، ماتېرىيالى ياكى سېلىشتۇرۇش ئۆلچىمىنى بىلدۈرىدۇ.",
                "Hereketning bashlinish nuqtisi, menbesi, matériyali yaki sélishturush ölchimini bildüridu.",
            ),
            harmonyNote = m6(
                "元音固定为中性 ى，仅遵守清浊辅音同化：浊辅音/元音后用 -دىن，清辅音后用 -تىن。",
                "母音固定為中性 ى，僅遵守清濁子音同化：濁子音／母音後用 -دىن，清子音後用 -تىن。",
                "The vowel is invariant neutral i; only voicing alternates (-din after vowels/voiced consonants, -tin after voiceless consonants).",
                "母音は中性 ى に固定され、有声・無声のみ交代します（有声・母音後は -دىن、無声後は -تىن）。",
                "سوزۇق تاۋۇشى ھەمىشە «ى» بولىدۇ؛ جاراڭلىق/سوزۇق كەينىدە -دىن، جاراڭسىز كەينىدە -تىن قوشۇلىدۇ.",
                "Sozuq tawushi hemishe «i» bolidu; jarangliq/sozuq keynide -din, jarangsiz keynide -tin qoshulidu.",
            ),
            usageScenarios = l6(
                listOf("起点/来源：ئۈرۈمچىدىن كەلدىم（我从乌鲁木齐来）", "比较：ئۇنىڭدىن چوڭ（比他大）", "材质：ياغاچتىن ياسالغان（用木头做的）"),
                listOf("起點／來源：ئۈرۈمچىدىن كەلدىم（我從烏魯木齊來）", "比較：ئۇنىڭدىن چوڭ（比他大）", "材質：ياغاچتىن ياسالغان（用木頭做的）"),
                listOf("Origin: Ürümchidin keldim (I came from Ürümqi)", "Comparison: uningdin chong (older/bigger than him)", "Material: yaghachtin yasalghan (made of wood)"),
                listOf("起点：ئۈرۈمچىدىن كەلدىم（ウルムチから来た）", "比較：ئۇنىڭدىن چوڭ（彼より大きい）", "材料：ياغاچتىن ياسالغان（木で作られた）"),
                listOf("مەنبە: ئۈرۈمچىدىن كەلدىم", "سېلىشتۇرۇش: ئۇنىڭدىن چوڭ", "ماتېرىيال: ياغاچتىن ياسالغان"),
                listOf("Menbe: Ürümchidin keldim", "Sélishturush: uningdin chong", "Matériyal: yaghachtin yasalghan"),
            ),
            variants = listOf(
                v("-دىن", "-din", m6("元音或浊辅音结尾", "母音或濁子音結尾", "After vowels or voiced consonants", "母音・有声子音の後", "سوزۇق ياكى جاراڭلىق تاۋۇش كەينىدە", "Sozuq yaki jarangliq tawush keynide"), "ئۆيدىن", "öydin", m6("从家里", "從家裡", "from home", "家から", "ئۆيدىن", "öydin")),
                v("-تىن", "-tin", m6("清辅音结尾", "清子音結尾", "After voiceless consonants", "無声子音の後", "جاراڭسىز ئۈزۈك تاۋۇش كەينىدە", "Jarangsiz üzük tawush keynide"), "مەكتەپتىن", "mekteptin", m6("从学校", "從學校", "from school", "学校から", "مەكتەپتىن", "mekteptin")),
            ),
            arabicForms = listOf("دىن", "تىن"),
            latinForms = listOf("din", "tin"),
            keywords = listOf("从格", "從格", "离格", "離格", "夺格", "奪格", "ablative", "چىقىش كېلىش", "چىقىش", "chiqish kelish", "chiqish kélish"),
        ),
        AffixGuide(
            id = "case_locqual",
            role = MorphemeRole.CASE,
            shortName = m6(
                "处所定语后缀 (-دىكى / -تىكى)",
                "處所定語後綴 (-دىكى / -تىكى)",
                "Locative-Adjectival (-diki / -tiki)",
                "場所形容詞化 (-دىكى / -تىكى)",
                "ئورۇن-سۈپەت قوشۇمچىسى (-دىكى / -تىكى)",
                "Orun-süpet qoshumchisi (-diki / -tiki)",
            ),
            summary = m6(
                "把地点或时间词转为定语修饰名词，意为“在……里面的/……时的”。",
                "把地點或時間詞轉為定語修飾名詞，意為「在……裡面的／……時的」。",
                "Turns a location or time noun into a modifier (“located in / from / at”).",
                "場所や時間を表す名詞を連体修飾語（「〜にある、〜の」）に変えます。",
                "ئورۇن ياكى ۋاقىت سۆزلىرىنى سۈپەت (ئېنىقلىغۇچى) غا ئايلاندۇرىدۇ.",
                "Orun yaki waqit sözlirini süpet (éniqlighuchi) gha aylanduridu.",
            ),
            harmonyNote = m6(
                "由位格 + 形容词化 -كى 融合而成，仅清浊交替：浊辅音/元音后 -دىكى，清辅音后 -تىكى。",
                "由位格 + 形容詞化 -كى 融合而成，僅清濁交替：濁子音／母音後 -دىكى，清子音後 -تىكى。",
                "Voicing-conditioned only: -diki after vowels/voiced consonants, -tiki after voiceless consonants.",
                "無声・有声のみ交代します（有声・母音後は -دىكى、無声後は -تىكى）。",
                "جاراڭلىق/سوزۇق كەينىدە -دىكى، جاراڭسىز كەينىدە -تىكى بولىدۇ.",
                "Jarangliq/sozuq keynide -diki, jarangsiz keynide -tiki bolidu.",
            ),
            usageScenarios = l6(
                listOf("修饰地点：ئۆيدىكى كىتاب（家里的书）", "修饰时间：بۈگۈنكى/باھاردىكى ھاۋا（春天的天气）"),
                listOf("修飾地點：ئۆيدىكى كىتاب（家裡的書）", "修飾時間：باھاردىكى ھاۋا（春天的天氣）"),
                listOf("Location modifier: öydiki kitab (the book at home)", "Time modifier: bahardiki hawa (spring weather)"),
                listOf("場所修飾：ئۆيدىكى كىتاب（家にある本）", "時間修飾：باھاردىكى ھاۋا（春の天気）"),
                listOf("ئورۇن ئېنىقلىغۇچى: ئۆيدىكى كىتاب", "ۋاقىت ئېنىقلىغۇچى: باھاردىكى ھاۋا"),
                listOf("Orun éniqlighuchi: öydiki kitab", "Waqit éniqlighuchi: bahardiki hawa"),
            ),
            variants = listOf(
                v("-دىكى", "-diki", m6("元音或浊辅音后", "母音或濁子音後", "After vowels/voiced consonants", "母音・有声子音の後", "سوزۇق/جاراڭلىق كەينىدە", "Sozuq/jarangliq keynide"), "ئۆيدىكى", "öydiki", m6("家里的", "家裡的", "in the house", "家にある", "ئۆيدىكى", "öydiki")),
                v("-تىكى", "-tiki", m6("清辅音后", "清子音後", "After voiceless consonants", "無声子音の後", "جاراڭسىز كەينىدە", "Jarangsiz keynide"), "مەكتەپتىكى", "mekteptiki", m6("学校里的", "學校裡的", "at the school", "学校にある", "مەكتەپتىكى", "mekteptiki")),
            ),
            arabicForms = listOf("دىكى", "تىكى"),
            latinForms = listOf("diki", "tiki"),
            keywords = listOf("处所定语", "處所定語", "locative adjectival", "diki", "tiki", "ئورۇن-سۈپەت", "場所形容詞"),
        ),
        AffixGuide(
            id = "case_lim",
            role = MorphemeRole.CASE,
            shortName = m6(
                "限格 (-غىچە / -گىچە / -قىچە / -كىچە)",
                "限格 (-غىچە / -گىچە / -قىچە / -كىچە)",
                "Limitative Case (-ghiche / -giche / -qiche / -kiche)",
                "限界格 (-غىچە / -گىچە / -قىچە / -كىچە)",
                "چەك كېلىش (-غىچە / -گىچە / -قىچە / -كىچە)",
                "Chek kélish (-ghiche / -giche / -qiche / -kiche)",
            ),
            summary = m6(
                "表示时间、空间或程度的终点（“直到……、一直到……”）。",
                "表示時間、空間或程度的終點（「直到……、一直到……」）。",
                "Marks an endpoint in time, space, or degree (“until / up to / as far as”).",
                "時間・空間・程度の到達限界（「〜まで」）を表します。",
                "ۋاقىت، ماكان ياكى دەرىجىنىڭ چېكىنى بىلدۈرىدۇ.",
                "Waqit, makan yaki derijining chékini bildüridu.",
            ),
            harmonyNote = m6(
                "与格四变体规律一致：后舌选 غ/ق，前舌选 گ/ك；清辅音后清化为 ق/ك。",
                "與格四變體規律一致：後舌選 غ/ق，前舌選 گ/ك；清子音後清化為 ق/ك。",
                "Same 4-way alternation as the dative: back -ghiche/-qiche, front -giche/-kiche; voiceless consonants trigger q/k.",
                "与格と同じ4通りの交替規則です（後舌 -غىچە/-قىچە、前舌 -گىچە/-كىچە）。",
                "يۆنىلىش كېلىشتەك قېلىن/ئىنچىكە ۋە جاراڭلىق/جاراڭسىزغا ئاساسەن تۆت شەكىلگە بۆلۈنىدۇ.",
                "Yönilish kélishtek qélin/inchike we jarangliq/jarangsizgha asasen töt shekilge bölünidu.",
            ),
            usageScenarios = l6(
                listOf("时间终点：ئەتە ئاخشامغىچە（直到明晚）", "空间终点：ئۆيگىچە ماڭدى（一路走到家）"),
                listOf("時間終點：ئەتە ئاخشامغىچە（直到明晚）", "空間終點：ئۆيگىچە ماڭدى（一路走到家）"),
                listOf("Time limit: axshamghiche (until evening)", "Spatial limit: öygiche (as far as home)"),
                listOf("時間の限界：ئاخشامغىچە（夕方まで）", "空間の限界：ئۆيگىچە（家まで）"),
                listOf("ۋاقىت چېكى: ئاخشامغىچە", "ماكان چېكى: ئۆيگىچە"),
                listOf("Waqit chéki: axshamghiche", "Makan chéki: öygiche"),
            ),
            variants = listOf(
                v("-غىچە", "-ghiche", m6("后舌 + 元音/浊辅音", "後舌 + 母音／濁子音", "Back + vowel/voiced", "後舌＋母音／有声", "قېلىن + جاراڭلىق", "Qélin + jarangliq"), "ئاخشامغىچە", "axshamghiche", m6("直到傍晚", "直到傍晚", "until evening", "夕方まで", "ئاخشامغىچە", "axshamghiche")),
                v("-گىچە", "-giche", m6("前舌 + 元音/浊辅音", "前舌 + 母音／濁子音", "Front + vowel/voiced", "前舌＋母音／有声", "ئىنچىكە + جاراڭلىق", "Inchike + jarangliq"), "ئۆيگىچە", "öygiche", m6("直到家", "直到家", "up to home", "家まで", "ئۆيگىچە", "öygiche")),
                v("-قىچە", "-qiche", m6("后舌 + 清辅音", "後舌 + 清子音", "Back + voiceless", "後舌＋無声", "قېلىن + جاراڭسىز", "Qélin + jarangsiz"), "ياشقىچە", "yashqiche", m6("直到……岁", "直到……歲", "up to age", "歳まで", "ياشقىچە", "yashqiche")),
                v("-كىچە", "-kiche", m6("前舌 + 清辅音", "前舌 + 清子音", "Front + voiceless", "前舌＋無声", "ئىنچىكە + جاراڭسىز", "Inchike + jarangsiz"), "كەچكىچە", "kechkiche", m6("直到天黑", "直到天黑", "until nightfall", "夜まで", "كەچكىچە", "kechkiche")),
            ),
            arabicForms = listOf("غىچە", "گىچە", "قىچە", "كىچە"),
            latinForms = listOf("ghiche", "giche", "qiche", "kiche"),
            keywords = listOf("限格", "限界格", "limitative", "until", "چەك كېلىش", "chek kelish", "chek kélish"),
        ),
        AffixGuide(
            id = "case_sim",
            role = MorphemeRole.CASE,
            shortName = m6(
                "比拟格 / 似格 (-دەك / -تەك)",
                "比擬格／似格 (-دەك / -تەك)",
                "Similative (-dek / -tek)",
                "類似格 (-دەك / -تەك)",
                "ئوخشىتىش قوشۇمچىسى (-دەك / -تەك)",
                "Oxshitish qoshumchisi (-dek / -tek)",
            ),
            summary = m6(
                "表示相似或比喻，意为“像……一样、如同……”。",
                "表示相似或比喻，意為「像……一樣、如同……」。",
                "Expresses resemblance or simile (“like / as ... as”).",
                "類似・比喩（「〜のように」）を表します。",
                "ئوخشىتىش ۋە قىياس قىلىشنى بىلدۈرىدۇ.",
                "Oxshitish we qiyas qilishni bildüridu.",
            ),
            harmonyNote = m6(
                "元音固定为 ە，按清浊辅音交替：浊辅音/元音后 -دەك，清辅音后 -تەك。",
                "母音固定為 ە，按清濁子音交替：濁子音／母音後 -دەك，清子音後 -تەك。",
                "Fixed front vowel e; voicing alternates (-dek after vowels/voiced, -tek after voiceless).",
                "母音は ە 固定で、有声・無声のみ交代します。",
                "جاراڭلىق/سوزۇق كەينىدە -دەك، جاراڭسىز كەينىدە -تەك قوشۇلىدۇ.",
                "Jarangliq/sozuq keynide -dek, jarangsiz keynide -tek qoshulidu.",
            ),
            usageScenarios = l6(
                listOf("比喻形容：سۇدەك سۈزۈك（像水一样清澈）", "程度强调：ئاتتەك يۈگۈردى（像马一样奔跑）"),
                listOf("比喻形容：سۇدەك سۈزۈك（像水一樣清澈）", "程度強調：ئاتتەك يۈگۈردى（像馬一樣奔跑）"),
                listOf("Simile: sudek süzük (clear as water)", "Comparison: attek (like a horse)"),
                listOf("比喩：سۇدەك سۈزۈك（水のように澄んでいる）", "程度：ئاتتەك يۈگۈردى（馬のように走った）"),
                listOf("ئوخشىتىش: سۇدەك سۈزۈك", "تەكىتلەش: ئاتتەك يۈگۈردى"),
                listOf("Oxshitish: sudek süzük", "Tekitlesh: attek yügürdi"),
            ),
            variants = listOf(
                v("-دەك", "-dek", m6("元音或浊辅音后", "母音或濁子音後", "After vowels/voiced consonants", "母音・有声子音後", "سوزۇق/جاراڭلىق كەينىدە", "Sozuq/jarangliq keynide"), "سۇدەك", "sudek", m6("像水一样", "像水一樣", "like water", "水のように", "سۇدەك", "sudek")),
                v("-تەك", "-tek", m6("清辅音后", "清子音後", "After voiceless consonants", "無声子音後", "جاراڭسىز كەينىدە", "Jarangsiz keynide"), "ئاتتەك", "attek", m6("像马一样", "像馬一樣", "like a horse", "馬のように", "ئاتتەك", "attek")),
            ),
            arabicForms = listOf("دەك", "تەك"),
            latinForms = listOf("dek", "tek"),
            keywords = listOf("比拟", "比擬", "似格", "similative", "類似", "ئوخشىتىش", "oxshitish"),
        ),
        AffixGuide(
            id = "case_equ",
            role = MorphemeRole.CASE,
            shortName = m6(
                "等格 / 语言方式后缀 (-چە)",
                "等格／語言方式後綴 (-چە)",
                "Equative / Language Suffix (-che)",
                "等格・言語接尾辞 (-چە)",
                "تەڭلەشتۈرۈش / تىل قوشۇمچىسى (-چە)",
                "Tengleshtürüsh / til qoshumchisi (-che)",
            ),
            summary = m6(
                "表示“像……那样/按照……方式”，或接在民族/国名后表示对应语言（如 ئۇيغۇرچە 维吾尔语）。",
                "表示「像……那樣／按照……方式」，或接在民族／國名後表示對應語言（如 ئۇيغۇرچە 維吾爾語）。",
                "Means “in the manner/style of” or forms language names (e.g. uyghurche = Uyghur language).",
                "「〜風に・〜式に」を表し、民族名・国名に付くと言語名（例：ئۇيغۇرچە ＝ ウイグル語）になります。",
                "بىرەر ئۇسۇل، قىياس ياكى تىل نامىنى بىلدۈرىدۇ (مەسىلەن: ئۇيغۇرچە).",
                "Birer usul, qiyas yaki til namini bildüridu (mesilen: uyghurche).",
            ),
            harmonyNote = m6(
                "固定单一形式 -چە，无元音和谐或清浊交替。",
                "固定單一形式 -چە，無母音和諧或清濁交替。",
                "Single invariant form -che.",
                "変化しない単一形 -چە です。",
                "بىر خىل -چە شەكلىدە قوشۇلىدۇ.",
                "Bir xil -che sheklide qoshulidu.",
            ),
            usageScenarios = l6(
                listOf("构成语言名：ئۇيغۇرچە（维语）、خەنزۇچە（汉语）、ياپونچە（日语）", "方式/按某人观点：مېنىڭچە（依我看）"),
                listOf("構成語言名：ئۇيغۇرچە（維語）、خەنزۇچە（漢語）、ياپونچە（日語）", "方式／按某人觀點：مېنىڭچە（依我看）"),
                listOf("Language names: uyghurche, xenzuche, yaponche", "Viewpoint/manner: méningche (in my opinion)"),
                listOf("言語名：ئۇيغۇرچە、خەنزۇچە、ياپونچە", "観点・方式：مېنىڭچە（私見では）"),
                listOf("تىل نامى: ئۇيغۇرچە، خەنزۇچە", "كۆز قاراش: مېنىڭچە"),
                listOf("Til nami: uyghurche, xenzuche", "Köz qarash: méningche"),
            ),
            variants = listOf(
                v("-چە", "-che", m6("接于所有名词/民族名/属格代词后", "接於所有名詞／民族名／屬格代詞後", "Attaches invariantly", "不変形で接続", "بىر خىل ئۇلىنىدۇ", "Bir xil ulinidu"), "ئۇيغۇرچە", "uyghurche", m6("维吾尔语", "維吾爾語", "Uyghur (language)", "ウイグル語", "ئۇيغۇرچە", "uyghurche")),
            ),
            arabicForms = listOf("چە"),
            latinForms = listOf("che"),
            keywords = listOf("等格", "equative", "语言后缀", "語言後綴", "تەڭلەشتۈرۈش", "uyghurche"),
        ),
        AffixGuide(
            id = "case_rep",
            role = MorphemeRole.CASE,
            shortName = m6(
                "所有代词化后缀 (-نىكى)",
                "所有代詞化後綴 (-نىكى)",
                "Representative / Belonging (-niki)",
                "所有代名詞化 (-نىكى)",
                "ئىگىلىك-تەۋەلىك قوشۇمچىسى (-نىكى)",
                "Igilik-tewelik qoshumchisi (-niki)",
            ),
            summary = m6(
                "相当于英语的“'s / mine / yours”独立物主代词，表示“属于……的东西/地方”。",
                "相當於英語的「's / mine / yours」獨立物主代詞，表示「屬於……的東西／地方」。",
                "Forms independent possessive pronouns/nouns (“the one belonging to ... / ...'s”).",
                "英語の mine / yours に相当する独立所有表現（「〜のもの、〜の家」）を作ります。",
                "«...غا تەۋە بولغان نەرسە / جاي» نى بىلدۈرىدۇ.",
                "«...gha tewe bolghan nerse / jay» ni bildüridu.",
            ),
            harmonyNote = m6(
                "固定单一形式 -نىكى；接在 مەن/سەن 后时变为 مېنىكى/سېنىكى。",
                "固定單一形式 -نىكى；接在 مەن/سەن 後時變為 مېنىكى/سېنىكى。",
                "Invariant suffix -niki; men/sen raise to méniki/séniki.",
                "単一形 -نىكى。مەن/سەن は مېنىكى/سېنىكى になります。",
                "بىر خىل -نىكى شەكلىدە كېلىدۇ.",
                "Bir xil -niki sheklide kélidu.",
            ),
            usageScenarios = l6(
                listOf("独立物主：بۇ كىتاب مېنىكى（这本书是我的）", "指代某人家：ئەلىنىكىگە باردىم（去了阿里家）"),
                listOf("獨立物主：بۇ كىتاب مېنىكى（這本書是我的）", "指代某人家：ئەلىنىكىگە باردىم（去了阿里家）"),
                listOf("Standalone possessive: bu kitab méniki (this book is mine)", "Someone's place: Eliniki (Ali's house)"),
                listOf("独立所有：بۇ كىتاب مېنىكى（この本は私のもの）", "宅・場所：ئەلىنىكىگە باردىم（アリさんの家へ行った）"),
                listOf("مۇستەقىل ئىگىلىك: بۇ كىتاب مېنىكى", "بىراۋنىڭ ئۆيى: ئەلىنىكى"),
                listOf("Musteqil igilik: bu kitab méniki", "Birawning öyi: Eliniki"),
            ),
            variants = listOf(
                v("-نىكى", "-niki", m6("统一形式", "統一形式", "Invariant form", "単一形", "بىر خىل", "Bir xil"), "مېنىكى", "méniki", m6("我的（东西）", "我的（東西）", "mine", "私のもの", "مېنىكى", "méniki")),
            ),
            arabicForms = listOf("نىكى"),
            latinForms = listOf("niki"),
            keywords = listOf("所有代词", "所有代詞", "representative", "belonging", "mine", "نىكى", "niki"),
        ),

        // ───────────────────── 2. NUMBER & POSSESSIVES (6) ─────────────────────
        AffixGuide(
            id = "plural",
            role = MorphemeRole.PLURAL,
            shortName = m6(
                "复数尾缀 (-لار / -لەر)",
                "複數尾綴 (-لار / -لەر)",
                "Plural (-lar / -ler)",
                "複数接尾辞 (-لار / -لەر)",
                "كۆپلۈك قوشۇمچىسى (-لار / -لەر)",
                "Köplük qoshumchisi (-lar / -ler)",
            ),
            summary = m6(
                "表示可数名词的复数（“们、多个”）。在现代维吾尔语中，数量词修饰名词时通常不再加复数尾缀（如 ئۈچ كىتاب）。",
                "表示可數名詞的複數（「們、多個」）。在現代維吾爾語中，數量詞修飾名詞時通常不再加複數尾綴（如 ئۈچ كىتاب）。",
                "Marks plural number on nouns. Usually omitted after explicit numerals (e.g., üch kitab = three books).",
                "名詞の複数を表します。数詞の後ろでは通常省略されます（例：ئۈچ كىتاب ＝ 3冊の本）。",
                "ئىسىملارنىڭ كۆپلۈكىنى بىلدۈرىدۇ. سان بىلەن كەلگەندە ئادەتتە ئىشلىتىلمەيدۇ.",
                "Isimlarning köplükini bildüridu. San bilen kelgende adette ishlitilmeydu.",
            ),
            harmonyNote = m6(
                "遵循前后元音和谐：后舌元音词接 -لار，前舌元音词接 -لەر；当后面继续接领属尾缀时，元音发生抬高变体 -لىر-（如 كىتابلار + -ىم → كىتابلىرىم）。",
                "遵循前後母音和諧：後舌母音詞接 -لار，前舌母音詞接 -لەر；當後面繼續接領屬尾綴時，母音發生抬高變體 -لىر-（如 كىتابلار + -ىم → كىتابلىرىم）。",
                "Back stems take -lar, front stems take -ler. When followed by a possessive suffix, the vowel raises to -lir- (kitablar + -im → kitablirim).",
                "後舌母音語幹には -لار、前舌母音語幹には -لەر。所有接尾辞が続く場合は -لىر- に上昇します。",
                "قېلىن سوزۇق تاۋۇشقا -لار، ئىنچىكە سوزۇق تاۋۇشقا -لەر؛ تەۋەلىك قوشۇمچىسى كەينىدە -لىر- غا ئۆزگىرىدۇ.",
                "Qélin sozuq tawushqa -lar, inchike sozuq tawushqa -ler; tewelik qoshumchisi keynide -lir- gha özgiridu.",
            ),
            usageScenarios = l6(
                listOf("普通名词复数：ئانارلار（石榴们）", "接领属抬高：كىتابلىرىم（我的书们）", "代词复数：بۇلار / شۇلار（这些/那些）"),
                listOf("普通名詞複數：ئانارلار（石榴們）", "接領屬抬高：كىتابلىرىم（我的書們）", "代詞複數：بۇلار / شۇلار（這些／那些）"),
                listOf("Noun plural: anarlar (pomegranates)", "Before possessive (raised): kitablirim (my books)", "Pronoun plural: bular / shular (these / those)"),
                listOf("名詞の複数：ئانارلار（ザクロ）", "所有形の前の上昇形：كىتابلىرىم（私の本たち）", "代名詞複数：بۇلار / شۇلار（これら／それら）"),
                listOf("ئىسىم كۆپلۈكى: ئانارلار", "تەۋەلىك ئالدىدا: كىتابلىرىم", "ئالماش كۆپلۈكى: بۇلار"),
                listOf("Isim köplüki: anarlar", "Tewelik aldida: kitablirim", "Almash köplüki: bular"),
            ),
            variants = listOf(
                v("-لار", "-lar", m6("后舌元音词干", "後舌母音詞幹", "Back-vowel stems", "後舌母音語幹", "قېلىن سوزۇق تاۋۇشلۇق سۆز", "Qélin sozuq tawushluq söz"), "ئانارلار", "anarlar", m6("石榴（复数）", "石榴（複數）", "pomegranates", "ザクロ（複数）", "ئانارلار", "anarlar")),
                v("-لەر", "-ler", m6("前舌元音词干", "前舌母音詞幹", "Front-vowel stems", "前舌母音語幹", "ئىنچىكە سوزۇق تاۋۇشلۇق سۆز", "Inchike sozuq tawushluq söz"), "ئۆيلەر", "öyler", m6("房屋（复数）", "房屋（複數）", "houses / homes", "家々", "ئۆيلەر", "öyler")),
                v("-لىر-", "-lir-", m6("接领属尾缀前的元音抬高形", "接領屬尾綴前的母音抬高形", "Vowel-raised form before possessives", "所有接尾辞の前の上昇形", "تەۋەلىك قوشۇمچىسى ئالدىدىكى ئۆزگەرگەن شەكلى", "Tewelik qoshumchisi aldidiki özgergen shekli"), "كىتابلىرىم", "kitablirim", m6("我的书（复数）", "我的書（複數）", "my books", "私の本たち", "كىتابلىرىم", "kitablirim")),
            ),
            arabicForms = listOf("لار", "لەر", "لىر"),
            latinForms = listOf("lar", "ler", "lir"),
            keywords = listOf("复数", "複數", "plural", "كۆپلۈك", "kopluk", "köplük", "複数"),
        ),
        AffixGuide(
            id = "poss_1sg",
            role = MorphemeRole.POSSESSIVE,
            shortName = m6(
                "第一人称单数领属 (-م / -ىم / -ۇم / -ۈم)",
                "第一人稱單數領屬 (-م / -ىم / -ۇم / -ۈم)",
                "1st Sg. Possessive (“my”)",
                "1人称単数所有（「私の」）",
                "1-شەخس بىرلىك تەۋەلىك (-م / -ىم / -ۇم / -ۈم)",
                "1-shexis birlik tewelik (-m / -im / -um / -üm)",
            ),
            summary = m6(
                "接在名词后表示“我的……”，常与属格 مېنىڭ 呼应（مېنىڭ ئۆيۈم）。",
                "接在名詞後表示「我的……」，常與屬格 مېنىڭ 呼應（مېنىڭ ئۆيۈم）。",
                "Marks possession by “I” (“my ...”), often paired with méning.",
                "名詞に付いて「私の〜」を表し、しばしば مېنىڭ と共起します。",
                "«مېنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ.",
                "«méning» dégen tewelikni bildüridu.",
            ),
            harmonyNote = m6(
                "同时遵守元音前后及圆唇和谐：元音结尾直接加 -م（词尾 ا/ە 常抬高为 ى）；辅音结尾展唇用 -ىم，后圆唇 (و/ۇ) 用 -ۇم，前圆唇 (ۆ/ۈ) 用 -ۈم。",
                "同時遵守母音前後及圓唇和諧：母音結尾直接加 -م（詞尾 ا/ە 常抬高為 ى）；子音結尾展唇用 -ىم，後圓唇 (و/ۇ) 用 -ۇم，前圓唇 (ۆ/ۈ) 用 -ۈم。",
                "Follows rounding harmony: vowel-final stems take -m; consonant-final stems take -im (unrounded), -um (back rounded), or -üm (front rounded).",
                "円唇調和に従います。母音末は -م、子音末は非円唇 -ىم、後舌円唇 -ۇم、前舌円唇 -ۈم です。",
                "سوزۇق بىلەن ئاياغلاشسا -م؛ ئۈزۈك بىلەن ئاياغلاشسا لەۋلەشمىگەندە -ىم، قېلىن لەۋلەشكەندە -ۇم، ئىنچىكە لەۋلەشكەندە -ۈم.",
                "Sozuq bilen ayaghlashsa -m; üzük bilen ayaghlashsa lewleshmigende -im, qélin lewleshkende -um, inchike lewleshkende -üm.",
            ),
            usageScenarios = l6(
                listOf("元音词尾：ئانا → ئانام（我的妈妈）", "圆唇词干：ئۆي → ئۆيۈم（我的家）", "常见搭配：مېنىڭ دوستۇم（我的朋友）"),
                listOf("母音詞尾：ئانا → ئانام（我的媽媽）", "圓唇詞幹：ئۆي → ئۆيۈم（我的家）", "常見搭配：مېنىڭ دوستۇم（我的朋友）"),
                listOf("Vowel-final: ana → anam (my mother)", "Rounded stem: öy → öyüm (my home)", "Paired: méning dostum (my friend)"),
                listOf("母音末：ئانا → ئانام（私の母）", "円唇語幹：ئۆي → ئۆيۈم（私の家）", "共起：مېنىڭ دوستۇم（私の友だち）"),
                listOf("ئانام (مېنىڭ ئانام)", "ئۆيۈم", "دوستۇم"),
                listOf("anam (méning anam)", "öyüm", "dostum"),
            ),
            variants = listOf(
                v("-م", "-m", m6("元音结尾词干", "母音結尾詞幹", "Vowel-final stems", "母音末語幹", "سوزۇق تاۋۇش بىلەن ئاياغلاشقان", "Sozuq tawush bilen ayaghlashqan"), "ئانام", "anam", m6("我的妈妈", "我的媽媽", "my mother", "私の母", "ئانام", "anam")),
                v("-ىم", "-im", m6("展唇辅音结尾", "展唇子音結尾", "Unrounded consonant-final", "非円唇子音末", "لەۋلەشمىگەن ئۈزۈك كەينىدە", "Lewleshmigen üzük keynide"), "ئىسمىم", "ismim", m6("我的名字", "我的名字", "my name", "私の名前", "ئىسمىم", "ismim")),
                v("-ۇم", "-um", m6("后圆唇 (و/ۇ) 辅音结尾", "後圓唇 (و/ۇ) 子音結尾", "Back-rounded consonant-final", "後舌円唇子音末", "قېلىن لەۋلەشكەن", "Qélin lewleshken"), "دوستۇم", "dostum", m6("我的朋友", "我的朋友", "my friend", "私の友だち", "دوستۇم", "dostum")),
                v("-ۈم", "-üm", m6("前圆唇 (ۆ/ۈ) 辅音结尾", "前圓唇 (ۆ/ۈ) 子音結尾", "Front-rounded consonant-final", "前舌円唇子音末", "ئىنچىكە لەۋلەشكەن", "Inchike lewleshken"), "ئۆيۈم", "öyüm", m6("我的家", "我的家", "my home", "私の家", "ئۆيۈم", "öyüm")),
            ),
            arabicForms = listOf("ىم", "ۇم", "ۈم", "م"),
            latinForms = listOf("im", "um", "üm", "m"),
            keywords = listOf("第一人称领属", "第一人稱領屬", "1st possessive", "my", "我的", "تەۋەلىك"),
        ),
        AffixGuide(
            id = "poss_2sg",
            role = MorphemeRole.POSSESSIVE,
            shortName = m6(
                "第二人称单数领属 (-ڭ / -ىڭ / -ۇڭ / -ۈڭ)",
                "第二人稱單數領屬 (-ڭ / -ىڭ / -ۇڭ / -ۈڭ)",
                "2nd Sg. Possessive (“your”)",
                "2人称単数所有（「あなたの」）",
                "2-شەخس بىرلىك تەۋەلىك (-ڭ / -ىڭ / -ۇڭ / -ۈڭ)",
                "2-shexis birlik tewelik (-ng / -ing / -ung / -üng)",
            ),
            summary = m6(
                "表示亲称单数领属（“你的……”）；尊称使用 -ىڭىز（“您的……”）。",
                "表示親稱單數領屬（「你的……」）；尊稱使用 -ىڭىز（「您的……」）。",
                "Marks informal singular possession (“your ...”). Polite singular uses -ingiz.",
                "親称単数の所有（「あなたの〜」）。敬称は -ىڭىز を使います。",
                "«سېنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ؛ ھۆرمەت شەكلى -ىڭىز بولىدۇ.",
                "«séning» dégen tewelikni bildüridu; hörmet shekli -ingiz bolidu.",
            ),
            harmonyNote = m6(
                "与第一人称领属遵循相同的圆唇和谐：元音末 -ڭ，展唇辅音末 -ىڭ，后圆唇 -ۇڭ，前圆唇 -ۈڭ。",
                "與第一人稱領屬遵循相同的圓唇和諧：母音末 -ڭ，展唇子音末 -ىڭ，後圓唇 -ۇڭ，前圓唇 -ۈڭ。",
                "Same rounding harmony as 1st person: -ng (vowel), -ing (unrounded), -ung (back rounded), -üng (front rounded).",
                "1人称と同様の円唇調和に従います。",
                "1-شەخس تەۋەلىك بىلەن ئوخشاش لەۋلىشىش ئاھاڭداشلىقىغا بويسۇنىدۇ.",
                "1-shexis tewelik bilen oxshash lewlishish ahangdashliqigha boysunidu.",
            ),
            usageScenarios = l6(
                listOf("亲称：ئۆيۈڭ（你的家）", "尊称：ئىسمىڭىز نېمە？（您叫什么名字？）"),
                listOf("親稱：ئۆيۈڭ（你的家）", "尊稱：ئىسمىڭىز نېمە？（您叫什麼名字？）"),
                listOf("Informal: öyüng (your home)", "Polite: ismingiz néme? (What is your name?)"),
                listOf("親称：ئۆيۈڭ（あなたの家）", "敬称：ئىسمىڭىز نېمە？（お名前は何ですか？）"),
                listOf("ئۆيۈڭ (سېنىڭ)", "ئىسمىڭىز (سىزنىڭ)"),
                listOf("öyüng (séning)", "ismingiz (sizning)"),
            ),
            variants = listOf(
                v("-ڭ", "-ng", m6("元音结尾", "母音結尾", "Vowel-final", "母音末", "سوزۇق بىلەن ئاياغلاشقان", "Sozuq bilen ayaghlashqan"), "ئاتاڭ", "atang", m6("你的父亲", "你的父親", "your father", "あなたのお父さん", "ئاتاڭ", "atang")),
                v("-ىڭ / -ۇڭ / -ۈڭ", "-ing / -ung / -üng", m6("辅音结尾按圆唇和谐", "子音結尾按圓唇和諧", "Consonant-final with rounding harmony", "子音末（円唇調和）", "ئۈزۈك تاۋۇش كەينىدە", "Üzük tawush keynide"), "ئۆيۈڭ", "öyüng", m6("你的家", "你的家", "your home", "あなたの家", "ئۆيۈڭ", "öyüng")),
                v("-ىڭىز", "-ingiz", m6("尊称（سىز）领属", "尊稱（سىز）領屬", "Polite possessive (siz)", "敬称所有（سىز）", "ھۆرمەت شەكلى (سىز)", "Hörmet shekli (siz)"), "ئىسمىڭىز", "ismingiz", m6("您的名字", "您的名字", "your name (polite)", "お名前", "ئىسمىڭىز", "ismingiz")),
            ),
            arabicForms = listOf("ىڭ", "ۇڭ", "ۈڭ", "ىڭىز", "ڭ"),
            latinForms = listOf("ing", "ung", "üng", "ingiz", "ng"),
            keywords = listOf("第二人称领属", "第二人稱領屬", "2nd possessive", "your", "你的", "ىڭىز", "ingiz"),
        ),
        AffixGuide(
            id = "poss_3",
            role = MorphemeRole.POSSESSIVE,
            shortName = m6(
                "第三人称领属 (-ى / -سى)",
                "第三人稱領屬 (-ى / -سى)",
                "3rd Person Possessive (-i / -si)",
                "3人称所有 (-ى / -سى)",
                "3-شەخس تەۋەلىك (-ى / -سى)",
                "3-shexis tewelik (-i / -si)",
            ),
            summary = m6(
                "表示“他的/她的/它的/他们的”，也是维吾尔语复合名词与“……之一”结构（如 بىرى）的核心标记。",
                "表示「他的／她的／它的／他們的」，也是維吾爾語複合名詞與「……之一」結構（如 بىرى）的核心標記。",
                "Marks 3rd person possession (“his/her/its/their”) and forms compounds and partitives like biri (“one of them”).",
                "「彼／彼女／それ／彼らの〜」を表し、複合名詞や「〜の一つ」（بىرى）にも不可欠な標識です。",
                "«ئۇنىڭ / ئۇلارنىڭ» تەۋەلىكىنى ۋە قىسىم-پۈتۈن بىرىكمىلىرىنى (مەسىلەن: بىرى) كۆرسىتىدۇ.",
                "«uning / ularning» tewelikini we qisim-pütün birikmilirini (mesilen: biri) körsitidu.",
            ),
            harmonyNote = m6(
                "辅音结尾接 -ى，元音结尾接 -سى（防元音相撞）。部分单音节词根发生元音抬高（如 باش → بېشى，تاش → تېشى，ئاغىز → ئاغزى）。",
                "子音結尾接 -ى，母音結尾接 -سى（防母音相撞）。部分單音節詞根發生母音抬高（如 باش → بېشى，تاش → تېشى，ئاغىز → ئاغزى）。",
                "Consonant-final stems take -i; vowel-final stems insert s and take -si. Many stems undergo vowel raising (bash → béshi) or syncope (aghiz → aghzi).",
                "子音末は -ى、母音末は -سى。一部の語幹は母音上昇（باش→بېشى）や中略（ئاغىز→ئاغزى）を起こします。",
                "ئۈزۈك كەينىدە -ى، سوزۇق كەينىدە -سى؛ بەزى سۆزلەردە تاۋۇش ئۆزگىرىشى (باش→بېشى، ئاغىز→ئاغزى) يۈز بېرىدۇ.",
                "Üzük keynide -i, sozuq keynide -si; bezi sözlerde tawush özgirishi (bash→béshi, aghiz→aghzi) yüz béridu.",
            ),
            usageScenarios = l6(
                listOf("属格搭配：بەش ئاناسىرنىڭ بىرى（五种元素之一）", "复合名词：ئۇيغۇر تىلى（维吾尔语）", "元音结尾：بالىسى（他的孩子）"),
                listOf("屬格搭配：بەش ئاناسىرنىڭ بىرى（五種元素之一）", "複合名詞：ئۇيغۇر تىلى（維吾爾語）", "母音結尾：بالىسى（他的孩子）"),
                listOf("With genitive: besh anasirning biri (one of the five elements)", "Compound noun: Uyghur tili (Uyghur language)", "Vowel-final stem: balisi (his/her child)"),
                listOf("属格と共起：بەش ئاناسىرنىڭ بىرى", "複合名詞：ئۇيغۇر تىلى（ウイグル語）", "母音末：بالىسى（その子）"),
                listOf("ئىگىلىك بىلەن: بەش ئاناسىرنىڭ بىرى", "ئىسىم بىرىكمىسى: ئۇيغۇر تىلى", "سوزۇق ئاخىرلىشىش: بالىسى"),
                listOf("Igilik bilen: besh anasirning biri", "Isim birikmisi: Uyghur tili", "Sozuq axirlashish: balisi"),
            ),
            variants = listOf(
                v("-ى", "-i", m6("辅音结尾词干", "子音結尾詞幹", "Consonant-final stems", "子音末語幹", "ئۈزۈك تاۋۇش بىلەن ئاياغلاشقان", "Üzük tawush bilen ayaghlashqan"), "بىرى", "biri", m6("其中之一", "其中之一", "one of them", "その一つ", "بىرى", "biri")),
                v("-سى", "-si", m6("元音结尾词干（词尾 ا/ە 常抬高为 ى）", "母音結尾詞幹（詞尾 ا/ە 常抬高為 ى）", "Vowel-final stems (final a/e raises to i)", "母音末語幹（語末 a/e は i に上昇）", "سوزۇق تاۋۇش بىلەن ئاياغلاشقان", "Sozuq tawush bilen ayaghlashqan"), "ئانىسى", "anisi", m6("他的母亲", "他的母親", "his/her mother", "その母", "ئانىسى", "anisi")),
            ),
            arabicForms = listOf("سى", "ى"),
            latinForms = listOf("si", "i"),
            keywords = listOf("第三人称领属", "第三人稱領屬", "3rd possessive", "his", "her", "its"),
        ),
        AffixGuide(
            id = "poss_1pl",
            role = MorphemeRole.POSSESSIVE,
            shortName = m6(
                "第一人称复数领属 (-مىز / -ىمىز / -ۇمىز / -ۈمىز)",
                "第一人稱複數領屬 (-مىز / -ىمىز / -ۇمىز / -ۈمىز)",
                "1st Pl. Possessive (“our”)",
                "1人称複数所有（「私たちの」）",
                "1-شەخس كۆپلۈك تەۋەلىك (-مىز / -ىمىز / -ۇمىز / -ۈمىز)",
                "1-shexis köplük tewelik (-miz / -imiz / -umiz / -ümiz)",
            ),
            summary = m6(
                "接在名词后表示“我们的……”。注意：接在动词现在时后则表示谓语人称“我们”（如 بارىمىز 我们去）。",
                "接在名詞後表示「我們的……」。注意：接在動詞現在時後則表示謂語人稱「我們」（如 بارىمىز 我們去）。",
                "Marks possession by “we” (“our ...”). On verbs it marks 1st-person plural subject (“we go”).",
                "名詞では「私たちの〜」、動詞では主語「私たちは」を表します。",
                "«بىزنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ.",
                "«bizning» dégen tewelikni bildüridu.",
            ),
            harmonyNote = m6(
                "圆唇和谐同第一人称单数：元音末 -مىز，展唇辅音末 -ىمىز，后圆唇 -ۇمىز，前圆唇 -ۈمىز。",
                "圓唇和諧同第一人稱單數：母音末 -مىز，展唇子音末 -ىمىز，後圓唇 -ۇمىز，前圓唇 -ۈمىز。",
                "Rounding harmony: -miz (vowel), -imiz (unrounded), -umiz (back rounded), -ümiz (front rounded).",
                "母音末 -مىز、子音末は円唇調和により -ىمىز / -ۇمىز / -ۈمىز となります。",
                "لەۋلىشىش ئاھاڭداشلىقىغا بويسۇنىدۇ.",
                "Lewlishish ahangdashliqigha boysunidu.",
            ),
            usageScenarios = l6(
                listOf("名词领属：ئۆيىمىز（我们的家）", "动词谓语：بىز بارىمىز（我们去）"),
                listOf("名詞領屬：ئۆيىمىز（我們的家）", "動詞謂語：بىز بارىمىز（我們去）"),
                listOf("Possessive: öyimiz (our home)", "Verb subject: biz barimiz (we go)"),
                listOf("所有：ئۆيىمىز（私たちの家）", "動詞主語：بىز بارىمىز（私たちは行く）"),
                listOf("تەۋەلىك: ئۆيىمىز", "پېئىل شەخس: بارىمىز"),
                listOf("Tewelik: öyimiz", "Pé’il shexis: barimiz"),
            ),
            variants = listOf(
                v("-مىز", "-miz", m6("元音结尾名词", "母音結尾名詞", "Vowel-final nouns", "母音末名詞", "سوزۇق ئاخىرلىشىش", "Sozuq axirlashish"), "ۋەتىنىمىز", "wetinimiz", m6("我们的家园/祖国", "我們的家園／祖國", "our homeland", "私たちの故郷", "ۋەتىنىمىز", "wetinimiz")),
                v("-ىمىز / -ۇمىز / -ۈمىز", "-imiz / -umiz / -ümiz", m6("辅音结尾按圆唇和谐", "子音結尾按圓唇和諧", "Consonant-final with rounding harmony", "子音末（円唇調和）", "ئۈزۈك تاۋۇش كەينىدە", "Üzük tawush keynide"), "ئۆيۈمىز", "öyümiz", m6("我们的家", "我們的家", "our home", "私たちの家", "ئۆيۈمىز", "öyümiz")),
            ),
            arabicForms = listOf("ىمىز", "ۇمىز", "ۈمىز", "مىز"),
            latinForms = listOf("imiz", "umiz", "ümiz", "miz"),
            keywords = listOf("第一人称复数", "第一人稱複數", "our", "we", "مىز", "imiz"),
        ),
        AffixGuide(
            id = "poss_2pl",
            role = MorphemeRole.POSSESSIVE,
            shortName = m6(
                "第二人称复数领属 (-ڭلار / -ىڭلار)",
                "第二人稱複數領屬 (-ڭلار / -ىڭلار)",
                "2nd Pl. Possessive (“your [pl.]”)",
                "2人称複数所有（「あなたたちの」）",
                "2-شەخس كۆپلۈك تەۋەلىك (-ڭلار / -ىڭلار)",
                "2-shexis köplük tewelik (-nglar / -inglar)",
            ),
            summary = m6(
                "表示“你们的……”，由第二人称单数 -ڭ 与复数 -لار 组合而成。",
                "表示「你們的……」，由第二人稱單數 -ڭ 與複數 -لار 組合而成。",
                "Marks plural possession (“your [pl.] ...”), combining 2nd-person -ng with plural -lar.",
                "複数の「あなたたちの〜」を表します。",
                "«سىلەرنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ.",
                "«silerning» dégen tewelikni bildüridu.",
            ),
            harmonyNote = m6(
                "元音结尾接 -ڭلار，辅音结尾按圆唇和谐接 -ىڭلار / -ۇڭلار / -ۈڭلار。",
                "母音結尾接 -ڭلار，子音結尾按圓唇和諧接 -ىڭلار / -ۇڭلار / -ۈڭلار。",
                "Vowel-final takes -nglar; consonant-final takes -inglar / -unglar / -ünglar.",
                "母音末は -ڭلار、子音末は円唇調和により -ىڭلار / -ۇڭلار / -ۈڭلار。",
                "سوزۇق كەينىدە -ڭلار، ئۈزۈك كەينىدە -ىڭلار/-ۇڭلار/-ۈڭلار.",
                "Sozuq keynide -nglar, üzük keynide -inglar/-unglar/-ünglar.",
            ),
            usageScenarios = l6(
                listOf("名词复数领属：كىتابىڭلار（你们的书）", "动词过去时复数：كەلدىڭلار（你们来了）"),
                listOf("名詞複數領屬：كىتابىڭلار（你們的書）", "動詞過去時複數：كەلدىڭلار（你們來了）"),
                listOf("Plural possessive: kitabinglar (your book)", "Past verb 2pl: keldinglar (you [pl.] came)"),
                listOf("所有：كىتابىڭلار（あなたたちの本）", "過去動詞：كەلدىڭلار（あなたたちは来た）"),
                listOf("تەۋەلىك: كىتابىڭلار", "ئۆتكەن زامان: كەلدىڭلار"),
                listOf("Tewelik: kitabinglar", "Ötken zaman: keldinglar"),
            ),
            variants = listOf(
                v("-ڭلار", "-nglar", m6("元音结尾", "母音結尾", "Vowel-final", "母音末", "سوزۇق كەينىدە", "Sozuq keynide"), "ئاناڭلار", "ananglar", m6("你们的母亲", "你們的母親", "your (pl.) mother", "あなたたちの母", "ئاناڭلار", "ananglar")),
                v("-ىڭلار", "-inglar", m6("辅音结尾（展唇）", "子音結尾（展唇）", "Consonant-final (unrounded)", "子音末（非円唇）", "ئۈزۈك كەينىدە", "Üzük keynide"), "كىتابىڭلار", "kitabinglar", m6("你们的书", "你們的書", "your (pl.) book", "あなたたちの本", "كىتابىڭلار", "kitabinglar")),
            ),
            arabicForms = listOf("ىڭلار", "ۇڭلار", "ۈڭلار", "ڭلار"),
            latinForms = listOf("inglar", "unglar", "ünglar", "nglar"),
            keywords = listOf("第二人称复数", "第二人稱複數", "ڭلار", "nglar", "inglar"),
        ),

        // ───────────────────── 3. VERBS / TENSE / MOOD / VOICE (12) ─────────────────────
        AffixGuide(
            id = "infinitive",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "动词不定式 (-ماق / -مەك)",
                "動詞不定式 (-ماق / -مەك)",
                "Infinitive (-maq / -mek)",
                "不定詞 (-ماق / -مەك)",
                "ھەرىكەت نامى (-ماق / -مەك)",
                "Hereket nami (-maq / -mek)",
            ),
            summary = m6(
                "维吾尔语动词在词典中的标准原形词尾（相当于英文 to do）。",
                "維吾爾語動詞在詞典中的標準原形詞尾（相當於英文 to do）。",
                "Citation/dictionary form of Uyghur verbs (equivalent to English “to do”).",
                "辞書の見出し形として使われる動詞の基本語尾です。",
                "لۇغەتتىكى پېئىلنىڭ ئەسلى باش شەكلى.",
                "Lughettiki pé’ilning esli bash shekli.",
            ),
            harmonyNote = m6(
                "遵循前后元音和谐：后舌元音词干接 -ماق，前舌元音词干接 -مەك。",
                "遵循前後母音和諧：後舌母音詞幹接 -ماق，前舌母音詞幹接 -مەك。",
                "Back stems take -maq; front stems take -mek.",
                "後舌母音語幹は -ماق、前舌母音語幹は -مەك です。",
                "قېلىن پېئىلغا -ماق، ئىنچىكە پېئىلغا -مەك قوشۇلىدۇ.",
                "Qélin pé’ilgha -maq, inchike pé’ilgha -mek qoshulidu.",
            ),
            usageScenarios = l6(
                listOf("词典查词原形：ئوقۇماق（读）、يازماق（写）、كەلمەك（来）", "表达意图/必要：بېرىش كېرەك / بارماقچى（打算去）"),
                listOf("詞典查詞原形：ئوقۇماق（讀）、يازماق（寫）、كەلمەك（來）", "表達意圖／必要：بارماقچى（打算去）"),
                listOf("Dictionary citation: oqumaq (to read), kelmek (to come)", "Intent construction: barmaqchi (intends to go)"),
                listOf("辞書見出し：ئوقۇماق（読む）、كەلمەك（来る）", "意図表現：بارماقچى（行くつもり）"),
                listOf("لۇغەت شەكلى: ئوقۇماق، كەلمەك", "مەقسەت: بارماقچى"),
                listOf("Lughet shekli: oqumaq, kelmek", "Meqset: barmaqchi"),
            ),
            variants = listOf(
                v("-ماق", "-maq", m6("后舌元音动词词干", "後舌母音動詞詞幹", "Back-vowel verb stems", "後舌母音動詞語幹", "قېلىن پېئىل", "Qélin pé’il"), "ئوقۇماق", "oqumaq", m6("读/学习", "讀／學習", "to read / study", "読む・学ぶ", "ئوقۇماق", "oqumaq")),
                v("-مەك", "-mek", m6("前舌元音动词词干", "前舌母音動詞詞幹", "Front-vowel verb stems", "前舌母音動詞語幹", "ئىنچىكە پېئىل", "Inchike pé’il"), "كەلمەك", "kelmek", m6("来", "來", "to come", "来る", "كەلمەك", "kelmek")),
            ),
            arabicForms = listOf("ماق", "مەك"),
            latinForms = listOf("maq", "mek"),
            keywords = listOf("不定式", "infinitive", "不定詞", "ھەرىكەت نامى", "动词原形", "動詞原形"),
        ),
        AffixGuide(
            id = "verbal_noun",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "动名词后缀 (-ىش / -ۇش / -ۈش / -ش)",
                "動名詞後綴 (-ىش / -ۇش / -ۈش / -ش)",
                "Verbal Noun (-ish / -ush / -üsh / -sh)",
                "動名詞 (-ىش / -ۇش / -ۈش / -ش)",
                "ئىسىمداش قوشۇمچىسى (-ىش / -ۇش / -ۈش / -ش)",
                "Isimdash qoshumchisi (-ish / -ush / -üsh / -sh)",
            ),
            summary = m6(
                "将动词词干转为名词（“做某事、……的行为”），之后可继续加格位或领属尾缀（如 ئۆگىنىشىم 我的学习）。",
                "將動詞詞幹轉為名詞（「做某事、……的行為」），之後可繼續加格位或領屬尾綴（如 ئۆگىنىشىم 我的學習）。",
                "Nominalizes a verb stem (“the act of doing”). Can take case and possessive endings afterward.",
                "動詞語幹を名詞化（「〜すること」）します。後ろに格や所有接尾辞を付けられます。",
                "پېئىلنى ئىسىمغا ئايلاندۇرىدۇ؛ كەينىگە كېلىش ياكى تەۋەلىك قوشۇمچىلىرى ئۇلىنىدۇ.",
                "Pé’ilni isimgha aylanduridu; keynige kélish yaki tewelik qoshumchiliri ulinidu.",
            ),
            harmonyNote = m6(
                "元音结尾加 -ش；辅音结尾按圆唇和谐：展唇 -ىش，后圆唇 -ۇش，前圆唇 -ۈش。",
                "母音結尾加 -ش；子音結尾按圓唇和諧：展唇 -ىش，後圓唇 -ۇش，前圓唇 -ۈش。",
                "Vowel-final takes -sh; consonant-final takes -ish (unrounded), -ush (back rounded), -üsh (front rounded).",
                "母音末は -ش、子音末は円唇調和で -ىش / -ۇش / -ۈش。",
                "سوزۇق كەينىدە -ش؛ ئۈزۈك كەينىدە -ىش / -ۇش / -ۈش.",
                "Sozuq keynide -sh; üzük keynide -ish / -ush / -üsh.",
            ),
            usageScenarios = l6(
                listOf("搭配 كېرەك（需要）：بېرىش كېرەك（需要去）", "作主语/宾语：ئوقۇش ياخشى ئىش（读书是好事）"),
                listOf("搭配 كېرەك（需要）：بېرىش كېرەك（需要去）", "作主語／受詞：ئوقۇش ياخشى ئىش（讀書是好事）"),
                listOf("With kérek: bérish kérek (need to go)", "Subject: oqush yaxshi ish (studying is good)"),
                listOf("كېرەك と共起：بېرىش كېرەك（行く必要がある）", "主語：ئوقۇش ياخشى ئىش（学ぶことは良いこと）"),
                listOf("«كېرەك» بىلەن: بېرىش كېرەك", "ئىگە: ئوقۇش ياخشى ئىش"),
                listOf("«kérek» bilen: bérish kérek", "Ige: oqush yaxshi ish"),
            ),
            variants = listOf(
                v("-ش", "-sh", m6("元音结尾动词干", "母音結尾動詞幹", "Vowel-final stem", "母音末語幹", "سوزۇق كەينىدە", "Sozuq keynide"), "ئوقۇش", "oqush", m6("阅读/学习", "閱讀／學習", "reading / studying", "読書・学習", "ئوقۇش", "oqush")),
                v("-ىش / -ۇش / -ۈش", "-ish / -ush / -üsh", m6("辅音结尾按圆唇和谐", "子音結尾按圓唇和諧", "Consonant-final with rounding harmony", "子音末（円唇調和）", "ئۈزۈك كەينىدە", "Üzük keynide"), "كېلىش", "kélish", m6("到来", "到來", "coming / arrival", "来ること", "كېلىش", "kélish")),
            ),
            arabicForms = listOf("ىش", "ۇش", "ۈش", "ش"),
            latinForms = listOf("ish", "ush", "üsh", "sh"),
            keywords = listOf("动名词", "動名詞", "verbal noun", "gerund", "ئىسىمداش"),
        ),
        AffixGuide(
            id = "neg",
            role = MorphemeRole.NEGATION,
            shortName = m6(
                "动词否定后缀 (-ما / -مە / -مى)",
                "動詞否定後綴 (-ما / -مە / -مى)",
                "Verbal Negation (-ma / -me / -mi)",
                "動詞否定 (-ما / -مە / -مى)",
                "ئىنكار قوشۇمچىسى (-ما / -مە / -مى)",
                "Inkar qoshumchisi (-ma / -me / -mi)",
            ),
            summary = m6(
                "接在动词词干之后、时态尾缀之前，表示“不、没有、别”。",
                "接在動詞詞幹之後、時態尾綴之前，表示「不、沒有、別」。",
                "Negates a verb stem (“not / did not / don't”), placed before tense/mood suffixes.",
                "動詞語幹と時制語尾の間に挿入され、否定（「〜ない・〜しなかった」）を表します。",
                "پېئىل ئۆزىكىدىن كېيىن، زامان قوشۇمچىسىدىن بۇرۇن كېلىپ ئىنكار مەنە بىلدۈرىدۇ.",
                "Pé’il özikidin kéyin, zaman qoshumchisidin burun kélip inkar mene bildüridu.",
            ),
            harmonyNote = m6(
                "后舌词干用 -ما，前舌词干用 -مە；在非重音开音节（如 -ىمەن/-ىپ/-ىش 前）元音 ا/ە 发生弱化抬高为 -مى-（如 بارمايمەن / كەلمىدى）。",
                "後舌詞幹用 -ما，前舌詞幹用 -مە；在非重音開音節（如 -ىمەن/-ىپ/-ىش 前）母音 ا/ە 發生弱化抬高為 -مى-（如 بارمايمەن / كەلمىدى）。",
                "Back stems use -ma, front stems use -me; in unstressed open syllables before endings like -di/-p, a/e raises to -mi- (kelmidi).",
                "後舌は -ما、前舌は -مە。非強勢開音節では -مى- に上昇します（例：كەلمىدى）。",
                "قېلىن پېئىلغا -ما، ئىنچىكە پېئىلغا -مە؛ ئاجىزلىشىش ئەھۋالىدا -مى- غا ئۆزگىرىدۇ.",
                "Qélin pé’ilgha -ma, inchike pé’ilgha -me; ajizlishish ehwalida -mi- gha özgiridu.",
            ),
            usageScenarios = l6(
                listOf("否定过去：كەلمىدى（没来）", "否定命令：بارما!（别去！）", "否定现在将来：يازمايمەن（我不写）"),
                listOf("否定過去：كەلمىدى（沒來）", "否定命令：بارما!（別去！）", "否定現在將來：يازمايمەن（我不寫）"),
                listOf("Negative past: kelmidi (did not come)", "Negative imperative: barma! (don't go!)", "Negative present-future: yazmaymen (I won't write)"),
                listOf("過去否定：كەلمىدى（来なかった）", "禁止：بارما!（行くな）", "現在否定：يازمايمەن（書かない）"),
                listOf("ئۆتكەن زامان ئىنكار: كەلمىدى", "بۇيرۇق ئىنكار: بارما!", "ھازىرقى ئىنكار: يازمايمەن"),
                listOf("Ötken zaman inkar: kelmidi", "Buyruq inkar: barma!", "Hazirqi inkar: yazmaymen"),
            ),
            variants = listOf(
                v("-ما", "-ma", m6("后舌词干", "後舌詞幹", "Back stems", "後舌語幹", "قېلىن پېئىل", "Qélin pé’il"), "بارما", "barma", m6("别去！", "別去！", "don't go!", "行くな", "بارما", "barma")),
                v("-مە", "-me", m6("前舌词干", "前舌詞幹", "Front stems", "前舌語幹", "ئىنچىكە پېئىل", "Inchike pé’il"), "كەلمە", "kelme", m6("别来！", "別來！", "don't come!", "来るな", "كەلمە", "kelme")),
                v("-مى-", "-mi-", m6("接 -دى/-تى/-پ/-ىش 等前抬高", "接 -دى/-تى/-پ/-ىش 等前抬高", "Raised before -di/-ti/-p/-ish", "-دى/-تى/-پ などの前で上昇", "ئاجىزلىشىپ «ى» غا ئۆزگەرگەن شەكلى", "Ajizliship «i» gha özgergen shekli"), "كەلمىدى", "kelmidi", m6("没来", "沒來", "did not come", "来なかった", "كەلمىدى", "kelmidi")),
            ),
            arabicForms = listOf("ما", "مە", "مى"),
            latinForms = listOf("ma", "me", "mi"),
            keywords = listOf("否定", "negation", "ئىنكار", "inkar", "negative"),
        ),
        AffixGuide(
            id = "tense_pres",
            role = MorphemeRole.TENSE,
            shortName = m6(
                "现在—将来时 (-ى / -ا / -ە / -ي)",
                "現在—將來時 (-ى / -ا / -ە / -ي)",
                "Present-Future Tense (-i / -a / -e / -y)",
                "現在・未来時制 (-ى / -ا / -ە / -ي)",
                "ھازىرقى-كەلگۈسى زامان (-ى / -ا / -ە / -ي)",
                "Hazirqi-kelgüsi zaman (-i / -a / -e / -y)",
            ),
            summary = m6(
                "表示习惯性动作、普遍事实或将要发生的动作，后接人称尾缀（-مەن/-سەن/-دۇ/-مىز）。",
                "表示習慣性動作、普遍事實或將要發生的動作，後接人稱尾綴（-مەن/-سەن/-دۇ/-مىز）。",
                "Marks habitual, general present, or future actions, followed by person endings (-men/-sen/-du/-miz).",
                "習慣・現在・未来の動作を表し、人称語尾 (-مەن/-سەن/-دۇ/-مىز) を伴います。",
                "ئادەتتىكى ياكى كەلگۈسىدە بولىدىغان ئىش-ھەرىكەتنى بىلدۈرىدۇ.",
                "Adettiki yaki kelgüside bolidighan ish-hereketni bildüridu.",
            ),
            harmonyNote = m6(
                "元音结尾词干用 -ي（如 ئوقۇيمەن）；辅音结尾词干在现代口语和书面语中多用 -ى/-ا/-ە（如 كېلىمەن、بارىمەن）。",
                "母音結尾詞幹用 -ي（如 ئوقۇيمەن）；子音結尾詞幹在現代口語和書面語中多用 -ى/-ا/-ە（如 كېلىمەن、بارىمەن）。",
                "Vowel-final stems take -y (oquymen); consonant-final stems typically take -i/-a/-e (kélimen, barimen).",
                "母音末は -ي、子音末は主に -ى/-ا/-ە が付きます。",
                "سوزۇق كەينىدە -ي؛ ئۈزۈك كەينىدە كۆپىنچە -ى / -ا / -ە قوشۇلىدۇ.",
                "Sozuq keynide -y; üzük keynide köpinche -i / -a / -e qoshulidu.",
            ),
            usageScenarios = l6(
                listOf("习惯动作：ھەر كۈنى ئوقۇيمەن（我每天读书）", "将来打算：ئەتە بارىمەن（我明天去）"),
                listOf("習慣動作：ھەر كۈنى ئوقۇيمەن（我每天讀書）", "將來打算：ئەتە بارىمەن（我明天去）"),
                listOf("Habit: her küni oquymen (I study every day)", "Future: ete barimen (I will go tomorrow)"),
                listOf("習慣：ھەر كۈنى ئوقۇيمەن（毎日勉強する）", "未来：ئەتە بارىمەن（明日行く）"),
                listOf("ئادەت: ھەر كۈنى ئوقۇيمەن", "كەلگۈسى: ئەتە بارىمەن"),
                listOf("Adet: her küni oquymen", "Kelgüsi: ete barimen"),
            ),
            variants = listOf(
                v("-ي", "-y", m6("元音结尾动词干", "母音結尾動詞幹", "Vowel-final stems", "母音末語幹", "سوزۇق كەينىدە", "Sozuq keynide"), "ئوقۇيمەن", "oquymen", m6("我读/我将要读", "我讀／我將要讀", "I read / will read", "私は読む", "ئوقۇيمەن", "oquymen")),
                v("-ى / -ا / -ە", "-i / -a / -e", m6("辅音结尾动词干", "子音結尾動詞幹", "Consonant-final stems", "子音末語幹", "ئۈزۈك كەينىدە", "Üzük keynide"), "كېلىمەن", "kélimen", m6("我来/我将要来", "我來／我將要來", "I come / will come", "私は来る", "كېلىمەن", "kélimen")),
            ),
            arabicForms = listOf("ىمەن", "ا", "ە", "ي"),
            latinForms = listOf("imen", "a", "e", "y"),
            keywords = listOf("现在时", "現在時", "将来时", "將來時", "present future", "hazirqi", "kelgusi"),
        ),
        AffixGuide(
            id = "tense_past",
            role = MorphemeRole.TENSE,
            shortName = m6(
                "确信过去时 (-دى / -تى)",
                "確信過去時 (-دى / -تى)",
                "Definite Past Tense (-di / -ti)",
                "過去時制 (-دى / -تى)",
                "ئۆتكەن زامان (-دى / -تى)",
                "Ötken zaman (-di / -ti)",
            ),
            summary = m6(
                "表示说话人亲历或确信已完成的过去动作（“做了、……了”），后接短人称尾缀（-م/-ڭ/-Ø/-ۇق）。",
                "表示說話人親歷或確信已完成的過去動作（「做了、……了」），後接短人称尾綴（-م/-ڭ/-Ø/-ۇق）。",
                "Marks a completed, directly witnessed past action, followed by short person markers (-m/-ng/-Ø/-uq).",
                "完了した確実な過去の動作（「〜した」）を表します。",
                "سۆزلىگۈچى ئېنىق بىلىدىغان ئۆتكەن ئىش-ھەرىكەتنى بىلدۈرىدۇ.",
                "Sözligüchi éniq bilidighan ötken ish-hereketni bildüridu.",
            ),
            harmonyNote = m6(
                "仅清浊交替：元音或浊辅音后用 -دى，清辅音 (پ ت چ خ س ش ف ق ك ھ) 后清化为 -تى。接第一人称复数时元音随唇音和谐变为 -دۇق/-دۈك/-تۇق/-تۈك。",
                "僅清濁交替：母音或濁子音後用 -دى，清子音 (پ ت چ خ س ش ف ق ك ھ) 後清化為 -تى。接第一人稱複數時母音隨唇音和諧變為 -دۇق/-دۈك/-تۇق/-تۈك。",
                "Voicing alternates: -di after vowels/voiced consonants, -ti after voiceless consonants. Before 1pl -q/-k, rounds to -duq/-dük/-tuq/-tük.",
                "有声・母音後は -دى、無声後は -تى。1人称複数の前は -دۇق/-دۈك/-تۇق/-تۈك に変化します。",
                "جاراڭلىق/سوزۇق كەينىدە -دى، جاراڭسىز كەينىدە -تى؛ 1-شەخس كۆپلۈكتە -دۇق/-دۈك/-تۇق/-تۈك.",
                "Jarangliq/sozuq keynide -di, jarangsiz keynide -ti; 1-shexis köplükte -duq/-dük/-tuq/-tük.",
            ),
            usageScenarios = l6(
                listOf("第一人称过去：مەن كەلدىم（我来了）", "清辅音词干：ياقتى（喜欢了）/ كەتتى（走了）", "我们过去：باردۇق（我们去了）"),
                listOf("第一人稱過去：مەن كەلدىم（我來了）", "清子音詞幹：كەتتى（走了）", "我們過去：باردۇق（我們去了）"),
                listOf("1sg past: men keldim (I came)", "Devoiced: ketti (left)", "1pl past: barduq (we went)"),
                listOf("1人称過去：مەن كەلدىم（私は来た）", "無声化：كەتتى（行ってしまった）", "1人称複数：باردۇق（私たちは行った）"),
                listOf("كەلدىم (مەن)", "كەتتى (ئۇ)", "باردۇق (بىز)"),
                listOf("keldim (men)", "ketti (u)", "barduq (biz)"),
            ),
            variants = listOf(
                v("-دى", "-di", m6("元音或浊辅音词干", "母音或濁子音詞幹", "Vowel or voiced consonant stem", "母音・有声子音語幹", "سوزۇق/جاراڭلىق كەينىدە", "Sozuq/jarangliq keynide"), "كەلدىم", "keldim", m6("我来了", "我來了", "I came", "私は来た", "كەلدىم", "keldim")),
                v("-تى", "-ti", m6("清辅音词干", "清子音詞幹", "Voiceless consonant stem", "無声子音語幹", "جاراڭسىز كەينىدە", "Jarangsiz keynide"), "كەتتى", "ketti", m6("他/她走了", "他／她走了", "he/she left", "行った", "كەتتى", "ketti")),
            ),
            arabicForms = listOf("دى", "تى", "دۇق", "دۈك", "تۇق", "تۈك"),
            latinForms = listOf("di", "ti", "duq", "dük", "tuq", "tük"),
            keywords = listOf("过去时", "過去時", "past tense", "definite past", "ئۆتكەن زامان", "otken zaman", "ötken zaman", "過去時制"),
        ),
        AffixGuide(
            id = "tense_cont",
            role = MorphemeRole.TENSE,
            shortName = m6(
                "现在进行时 (-ۋاتى / -ىۋاتى)",
                "現在進行時 (-ۋاتى / -ىۋاتى)",
                "Continuous Tense (-wati / -iwati)",
                "現在進行 (-ۋاتى / -ىۋاتى)",
                "داۋاملىشىۋاتقان ھازىرقى زامان (-ۋاتى)",
                "Dawamlishiwatqan hazirqi zaman (-wati)",
            ),
            summary = m6(
                "表示动作此刻正在持续进行（“正在……”），源自副动词 -(ى)پ 与助动词 يات- 的语音合流。",
                "表示動作此刻正在持續進行（「正在……」），源自副動詞 -(ى)پ 與助動詞 يات- 的語音合流。",
                "Marks an action currently in progress (“is doing”), historically fused from converb -(i)p + yat-.",
                "今まさに進行中の動作（「〜している」）を表します。",
                "ئىش-ھەرىكەتنىڭ ھازىر داۋاملىشىۋاتقانلىقىنى بىلدۈرىدۇ.",
                "Ish-hereketning hazir dawamlishiwatqanliqini bildüridu.",
            ),
            harmonyNote = m6(
                "元音结尾词干直接接 -ۋاتى-；辅音结尾词干按圆唇和谐加连接元音 -ىۋاتى- / -ۇۋاتى- / -ۈۋاتى-。",
                "母音結尾詞幹直接接 -ۋاتى-；子音結尾詞幹按圓唇和諧加連接母音 -ىۋاتى- / -ۇۋاتى- / -ۈۋاتى-。",
                "Vowel-final stems take -wati-; consonant-final stems insert a rounding-harmonized linking vowel (-iwati- / -uwati- / -üwati-).",
                "母音末は -ۋاتى-、子音末は円唇調和により -ىۋاتى- / -ۇۋاتى- / -ۈۋاتى-。",
                "سوزۇق كەينىدە -ۋاتى-؛ ئۈزۈك كەينىدە -ىۋاتى- / -ۇۋاتى- / -ۈۋاتى-.",
                "Sozuq keynide -wati-; üzük keynide -iwati- / -uwati- / -üwati-.",
            ),
            usageScenarios = l6(
                listOf("此刻正在做：ئوقۇۋاتىمەن（我正在读）", "正在来：كېلىۋاتىدۇ（正在来）"),
                listOf("此刻正在做：ئوقۇۋاتىمەن（我正在讀）", "正在來：كېلىۋاتىدۇ（正在來）"),
                listOf("In progress: oquwatimen (I am reading)", "Ongoing: kéliwatidu (is coming)"),
                listOf("進行中：ئوقۇۋاتىمەن（読んでいる）", "進行中：كېلىۋاتىدۇ（来ている）"),
                listOf("ئوقۇۋاتىمەن", "كېلىۋاتىدۇ"),
                listOf("oquwatimen", "kéliwatidu"),
            ),
            variants = listOf(
                v("-ۋاتى-", "-wati-", m6("元音结尾词干", "母音結尾詞幹", "Vowel-final stems", "母音末語幹", "سوزۇق كەينىدە", "Sozuq keynide"), "ئوقۇۋاتىمەن", "oquwatimen", m6("我正在读书", "我正在讀書", "I am reading", "私は読んでいる", "ئوقۇۋاتىمەن", "oquwatimen")),
                v("-ىۋاتى- / -ۇۋاتى- / -ۈۋاتى-", "-iwati- / -uwati- / -üwati-", m6("辅音结尾词干", "子音結尾詞幹", "Consonant-final stems", "子音末語幹", "ئۈزۈك كەينىدە", "Üzük keynide"), "كېلىۋاتىدۇ", "kéliwatidu", m6("他/她正在来", "他／她正在來", "he/she is coming", "来ている", "كېلىۋاتىدۇ", "kéliwatidu")),
            ),
            arabicForms = listOf("ىۋاتى", "ۇۋاتى", "ۈۋاتى", "ۋاتى"),
            latinForms = listOf("iwati", "uwati", "üwati", "wati"),
            keywords = listOf("进行时", "進行時", "正在", "continuous", "progressive", "dawamlishiwatqan", "進行"),
        ),
        AffixGuide(
            id = "part_past",
            role = MorphemeRole.PARTICIPLE,
            shortName = m6(
                "过去分词 (-غان / -گەن / -قان / -كەن)",
                "過去分詞 (-غان / -گەن / -قان / -كەن)",
                "Past Participle (-ghan / -gen / -qan / -ken)",
                "過去分詞 (-غان / -گەن / -قان / -كەن)",
                "ئۆتكەن زامان سۈپەتدېشى (-غان / -گەن / -قان / -كەن)",
                "Ötken zaman süpetdéshi (-ghan / -gen / -qan / -ken)",
            ),
            summary = m6(
                "构成形容词性动词“……了的”，同时也是间接/完成过去时（“听说/曾经……”）的标记。",
                "構成形容詞性動詞「……了的」，同時也是間接／完成過去時（「聽說／曾經……」 ）的標記。",
                "Forms past/perfect participles (“having done / that did”) and serves as the indirect/experiential past tense.",
                "「〜した（ことのある）」の連体修飾形および完了・伝聞過去形を作ります。",
                "پېئىلنى سۈپەتلىك ئېنىقلىغۇچى ياكى ئاڭلىغان/ئۆتكەن ھەرىكەت زامىنى قىلىپ ئىپادىلەيدۇ.",
                "Pé’ilni süpetlik éniqlighuchi yaki anglighan/ötken hereket zamini qilip ipadileydu.",
            ),
            harmonyNote = m6(
                "与格四变体规律完全一致：后舌用 -غان/-قان，前舌用 -گەن/-كەن；清辅音后清化为 ق/ك。",
                "與格四變體規律完全一致：後舌用 -غان/-قان，前舌用 -گەن/-كەن；清子音後清化為 ق/ك。",
                "Same 4-way alternation as dative: back -ghan/-qan, front -gen/-ken; voiceless triggers q/k.",
                "与格と同じ4通りの交替規則です（後舌 -غان/-قان、前舌 -گەن/-كەن）。",
                "قېلىن/ئىنچىكە ۋە جاراڭلىق/جاراڭسىز بويىچە تۆت شەكلى بار.",
                "Qélin/inchike we jarangliq/jarangsiz boyiche töt shekli bar.",
            ),
            usageScenarios = l6(
                listOf("定语修饰：يازغان خېتىم（我写的那封信）", "间接/经验过去：ئۇ كەلگەن（他来过/听说他来了）"),
                listOf("定語修飾：يازغان خېتىم（我寫的那封信）", "間接／經驗過去：ئۇ كەلگەن（他來過／聽說他來了）"),
                listOf("Relative modifier: yazghan xétim (the letter I wrote)", "Experiential past: u kelgen (he came / has come)"),
                listOf("連体修飾：يازغان خېتىم（私が書いた手紙）", "完了・伝聞：ئۇ كەلگەن（彼は来たことがある）"),
                listOf("ئېنىقلىغۇچى: يازغان خېتىم", "بايان ئۆتكەن زامان: ئۇ كەلگەن"),
                listOf("Éniqlighuchi: yazghan xétim", "Bayan ötken zaman: u kelgen"),
            ),
            variants = listOf(
                v("-غان", "-ghan", m6("后舌 + 元音/浊辅音", "後舌 + 母音／濁子音", "Back + vowel/voiced", "後舌＋母音／有声", "قېلىن + جاراڭلىق", "Qélin + jarangliq"), "يازغان", "yazghan", m6("写过的", "寫過的", "written / wrote", "書いた", "يازغان", "yazghan")),
                v("-گەن", "-gen", m6("前舌 + 元音/浊辅音", "前舌 + 母音／濁子音", "Front + vowel/voiced", "前舌＋母音／有声", "ئىنچىكە + جاراڭلىق", "Inchike + jarangliq"), "كەلگەن", "kelgen", m6("来过的", "來過的", "came / having come", "来た", "كەلگەن", "kelgen")),
                v("-قان", "-qan", m6("后舌 + 清辅音", "後舌 + 清子音", "Back + voiceless", "後舌＋無声", "قېلىن + جاراڭسىز", "Qélin + jarangsiz"), "ئاققان", "aqqan", m6("流淌过的", "流淌過的", "flowed", "流れた", "ئاققان", "aqqan")),
                v("-كەن", "-ken", m6("前舌 + 清辅音", "前舌 + 清子音", "Front + voiceless", "前舌＋無声", "ئىنچىكە + جاراڭسىز", "Inchike + jarangsiz"), "ئىچكەن", "ichken", m6("喝过的", "喝過的", "drank / having drunk", "飲んだ", "ئىچكەن", "ichken")),
            ),
            arabicForms = listOf("غان", "گەن", "قان", "كەن"),
            latinForms = listOf("ghan", "gen", "qan", "ken"),
            keywords = listOf("过去分词", "過去分詞", "past participle", "سۈپەتدېش", "supetdesh", "süpetdéshi"),
        ),
        AffixGuide(
            id = "mood_cond",
            role = MorphemeRole.TENSE,
            shortName = m6(
                "条件式 (-سا / -سە)",
                "條件式 (-سا / -سە)",
                "Conditional Mood (-sa / -se)",
                "条件法 (-سا / -سە)",
                "شەرت مەيلى (-سا / -سە)",
                "Shert meyli (-sa / -se)",
            ),
            summary = m6(
                "表示假设、条件（“如果……的话”），后接短人称尾缀（-م/-ڭ/-Ø/-ق）。",
                "表示假設、條件（「如果……的話」），後接短人稱尾綴（-م/-ڭ/-Ø/-ق）。",
                "Expresses condition or supposition (“if ...”), taking short person markers (-m/-ng/-Ø/-q).",
                "仮定・条件（「もし〜ならば」）を表します。",
                "پەرەز ياكى شەرت مەنىسىنى («ئەگەر ... بولسا») بىلدۈرىدۇ.",
                "Perez yaki shert menisini («eger ... bolsa») bildüridu.",
            ),
            harmonyNote = m6(
                "仅遵守前后元音和谐：后舌词干用 -سا，前舌词干用 -سە。",
                "僅遵守前後母音和諧：後舌詞幹用 -سا，前舌詞幹用 -سە。",
                "Front/back vowel harmony only: -sa for back stems, -se for front stems.",
                "前舌・後舌の母音調和のみ：後舌は -سا、前舌は -سە。",
                "قېلىن پېئىلغا -سا، ئىنچىكە پېئىلغا -سە قوشۇلىدۇ.",
                "Qélin pé’ilgha -sa, inchike pé’ilgha -se qoshulidu.",
            ),
            usageScenarios = l6(
                listOf("条件句：ۋاقتىم بولسا بارىمەن（如果我有时间就去）", "客气请求：كەلسىڭىز ياخشى بولاتتى（您要是能来就好了）"),
                listOf("條件句：ۋاقتىم بولسا بارىمەن（如果我有時間就去）", "客氣請求：كەلسىڭىز ياخشى بولاتتى（您要是能來就好了）"),
                listOf("Conditional: waqtim bolsa barimen (if I have time, I'll go)", "Polite wish: kelsingiz yaxshi bolatti (it would be nice if you came)"),
                listOf("条件節：ۋاقتىم بولسا بارىمەن（時間があれば行く）", "希望：كەلسىڭىز ياخشى بولاتتى（来ていただければ嬉しい）"),
                listOf("شەرت: ۋاقتىم بولسا بارىمەن", "ئارزۇ: كەلسىڭىز ياخشى بولاتتى"),
                listOf("Shert: waqtim bolsa barimen", "Arzu: kelsingiz yaxshi bolatti"),
            ),
            variants = listOf(
                v("-سا", "-sa", m6("后舌词干", "後舌詞幹", "Back stems", "後舌語幹", "قېلىن پېئىل", "Qélin pé’il"), "بولسا", "bolsa", m6("如果是/如果有", "如果是／如果有", "if it is / if there is", "もし〜なら", "بولسا", "bolsa")),
                v("-سە", "-se", m6("前舌词干", "前舌詞幹", "Front stems", "前舌語幹", "ئىنچىكە پېئىل", "Inchike pé’il"), "كەلسە", "kelse", m6("如果来", "如果來", "if he/she comes", "もし来たら", "كەلسە", "kelse")),
            ),
            arabicForms = listOf("سا", "سە"),
            latinForms = listOf("sa", "se"),
            keywords = listOf("条件式", "條件式", "如果", "conditional", "شەرت مەيلى", "shert"),
        ),
        AffixGuide(
            id = "converb_ip",
            role = MorphemeRole.PARTICIPLE,
            shortName = m6(
                "连接副动词 (-ىپ / -ۇپ / -ۈپ / -پ)",
                "連接副動詞 (-ىپ / -ۇپ / -ۈپ / -پ)",
                "Converb (-ip / -up / -üp / -p)",
                "連用形・副動詞 (-ىپ / -ۇپ / -ۈپ / -پ)",
                "رەۋىشدېش (-ىپ / -ۇپ / -ۈپ / -پ)",
                "Rewishdésh (-ip / -up / -üp / -p)",
            ),
            summary = m6(
                "串联两个先后或伴随动作（“……之后、……着”），也用于与助动词搭配构成体貌（如 كېتىپ قالدى 走掉了）。",
                "串聯兩個先後或伴隨動作（「……之後、……著」），也用於與助動詞搭配構成體貌（如 كېتىپ قالدى 走掉了）。",
                "Links sequential or manner verbs (“doing and ... / having done”), and pairs with auxiliary verbs for aspect.",
                "連続動作や付帯状況（「〜して」）を結び、補助動詞と組んでアスペクトを表します。",
                "ئىككى ھەرىكەتنى بىر-بىرىگە ئۇلايدۇ ياكى ياردەمچى پېئىل بىلەن كېلىدۇ.",
                "Ikki hereketni bir-birige ulaydu yaki yardemchi pé’il bilen kélidu.",
            ),
            harmonyNote = m6(
                "元音结尾词干加 -پ；辅音结尾词干按圆唇和谐加 -ىپ / -ۇپ / -ۈپ。",
                "母音結尾詞幹加 -پ；子音結尾詞幹按圓唇和諧加 -ىپ / -ۇپ / -ۈپ。",
                "Vowel-final takes -p; consonant-final takes -ip / -up / -üp by rounding harmony.",
                "母音末は -پ、子音末は円唇調和で -ىپ / -ۇپ / -ۈپ。",
                "سوزۇق كەينىدە -پ؛ ئۈزۈك كەينىدە -ىپ / -ۇپ / -ۈپ.",
                "Sozuq keynide -p; üzük keynide -ip / -up / -üp.",
            ),
            usageScenarios = l6(
                listOf("动作串联：يېزىپ بولدى（写完了）", "礼貌问候：ئوقۇپ ئولتۇرىدۇ（坐着读书）"),
                listOf("動作串聯：يېزىپ بولدى（寫完了）", "伴隨動作：ئوقۇپ ئولتۇرىدۇ（坐著讀書）"),
                listOf("Sequential: yézip boldi (finished writing)", "Manner: oqup olturidu (sits reading)"),
                listOf("連続動作：يېزىپ بولدى（書き終えた）", "付帯：ئوقۇپ ئولتۇرىدۇ（座って読んでいる）"),
                listOf("ئىش ئۇلاش: يېزىپ بولدى", "ھالەت: ئوقۇپ ئولتۇرىدۇ"),
                listOf("Ish ulash: yézip boldi", "Halet: oqup olturidu"),
            ),
            variants = listOf(
                v("-پ", "-p", m6("元音结尾", "母音結尾", "Vowel-final", "母音末", "سوزۇق كەينىدە", "Sozuq keynide"), "ئوقۇپ", "oqup", m6("读完/读着", "讀完／讀著", "reading / having read", "読んで", "ئوقۇپ", "oqup")),
                v("-ىپ / -ۇپ / -ۈپ", "-ip / -up / -üp", m6("辅音结尾按圆唇和谐", "子音結尾按圓唇和諧", "Consonant-final with rounding harmony", "子音末（円唇調和）", "ئۈزۈك كەينىدە", "Üzük keynide"), "كېلىپ", "kélip", m6("来了之后", "來了之後", "having come", "来て", "كېلىپ", "kélip")),
            ),
            arabicForms = listOf("ىپ", "ۇپ", "ۈپ", "پ"),
            latinForms = listOf("ip", "up", "üp", "p"),
            keywords = listOf("副动词", "副動詞", "converb", "رەۋىشدېش", "rewishdesh", "連用形"),
        ),
        AffixGuide(
            id = "voice_pass",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "被动态 / 反身态 (-ىل / -ۇل / -ۈل / -ىن)",
                "被動態／反身態 (-ىل / -ۇل / -ۈل / -ىن)",
                "Passive / Reflexive Voice (-il / -ul / -ül / -in)",
                "受動態・再帰態 (-ىل / -ۇل / -ۈل / -ىن)",
                "مەجھۇل / ئۆزلۈك دەرىجە (-ىل / -ىن)",
                "Mejhul / özlük derije (-il / -in)",
            ),
            summary = m6(
                "构成动词被动态（“被……”）或反身态（动作作用于自身）。词干以 ل 结尾时多用 -ىن/-ۇن/-ۈن。",
                "構成動詞被動態（「被……」 ）或反身態（動作作用於自身）。詞幹以 ل 結尾時多用 -ىن/-ۇن/-ۈن。",
                "Forms passive (“be done”) or reflexive verbs. Stems ending in -l take -in/-un/-ün instead of -il.",
                "受動態（「〜される」）や再帰態を作ります。語幹末が ل の場合は -ىن 系を取ります。",
                "پېئىلنىڭ مەجھۇل ياكى ئۆزلۈك دەرىجىسىنى ياسايدۇ.",
                "Pé’ilning mejhul yaki özlük derijisini yasaydu.",
            ),
            harmonyNote = m6(
                "遵守圆唇和谐：一般辅音后 -ىل/-ۇل/-ۈل；以 ل 或元音结尾时使用 -ن/-ىن/-ۇن/-ۈن。",
                "遵守圓唇和諧：一般子音後 -ىل/-ۇل/-ۈل；以 ل 或母音結尾時使用 -ن/-ىن/-ۇن/-ۈن。",
                "Follows rounding harmony; -l/-vowel final stems dissimilate to -n / -in / -un / -ün.",
                "円唇調和に従い、ل・母音末の語幹は -ن 系になります。",
                "لەۋلىشىش ئاھاڭداشلىقىغا بويسۇنىدۇ؛ «ل» دىن كېيىن «ن» ئىشلىتىلىدۇ.",
                "Lewlishish ahangdashliqigha boysunidu; «l» din kéyin «n» ishlitilidu.",
            ),
            usageScenarios = l6(
                listOf("被动表达：ئىشىك ئېچىلدى（门被打开了）", "书写完成：خەت يېزىلدى（信写好了）", "反身：يۇيۇنـ（洗澡/清洗自己）"),
                listOf("被動表達：ئىشىك ئېچىلدى（門被打開了）", "書寫完成：خەت يېزىلدى（信寫好了）", "反身：يۇيۇنـ（洗澡）"),
                listOf("Passive: ishik échildi (the door opened / was opened)", "Written: xet yézildi (the letter was written)", "Reflexive: yuyunmaq (to wash oneself)"),
                listOf("受動：ئىشىك ئېچىلدى（ドアが開いた／開けられた）", "完了受動：خەت يېزىلدى（手紙が書かれた）", "再帰：يۇيۇنماق（体を洗う）"),
                listOf("مەجھۇل: ئىشىك ئېچىلدى", "مەجھۇل: خەت يېزىلدى", "ئۆزلۈك: يۇيۇنماق"),
                listOf("Mejhul: ishik échildi", "Mejhul: xet yézildi", "Özlük: yuyunmaq"),
            ),
            variants = listOf(
                v("-ىل / -ۇل / -ۈل", "-il / -ul / -ül", m6("非 ل 辅音结尾", "非 ل 子音結尾", "Consonant-final (not -l)", "ل 以外の子音末", "ل دىن باشقا ئۈزۈك", "l din bashqa üzük"), "يېزىلدى", "yézildi", m6("被写了", "被寫了", "was written", "書かれた", "يېزىلدى", "yézildi")),
                v("-ىن / -ۇن / -ۈن", "-in / -un / -ün", m6("以 ل 或元音结尾", "以 ل 或母音結尾", "After -l or vowel", "ل または母音末", "ل ياكى سوزۇق كەينىدە", "l yaki sozuq keynide"), "ئېلىندى", "élindi", m6("被拿走/被录取", "被拿走／被錄取", "was taken / admitted", "取られた／採用された", "ئېلىندى", "élindi")),
            ),
            arabicForms = listOf("ىل", "ۇل", "ۈل", "ىن", "ۇن", "ۈن"),
            latinForms = listOf("il", "ul", "ül", "in", "un", "ün"),
            keywords = listOf("被动态", "被動態", "反身态", "反身態", "passive", "reflexive", "مەجھۇل", "ئۆزلۈك", "受動態"),
        ),
        AffixGuide(
            id = "voice_caus",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "使动态 (-دۇر / -دۈر / -تۇر / -تۈر / -غۇز)",
                "使動態 (-دۇر / -دۈر / -تۇر / -تۈر / -غۇز)",
                "Causative Voice (-dur / -dür / -tur / -tür / -ghuz)",
                "使役態 (-دۇر / -دۈر / -تۇر / -تۈر / -غۇز)",
                "مەجبۇرىي دەرىجە (-دۇر / -تۇر / -غۇز)",
                "Mejburiy derije (-dur / -tur / -ghuz)",
            ),
            summary = m6(
                "表示“使/让某人做某事”，也可将不及物动词变为及物动词。",
                "表示「使／讓某人做某事」，也可將不及物動詞變為及物動詞。",
                "Means “to cause/make someone do something”, transitivizing intransitive verbs.",
                "「〜させる」という使役の意味を表し、自動詞を他動詞化します。",
                "بىراۋغا ئىش قىلدۇرۇشنى (مەجبۇرىي دەرىجە) بىلدۈرىدۇ.",
                "Birawgha ish qildurushni (mejburiy derije) bildüridu.",
            ),
            harmonyNote = m6(
                "遵循前后元音和谐与清浊同化：浊辅音/元音后 -دۇر/-دۈر，清辅音后 -تۇر/-تۈر；部分单音节词干使用 -غۇز/-گۈز/-قۇز/-كۈز 或 -ت。",
                "遵循前後母音和諧與清濁同化：濁子音／母音後 -دۇر/-دۈر，清子音後 -تۇر/-تۈر；部分單音節詞幹使用 -غۇز/-گۈز/-قۇز/-كۈز 或 -ت。",
                "Follows front/back harmony and voicing (-dur/-dür vs -tur/-tür); select monosyllabic stems take -ghuz/-güz/-quz/-küz.",
                "前後母音調和と有声・無声に従い -دۇر/-دۈر/-تۇر/-تۈر を使い分けます。",
                "قېلىن/ئىنچىكە ۋە جاراڭلىق/جاراڭسىزغا ئاساسەن ئۆزگىرىدۇ.",
                "Qélin/inchike we jarangliq/jarangsizgha asasen özgiridu.",
            ),
            usageScenarios = l6(
                listOf("使人做：يازدۇردى（让写了）", "让学习：ئوقۇتتى（教/让读书）", "带/领：بىلدۈردى（通知/表明）"),
                listOf("使人做：يازدۇردى（讓寫了）", "讓學習：ئوقۇتتى（教／讓讀書）", "表明：بىلدۈردى（通知／表明）"),
                listOf("Causative: yazdurdı / yazdurdi (had written)", "Notify: bildürdi (informed / expressed)"),
                listOf("使役：يازدۇردى（書かせた）", "通知：بىلدۈردى（知らせた／表明した）"),
                listOf("يازدۇردى", "بىلدۈردى"),
                listOf("yazdurdi", "bildürdi"),
            ),
            variants = listOf(
                v("-دۇر / -دۈر", "-dur / -dür", m6("浊辅音/元音后（后舌/前舌）", "濁子音／母音後（後舌／前舌）", "After voiced/vowel (back/front)", "有声・母音後", "جاراڭلىق كەينىدە", "Jarangliq keynide"), "بىلدۈردى", "bildürdi", m6("表明/告知", "表明／告知", "informed / expressed", "知らせた", "بىلدۈردى", "bildürdi")),
                v("-تۇر / -تۈر", "-tur / -tür", m6("清辅音后（后舌/前舌）", "清子音後（後舌／前舌）", "After voiceless (back/front)", "無声子音後", "جاراڭسىز كەينىدە", "Jarangsiz keynide"), "كۈلتۈردى", "kültürdi", m6("逗笑了", "逗笑了", "made laugh", "笑わせた", "كۈلتۈردى", "kültürdi")),
                v("-غۇز / -گۈز / -قۇز / -كۈز", "-ghuz / -güz / -quz / -küz", m6("部分特定单音节动词干", "部分特定單音節動詞幹", "Select monosyllabic verb stems", "一部の単音節動詞語幹", "بەزى بىر بوغۇملۇق پېئىللار", "Bezi bir boghumluq pé’illar"), "ياتقۇزدى", "yatquzdi", m6("让躺下/住院", "讓躺下／住院", "put to bed / hospitalized", "寝かせた／入院させた", "ياتقۇزدى", "yatquzdi")),
            ),
            arabicForms = listOf("دۇر", "دۈر", "تۇر", "تۈر", "غۇز", "گۈز", "قۇز", "كۈز"),
            latinForms = listOf("dur", "dür", "tur", "tür", "ghuz", "güz", "quz", "küz"),
            keywords = listOf("使动态", "使動態", "使役", "causative", "مەجبۇرىي"),
        ),
        AffixGuide(
            id = "pers_pred",
            role = MorphemeRole.PERSON,
            shortName = m6(
                "谓语人称尾缀 (-مەن / -سەن / -دۇ / -مىز)",
                "謂語人稱尾綴 (-مەن / -سەن / -دۇ / -مىز)",
                "Predicative Person Endings (-men / -sen / -du / -miz)",
                "人称述語語尾 (-مەن / -سەن / -دۇ / -مىز)",
                "شەخس قوشۇمچىلىرى (-مەن / -سەن / -دۇ / -مىز)",
                "Shexis qoshumchiliri (-men / -sen / -du / -miz)",
            ),
            summary = m6(
                "接在动词时态或名词谓语之后，标示句子主语的人称与数（我/你/您/他/我们/你们）。",
                "接在動詞時態或名詞謂語之後，標示句子主語的人稱與數（我／你／您／他／我們／你們）。",
                "Agrees with the grammatical subject person and number on verb tenses and nominal predicates.",
                "動詞時制や名詞述語の後ろに付いて、主語の人称と数を表します。",
                "جۈملىدىكى ئىگىنىڭ شەخسى ۋە سانىنى كۆرسىتىدۇ.",
                "Jümlidiki igining shexsi we sanini körsitidu.",
            ),
            harmonyNote = m6(
                "现代标准维吾尔语现在/进行时谓语尾缀固定不随元音和谐改变（-مەن/-سەن/-سىز/-دۇ/-مىز/-سىلەر）；过去时和条件式使用短形（-م/-ڭ/-Ø/-ق）。",
                "現代標準維吾爾語現在／進行時謂語尾綴固定不隨母音和諧改變（-مەن/-سەن/-سىز/-دۇ/-مىز/-سىلەر）；過去時和條件式使用短形（-م/-ڭ/-Ø/-ق）。",
                "Present/continuous endings are invariant (-men/-sen/-siz/-du/-miz/-siler). Past & conditional tenses take short endings (-m/-ng/-Ø/-q).",
                "現在・進行形の人称語尾は不変形 (-مەن/-سەن/-سىز/-دۇ/-مىز/-سىلەر)。過去形・条件形は短縮形です。",
                "ھازىرقى زاماندا -مەن/-سەن/-سىز/-دۇ/-مىز/-سىلەر؛ ئۆتكەن زاماندا -م/-ڭ/-Ø/-ۇق.",
                "Hazirqi zamanda -men/-sen/-siz/-du/-miz/-siler; ötken zamanda -m/-ng/-Ø/-uq.",
            ),
            usageScenarios = l6(
                listOf("名词谓语：مەن ئوقۇتقۇچىمەن（我是老师）", "动词谓语：ئۇ كېلىۋاتىدۇ（他正在来）"),
                listOf("名詞謂語：مەن ئوقۇتقۇچىمەن（我是老師）", "動詞謂語：ئۇ كېلىۋاتىدۇ（他正在來）"),
                listOf("Nominal predicate: men oqutquchimen (I am a teacher)", "Verb predicate: u kéliwatidu (he/she is coming)"),
                listOf("名詞述語：مەن ئوقۇتقۇچىمەن（私は教師です）", "動詞述語：ئۇ كېلىۋاتىدۇ（彼は来ている）"),
                listOf("ئىسىم خەۋەر: مەن ئوقۇتقۇچىمەن", "پېئىل خەۋەر: ئۇ كېلىۋاتىدۇ"),
                listOf("Isim xewer: men oqutquchimen", "Pé’il xewer: u kéliwatidu"),
            ),
            variants = listOf(
                v("-مەن", "-men", m6("第一人称单数“我”", "第一人稱單數「我」", "1st sg. (“I”)", "1人称単数", "1-شەخس بىرلىك", "1-shexis birlik"), "بارىمەن", "barimen", m6("我去", "我去", "I go", "私は行く", "بارىمەن", "barimen")),
                v("-سەن / -سىز", "-sen / -siz", m6("第二人称亲称“你” / 尊称“您”", "第二人稱親稱「你」／尊稱「您」", "2nd sg. informal / polite", "2人称親称／敬称", "2-شەخس بىرلىك", "2-shexis birlik"), "بارىسىز", "barisiz", m6("您去", "您去", "you (polite) go", "あなたは行きます", "بارىسىز", "barisiz")),
                v("-دۇ", "-du", m6("第三人称“他/她/它/他们”", "第三人稱「他／她／它／他們」", "3rd person", "3人称", "3-شەخس", "3-shexis"), "بارىدۇ", "baridu", m6("他/他们去", "他／他們去", "he/she/they go", "行く", "بارىدۇ", "baridu")),
                v("-سىلەر", "-siler", m6("第二人称复数“你们”", "第二人稱複數「你們」", "2nd plural (“you all”)", "2人称複数", "2-شەخس كۆپلۈك", "2-shexis köplük"), "بارىسىلەر", "barisiler", m6("你们去", "你們去", "you (pl.) go", "あなたたちは行く", "بارىسىلەر", "barisiler")),
            ),
            arabicForms = listOf("مەن", "سەن", "سىلەر", "دۇ"),
            latinForms = listOf("men", "sen", "siler", "du"),
            keywords = listOf("人称尾缀", "人稱尾綴", "谓语人称", "謂語人稱", "person ending", "شەخس قوشۇمچىسى", "人称語尾"),
            relatedTagIds = listOf("pers_1sg", "pers_2sg", "pers_3", "pers_1pl"),
        ),

        // ───────────────────── 4. DERIVATIONAL & PARTICLES (6) ─────────────────────
        AffixGuide(
            id = "deriv_liq",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "属性/抽象名词后缀 (-لىق / -لىك / -لۇق / -لۈك)",
                "屬性／抽象名詞後綴 (-لىق / -لىك / -لۇق / -لۈك)",
                "Derivational (-liq / -lik / -luq / -lük)",
                "形容詞・抽象名詞化 (-لىق / -لىك / -لۇق / -لۈك)",
                "خاسلىق قوشۇمچىسى (-لىق / -لىك / -لۇق / -لۈك)",
                "Xasliq qoshumchisi (-liq / -lik / -luq / -lük)",
            ),
            summary = m6(
                "极其能产的构词后缀：构成形容词（“有……的、来自……的”）或抽象名词（“……性、……度”）。",
                "極其能產的構詞後綴：構成形容詞（「有……的、來自……的」）或抽象名詞（「……性、……度」）。",
                "Highly productive suffix forming adjectives (“having / from ...”) or abstract nouns (“-ness / -hood”).",
                "非常に生産性の高い接尾辞で、形容詞（「〜のある、〜出身の」）や抽象名詞（「〜さ、〜性」）を作ります。",
                "ئىسىمدىن سۈپەت ياكى ئابستراكت ئىسىم ياسايدىغان مۇھىم قوشۇمچە.",
                "Isimdin süpet yaki abstrakt isim yasaydighan muhim qoshumche.",
            ),
            harmonyNote = m6(
                "典型的四维元音+辅音和谐：后舌展唇 -لىق、前舌展唇 -لىك、后舌圆唇 -لۇق、前舌圆唇 -لۈك。",
                "典型的四維母音+子音和諧：後舌展唇 -لىق、前舌展唇 -لىك、後舌圓唇 -لۇق、前舌圓唇 -لۈك。",
                "Classic 4-way harmony: -liq (back unrounded), -lik (front unrounded), -luq (back rounded), -lük (front rounded).",
                "典型的な4方向調和：後舌非円唇 -لىق、前舌非円唇 -لىك、後舌円唇 -لۇق、前舌円唇 -لۈك。",
                "قېلىن/ئىنچىكە ۋە لەۋلەشكەن/لەۋلەشمىگەن بويىچە تۆت شەكىلگە بۆلۈنىدۇ.",
                "Qélin/inchike we lewleshken/lewleshmigen boyiche töt shekilge bölünidu.",
            ),
            usageScenarios = l6(
                listOf("抽象名词：ياخشىلىق（善意）、دوستلۇق（友谊）", "籍贯/属性：شىنجاڭلىق（新疆人）、سۈتلۈك چاي（奶茶）"),
                listOf("抽象名詞：ياخشىلىق（善意）、دوستلۇق（友誼）", "籍貫／屬性：شىنجاڭلىق（新疆人）、سۈتلۈك چاي（奶茶）"),
                listOf("Abstract noun: yaxshiliq (kindness), dostluq (friendship)", "Origin/quality: Shinjangliq (from Xinjiang), sütlük chay (milk tea)"),
                listOf("抽象名詞：ياخشىلىق（親切さ）、دوستلۇق（友情）", "出身・属性：سۈتلۈك چاي（ミルクティー）"),
                listOf("ئابستراكت ئىسىم: ياخشىلىق، دوستلۇق", "سۈپەت: سۈتلۈك چاي"),
                listOf("Abstrakt isim: yaxshiliq, dostluq", "Süpet: sütlük chay"),
            ),
            variants = listOf(
                v("-لىق", "-liq", m6("后舌展唇", "後舌展唇", "Back unrounded", "後舌非円唇", "قېلىن، لەۋلەشمىگەن", "Qélin, lewleshmigen"), "ياخشىلىق", "yaxshiliq", m6("善意/好处", "善意／好處", "goodness / kindness", "善意・良さ", "ياخشىلىق", "yaxshiliq")),
                v("-لىك", "-lik", m6("前舌展唇", "前舌展唇", "Front unrounded", "前舌非円唇", "ئىنچىكە، لەۋلەشمىگەن", "Inchike, lewleshmigen"), "گۈزەللىك", "güzellik", m6("美丽", "美麗", "beauty", "美しさ", "گۈزەللىك", "güzellik")),
                v("-لۇق", "-luq", m6("后舌圆唇", "後舌圓唇", "Back rounded", "後舌円唇", "قېلىن، لەۋلەشكەن", "Qélin, lewleshken"), "دوستلۇق", "dostluq", m6("友谊", "友誼", "friendship", "友情", "دوستلۇق", "dostluq")),
                v("-لۈك", "-lük", m6("前舌圆唇", "前舌圓唇", "Front rounded", "前舌円唇", "ئىنچىكە، لەۋلەشكەن", "Inchike, lewleshken"), "سۈتلۈك", "sütlük", m6("含奶的", "含奶的", "milky / with milk", "ミルク入りの", "سۈتلۈك", "sütlük")),
            ),
            arabicForms = listOf("لىق", "لىك", "لۇق", "لۈك"),
            latinForms = listOf("liq", "lik", "luq", "lük"),
            keywords = listOf("属性后缀", "屬性後綴", "抽象名词", "抽象名詞", "liq", "lik", "luq", "luk", "خاسلىق"),
        ),
        AffixGuide(
            id = "deriv_siz",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "否定形容词后缀 (-سىز / “无……的”)",
                "否定形容詞後綴 (-سىز / 「無……的」)",
                "Privative Suffix (-siz / “without / -less”)",
                "欠如形容詞 (-سىز / 「〜のない」)",
                "يوقلۇق قوشۇمچىسى (-سىز)",
                "Yoqluq qoshumchisi (-siz)",
            ),
            summary = m6(
                "接在名词后表示缺乏或否定（相当于英文 -less / without），如 سۇسىز（无水的）。",
                "接在名詞後表示缺乏或否定（相當於英文 -less / without），如 سۇسىز（無水的）。",
                "Forms adjectives meaning “without / -less” (e.g. susiz = waterless, tuzsiz = unsalted).",
                "名詞に付いて「〜のない・無〜」（英語の -less）を表します。",
                "بىرەر نەرسىنىڭ يوقلۇقىنى ياكى كەملىكىنى بىلدۈرىدۇ.",
                "Birer nersining yoqluqini yaki kemlikini bildüridu.",
            ),
            harmonyNote = m6(
                "现代标准维吾尔语统一拼写为 -سىز（不要与第二人称尊称代词 سىز 混淆）。",
                "現代標準維吾爾語統一拼寫為 -سىز（不要與第二人稱尊稱代詞 سىز 混淆）。",
                "Invariant spelling -siz (distinct from the polite pronoun siz “you”).",
                "統一表記 -سىز です（敬称代名詞 سىز とは別機能）。",
                "بىر خىل -سىز شەكلىدە يېزىلىدۇ.",
                "Bir xil -siz sheklide yézilidu.",
            ),
            usageScenarios = l6(
                listOf("缺乏某种性质：تۇزسىز（无盐的）、شېكەرسىز（无糖的）", "构词：چەكسىز（无限的）"),
                listOf("缺乏某種性質：تۇزسىز（無鹽的）、شېكەرسىز（無糖的）", "構詞：چەكسىز（無限的）"),
                listOf("Without: tuzsiz (unsalted), shékersiz (sugar-free)", "Derivational: cheksiz (endless)"),
                listOf("無〜：تۇزسىز（無塩の）、شېكەرسىز（無糖の）", "派生：چەكسىز（無限の）"),
                listOf("تۇزسىز، شېكەرسىز", "چەكسىز"),
                listOf("tuzsiz, shékersiz", "cheksiz"),
            ),
            variants = listOf(
                v("-سىز", "-siz", m6("接于名词后（统一形式）", "接於名詞後（統一形式）", "Attaches invariantly to nouns", "名詞に不変形で接続", "ئىسىملارغا بىر خىل ئۇلىنىدۇ", "Isimlargha bir xil ulinidu"), "شېكەرسىز", "shékersiz", m6("无糖的", "無糖的", "sugar-free", "無糖の", "شېكەرسىز", "shékersiz")),
            ),
            arabicForms = listOf("سىز"),
            latinForms = listOf("siz"),
            keywords = listOf("无", "缺乏", "without", "privative", "-less", "سىز", "siz"),
        ),
        AffixGuide(
            id = "deriv_chi",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "职业/人物后缀 (-چى)",
                "職業／人物後綴 (-چى)",
                "Agent / Occupation Suffix (-chi)",
                "職業・行為者接尾辞 (-چى)",
                "كەسىپ قوشۇمچىسى (-چى)",
                "Kesip qoshumchisi (-chi)",
            ),
            summary = m6(
                "接在名词后表示从事该职业或具有该特征的人（“……者、……师、……家”）。",
                "接在名詞後表示從事該職業或具有該特徵的人（「……者、……師、……家」）。",
                "Forms nouns for occupations or habitual actors (“-er / -ist / specialist”).",
                "職業や従事者（「〜家・〜師・〜者」）を表します。",
                "بىرەر كەسىپ ياكى ئىش بىلەن شۇغۇللانغۇچى كىشىنى بىلدۈرىدۇ.",
                "Birer kesip yaki ish bilen shughullanghuchi kishini bildüridu.",
            ),
            harmonyNote = m6(
                "统一单一形式 -چى，无元音和谐变化。",
                "統一單一形式 -چى，無母音和諧變化。",
                "Invariant form -chi.",
                "不変形 -چى です。",
                "بىر خىل -چى شەكلىدە كېلىدۇ.",
                "Bir xil -chi sheklide kélidu.",
            ),
            usageScenarios = l6(
                listOf("职业：ئىشچى（工人）、ناخشىچى（歌手）", "日常：سودىگەر/يولۇچى（旅客）"),
                listOf("職業：ئىشچى（工人）、ناخشىچى（歌手）", "日常：يولۇچى（旅客）"),
                listOf("Occupation: ishchi (worker), naxshichi (singer)", "Role: yoluchi (traveler)"),
                listOf("職業：ئىشچى（労働者）、ناخشىچى（歌手）", "役割：يولۇچى（旅行者）"),
                listOf("ئىشچى، ناخشىچى", "يولۇچى"),
                listOf("ishchi, naxshichi", "yoluchi"),
            ),
            variants = listOf(
                v("-چى", "-chi", m6("接于名词后", "接於名詞後", "Attaches to nouns", "名詞に接続", "ئىسىملارغا ئۇلىنىدۇ", "Isimlargha ulinidu"), "ناخشىچى", "naxshichi", m6("歌手", "歌手", "singer", "歌手", "ناخشىچى", "naxshichi")),
            ),
            arabicForms = listOf("چى"),
            latinForms = listOf("chi"),
            keywords = listOf("职业后缀", "職業後綴", "人物后缀", "occupation", "agent", "كەسىپ", "چى"),
        ),
        AffixGuide(
            id = "deriv_ghuchi",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "施动者后缀 (-غۇچى / -گۈچى / -قۇچى / -كۈچى)",
                "施動者後綴 (-غۇچى / -گۈچى / -قۇچى / -كۈچى)",
                "Agentive Noun (-ghuchi / -güchi / -quchi / -küchi)",
                "行為者名詞 (-غۇچى / -گۈچى / -قۇچى / -كۈچى)",
                "قىلغۇچى قوشۇمچىسى (-غۇچى / -گۈچى / -قۇچى / -كۈچى)",
                "Qilghuchi qoshumchisi (-ghuchi / -güchi / -quchi / -küchi)",
            ),
            summary = m6(
                "接在动词词干后表示“做某动作的人或工具”（如 ئوقۇغۇچى 学生/读者、ئوقۇتقۇچى 老师）。",
                "接在動詞詞幹後表示「做某動作的人或工具」（如 ئوقۇغۇچى 學生／讀者、ئوقۇتقۇچى 老師）。",
                "Attaches to verb stems to form agent nouns (“one who does / -er”, e.g. oqughuchi = student, oqutquchi = teacher).",
                "動詞語幹から行為者名詞（例：ئوقۇغۇچى ＝ 学生、ئوقۇتقۇچى ＝ 教師）を作ります。",
                "پېئىلدىن شۇ ئىشنى قىلغۇچى شەخس ياكى ئەسۋابنى ياسايدۇ.",
                "Pé’ildin shu ishni qilghuchi shexis yaki eswabni yasaydu.",
            ),
            harmonyNote = m6(
                "遵循与格四变体规律：后舌用 غ/ق，前舌用 گ/ك；清辅音后清化为 ق/ك。",
                "遵循與格四變體規律：後舌用 غ/ق，前舌用 گ/ك；清子音後清化為 ق/ك。",
                "Same 4-way front/back and voicing alternation as dative: -ghuchi/-güchi/-quchi/-küchi.",
                "与格と同じ4通りの交替規則です。",
                "قېلىن/ئىنچىكە ۋە جاراڭلىق/جاراڭسىز بويىچە تۆت شەكلى بار.",
                "Qélin/inchike we jarangliq/jarangsiz boyiche töt shekli bar.",
            ),
            usageScenarios = l6(
                listOf("学生/读者：ئوقۇغۇچى", "教师：ئوقۇتقۇچى", "作者：يازغۇچى"),
                listOf("學生／讀者：ئوقۇغۇچى", "教師：ئوقۇتقۇچى", "作者：يازغۇچى"),
                listOf("Student: oqughuchi", "Teacher: oqutquchi", "Writer: yazghuchi"),
                listOf("学生：ئوقۇغۇچى", "教師：ئوقۇتقۇچى", "作家：يازغۇچى"),
                listOf("ئوقۇغۇچى، ئوقۇتقۇچى", "يازغۇچى"),
                listOf("oqughuchi, oqutquchi", "yazghuchi"),
            ),
            variants = listOf(
                v("-غۇچى", "-ghuchi", m6("后舌 + 元音/浊辅音", "後舌 + 母音／濁子音", "Back + vowel/voiced", "後舌＋母音／有声", "قېلىن + جاراڭلىق", "Qélin + jarangliq"), "يازغۇچى", "yazghuchi", m6("作家", "作家", "writer", "作家", "يازغۇچى", "yazghuchi")),
                v("-گۈچى", "-güchi", m6("前舌 + 元音/浊辅音", "前舌 + 母音／濁子音", "Front + vowel/voiced", "前舌＋母音／有声", "ئىنچىكە + جاراڭلىق", "Inchike + jarangliq"), "كۆرگۈچى", "körguchi".replace("gu", "gü"), m6("观众/观看者", "觀眾／觀看者", "viewer", "視聴者", "كۆرگۈچى", "körguchi".replace("gu", "gü"))),
                v("-قۇچى", "-quchi", m6("后舌 + 清辅音", "後舌 + 清子音", "Back + voiceless", "後舌＋無声", "قېلىن + جاراڭسىز", "Qélin + jarangsiz"), "ئوقۇتقۇچى", "oqutquchi", m6("教师", "教師", "teacher", "教師", "ئوقۇتقۇچى", "oqutquchi")),
                v("-كۈچى", "-küchi", m6("前舌 + 清辅音", "前舌 + 清子音", "Front + voiceless", "前舌＋無声", "ئىنچىكە + جاراڭسىز", "Inchike + jarangsiz"), "تۈزەتكۈچى", "tüzetküchi", m6("校对者/修正者", "校對者／修正者", "corrector / editor", "校正者", "تۈزەتكۈچى", "tüzetküchi")),
            ),
            arabicForms = listOf("غۇچى", "گۈچى", "قۇچى", "كۈچى"),
            latinForms = listOf("ghuchi", "güchi", "quchi", "küchi"),
            keywords = listOf("施动者", "施動者", "ghuchi", "quchi", "actor", "agentive"),
        ),
        AffixGuide(
            id = "deriv_la",
            role = MorphemeRole.DERIVATIONAL,
            shortName = m6(
                "名词变动词后缀 (-لا / -لە)",
                "名詞變動詞後綴 (-لا / -لە)",
                "Verbalizer (-la / -le)",
                "動詞化接尾辞 (-لا / -لە)",
                "پېئىل ياسىغۇچى (-لا / -لە)",
                "Pé’il yasighuchi (-la / -le)",
            ),
            summary = m6(
                "最常用的名词/形容词转动词后缀（如 ئىش → ئىشلىمەك 工作，باش → باشلىماق 开始）。",
                "最常用的名詞／形容詞轉動詞後綴（如 ئىش → ئىشلىمەك 工作，باش → باشلىماق 開始）。",
                "Productive denominal verbalizer (e.g. ish → ishlimek “to work”, bash → bashlimaq “to begin”).",
                "名詞や形容詞を動詞化する代表的な接尾辞（例：باش→باشلىماق「始める」）。",
                "ئىسىم ياكى سۈپەتتىن پېئىل ياسايدۇ.",
                "Isim yaki süpettin pé’il yasaydu.",
            ),
            harmonyNote = m6(
                "后舌词干用 -لا，前舌词干用 -لە；后续接 -ماق/-دى/-پ 等时常发生开音节抬高为 -لى-（如 باشلىدى）。",
                "後舌詞幹用 -لا，前舌詞幹用 -لە；後續接 -ماق/-دى/-پ 等時常發生開音節抬高為 -لى-（如 باشلىدى）。",
                "Back stems take -la, front stems take -le; raises to -li- in unstressed open syllables (bashlidi).",
                "後舌は -لا、前舌は -لە。開音節では -لى- に上昇します。",
                "قېلىن سۆزگە -لا، ئىنچىكە سۆزگە -لە؛ ئاجىزلىشىپ -لى- غا ئۆزگىرىدۇ.",
                "Qélin sözge -la, inchike sözge -le; ajizliship -li- gha özgiridu.",
            ),
            usageScenarios = l6(
                listOf("工作：ئىش → ئىشلىدى（工作了）", "开始：باش → باشلىماق（开始）"),
                listOf("工作：ئىش → ئىشلىدى（工作了）", "開始：باش → باشلىماق（開始）"),
                listOf("To work: ish → ishlidi", "To begin: bash → bashlimaq"),
                listOf("働く：ئىش → ئىشلىدى", "始める：باش → باشلىماق"),
                listOf("ئىش → ئىشلىدى", "باش → باشلىماق"),
                listOf("ish → ishlidi", "bash → bashlimaq"),
            ),
            variants = listOf(
                v("-لا", "-la", m6("后舌词干", "後舌詞幹", "Back stems", "後舌語幹", "قېلىن سۆز", "Qélin söz"), "باشلىماق", "bashlimaq", m6("开始", "開始", "to begin", "始める", "باشلىماق", "bashlimaq")),
                v("-لە", "-le", m6("前舌词干", "前舌詞幹", "Front stems", "前舌語幹", "ئىنچىكە سۆز", "Inchike söz"), "ئىشلىمەك", "ishlimek", m6("工作", "工作", "to work", "働く", "ئىشلىمەك", "ishlimek")),
            ),
            arabicForms = listOf("لا", "لە"),
            latinForms = listOf("la", "le"),
            keywords = listOf("动词化", "動詞化", "verbalizer", "denominal"),
        ),
        AffixGuide(
            id = "particle_mu",
            role = MorphemeRole.PARTICIPLE,
            shortName = m6(
                "疑问/强调助词 (-مۇ)",
                "疑問／強調助詞 (-مۇ)",
                "Question / Focus Particle (-mu)",
                "疑問・強調助詞 (-مۇ)",
                "سوئال / تەكىتلەش يۈكلىمىسى (-مۇ)",
                "So’al / tekitlesh yüklimisi (-mu)",
            ),
            summary = m6(
                "构成一般疑问句（“吗？”），或表示“也/连……都”的强调语气（如 ياخشىمۇسىز 您好吗？）。",
                "構成一般疑問句（「嗎？」），或表示「也／連……都」的強調語氣（如 ياخشىمۇسىز 您好嗎？）。",
                "Forms yes/no questions (“...?”) or adds inclusive focus (“also / even”), e.g. yaxshimusiz (“how are you?”).",
                "疑問文（「〜ですか？」）または「〜も・〜さえ」という強調を表します（例：ياخشىمۇسىز）。",
                "سوئال جۈملە ياسايدۇ ياكى «ھەم/تېخى» مەنىسىدە تەكىتلەيدۇ.",
                "So’al jümle yasaydu yaki «hem/téxi» meniside tekitleydu.",
            ),
            harmonyNote = m6(
                "标准形式统一为 -مۇ，在人称尾缀之前常连写（如 ياخشىمۇسىز、كەلدىمۇ）。",
                "標準形式統一為 -مۇ，在人稱尾綴之前常連寫（如 ياخشىمۇسىز、كەلدىمۇ）。",
                "Invariant spelling -mu; attaches directly to predicates before personal endings (yaxshimusiz).",
                "統一表記 -مۇ。述語に直接付き、人称語尾の前に置かれることもあります。",
                "بىر خىل -مۇ شەكلىدە يېزىلىدۇ.",
                "Bir xil -mu sheklide yézilidu.",
            ),
            usageScenarios = l6(
                listOf("一般疑问：ياخشىمۇسىز？（您好吗？）", "过去疑问：كەلدىمۇ？（来了吗？）", "“也”：مەنمۇ بارىمەن（我也去）"),
                listOf("一般疑問：ياخشىمۇسىز？（您好嗎？）", "過去疑問：كەلدىمۇ？（來了嗎？）", "「也」：مەنمۇ بارىمەن（我也去）"),
                listOf("Greeting: yaxshimusiz? (how are you?)", "Question: keldimu? (did they come?)", "Inclusive: menmu barimen (I'm going too)"),
                listOf("挨拶：ياخشىمۇسىز？（お元気ですか？）", "疑問：كەلدىمۇ？（来ましたか？）", "「〜も」：مەنمۇ بارىمەن（私も行く）"),
                listOf("ياخشىمۇسىز؟", "كەلدىمۇ؟", "مەنمۇ بارىمەن"),
                listOf("yaxshimusiz?", "keldimu?", "menmu barimen"),
            ),
            variants = listOf(
                v("-مۇ", "-mu", m6("接于谓语或焦点词后", "接於謂語或焦點詞後", "Attaches to predicates or focused words", "述語または焦点語に接続", "خەۋەر ياكى ئېنىقلىنغان سۆزگە ئۇلىنىدۇ", "Xewer yaki éniqlin’ghan sözge ulinidu"), "ياخشىمۇسىز؟", "yaxshimusiz?", m6("您好吗？", "您好嗎？", "How are you?", "お元気ですか？", "ياخشىمۇسىز؟", "yaxshimusiz?")),
            ),
            arabicForms = listOf("مۇ"),
            latinForms = listOf("mu"),
            keywords = listOf("疑问", "疑問", "助词", "助詞", "吗", "嗎", "question particle", "سوئال", "مۇ", "mu"),
        ),
    )

    private val BY_ID: Map<String, AffixGuide> = buildMap {
        for (guide in ALL_GUIDES) {
            put(guide.id, guide)
            for (rel in guide.relatedTagIds) {
                put(rel, guide)
            }
        }
    }

    fun findById(tagId: String): AffixGuide? = BY_ID[tagId]

    /**
     * Detects whether a user's search query matches one or more Uyghur grammatical affixes
     * (either directly by Arabic/Latin suffix form, or by multilingual grammar term keywords).
     *
     * Guard: bare single characters without explicit `-` (e.g. `a`, `i`, `m`, `ى`) do NOT trigger
     * affix bubbles so ordinary dictionary browsing remains noise-free.
     */
    fun matchQuery(rawQuery: String, normalizedChinese: String = ""): List<AffixGuide> {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return emptyList()

        val hasExplicitHyphen = trimmed.startsWith('-') || trimmed.startsWith('−') ||
            trimmed.endsWith('-') || trimmed.endsWith('−')
        val stripped = trimmed.trim('-', '−', ' ').trim()
        if (stripped.isEmpty()) return emptyList()

        // No-noise guard for single bare letters without hyphen
        if (!hasExplicitHyphen && stripped.length == 1) {
            return emptyList()
        }

        val arNorm = UyghurScriptConverter.normalizeArabic(stripped)
            .removePrefix("\u0626") // allow `ئىم`/`ئىش`/`ئىپ` to match `ىم`/`ىش`/`ىپ`
        val latFold = UyghurScriptConverter.foldLatinToAscii(stripped)
        val qLower = stripped.lowercase()
        val zhLower = normalizedChinese.trim().lowercase()

        val scored = mutableListOf<Pair<Int, AffixGuide>>()
        for (guide in ALL_GUIDES) {
            var bestScore = 0

            // 1. Exact Arabic / Latin affix form match
            val exactAr = guide.arabicForms.any { arNorm == it }
            val exactLat = latFold.isNotEmpty() && guide.latinForms.any {
                latFold == UyghurScriptConverter.foldLatinToAscii(it)
            }
            if (exactAr || exactLat) {
                bestScore = 100
            }

            // 2. Exact keyword match (e.g. "属格", "dative", "plural", "ئىگىلىك كېلىش")
            if (bestScore < 90) {
                val exactKw = guide.keywords.any { kw ->
                    val kwL = kw.lowercase()
                    kwL == qLower || (zhLower.isNotEmpty() && kwL == zhLower) || kwL == arNorm
                }
                if (exactKw) bestScore = 90
            }

            // 3. Substring keyword match (only for meaningful lengths)
            if (bestScore < 70) {
                val zhHasCjk = zhLower.any { it.code in 0x3400..0x9FFF }
                val partialKw = guide.keywords.any { kw ->
                    val kwL = kw.lowercase()
                    val kwIsCjkOrAr = kwL.any { it.code in 0x0600..0x06FF || it.code in 0x3400..0x9FFF }
                    val minQueryLen = if (kwIsCjkOrAr) 2 else 4
                    val queryMatches = (qLower.length >= minQueryLen && kwL.contains(qLower)) ||
                        (zhHasCjk && zhLower.length >= 2 && kwL.contains(zhLower))
                    val kwMatchesQuery = (kwL.length >= minQueryLen && qLower.contains(kwL)) ||
                        (zhHasCjk && kwIsCjkOrAr && kwL.length >= 2 && zhLower.contains(kwL))
                    queryMatches || kwMatchesQuery
                }
                if (partialKw) bestScore = 70
            }

            if (bestScore > 0) {
                // Slight tie-break boost when explicit hyphen is used
                if (hasExplicitHyphen) bestScore += 5
                scored.add(bestScore to guide)
            }
        }

        return scored
            .sortedByDescending { it.first }
            .map { it.second }
            .distinctBy { it.id }
            .take(3)
    }
}
