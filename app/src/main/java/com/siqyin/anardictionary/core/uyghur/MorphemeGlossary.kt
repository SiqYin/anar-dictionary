package com.siqyin.anardictionary.core.uyghur

enum class MorphemeRole {
    STEM,
    PLURAL,
    POSSESSIVE,
    CASE,
    NEGATION,
    TENSE,
    PERSON,
    PARTICIPLE,
    DERIVATIONAL,
}

data class MorphemePart(
    val arabic: String,
    val latin: String,
    val role: MorphemeRole,
    val tagId: String,
)

data class AffixExplanation(
    val tagId: String,
    val role: MorphemeRole,
    val title: Map<String, String>,
    val detail: Map<String, String>,
)

/**
 * 6-language grammatical explanation dictionary for Uyghur agglutinative affixes.
 * Keys: `zh-Hans`, `zh-Hant`, `en`, `ja`, `ug`, `ug-Latn`.
 */
object MorphemeGlossary {

    private fun entry(
        tagId: String,
        role: MorphemeRole,
        zhHansTitle: String, zhHansDetail: String,
        zhHantTitle: String, zhHantDetail: String,
        enTitle: String, enDetail: String,
        jaTitle: String, jaDetail: String,
        ugTitle: String, ugDetail: String,
        ugLatnTitle: String, ugLatnDetail: String,
    ) = tagId to AffixExplanation(
        tagId = tagId,
        role = role,
        title = mapOf(
            "zh-Hans" to zhHansTitle,
            "zh-Hant" to zhHantTitle,
            "en" to enTitle,
            "ja" to jaTitle,
            "ug" to ugTitle,
            "ug-Latn" to ugLatnTitle,
        ),
        detail = mapOf(
            "zh-Hans" to zhHansDetail,
            "zh-Hant" to zhHantDetail,
            "en" to enDetail,
            "ja" to jaDetail,
            "ug" to ugDetail,
            "ug-Latn" to ugLatnDetail,
        ),
    )

    private val MAP: Map<String, AffixExplanation> = mapOf(
        entry(
            "stem", MorphemeRole.STEM,
            "词根 / 词干", "词的核心语义部分，后续的格、数、人称、时态等黏着尾缀都接在词干之后。",
            "詞根／詞幹", "詞的核心語義部分，後續的格、數、人稱、時態等黏著尾綴都接在詞幹之後。",
            "Stem / Root", "The lexical core of the word to which grammatical suffixes attach.",
            "語幹・語根", "語の中核となる意味部分です。格・数・人称・時制などの接尾辞はこの後に接続します。",
            "تۈپ سۆز / سۆز ئۆزىكى", "سۆزنىڭ ئاساسىي مەنىسىنى بىلدۈرىدىغان قىسمى؛ قوشۇمچىلار مۇشۇ قىسىمغا ئۇلىنىدۇ.",
            "Tüp söz / Söz öziki", "Sözning asasiy menisini bildüridighan qismi; qoshumchilar mushu qisimgha ulinidu.",
        ),
        entry(
            "plural", MorphemeRole.PLURAL,
            "复数尾缀 (-لار / -لەر)", "表示名词的复数（“们、多个”）。后舌元音词接 -لار，前舌元音词接 -لەر。",
            "複數尾綴 (-لار / -لەر)", "表示名詞的複數（「們、多個」）。後舌母音詞接 -لار，前舌母音詞接 -لەر。",
            "Plural (-lar / -ler)", "Marks plural number on nouns. Uses -lar with back vowels and -ler with front vowels.",
            "複数接尾辞 (-لار / -لەر)", "名詞の複数を表します。後舌母音語幹には -لار、前舌母音語幹には -لەر が付きます。",
            "كۆپلۈك قوشۇمچىسى (-لار / -لەر)", "ئىسىملارنىڭ كۆپلۈكىنى بىلدۈرىدۇ. قېلىن سوزۇق تاۋۇشلارغا -لار، ئىنچىكە سوزۇق تاۋۇشلارغا -لەر قوشۇلىدۇ.",
            "Köplük qoshumchisi (-lar / -ler)", "Isimlarning köplükini bildüridu. Qélin sozuq tawushlargha -lar, inchike sozuq tawushlargha -ler qoshulidu.",
        ),
        entry(
            "case_gen", MorphemeRole.CASE,
            "属格 / 所有格 (-نىڭ)", "表示“……的”，用于表达所属、部分与整体关系（如：بەش ئاناسىرنىڭ بىرى = 五种元素“的”之一）。",
            "屬格／所有格 (-نىڭ)", "表示「……的」，用於表達所屬、部分與整體關係（如：بەش ئاناسىرنىڭ بىرى = 五種元素「的」之一）。",
            "Genitive Case (-ning)", "Indicates possession or part-whole relation (“of / 's”), e.g. besh anasir-ning biri (“one of the five elements”).",
            "属格・所有格 (-نىڭ)", "所有や部分と全体の関係（「〜の」）を表します（例：بەش ئاناسىرنىڭ بىرى ＝ 五つの要素「の」一つ）。",
            "ئىگىلىك كېلىش (-نىڭ)", "بىر نەرسىنىڭ ئىگىسى ياكى قىسىم-پۈتۈن مۇناسىۋىتىنى بىلدۈرىدۇ.",
            "Igilik kélish (-ning)", "Bir nersining igisi yaki qisim-pütün munasiwitini bildüridu.",
        ),
        entry(
            "case_acc", MorphemeRole.CASE,
            "宾格 / 受格 (-نى)", "标记动作的特定/已知直接宾语（把……）。",
            "賓格／受格 (-نى)", "標記動作的特定／已知直接受詞（把……）。",
            "Accusative Case (-ni)", "Marks a definite or specific direct object of a transitive verb.",
            "対格 (-نى)", "他動詞の特定された直接目的語（「〜を」）を示します。",
            "چۈشۈم كېلىش (-نى)", "ھەرىكەتنىڭ ئېنىق ئوبيېكتىنى كۆرسىتىدۇ.",
            "Chüshüm kélish (-ni)", "Hereketning éniq obyéktini körsitidu.",
        ),
        entry(
            "case_dat", MorphemeRole.CASE,
            "与格 / 向格 (-غا / -گە / -قا / -كە)", "表示动作的方向、对象或目的地（“向、到、给……”）。清辅音后清化为 -قا/-كە，浊辅音/元音后为 -غا/-گە。",
            "與格／向格 (-غا / -گە / -قا / -كە)", "表示動作的方向、對象或目的地（「向、到、給……」）。清子音後清化為 -قا/-كە，濁子音／母音後為 -غا/-گە。",
            "Dative Case (-gha / -ge / -qa / -ke)", "Indicates direction, recipient, or goal (“to / toward / for”). Assimilates in voicing and vowel harmony.",
            "与格・方向格 (-غا / -گە / -قا / -كە)", "方向・到達点・受け手（「〜へ、〜に」）を表し、母音調和と無声化に従います。",
            "يۆنىلىش كېلىش (-غا / -گە / -قا / -كە)", "ئىش-ھەرىكەتنىڭ يۆنىلىشى، مەنزىلى ياكى ئوبيېكتىنى بىلدۈرىدۇ.",
            "Yönilish kélish (-gha / -ge / -qa / -ke)", "Ish-hereketning yönilishi, menzili yaki obyéktini bildüridu.",
        ),
        entry(
            "case_loc", MorphemeRole.CASE,
            "位格 / 处格 (-دا / -دە / -تا / -تە)", "表示位置或时间（“在……里/上/时”）。清辅音后用 -تا/-تە。",
            "位格／處格 (-دا / -دە / -تا / -تە)", "表示位置或時間（「在……裡／上／時」）。清子音後用 -تا/-تە。",
            "Locative Case (-da / -de / -ta / -te)", "Marks location or time (“in / at / on”). Devoices to -ta/-te after voiceless consonants.",
            "位格・処格 (-دا / -دە / -تا / -تە)", "場所や時間（「〜で、〜に」）を表します。無声子音の後は -تا/-تە になります。",
            "ئورۇن كېلىش (-دا / -دە / -تا / -تە)", "ئورۇن ياكى ۋاقىتنى بىلدۈرىدۇ.",
            "Orun kélish (-da / -de / -ta / -te)", "Orun yaki waqitni bildüridu.",
        ),
        entry(
            "case_abl", MorphemeRole.CASE,
            "从格 / 离格 (-دىن / -تىن)", "表示起点、来源或比较基准（“从……、比……”）。清辅音后用 -تىن。",
            "從格／離格 (-دىن / -تىن)", "表示起點、來源或比較基準（「從……、比……」）。清子音後用 -تىن。",
            "Ablative Case (-din / -tin)", "Marks origin, separation, or comparison (“from / out of / than”).",
            "奪格・離格 (-دىن / -تىن)", "起点・由来・比較の基準（「〜から、〜より」）を表します。",
            "چىقىش كېلىش (-دىن / -تىن)", "ھەرىكەتنىڭ باشلىنىش نۇقتىسى ياكى مەنبەسىنى بىلدۈرىدۇ.",
            "Chiqish kélish (-din / -tin)", "Hereketning bashlinish nuqtisi yaki menbesini bildüridu.",
        ),
        entry(
            "case_locqual", MorphemeRole.CASE,
            "处所定语后缀 (-دىكى / -تىكى)", "将地点/时间词转化为定语（“在……里面的/的”）。",
            "處所定語後綴 (-دىكى / -تىكى)", "將地點／時間詞轉化為定語（「在……裡面的／的」）。",
            "Locative-Adjectival (-diki / -tiki)", "Turns a location/time expression into a modifier (“located in / from”).",
            "場所形容詞化 (-دىكى / -تىكى)", "場所や時間の表現を修飾語（「〜にある」）に変えます。",
            "ئورۇن-سۈپەت قوشۇمچىسى (-دىكى / -تىكى)", "ئورۇن ياكى ۋاقىت سۆزلىرىنى سۈپەت (ئېنىقلىغۇچى) غا ئايلاندۇرىدۇ.",
            "Orun-süpet qoshumchisi (-diki / -tiki)", "Orun yaki waqit sözlirini süpet (éniqlighuchi) gha aylanduridu.",
        ),
        entry(
            "case_lim", MorphemeRole.CASE,
            "限格 (-غىچە / -گىچە / -قىچە / -كىچە)", "表示时间或空间的终点（“直到……”）。",
            "限格 (-غىچە / -گىچە / -قىچە / -كىچە)", "表示時間或空間的終點（「直到……」）。",
            "Limitative (-ghiche / -giche / -qiche / -kiche)", "Marks an endpoint in time or space (“until / up to / as far as”).",
            "限界格 (-غىچە / -گىچە / -قىچە / -كىچە)", "時間・空間の到達限界（「〜まで」）を表します。",
            "چەك كېلىش (-غىچە / -گىچە / -قىچە / -كىچە)", "ۋاقىت ياكى ماكاننىڭ چېكىنى بىلدۈرىدۇ.",
            "Chek kélish (-ghiche / -giche / -qiche / -kiche)", "Waqit yaki makanning chékini bildüridu.",
        ),
        entry(
            "case_sim", MorphemeRole.CASE,
            "比拟后缀 (-دەك / -تەك)", "表示相似（“像……一样”）。",
            "比擬後綴 (-دەك / -تەك)", "表示相似（「像……一樣」）。",
            "Similative (-dek / -tek)", "Expresses likeness (“like / similar to / as ... as”).",
            "類似接尾辞 (-دەك / -تەك)", "類似・比喩（「〜のように」）を表します。",
            "ئوخشىتىش قوشۇمچىسى (-دەك / -تەك)", "ئوخشىتىشنى (…دەك، …تەك) بىلدۈرىدۇ.",
            "Oxshitish qoshumchisi (-dek / -tek)", "Oxshitishni (…dek, …tek) bildüridu.",
        ),
        entry(
            "poss_1sg", MorphemeRole.POSSESSIVE,
            "第一人称单数领属 (-م / -ىم / -ۇم / -ۈم)", "表示“我的……”。圆唇元音词尾随唇音和谐变为 -ۇم/-ۈم。",
            "第一人稱單數領屬 (-م / -ىم / -ۇم / -ۈم)", "表示「我的……」。圓唇母音詞尾隨唇音和諧變為 -ۇم/-ۈم。",
            "1st Person Singular Possessive (“my”)", "Marks possession by “I” (-m / -im / -um / -üm, following vowel rounding harmony).",
            "1人称単数所有（「私の」）", "「私の〜」を表します。円唇調和により -ۇم/-ۈم に変化します。",
            "1-شەخس بىرلىك تەۋەلىك (-م / -ىم / -ۇم / -ۈم)", "«مېنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ.",
            "1-shexis birlik tewelik (-m / -im / -um / -üm)", "«méning» dégen tewelikni bildüridu.",
        ),
        entry(
            "poss_2sg", MorphemeRole.POSSESSIVE,
            "第二人称单数领属 (-ڭ / -ىڭ / -ۇڭ / -ۈڭ)", "表示“你的……”。随圆唇和谐变为 -ۇڭ/-ۈڭ。",
            "第二人稱單數領屬 (-ڭ / -ىڭ / -ۇڭ / -ۈڭ)", "表示「你的……」。隨圓唇和諧變為 -ۇڭ/-ۈڭ。",
            "2nd Person Singular Possessive (“your”)", "Marks informal singular possession (“your”).",
            "2人称単数所有（「あなたの」）", "親称の「あなたの〜」を表します。",
            "2-شەخس بىرلىك تەۋەلىك (-ڭ / -ىڭ / -ۇڭ / -ۈڭ)", "«سېنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ.",
            "2-shexis birlik tewelik (-ng / -ing / -ung / -üng)", "«séning» dégen tewelikni bildüridu.",
        ),
        entry(
            "poss_3", MorphemeRole.POSSESSIVE,
            "第三人称领属 (-ى / -سى)", "表示“他的/她的/它的/他们的”（如：بىر + -ى = بىرى = 其中之一）。辅音结尾接 -ى，元音结尾接 -سى。",
            "第三人稱領屬 (-ى / -سى)", "表示「他的／她的／它的／他們的」（如：بىر + -ى = بىرى = 其中之一）。子音結尾接 -ى，母音結尾接 -سى。",
            "3rd Person Possessive (-i / -si)", "Marks 3rd person possession (“his/her/its/their” or “one of them”, e.g. bir-i).",
            "3人称所有 (-ى / -سى)", "「彼／彼女／それ／彼らの〜」を表します（例：بىرى ＝ その一つ）。",
            "3-شەخس تەۋەلىك (-ى / -سى)", "«ئۇنىڭ / ئۇلارنىڭ» تەۋەلىكىنى بىلدۈرىدۇ (مەسىلەن: بىر + -ى = بىرى).",
            "3-shexis tewelik (-i / -si)", "«uning / ularning» tewelikini bildüridu (mesilen: bir + -i = biri).",
        ),
        entry(
            "poss_1pl", MorphemeRole.POSSESSIVE,
            "第一人称复数领属 (-مىز / -ىمىز / -ۇمىز / -ۈمىز)", "表示“我们的……”。",
            "第一人稱複數領屬 (-مىز / -ىمىز / -ۇمىز / -ۈمىز)", "表示「我們的……」。",
            "1st Person Plural Possessive (“our”)", "Marks possession by “we”.",
            "1人称複数所有（「私たちの」）", "「私たちの〜」を表します。",
            "1-شەخس كۆپلۈك تەۋەلىك (-مىز / -ىمىز / -ۇمىز / -ۈمىز)", "«بىزنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ.",
            "1-shexis köplük tewelik (-miz / -imiz / -umiz / -ümiz)", "«bizning» dégen tewelikni bildüridu.",
        ),
        entry(
            "poss_2pl", MorphemeRole.POSSESSIVE,
            "第二人称复数领属 (-ڭلار / -ىڭلار)", "表示“你们的……”。",
            "第二人稱複數領屬 (-ڭلار / -ىڭلار)", "表示「你們的……」。",
            "2nd Person Plural Possessive (“your [pl.]”)", "Marks plural possession (“your”).",
            "2人称複数所有（「あなたたちの」）", "複数の「あなたたちの〜」を表します。",
            "2-شەخس كۆپلۈك تەۋەلىك (-ڭلار / -ىڭلار)", "«سىلەرنىڭ» دېگەن تەۋەلىكنى بىلدۈرىدۇ.",
            "2-shexis köplük tewelik (-nglar / -inglar)", "«silerning» dégen tewelikni bildüridu.",
        ),
        entry(
            "neg", MorphemeRole.NEGATION,
            "动词否定后缀 (-ما / -مە / -مى)", "表示动作的否定（“不、没有”）。",
            "動詞否定後綴 (-ما / -مە / -مى)", "表示動作的否定（「不、沒有」）。",
            "Verbal Negation (-ma / -me / -mi)", "Negates a verb stem (“not / did not”).",
            "動詞否定 (-ما / -مە / -مى)", "動詞を否定形（「〜ない・〜なかった」）にします。",
            "ئىنكار قوشۇمچىسى (-ما / -مە / -مى)", "پېئىلنىڭ بولۇشسىز (ئىنكار) شەكلىنى ياسايدۇ.",
            "Inkar qoshumchisi (-ma / -me / -mi)", "Pé’ilning bolushsiz (inkar) sheklini yasaydu.",
        ),
        entry(
            "tense_pres", MorphemeRole.TENSE,
            "现在—将来时 (-ى / -ا / -ە / -ي)", "表示习惯性动作、一般现在时或将要发生的动作。",
            "現在—將來時 (-ى / -ا / -ە / -ي)", "表示習慣性動作、一般現在時或將要發生的動作。",
            "Present-Future Tense (-i / -a / -e / -y)", "Imperfective present/future aspect for habitual or upcoming actions.",
            "現在・未来時制 (-ى / -ا / -ە / -ي)", "習慣的動作や現在・未来の出来事を表します。",
            "ھازىرقى-كەلگۈسى زامان (-ى / -ا / -ە / -ي)", "ئادەتتىكى ياكى كەلگۈسىدە بولىدىغان ھەرىكەتنى بىلدۈرىدۇ.",
            "Hazirqi-kelgüsi zaman (-i / -a / -e / -y)", "Adettiki yaki kelgüside bolidighan hereketni bildüridu.",
        ),
        entry(
            "tense_past", MorphemeRole.TENSE,
            "确信过去时 (-دى / -تى)", "表示说话人亲历或确信已完成的过去动作。清辅音后用 -تى。",
            "確信過去時 (-دى / -تى)", "表示說話人親歷或確信已完成的過去動作。清子音後用 -تى。",
            "Definite Past Tense (-di / -ti)", "Marks a completed, directly known past action. Devoices to -ti after voiceless consonants.",
            "過去時制 (-دى / -تى)", "完了した確実な過去の動作（「〜した」）を表します。",
            "ئۆتكەن زامان (-دى / -تى)", "تەسەۋۋۇردىكى ئەمەس، ئېنىق بولۇپ ئۆتكەن ھەرىكەتنى بىلدۈرىدۇ.",
            "Ötken zaman (-di / -ti)", "Éniq bolup ötken hereketni bildüridu.",
        ),
        entry(
            "tense_cont", MorphemeRole.TENSE,
            "现在进行时 (-ۋاتى)", "表示动作此刻正在发生（“正在……”）。",
            "現在進行時 (-ۋاتى)", "表示動作此刻正在發生（「正在……」）。",
            "Continuous Tense (-wati)", "Marks an action currently in progress (“is doing”).",
            "現在進行 (-ۋاتى)", "今まさに進行中の動作（「〜している」）を表します。",
            "داۋاملىشىۋاتقان ھازىرقى زامان (-ۋاتى)", "ھەرىكەتنىڭ ھازىر داۋاملىشىۋاتقانلىقىنى بىلدۈرىدۇ.",
            "Dawamlishiwatqan hazirqi zaman (-wati)", "Hereketning hazir dawamlishiwatqanliqini bildüridu.",
        ),
        entry(
            "part_past", MorphemeRole.PARTICIPLE,
            "过去分词 (-غان / -گەن / -قان / -كەن)", "构成“……了的”形容词性动词，也可用于完成/间接过去时。",
            "過去分詞 (-غان / -گەن / -قان / -كەن)", "構成「……了的」形容詞性動詞，也可用於完成／間接過去時。",
            "Past Participle (-ghan / -gen / -qan / -ken)", "Forms a past/perfect participle (“that did / having done”).",
            "過去分詞 (-غان / -گەن / -قان / -كەن)", "「〜した（ことのある）」という連体修飾・完了表現を作ります。",
            "ئۆتكەن زامان سۈپەتدېشى (-غان / -گەن / -قان / -كەن)", "ئىش-ھەرىكەتنى سۈپەت قىلىپ ئىپادىلەيدۇ.",
            "Ötken zaman süpetdéshi (-ghan / -gen / -qan / -ken)", "Ish-hereketni süpet qilip ipdileydu.",
        ),
        entry(
            "verbal_noun", MorphemeRole.DERIVATIONAL,
            "动名词后缀 (-ىش / -ۇش / -ۈش / -ش)", "将动词词干名词化（“……的行为/做……”）。",
            "動名詞後綴 (-ىش / -ۇش / -ۈش / -ش)", "將動詞詞幹名詞化（「……的行為／做……」）。",
            "Verbal Noun (-ish / -ush / -üsh / -sh)", "Nominalizes a verb stem (“the act of doing”).",
            "動名詞 (-ىش / -ۇش / -ۈش / -ش)", "動詞語幹を名詞化（「〜すること」）します。",
            "ئىسىمداش قوشۇمچىسى (-ىش / -ۇش / -ۈش / -ش)", "پېئىلنى ئىسىمغا ئايلاندۇرىدۇ.",
            "Isimdash qoshumchisi (-ish / -ush / -üsh / -sh)", "Pé’ilni isimgha aylanduridu.",
        ),
        entry(
            "infinitive", MorphemeRole.DERIVATIONAL,
            "动词不定式 (-ماق / -مەك)", "词典中动词的标准原形词尾。",
            "動詞不定式 (-ماق / -مەك)", "詞典中動詞的標準原形詞尾。",
            "Infinitive (-maq / -mek)", "Citation (dictionary) form of a Uyghur verb.",
            "不定詞 (-ماق / -مەك)", "辞書の標準見出し形となる動詞語尾です。",
            "ھەرىكەت نامى (-ماق / -مەك)", "لۇغەتتىكى پېئىلنىڭ ئەسلى شەكلى.",
            "Hereket nami (-maq / -mek)", "Lughettiki pé’ilning esli shekli.",
        ),
        entry(
            "pers_1sg", MorphemeRole.PERSON,
            "第一人称单数谓语 (-مەن / -م)", "主语为“我”（مەن）。现在/进行时用 -مەن，过去时用 -م。",
            "第一人稱單數謂語 (-مەن / -م)", "主語為「我」（مەن）。現在／進行時用 -مەن，過去時用 -م。",
            "1st Person Singular (“I”)", "Subject agreement marker for “I” (-men present, -m past).",
            "1人称単数（「私は」）", "主語が「私」であることを示す人称語尾です。",
            "1-شەخس بىرلىك (-مەن / -م)", "ئىگە «مەن» ئىكەنلىكىنى كۆرسىتىدۇ.",
            "1-shexis birlik (-men / -m)", "Ige «men» ikenlikini körsitidu.",
        ),
        entry(
            "pers_2sg", MorphemeRole.PERSON,
            "第二人称单数谓语 (-سەن / -ڭ)", "主语为“你”（سەن）。现在/进行时用 -سەن，过去时用 -ڭ。",
            "第二人稱單數謂語 (-سەن / -ڭ)", "主語為「你」（سەن）。現在／進行時用 -سەن，過去時用 -ڭ。",
            "2nd Person Singular (“you”)", "Informal subject agreement marker for “you”.",
            "2人称単数（「あなたは」）", "親称の主語「あなた」を示す人称語尾です。",
            "2-شەخس بىرلىك (-سەن / -ڭ)", "ئىگە «سەن» ئىكەنلىكىنى كۆرسىتىدۇ.",
            "2-shexis birlik (-sen / -ng)", "Ige «sen» ikenlikini körsitidu.",
        ),
        entry(
            "pers_3", MorphemeRole.PERSON,
            "第三人称谓语 (-دۇ / -Ø)", "主语为“他/她/它/他们”。现在时用 -دۇ，过去时无额外尾缀。",
            "第三人稱謂語 (-دۇ / -Ø)", "主語為「他／她／它／他們」。現在時用 -دۇ，過去時無額外尾綴。",
            "3rd Person (“he/she/it/they”)", "3rd person agreement (-du in present/future, zero suffix in past).",
            "3人称（「彼／彼女／それ」）", "3人称の人称語尾です（現在時制は -دۇ、過去時制はゼロ語尾）。",
            "3-شەخس (-دۇ)", "ئىگە «ئۇ / ئۇلار» ئىكەنلىكىنى كۆرسىتىدۇ.",
            "3-shexis (-du)", "Ige «u / ular» ikenlikini körsitidu.",
        ),
        entry(
            "pers_1pl", MorphemeRole.PERSON,
            "第一人称复数谓语 (-مىز / -ۇق / -ۈك)", "主语为“我们”（بىز）。",
            "第一人稱複數謂語 (-مىز / -ۇق / -ۈك)", "主語為「我們」（بىز）。",
            "1st Person Plural (“we”)", "Subject agreement marker for “we” (-miz present, -uq/-ük past).",
            "1人称複数（「私たちは」）", "主語が「私たち」であることを示す人称語尾です。",
            "1-شەخس كۆپلۈك (-مىز / -ۇق / -ۈك)", "ئىگە «بىز» ئىكەنلىكىنى كۆرسىتىدۇ.",
            "1-shexis köplük (-miz / -uq / -ük)", "Ige «biz» ikenlikini körsitidu.",
        ),
    )

    fun get(tagId: String): AffixExplanation? = MAP[tagId]

    fun titleFor(tagId: String, localeTag: String): String {
        val exp = MAP[tagId] ?: return tagId
        return exp.title[localeTag] ?: exp.title["en"] ?: tagId
    }

    fun detailFor(tagId: String, localeTag: String): String {
        val exp = MAP[tagId] ?: return ""
        return exp.detail[localeTag] ?: exp.detail["en"] ?: ""
    }
}
