#!/usr/bin/env python3
"""Build offline SQLite dictionary DB v2 (anar_dict.db.gz) with full corpus audit,
POS tagging from gheyret/imlalughet, ranking scores, register tags, and curated
6-language cultural/etymological notes.

Data sources (open source by @gheyret / Kenjisoft):
  - gheyret/Uyghur-ChineseDictionary (master)
  - gheyret/Chinese-UyghurDictionary (master)
  - gheyret/imlalughet (main, MIT) — POS & archaic markers
  - Presentation-form & ULY rules from gheyret/uls (uls_js/js/uls.js)
"""

from __future__ import annotations

import gzip
import html
import json
import re
import shutil
import sqlite3
import sys
import urllib.parse
import urllib.request
import zipfile
from pathlib import Path

import opencc

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
CACHE_DIR = SCRIPT_DIR / ".cache"
ASSETS_DIR = PROJECT_ROOT / "app" / "src" / "main" / "assets"
OPENCC_OUT_DIR = ASSETS_DIR / "opencc"
RAW_DB_PATH = CACHE_DIR / "anar_dict.db"
GZ_DB_PATH = ASSETS_DIR / "anar_dict.db.gz"

IMLA_ZIP_URL = "https://github.com/gheyret/imlalughet/archive/refs/heads/main.zip"
IMLA_ZIP_PATH = CACHE_DIR / "imlalughet-main.zip"

UY_TO_ZH_FILES = [
    ("gheyret/Uyghur-ChineseDictionary", "master", "1Words_1~3000"),
    ("gheyret/Uyghur-ChineseDictionary", "master", "2Words_3001~6000"),
    ("gheyret/Uyghur-ChineseDictionary", "master", "2Words_6001~9000"),
    ("gheyret/Uyghur-ChineseDictionary", "master", "4Words_9001~12000"),
    ("gheyret/Uyghur-ChineseDictionary", "master", "Uyghurqa-Hanzuqa_1~180,000 soz.txt"),
    ("gheyret/Uyghur-ChineseDictionary", "master", "Uyghurqa-Hanzuqa_185,001~370,000 soz.txt"),
]

ZH_TO_UY_FILES = [
    ("gheyret/Chinese-UyghurDictionary", "master", "1Words_1~3000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "2Words_3001~6000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "3Words_6001~9000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "4Words_9001~12000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "5Words_12001~15000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "6Words_15001~18000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "7Words_18001~21000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "8Words_21001~24000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "9Words_24001~27000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "10Words_27001~30000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "11Words_30'001~33'000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "12Words_33'001~36'000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "13Words_36'001~39'000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "14Words_39'001~42'000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "15Words_42'001~45'000"),
    ("gheyret/Chinese-UyghurDictionary", "master", "Hanzucha-Uyghurcha_50,000-150,000.txt"),
    ("gheyret/Chinese-UyghurDictionary", "master", "Hanzucha-Uyghurcha_150,001-220,000.txt"),
    ("gheyret/Chinese-UyghurDictionary", "master", "Hanzucha-Uyghurcha_220,001-280,00+.txt"),
]

# Core Uyghur pronouns (explicit POS override)
CORE_PRONOUNS = {
    "مەن", "سەن", "سىز", "ئۇ", "بىز", "سىلەر", "سىزلەر", "ئۇلار",
    "بۇ", "شۇ", "بۇلار", "شۇلار", "كىم", "نېمە", "قانداق", "قەيەر", "قاچان",
    "ئۆز", "بارلىق", "ھەممە", "ھېچكىم", "ھېچنېمە", "قايسى",
}

# Curated 6-language cultural / etymological / register notes
CULTURAL_NOTES: dict[str, dict[str, str]] = {
    "five_elements": {
        "zh_hans": "「ئاناسىر」(anasir) 源自阿拉伯语 عناصر（意为“元素”），在此处用于对译中国传统哲学中的「五行」（金、木、水、火、土）。字面含义为“五种元素之一”（بەش = 五，ئاناسىر = 元素，-نىڭ = 属格“的”，بىرى = 其一）。词典收录此义项是为了解释汉字「水」「木」「火」「土」「金」以及天干地支「寅」「庚」等在五行学说中的概念义，并非日常“饮用水”的表达。",
        "zh_hant": "「ئاناسىر」(anasir) 源自阿拉伯語 عناصر（意為「元素」），在此處用於對譯中國傳統哲學中的「五行」（金、木、水、火、土）。字面含義為「五種元素之一」（بەش = 五，ئاناسىر = 元素，-نىڭ = 屬格「的」，بىرى = 其一）。詞典收錄此義項是為了解釋漢字「水」「木」「火」「土」「金」以及天干地支「寅」「庚」等在五行學說中的概念義，並非日常「飲用水」的表達。",
        "en": "The loanword “ئاناسىر” (anasir) comes from Arabic عناصر (“elements”) and renders the Chinese philosophical concept of Five Elements / Five Phases (五行: Metal, Wood, Water, Fire, Earth). Literally “one of the five elements” (besh = five, anasir = elements, -ning = genitive “of”, biri = one of them). This gloss explains classical/TCM senses of characters such as 水, 寅, and 庚 — not everyday drinking water.",
        "ja": "「ئاناسىر」(anasir) はアラビア語 عناصر（要素・元素群）に由来する借用語で、ここでは中国伝統思想の「五行」（木・火・土・金・水）の訳語として使われています。直訳は「五つの要素の一つ」（بەش＝五、ئاناسىر＝要素、-نىڭ＝属格「の」、بىرى＝その一つ）。「水」「寅」「庚」などの古典・五行上の意味を説明するための語釈であり、日常の「飲み水」を指すものではありません。",
        "ug": "«ئاناسىر» سۆزى ئەرەبچە عناصر (ئېلېمېنتلار) سۆزىدىن كىرگەن بولۇپ، بۇ يەردە جۇڭگو ئەنئەنىۋى پەلسەپىسىدىكى «بەش ئاناسىر» (ئالتۇن، ياغاچ، سۇ، ئوت، تۇپراق) نى بىلدۈرىدۇ. بۇ ئىزاھ كۈندىلىك ئىچىملىك سۇنى ئەمەس، بەلكى خەنزۇچە «水» قاتارلىق خەتلەرنىڭ بەش ئاناسىر تەلىماتىدىكى مەنىسىنى چۈشەندۈرىدۇ.",
        "ug_latn": "«anasir» sözi Erebche عناصر (éléméntlar) sözidin kirgen bolup, bu yerde Junggo en’eniwi pelsepisidiki «besh anasir» (altun, yaghach, su, ot, tupraq) ni bildüridu. Bu izah kündilik ichimlik suni emes, belki Xenzuche «水» qatarliq xetlerning besh anasir telimatidiki menisini chüshendüridu.",
    },
    "four_elements": {
        "zh_hans": "「تۆت ئاناسىر」(töt anasir) 源自阿拉伯语及古希腊—伊斯兰医学（尤纳尼/维吾尔传统医学）的「四要素/四大元素」理论（火、气、水、土），对应汉字「四行」。",
        "zh_hant": "「تۆت ئاناسىر」(töt anasir) 源自阿拉伯語及古希臘—伊斯蘭醫學（尤納尼/維吾爾傳統醫學）的「四要素/四大元素」理論（火、氣、水、土），對應漢字「四行」。",
        "en": "“تۆت ئاناسىر” (töt anasir) refers to the Four Classical Elements (Fire, Air, Water, Earth) in Greco-Islamic and traditional Uyghur medicine.",
        "ja": "「تۆت ئاناسىر」(töt anasir) は古代ギリシャ・イスラム医学および伝統ウイグル医学の「四大元素」（火・風・水・土）を指します。",
        "ug": "«تۆت ئاناسىر» قەدىمكى گىرېك-ئىسلام تېبابىتى ۋە ئۇيغۇر تېبابىتىدىكى ئوت، ھاۋا، سۇ، تۇپراقتىن ئىبارەت تۆت ئاساسىي ماددىنى كۆرسىتىدۇ.",
        "ug_latn": "«töt anasir» qedimki Girék-Islam tébabiti we Uyghur tébabitidiki ot, hawa, su, tupraqtin ibaret töt asasiy maddini körsitidu.",
    },
    "silver_fineness": {
        "zh_hans": "这是汉字「水」在旧时货币与银号用语中的历史义项，指银两/银元的成色（含银比例）或兑换时的“贴水/汇水”，因此词典用“货币中的含银成分”来解释。",
        "zh_hant": "這是漢字「水」在舊時貨幣與銀號用語中的歷史義項，指銀兩/銀元的成色（含銀比例）或兌換時的「貼水/匯水」，因此詞典用「貨幣中的含銀成分」來解釋。",
        "en": "A historical monetary sense of Chinese 水 referring to silver fineness/purity in coinage or exchange-rate premiums (贴水/汇水).",
        "ja": "漢字「水」の旧貨幣用語としての歴史的な意味で、銀貨の品位（純度）や両替時の打歩（貼水）を指します。",
        "ug": "بۇ خەنزۇچە «水» خېتىنىڭ كونا پۇل مۇئامىلىسىدىكى تارىخىي مەنىسى بولۇپ، كۈمۈش پۇللارنىڭ ساپلىق دەرىجىسىنى بىلدۈرىدۇ.",
        "ug_latn": "Bu Xenzuche «水» xétining kona pul mu’amilisidiki tarixiy menisi bolup, kümüsh pullarning sapliq derijisini bildüridu.",
    },
    "extra_income": {
        "zh_hans": "这是汉语「水」（如“油水”“外水”）的引申义，指正式薪资之外的额外收入或好处，因此维吾尔语直译为“附加收入（قوشۇمچە كىرىم）”。",
        "zh_hant": "這是漢語「水」（如「油水」「外水」）的引申義，指正式薪資之外的額外收入或好處，因此維吾爾語直譯為「附加收入（قوشۇمچە كىرىم）」。",
        "en": "Figurative extension of Chinese 水 (as in 油水 “extra pickings/side income”), hence the Uyghur explanatory gloss “additional income”.",
        "ja": "中国語「水」（「油水」など）の比喩的な拡張義で、本収入以外の臨時・副収入を指します。",
        "ug": "بۇ خەنزۇچە «水» خېتىنىڭ كۆچمە مەنىسى بولۇپ، مۇئاش سىرتىدىكى قوشۇمچە كىرىمنى كۆرسىتىدۇ.",
        "ug_latn": "Bu Xenzuche «水» xétining köchme menisi bolup, mu’ash sirtidiki qoshumche kirimni körsitidu.",
    },
    "surname_usage": {
        "zh_hans": "此处标记为「فامىلە」（姓氏），表示该词条用作汉语或特定民族的姓氏音译，而非其普通实词含义。",
        "zh_hant": "此處標記為「فامىلە」（姓氏），表示該詞條用作漢語或特定民族的姓氏音譯，而非其普通實詞含義。",
        "en": "Marked with “فامىلە” (surname): this gloss represents a transliterated family name rather than an ordinary lexical meaning.",
        "ja": "「فامىلە」（姓氏）と注記されており、通常の語義ではなく人名の苗字の音訳であることを示します。",
        "ug": "بۇ سۆز «فامىلە» دەپ بەلگىلەنگەن بولۇپ، ئادەتتىكى لۇغەت مەنىسىنى ئەمەس، بەلكى جەمەت ئىسمى (فامىلە) نى بىلدۈرىدۇ.",
        "ug_latn": "Bu söz «famile» dep belgilengen bolup, adettiki lughet menisini emes, belki jemet ismi (famile) ni bildüridu.",
    },
    "idiom_proverb": {
        "zh_hans": "本词条属于成语、谚语或固定俗语。理解此类表达时，不能仅按字面拼凑，而需要结合其背后的历史典故、民间生活经验或比喻结构来把握整体含义。",
        "zh_hant": "本詞條屬於成語、諺語或固定俗語。理解此類表達時，不能僅按字面拼湊，而需要結合其背後的歷史典故、民間生活經驗或比喻結構來把握整體含義。",
        "en": "This entry is an idiom, proverb, or fixed saying. Its overall meaning cannot always be read literally — consider the underlying metaphor, historical allusion, or everyday folk wisdom.",
        "ja": "この項目は成語・ことわざ・慣用句です。字面だけでなく、背景にある故事・生活経験・比喩構造から全体の意味を捉える必要があります。",
        "ug": "بۇ سۆز ئىدىئوم ياكى ماقال-تەمسىل تۈرىگە كىرىدۇ. مەنىسىنى چۈشىنىشتە پەقەت سۆز بويىچە ئەمەس، بەلكى كۆچمە ۋە مەدەنىيەت مەنىسىگە قاراش كېرەك.",
        "ug_latn": "Bu söz idi’om yaki maqal-temsil türige kiridu. Menisini chüshinishte peqet söz boyiche emes, belki köchme we medeniyet menisige qarash kérek.",
    },
    "figurative_ext": {
        "zh_hans": "本词条包含比喻或引申用法：词典通过将具体事物或动作迁移到抽象语境来表达新的含义，建议结合词根的本义对照理解“为什么能这样引申”。",
        "zh_hant": "本詞條包含比喻或引申用法：詞典透過將具體事物或動作遷移到抽象語境來表達新的含義，建議結合詞根的本義對照理解「為什麼能這樣引申」。",
        "en": "This entry carries a figurative or extended sense, mapping a concrete literal image onto an abstract idea.",
        "ja": "この項目は比喩・転義の用法を含みます。元の具体的な意味が抽象的な文脈にどう広がったかを意識して理解してください。",
        "ug": "بۇ سۆزدە كۆچمە ياكى كېڭەيگەن مەنە بار بولۇپ، ئەسلى ئېنىق مەنىسىدىن ئابستراكت ئۇقۇمغا كۆچۈرۈلگەن.",
        "ug_latn": "Bu sözde köchme yaki kéngeygen mene bar bolup, esli éniq menisidin abstrakt uqumgha köchürülgen.",
    },
    "archaic_term": {
        "zh_hans": "据权威正字法词典《现代维吾尔语文学语言正字词典》（imlalughet）或汉语标注，本词条属于古语/书面历史用词，现代日常口语中较少单独使用，多见于古典文学或历史文献。",
        "zh_hant": "據權威正字法詞典《現代維吾爾語文學語言正字詞典》（imlalughet）或漢語標註，本詞條屬於古語/書面歷史用詞，現代日常口語中較少單獨使用，多見於古典文學或歷史文獻。",
        "en": "Marked as archaic/historical (from gheyret/imlalughet or classical gloss tags). Rarely used in everyday speech, mainly found in classical literature and historical texts.",
        "ja": "正書法辞典（imlalughet）または古典注記により古語・文語とされています。現代の日常会話では稀で、主に古典文学や歴史文献に見られます。",
        "ug": "«ھازىرقى زامان ئۇيغۇر ئەدەبىي تىلىنىڭ ئىملا لۇغىتى» گە ئاساسەن، بۇ سۆز قەدىمكى (تارىخىي) سۆز بولۇپ، كۆپىنچە كلاسسىك ئەسەرلەردە ئۇچرايدۇ.",
        "ug_latn": "«Hazirqi Zaman Uyghur Edebiy Tilining Imla Lughiti» ge asasen, bu söz qedimki (tarixiy) söz bolup, köpinche klassik eserlerde uchraydu.",
    },
    "uy_music_culture": {
        "zh_hans": "维吾尔传统音乐与文化核心词汇（如木卡姆 Muqam、都塔尔 Dutar、热瓦普 Rawap 等）。十二木卡姆是被列入联合国非物质文化遗产的大型古典音乐套曲，都塔尔（双弦琴）与热瓦普（弹拨乐器）是其代表性伴奏乐器。",
        "zh_hant": "維吾爾傳統音樂與文化核心詞彙（如木卡姆 Muqam、都塔爾 Dutar、熱瓦普 Rawap 等）。十二木卡姆是被列入聯合國非物質文化遺產的大型古典音樂套曲，都塔爾（雙弦琴）與熱瓦普（彈撥樂器）是其代表性伴奏樂器。",
        "en": "Core Uyghur musical/cultural term (e.g., Muqam, Dutar, Rawap). The Twelve Muqam is a UNESCO-recognized classical suite tradition accompanied by iconic plucked lutes like the two-stringed dutar and rawap.",
        "ja": "ウイグル伝統音楽・文化の代表的な語彙です（ムカム、ドゥタール、ラワプなど）。十二ムカムはユネスコ無形文化遺産の古典音楽体系です。",
        "ug": "ئۇيغۇر ئەنئەنىۋى مۇزىكا ۋە مەدەنىيىتىنىڭ مۇھىم ئۇقۇمى (مۇقام، دۇتار، راۋاب قاتارلىقلار).",
        "ug_latn": "Uyghur en’eniwi muzika we medeniyitining muhim uqumi (muqam, dutar, rawab qatarliqlar).",
    },
    "uy_nowruz": {
        "zh_hans": "「نورۇز」（Nowruz，诺鲁孜节）意为“新的一天”（源自波斯语 نو روز），是维吾尔及中亚多民族在每年春分（3月21日前后）庆祝春耕与新年的传统节日。",
        "zh_hant": "「نورۇز」（Nowruz，諾魯孜節）意為「新的一天」（源自波斯語 نو روز），是維吾爾及中亞多民族在每年春分（3月21日前後）慶祝春耕與新年的傳統節日。",
        "en": "“نورۇز” (Nowruz) literally means “New Day” (from Persian نو روز), the traditional spring equinox New Year celebrated across Uyghur and Central Asian cultures.",
        "ja": "「نورۇز」（ノウルーズ）はペルシア語起源で「新しい日」を意味し、春分の日（3月21日頃）を祝うウイグルおよび中央アジアの伝統的な新年祭です。",
        "ug": "«نورۇز» سۆزى «يېڭى كۈن» دېگەن مەنىدە بولۇپ، ئەتىياز پەسلى ۋە يېڭى يىلنىڭ باشلىنىشىنى كۈتۈۋالىدىغان ئەنئەنىۋى بايرامدۇر.",
        "ug_latn": "«Noruz» sözi «yéngi kün» dégen menide bolup, etiyaz pesli we yéngi yilning bashlinishini kütüwalidighan en’eniwi bayramdur.",
    },
    "uy_anar": {
        "zh_hans": "「ئانار」（anar，石榴）既是新疆皮亚曼、叶城等地著名的特色水果，在维吾尔语与中华共同文化意象中也常象征“石榴籽般紧紧抱在一起”、团结、富饶与多子多福。本词典亦以此命名。",
        "zh_hant": "「ئانار」（anar，石榴）既是新疆皮亞曼、葉城等地著名的特色水果，在維吾爾語與中華共同文化意象中也常象徵「石榴籽般緊緊抱在一起」、團結、富饒與多子多福。本詞典亦以此命名。",
        "en": "“ئانار” (anar, pomegranate) is both an iconic fruit of Xinjiang oases and a cultural symbol of unity, abundance, and warmth — and the namesake of this dictionary.",
        "ja": "「ئانار」（アナール／ザクロ）は新疆の代表的な果実であると同時に、団結・豊饒・子孫繁栄の象徴とされ、本辞典の名の由来でもあります。",
        "ug": "«ئانار» شىنجاڭنىڭ داڭلىق مېۋىسى شۇنداقلا ئىتتىپاقلىق، مولچىلىق ۋە بەرىكەتنىڭ سىمۋولىدۇر. مەزكۇر لۇغەتمۇ شۇ نام بىلەن ئاتالغان.",
        "ug_latn": "«Anar» Shinjangning dangliq méwisi shundaqla ittipaqliq, molchiliq we beriketning simwolidur. Mezkur lughetmu shu nam bilen atalghan.",
    },
    "uy_afandi": {
        "zh_hans": "「ئەپەندى」（Apandi / Ependi，阿凡提）是维吾尔与中亚民间文学中最经典的机智幽默人物，常借诙谐故事针砭时弊、弘扬智慧。词典中也可作尊称“先生”。",
        "zh_hant": "「ئەپەندى」（Apandi / Ependi，阿凡提）是維吾爾與中亞民間文學中最經典的機智幽默人物，常借詼諧故事針砭時弊、弘揚智慧。詞典中也可作尊稱「先生」。",
        "en": "“ئەپەندى” (Epandi/Afandi) is the beloved witty folk hero of Uyghur and Central Asian storytelling, and also a polite honorific meaning “sir/Mr.”.",
        "ja": "「ئەپەندى」（アファンティ／エペンディ）はウイグルや中央アジアの民話に登場する機知に富んだ主人公であり、敬称「〜さん／先生」としても使われます。",
        "ug": "«ئەپەندى» ئۇيغۇر خەلق ئېغىز ئەدەبىياتىدىكى ئەقىللىق، چاقچاقچى قەھرىمان، شۇنداقلا ھۆرمەت بىلەن ئېيتىلىدىغان ئاتالغۇ.",
        "ug_latn": "«Ependi» Uyghur xelq éghiz edebiyatidiki eqilliq, chaqchaqchi qehriman, shundaqla hörmet bilen éytilidighan atalghu.",
    },
    "uy_food_craft": {
        "zh_hans": "维吾尔传统饮食或服饰工艺核心词（如抓饭 پولۇ、拉条子 لەڭمەن、烤肉 كاۋاپ、烤包子 سامسا、馕 نان、小花帽 دوپپا、艾德莱斯绸 ئەتلەس 等），承载着丝绸之路绿洲生活方式与待客礼仪。",
        "zh_hant": "維吾爾傳統飲食或服飾工藝核心詞（如抓飯 پولۇ、拉條子 لەڭمەن、烤肉 كاۋاپ、烤包子 سامسا、饢 نان、小花帽 دوپپا、艾德萊斯綢 ئەتلەس 等），承載著絲綢之路綠洲生活方式與待客禮儀。",
        "en": "Traditional Uyghur culinary or craft term (e.g., polu, leghmen, kawap, samsa, nan, doppa, etles silk), reflecting Silk Road oasis hospitality and heritage.",
        "ja": "ウイグルの伝統料理や工芸（ポロ、ラグマン、カワープ、サムサ、ナン、ドッパ帽、アトラスシルクなど）を表す代表的な文化語彙です。",
        "ug": "ئۇيغۇر ئەنئەنىۋى يېمەك-ئىچمەك ۋە قول ھۈنەرۋەنچىلىك مەدەنىيىتىگە ئائىت مۇھىم سۆز.",
        "ug_latn": "Uyghur en’eniwi yémek-ichmek we qol hünerwenchilik medeniyitige a’it muhim söz.",
    },
    "uy_region_place": {
        "zh_hans": "新疆与丝绸之路重要地理与历史文化名称（如天山 تەڭرىتاغ、塔里木 تارىم、喀什 قەشقەر、乌鲁木齐 ئۈرۈمچى、吐鲁番 تۇرپان、和田 خوتەن 等）。",
        "zh_hant": "新疆與絲綢之路重要地理與歷史文化名稱（如天山 تەڭرىتاغ、塔里木 تارىم、喀什 قەشقەر、烏魯木齊 ئۈرۈمچى、吐魯番 تۇرپان、和田 خوتەن 等）。",
        "en": "Key historical or geographic place name of Xinjiang and the Silk Road (e.g., Tengri Tagh / Tianshan, Tarim, Kashgar, Ürümqi, Turpan, Hotan).",
        "ja": "新疆およびシルクロードの重要な地名・歴史文化名称（天山、タリム、カシュガル、ウルムチ、トルファン、ホータンなど）です。",
        "ug": "شىنجاڭ ۋە يىپەك يولىدىكى مۇھىم جۇغراپىيىلىك ۋە تارىخىي جاي نامى.",
        "ug_latn": "Shinjang we Yipek Yolidiki muhim jughrapiyilik we tarixiy jay nami.",
    },
    "tcm_term": {
        "zh_hans": "本词条带有【中医】或传统医学标记，释义依从传统医学概念体系（如阴阳、五行、脏腑、经络、气血等），阅读时请结合医学语境理解。",
        "zh_hant": "本詞條帶有【中醫】或傳統醫學標記，釋義依從傳統醫學概念體系（如陰陽、五行、臟腑、經絡、氣血等），閱讀時請結合醫學語境理解。",
        "en": "Tagged as a traditional medicine term (TCM/Uyghur medicine context such as Yin-Yang, Five Elements, meridians, qi/blood).",
        "ja": "【中医】・伝統医学の専門用語として注記されています。陰陽・五行・経絡・気血などの伝統医学の文脈で理解してください。",
        "ug": "بۇ سۆز ئەنئەنىۋى تېبابەت ئاتالغۇسى بولۇپ، تېببىي مەزمۇن ئاساسىدا چۈشىنىش كېرەك.",
        "ug_latn": "Bu söz en’eniwi tébabet atalghusi bolup, tébbiy mezmun asasida chüshinish kérek.",
    },
}

# Exact Arabic presentation forms -> base Uyghur Arabic letters
PRES_TO_BASE: dict[str, str] = {
    "\uFE8B": "\u0626", "\uFE8C": "\u0626",
    "\uFE8D": "\u0627", "\uFE8E": "\u0627",
    "\uFEE9": "\u06D5", "\uFEEA": "\u06D5",
    "\uFE8F": "\u0628", "\uFE90": "\u0628", "\uFE91": "\u0628", "\uFE92": "\u0628",
    "\uFB56": "\u067E", "\uFB57": "\u067E", "\uFB58": "\u067E", "\uFB59": "\u067E",
    "\uFE95": "\u062A", "\uFE96": "\u062A", "\uFE97": "\u062A", "\uFE98": "\u062A",
    "\uFE9D": "\u062C", "\uFE9E": "\u062C", "\uFE9F": "\u062C", "\uFEA0": "\u062C",
    "\uFB7A": "\u0686", "\uFB7B": "\u0686", "\uFB7C": "\u0686", "\uFB7D": "\u0686",
    "\uFEA5": "\u062E", "\uFEA6": "\u062E", "\uFEA7": "\u062E", "\uFEA8": "\u062E",
    "\uFEA9": "\u062F", "\uFEAA": "\u062F",
    "\uFEAD": "\u0631", "\uFEAE": "\u0631",
    "\uFEAF": "\u0632", "\uFEB0": "\u0632",
    "\uFB8A": "\u0698", "\uFB8B": "\u0698",
    "\uFEB1": "\u0633", "\uFEB2": "\u0633", "\uFEB3": "\u0633", "\uFEB4": "\u0633",
    "\uFEB5": "\u0634", "\uFEB6": "\u0634", "\uFEB7": "\u0634", "\uFEB8": "\u0634",
    "\uFECD": "\u063A", "\uFECE": "\u063A", "\uFECF": "\u063A", "\uFED0": "\u063A",
    "\uFED1": "\u0641", "\uFED2": "\u0641", "\uFED3": "\u0641", "\uFED4": "\u0641",
    "\uFED5": "\u0642", "\uFED6": "\u0642", "\uFED7": "\u0642", "\uFED8": "\u0642",
    "\uFED9": "\u0643", "\uFEDA": "\u0643", "\uFEDB": "\u0643", "\uFEDC": "\u0643",
    "\uFB92": "\u06AF", "\uFB93": "\u06AF", "\uFB94": "\u06AF", "\uFB95": "\u06AF",
    "\uFBD3": "\u06AD", "\uFBD4": "\u06AD", "\uFBD5": "\u06AD", "\uFBD6": "\u06AD",
    "\uFEDD": "\u0644", "\uFEDE": "\u0644", "\uFEDF": "\u0644", "\uFEE0": "\u0644",
    "\uFEE1": "\u0645", "\uFEE2": "\u0645", "\uFEE3": "\u0645", "\uFEE4": "\u0645",
    "\uFEE5": "\u0646", "\uFEE6": "\u0646", "\uFEE7": "\u0646", "\uFEE8": "\u0646",
    "\uFBAA": "\u06BE", "\uFBAB": "\u06BE", "\uFBAC": "\u06BE", "\uFBAD": "\u06BE",
    "\uFEEB": "\u06BE", "\uFEEC": "\u06BE",
    "\uFEED": "\u0648", "\uFEEE": "\u0648",
    "\uFBD7": "\u06C7", "\uFBD8": "\u06C7",
    "\uFBD9": "\u06C6", "\uFBDA": "\u06C6",
    "\uFBDB": "\u06C8", "\uFBDC": "\u06C8",
    "\uFBDE": "\u06CB", "\uFBDF": "\u06CB",
    "\uFBE4": "\u06D0", "\uFBE5": "\u06D0", "\uFBE6": "\u06D0", "\uFBE7": "\u06D0",
    "\uFEEF": "\u0649", "\uFEF0": "\u0649", "\uFBE8": "\u0649", "\uFBE9": "\u0649",
    "\uFEF1": "\u064A", "\uFEF2": "\u064A", "\uFEF3": "\u064A", "\uFEF4": "\u064A",
    "\uFEFB": "\u0644\u0627", "\uFEFC": "\u0644\u0627",
    "\uFBEA": "\u0626\u0627", "\uFBEB": "\u0626\u0627",
    "\uFBEC": "\u0626\u06D5", "\uFBED": "\u0626\u06D5",
    "\uFBEE": "\u0626\u0648", "\uFBEF": "\u0626\u0648",
    "\uFBF0": "\u0626\u06C7", "\uFBF1": "\u0626\u06C7",
    "\uFBF2": "\u0626\u06C6", "\uFBF3": "\u0626\u06C6",
    "\uFBF4": "\u0626\u06C8", "\uFBF5": "\u0626\u06C8",
    "\uFBF6": "\u0626\u06D0", "\uFBF7": "\u0626\u06D0", "\uFBF8": "\u0626\u06D0",
    "\uFBF9": "\u0626\u0649", "\uFBFA": "\u0626\u0649", "\uFBFB": "\u0626\u0649",
    "\u0647": "\u06D5",
    "\u06A9": "\u0643",
    "\u06CC": "\u064A",
}
PRES_TABLE = str.maketrans(PRES_TO_BASE)

UL_MAP: dict[str, str] = {
    "\u0626": "'", "\u0627": "a", "\u06D5": "e", "\u0628": "b", "\u067E": "p",
    "\u062A": "t", "\u062C": "j", "\u0686": "ch", "\u062E": "x", "\u062F": "d",
    "\u0631": "r", "\u0632": "z", "\u0698": "zh", "\u0633": "s", "\u0634": "sh",
    "\u063A": "gh", "\u0641": "f", "\u0642": "q", "\u0643": "k", "\u06AF": "g",
    "\u06AD": "ng", "\u0644": "l", "\u0645": "m", "\u0646": "n", "\u06BE": "h",
    "\u0648": "o", "\u06C7": "u", "\u06C6": "ö", "\u06C8": "ü", "\u06CB": "w",
    "\u06D0": "é", "\u0649": "i", "\u064A": "y",
}
BELGE_MAP: dict[str, str] = {
    "؟": "?", "،": ",", "؛": ";", "٭": "*", "“": "«", "„": "«", "”": "»", "‟": "»",
}

RE_HTML_TAG = re.compile(r"<[^>]+>")
RE_ARABIC = re.compile(r"[\u0600-\u06FF\uFB50-\uFEFF]")
RE_CJK = re.compile(r"[\u4E00-\u9FFF\u3400-\u4DBF]")
RE_SPACES = re.compile(r"[ \t\r\f\v]+")
RE_HAS_TONE = re.compile(r"[āáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜ]")
RE_TRAILING_PINYIN_STRICT = re.compile(
    r"^([\u4E00-\u9FFF\u3400-\u4DBF0-9a-zA-Z（）()【】\[\]、，。：·\-]+?)\s+"
    r"((?:[a-zA-Zāáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜü]+\s*){1,12}[0-9]*)$"
)
RE_ZH_HEAD_WITH_UG_BODY_TAG = re.compile(r"<p[^>]*>(.*?)</p>", re.S | re.I)
RE_BRACKET_TAGS = re.compile(r"【([^】]{1,16})】")
RE_IMLA_LINE = re.compile(
    r"^([^\s(=<]+)\s*(?:\(([^)]+)\))?\s*(?:\(([^)]+)\))?\s*(?:<([^>]+)>)?"
)


def normalize_ug(text: str) -> str:
    return text.translate(PRES_TABLE).strip()


def ug_to_uly(text: str) -> str:
    norm = text.translate(PRES_TABLE)
    out: list[str] = []
    aldi_n = False
    aldi_z = False
    skip = True
    for ch in norm:
        if ch == "\u0626":
            aldi_n = False; aldi_z = False
            if not skip:
                out.append("’")
        elif ch == "\u0632":
            aldi_n = False; aldi_z = True; skip = False; out.append("z")
        elif ch == "\u06BE":
            out.append("’h" if aldi_z else "h")
            aldi_n = False; aldi_z = False; skip = False
        elif ch == "\u063A":
            out.append("’gh" if aldi_n else "gh")
            aldi_n = False; aldi_z = False; skip = False
        elif ch == "\u06AF":
            out.append("’g" if aldi_n else "g")
            aldi_n = False; aldi_z = False; skip = False
        elif ch == "\u0646":
            out.append("n")
            aldi_n = True; aldi_z = False; skip = False
        else:
            aldi_n = False; aldi_z = False
            mapped = UL_MAP.get(ch)
            if mapped is not None:
                out.append(mapped); skip = False
            else:
                out.append(BELGE_MAP.get(ch, ch)); skip = True
    return "".join(out)


def fold_uly_ascii(uly: str) -> str:
    return (
        uly.lower()
        .replace("é", "e").replace("è", "e").replace("ö", "o").replace("ü", "u")
        .replace("’", "").replace("'", "").replace("ʼ", "")
        .strip()
    )


def strip_html_clean(raw: str) -> str:
    s = raw.replace("\\r\\n", "\n").replace("\\n", "\n").replace("\\t", " ")
    s = re.sub(r"<br\s*/?>", "\n", s, flags=re.I)
    s = re.sub(r"</p\s*>", "\n", s, flags=re.I)
    s = RE_HTML_TAG.sub("", s)
    s = html.unescape(s)
    lines = [RE_SPACES.sub(" ", ln).strip() for ln in s.splitlines()]
    return "\n".join(ln for ln in lines if ln)


def has_arabic(s: str) -> bool:
    return bool(RE_ARABIC.search(s))


def has_cjk(s: str) -> bool:
    return bool(RE_CJK.search(s))


def strip_wrapping_quotes(s: str) -> str:
    return s.strip().strip("\"'“”").strip()


def dedup_ug_segments(text: str) -> tuple[str, str]:
    parts = [strip_wrapping_quotes(p) for p in re.split(r"[؛；;]+", text)]
    unique = [p for p in dict.fromkeys(parts) if p and has_arabic(p)]
    if not unique:
        cleaned = strip_wrapping_quotes(text)
        return cleaned, cleaned
    return unique[0], "؛ ".join(unique)


def clean_pinyin_only(raw_py: str) -> str:
    if not raw_py:
        return ""
    segs = [s.strip() for s in re.split(r"[；;]+", raw_py) if s.strip()]
    latin_segs = [s for s in segs if not has_cjk(s) and not has_arabic(s)]
    if not latin_segs:
        return ""
    py = latin_segs[0].strip()
    return py if len(py) <= 80 else ""


def extract_zh_and_pinyin(segment: str) -> tuple[str, str]:
    seg = segment.strip().strip("；;、,，")
    if not seg:
        return "", ""
    m = RE_TRAILING_PINYIN_STRICT.match(seg)
    if m and has_cjk(m.group(1)):
        zh_part = m.group(1).strip()
        py_part = RE_SPACES.sub(" ", m.group(2)).strip()
        if RE_HAS_TONE.search(py_part) or (
            len(py_part) >= 2 and all(c.isalpha() or c.isspace() or c.isdigit() for c in py_part)
        ):
            return zh_part, py_part
    if not has_cjk(seg) and (RE_HAS_TONE.search(seg) or seg.replace(" ", "").isalpha()):
        return "", seg
    return seg, ""


def load_imlalughet() -> tuple[dict[str, str], set[str], list[tuple[str, str, str, int]], list[tuple[str, str, str]]]:
    """Download gheyret/imlalughet main.zip and parse POS, archaic markers, lexicon roots, and official possessive variants."""
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    if not IMLA_ZIP_PATH.exists() or IMLA_ZIP_PATH.stat().st_size < 10_000:
        print("Downloading gheyret/imlalughet (main.zip) ...")
        req = urllib.request.Request(IMLA_ZIP_URL, headers={"User-Agent": "anar-dictionary-builder/1.1.1"})
        with urllib.request.urlopen(req, timeout=60) as resp, open(IMLA_ZIP_PATH, "wb") as out:
            shutil.copyfileobj(resp, out)
        print(f"  -> {IMLA_ZIP_PATH.stat().st_size / 1024:.1f} KB")

    pos_map: dict[str, str] = {}
    archaic_set: set[str] = set()
    lexicon_map: dict[str, tuple[str, str, int]] = {}  # word -> (pos, poss_hint, is_archaic)
    variants_map: dict[str, tuple[str, str]] = {}      # surface -> (lemma, tag_id)
    pos_kw = {
        "تۇرغۇن": "noun",
        "پېئىل": "verb",
        "ياردەمچى": "particle",
        "ئۈندەش": "interjection",
        "تەقلىد": "onomatopoeia",
    }

    with zipfile.ZipFile(IMLA_ZIP_PATH, "r") as zf:
        for name in zf.namelist():
            if not ("imla_ocr_" in name and name.endswith(".txt")):
                continue
            raw = zf.read(name).decode("utf-8", errors="replace").lstrip("\ufeff")
            for line in raw.splitlines():
                line = line.strip()
                if not line or "=" in line:
                    continue
                m = RE_IMLA_LINE.match(line)
                if not m:
                    continue
                raw_head = m.group(1)
                g2 = m.group(2) or ""
                g3 = m.group(3) or ""
                tag_raw = m.group(4) or ""

                matched_pos = ""
                poss_hint = ""
                for k, v in pos_kw.items():
                    if k in g2:
                        matched_pos = v
                        break
                    if k in g3:
                        matched_pos = v
                        poss_hint = normalize_ug(g2)
                        break

                word = normalize_ug(raw_head.rstrip("-"))
                if not word or not has_arabic(word):
                    continue
                is_arch = 1 if "قەدىمكى" in tag_raw else 0
                if is_arch:
                    archaic_set.add(word)
                if not matched_pos:
                    continue

                if matched_pos == "verb" and raw_head.endswith("-"):
                    pos_map.setdefault(word + "ماق", "verb")
                    pos_map.setdefault(word + "مەك", "verb")
                    lexicon_map.setdefault(word + "ماق", ("verb", "", is_arch))
                    lexicon_map.setdefault(word + "مەك", ("verb", "", is_arch))
                else:
                    pos_map.setdefault(word, matched_pos)
                    prev = lexicon_map.get(word)
                    if prev is None or (poss_hint and not prev[1]):
                        lexicon_map[word] = (matched_pos, poss_hint or (prev[1] if prev else ""), is_arch or (prev[2] if prev else 0))

                    if poss_hint:
                        forms = [normalize_ug(f.strip()) for f in re.split(r"[،,]+", poss_hint) if f.strip()]
                        if len(forms) == 3:
                            for form_s, tid in zip(forms, ("poss_1sg", "poss_2sg", "poss_3")):
                                if form_s != word and len(form_s) >= 2 and " " not in form_s:
                                    variants_map.setdefault(form_s, (word, tid))
                        elif len(forms) == 1:
                            form_s = forms[0]
                            if form_s != word and len(form_s) >= 2 and " " not in form_s:
                                variants_map.setdefault(form_s, (word, "poss_3"))

    # Add core pronouns and curated classical literary lemmas
    for pron in CORE_PRONOUNS:
        lexicon_map[pron] = ("pronoun", "", 0)
    for lit_word in ("ئاناسىر", "ئەناسىر"):
        lexicon_map.setdefault(lit_word, ("noun", "", 1))

    lexicon_rows = [(w, p, h, a) for w, (p, h, a) in lexicon_map.items()]
    variant_rows = [(s, lem, tid) for s, (lem, tid) in variants_map.items()]
    print(
        f"Loaded imlalughet: pos_entries={len(pos_map):,}, archaic_entries={len(archaic_set):,}, "
        f"lexicon={len(lexicon_rows):,}, variants={len(variant_rows):,}"
    )
    return pos_map, archaic_set, lexicon_rows, variant_rows


def classify_entry(
    dir_val: int,
    ug: str,
    zh_sc: str,
    body: str,
    imla_pos: dict[str, str],
    archaic_set: set[str],
) -> tuple[str, str, int, str]:
    """Compute (pos, tags, rank_score, note_key) for every dictionary entry."""
    tags_list: list[str] = []
    note_key = ""

    # 1. Extract bracketed tags like 【成语】, 【中医】, 【古】
    for m in RE_BRACKET_TAGS.findall(body):
        t = m.strip()
        if t and t not in tags_list:
            tags_list.append(t)

    # 2. Detect multi-word / parenthetical / punctuation structure
    words = [w for w in ug.split() if w]
    is_single = len(words) == 1 and "，" not in ug and "、" not in ug and "," not in ug and "؛" not in ug
    is_paren_gloss = ug.startswith("(") or "(" in ug

    # 3. Determine POS
    pos = ""
    if ug in CORE_PRONOUNS:
        pos = "pronoun"
    elif is_single and ug in imla_pos:
        pos = imla_pos[ug]
    elif is_single and (ug.endswith("ماق") or ug.endswith("مەك")) and len(ug) >= 4:
        pos = "verb"
    elif "成语" in tags_list or "成语" in body:
        pos = "idiom"
    elif "谚语" in tags_list or "俗语" in tags_list:
        pos = "proverb"
    elif is_single and not is_paren_gloss:
        pos = "noun"
    elif len(words) > 1:
        pos = "phrase"
    else:
        pos = "gloss"

    # 4. Archaic tag from imlalughet or Chinese tag
    if ug in archaic_set or "古" in tags_list or "古语" in tags_list or "<古>" in body:
        if "archaic" not in tags_list:
            tags_list.append("archaic")

    # 5. Match cultural / etymological / register note_key across the full corpus
    ug_norm = ug
    if "بەش ئاناسىر" in ug_norm:
        note_key = "five_elements"
        if "culture" not in tags_list:
            tags_list.append("culture")
    elif "تۆت ئاناسىر" in ug_norm:
        note_key = "four_elements"
        if "culture" not in tags_list:
            tags_list.append("culture")
    elif "تەڭگە پۇللارنىڭ كۈمۈش تەركىبى" in ug_norm:
        note_key = "silver_fineness"
        if "history" not in tags_list:
            tags_list.append("history")
    elif "قوشۇمچە كىرىم" in ug_norm and zh_sc in ("水", "油水", "外水", "外快"):
        note_key = "extra_income"
        if "figurative" not in tags_list:
            tags_list.append("figurative")
    elif "فامىلە" in ug_norm:
        note_key = "surname_usage"
        if "surname" not in tags_list:
            tags_list.append("surname")
    elif ug_norm in ("ئانار", "ئانار دەرەخى"):
        note_key = "uy_anar"
        if "culture" not in tags_list:
            tags_list.append("culture")
    elif "نورۇز" in ug_norm and len(words) <= 2:
        note_key = "uy_nowruz"
        if "culture" not in tags_list:
            tags_list.append("culture")
    elif "ئەپەندى" in ug_norm and len(words) <= 2:
        note_key = "uy_afandi"
        if "culture" not in tags_list:
            tags_list.append("culture")
    elif any(k in ug_norm for k in ("مۇقام", "دۇتار", "راۋاب", "تەمبۇر", "ساتار", "داپ")) and len(words) <= 3:
        note_key = "uy_music_culture"
        if "culture" not in tags_list:
            tags_list.append("culture")
    elif ug_norm in ("پولۇ", "لەڭمەن", "كاۋاپ", "سامسا", "نان", "دوپپا", "ئەتلەس", "بەشبارماق", "كۆكچاي"):
        note_key = "uy_food_craft"
        if "culture" not in tags_list:
            tags_list.append("culture")
    elif ug_norm in ("تەڭرىتاغ", "تارىم", "قەشقەر", "ئۈرۈمچى", "تۇرپان", "خوتەن", "يەركەن", "ئاقسۇ", "قۇمۇل", "غۇلجا", "كورلا"):
        note_key = "uy_region_place"
        if "place" not in tags_list:
            tags_list.append("place")
    elif "中医" in tags_list:
        note_key = "tcm_term"
    elif pos in ("idiom", "proverb") or "ماقال-تەمسىل" in ug_norm or "ئىدىئوم" in ug_norm:
        note_key = "idiom_proverb"
    elif "喻" in body or "比喻" in body or "引申" in body:
        note_key = "figurative_ext"
    elif "archaic" in tags_list:
        note_key = "archaic_term"

    # 6. Compute rank_score (lower = shown higher in search results!)
    if is_single and not is_paren_gloss:
        score = 10
    elif len(words) == 2 and not is_paren_gloss and len(ug) <= 18:
        score = 30
    elif len(words) <= 3 and not is_paren_gloss and len(ug) <= 26:
        score = 45
    elif is_paren_gloss or len(ug) >= 35:
        score = 80
    else:
        score = 60

    # Slightly boost direct zh->uy headword entries
    if dir_val == 1 and is_single:
        score = max(5, score - 4)
    # Slightly deprioritize explanatory glosses like "besh anasirning biri"
    if "بىرى" in words or "كۆرسىتىدۇ" in words or "ئاتىلىشى" in words:
        score = max(score, 75)

    tags = ",".join(tags_list[:5])
    return pos, tags, score, note_key


def download_file(repo: str, branch: str, filename: str) -> Path:
    repo_cache = CACHE_DIR / repo.replace("/", "__")
    repo_cache.mkdir(parents=True, exist_ok=True)
    local_path = repo_cache / filename
    if local_path.exists() and local_path.stat().st_size > 0:
        return local_path
    quoted = urllib.parse.quote(filename, safe="")
    url = f"https://raw.githubusercontent.com/{repo}/{branch}/{quoted}"
    print(f"Downloading {repo}/{filename} ...")
    req = urllib.request.Request(url, headers={"User-Agent": "anar-dictionary-builder/1.1"})
    with urllib.request.urlopen(req, timeout=120) as resp, open(local_path, "wb") as out:
        shutil.copyfileobj(resp, out)
    return local_path


def decode_text_bytes(raw: bytes) -> str:
    if raw.startswith(b"\xef\xbb\xbf"):
        return raw[3:].decode("utf-8", errors="replace")
    try:
        return raw.decode("utf-8")
    except UnicodeDecodeError:
        return raw.decode("gb18030", errors="replace")


def parse_uy_to_zh(path: Path, t2s: opencc.OpenCC) -> tuple[list[tuple], int, int]:
    rows: list[tuple] = []
    parsed = skipped = 0
    text = decode_text_bytes(path.read_bytes())
    for line in text.splitlines():
        if "\t" not in line:
            if line.strip():
                skipped += 1
            continue
        left, right = line.split("\t", 1)
        head = strip_html_clean(left).replace("\n", " ").strip()
        body = strip_html_clean(right).strip()
        if not head or not body:
            skipped += 1
            continue
        if has_arabic(head):
            ug, _ = dedup_ug_segments(normalize_ug(strip_wrapping_quotes(head)))
            first_seg = re.split(r"[；;\n]", body, maxsplit=1)[0].strip()
            zh_raw, pinyin = extract_zh_and_pinyin(first_seg)
            zh_sc = strip_wrapping_quotes(t2s.convert(zh_raw or first_seg))
            body_clean = strip_wrapping_quotes(t2s.convert(body.replace("\n", "；")).strip("；; "))
            dir_val = 0
        elif has_cjk(head) and has_arabic(body):
            zh_sc = strip_wrapping_quotes(t2s.convert(head))
            ug, body_clean = dedup_ug_segments(normalize_ug(body.replace("\n", "；")))
            pinyin = ""
            dir_val = 1
        else:
            skipped += 1
            continue
        if not ug or not zh_sc:
            skipped += 1
            continue
        rows.append((dir_val, ug, fold_uly_ascii(ug_to_uly(ug)), zh_sc, pinyin, body_clean))
        parsed += 1
    return rows, parsed, skipped


def parse_zh_to_uy(path: Path, t2s: opencc.OpenCC) -> tuple[list[tuple], int, int]:
    rows: list[tuple] = []
    parsed = skipped = 0
    text = decode_text_bytes(path.read_bytes())
    for line in text.splitlines():
        if "\t" not in line:
            if line.strip():
                skipped += 1
            continue
        left, right = line.split("\t", 1)
        zh_raw = strip_html_clean(left).replace("\n", " ").strip()
        if not zh_raw or not has_cjk(zh_raw):
            if has_arabic(zh_raw):
                ug, _ = dedup_ug_segments(normalize_ug(strip_wrapping_quotes(zh_raw)))
                body = strip_html_clean(right).strip()
                if not body:
                    skipped += 1
                    continue
                first_seg = re.split(r"[；;\n]", body, maxsplit=1)[0].strip()
                zh_g, pinyin = extract_zh_and_pinyin(first_seg)
                zh_sc = strip_wrapping_quotes(t2s.convert(zh_g or first_seg))
                body_clean = strip_wrapping_quotes(t2s.convert(body.replace("\n", "；")).strip("；; "))
                rows.append((0, ug, fold_uly_ascii(ug_to_uly(ug)), zh_sc, pinyin, body_clean))
                parsed += 1
                continue
            skipped += 1
            continue
        zh_sc = strip_wrapping_quotes(t2s.convert(zh_raw))
        right_unescaped = right.replace("\\r\\n", "\n").replace("\\n", "\n")
        p_blocks = RE_ZH_HEAD_WITH_UG_BODY_TAG.findall(right_unescaped)
        if p_blocks:
            ug_raw_joined = "؛ ".join(
                normalize_ug(strip_html_clean(b).replace("\n", " ")) for b in p_blocks
            )
            ug, body_clean = dedup_ug_segments(ug_raw_joined)
            before_p = RE_ZH_HEAD_WITH_UG_BODY_TAG.split(right_unescaped, maxsplit=1)[0]
            before_clean = strip_html_clean(before_p).replace("\n", " ").strip("；; ")
            pinyin = clean_pinyin_only(before_clean)
            if not ug or not has_arabic(ug):
                skipped += 1
                continue
        else:
            cleaned = strip_html_clean(right_unescaped)
            lines = [ln for ln in cleaned.splitlines() if ln.strip()]
            ug_lines = [normalize_ug(ln) for ln in lines if has_arabic(ln)]
            non_ug_lines = [ln.strip("；; ") for ln in lines if not has_arabic(ln)]
            if not ug_lines:
                m_ar = RE_ARABIC.search(cleaned)
                if not m_ar:
                    skipped += 1
                    continue
                pinyin = clean_pinyin_only(cleaned[: m_ar.start()].strip("；; \n"))
                ug, body_clean = dedup_ug_segments(normalize_ug(cleaned[m_ar.start() :].replace("\n", " ")))
            else:
                ug, body_clean = dedup_ug_segments("؛ ".join(ug_lines))
                pinyin = clean_pinyin_only(non_ug_lines[0]) if non_ug_lines else ""
        if len(ug) > 200:
            ug = ug[:200].strip()
        if not ug or not zh_sc:
            skipped += 1
            continue
        rows.append((1, ug, fold_uly_ascii(ug_to_uly(ug)), zh_sc, pinyin, body_clean))
        parsed += 1
    return rows, parsed, skipped


def copy_opencc_assets() -> None:
    opencc_pkg_dir = Path(opencc.__file__).resolve().parent
    src_dir = opencc_pkg_dir / "clib" / "share" / "opencc"
    if not src_dir.is_dir():
        candidates = list(opencc_pkg_dir.rglob("TSCharacters.txt"))
        if not candidates:
            raise FileNotFoundError(f"Could not find OpenCC data files under {opencc_pkg_dir}")
        src_dir = candidates[0].parent
    OPENCC_OUT_DIR.mkdir(parents=True, exist_ok=True)
    for fname in ["TSCharacters.txt", "TSPhrases.txt", "STCharacters.txt", "STPhrases.txt"]:
        dst = OPENCC_OUT_DIR / fname
        shutil.copy2(src_dir / fname, dst)


EN_UG_JSON_URL = "https://raw.githubusercontent.com/gheyret/uyghur-dictionary/main/english-uyghur-dictionary/english-uyghur.json"
EN_UG_JSON_PATH = CACHE_DIR / "english-uyghur.json"
ATALGHULAR_URL = "https://raw.githubusercontent.com/gheyret/atalghular/master/atalghular.txt"
ATALGHULAR_PATH = CACHE_DIR / "atalghular.txt"
EN_GLOSS_CACHE_DB = CACHE_DIR / "en_gloss_cache.db"

EN_NOTE_OVERRIDES: dict[str, str] = {
    "four_elements": "four classical elements",
    "silver_fineness": "silver fineness of coins",
    "extra_income": "extra income; side earnings",
}


def load_english_sources(t2s: opencc.OpenCC) -> tuple[dict[str, str], dict[str, list[str]]]:
    """Load Index-Translate-2B zh->en cache + upstream @gheyret EN-UG seeds."""
    CACHE_DIR.mkdir(parents=True, exist_ok=True)

    # 1. Load zh_en cache produced by scripts/translate_en_glosses.py
    zh_en: dict[str, str] = {}
    if EN_GLOSS_CACHE_DB.exists():
        ec = sqlite3.connect(str(EN_GLOSS_CACHE_DB))
        try:
            for zh, en in ec.execute("SELECT zh_sc, en FROM zh_en WHERE en != ''").fetchall():
                if zh and en:
                    zh_en[zh] = en.replace("アナル", "アナール").strip()
        finally:
            ec.close()
    print(f"Loaded en_gloss_cache.db: zh_en={len(zh_en):,}")

    # 2. Upstream @gheyret/uyghur-dictionary english-uyghur.json -> ug -> [en]
    ug_en_lists: dict[str, list[str]] = {}
    if not EN_UG_JSON_PATH.exists() or EN_UG_JSON_PATH.stat().st_size < 10_000:
        req = urllib.request.Request(EN_UG_JSON_URL, headers={"User-Agent": "anar-dictionary-builder/1.2"})
        with urllib.request.urlopen(req, timeout=60) as resp, open(EN_UG_JSON_PATH, "wb") as out:
            shutil.copyfileobj(resp, out)
    try:
        data = json.loads(EN_UG_JSON_PATH.read_text(encoding="utf-8", errors="replace"))
        re_pos_prefix = re.compile(r"^\s*(?:\([^)]*\)\s*)?(?:n|v|vt|vi|adj|adv|prep|conj|pron|num|int|art|indef\.art|pl)\.\s*", re.I)
        re_circled = re.compile(r"[①-⑳]")
        for item in data.get("Entries", []):
            en_head_raw = str(item.get("word", "")).strip()
            if not en_head_raw or "," in en_head_raw and len(en_head_raw) <= 6:
                continue
            en_head = en_head_raw.split(",")[0].strip()
            if not en_head or len(en_head) < 2 or len(en_head) > 36:
                continue
            if not re.match(r"^[A-Za-z][A-Za-z\s\-']*$", en_head):
                continue
            defn = str(item.get("definition", ""))
            defn = re_pos_prefix.sub("", defn)
            defn = re.split(r"[:：\.。;؛/①-⑳]", re_circled.split(defn, maxsplit=2)[-1] if "①" in defn else defn, maxsplit=1)[0]
            for seg in re.split(r"[،,]+", defn):
                ug_tok = normalize_ug(seg.strip().strip(".،,()"))
                if ug_tok and has_arabic(ug_tok) and " " not in ug_tok and len(ug_tok) >= 2:
                    lst = ug_en_lists.setdefault(ug_tok, [])
                    low = en_head.lower()
                    if low not in {x.lower() for x in lst} and len(lst) < 3:
                        lst.append(en_head)
    except Exception as exc:
        print(f"WARN: failed to parse english-uyghur.json: {exc}")

    # 3. Upstream @gheyret/atalghular trilingual EN-ZH-UG technical terms
    if not ATALGHULAR_PATH.exists() or ATALGHULAR_PATH.stat().st_size < 10_000:
        req = urllib.request.Request(ATALGHULAR_URL, headers={"User-Agent": "anar-dictionary-builder/1.2"})
        with urllib.request.urlopen(req, timeout=60) as resp, open(ATALGHULAR_PATH, "wb") as out:
            shutil.copyfileobj(resp, out)
    try:
        for ln in ATALGHULAR_PATH.read_text(encoding="utf-8", errors="replace").lstrip("\ufeff").splitlines():
            parts = ln.split("\t")
            if len(parts) < 5:
                continue
            en_term = parts[2].strip()
            zh_term = t2s.convert(parts[3].strip())
            ug_term = normalize_ug(parts[4].strip())
            if not en_term or len(en_term) > 64 or has_cjk(en_term) or has_arabic(en_term):
                continue
            if zh_term and zh_term not in zh_en:
                zh_en[zh_term] = en_term
            if ug_term and has_arabic(ug_term):
                lst = ug_en_lists.setdefault(ug_term, [])
                if en_term.lower() not in {x.lower() for x in lst} and len(lst) < 3:
                    lst.append(en_term)
    except Exception as exc:
        print(f"WARN: failed to parse atalghular.txt: {exc}")

    print(f"English sources ready: zh_en={len(zh_en):,}, ug_en_seeds={len(ug_en_lists):,}")
    return zh_en, ug_en_lists


def compose_entry_en(
    dir_val: int,
    ug: str,
    zh_sc: str,
    note_key: str,
    zh_en: dict[str, str],
    ug_en_lists: dict[str, list[str]],
) -> str:
    if ug == "بەش ئاناسىرنىڭ بىرى":
        return "one of the five elements (water)"
    if note_key in EN_NOTE_OVERRIDES:
        return EN_NOTE_OVERRIDES[note_key]

    base = zh_en.get(zh_sc, "").strip()
    seeds = ug_en_lists.get(ug)
    if seeds and (dir_val == 0 or not base):
        parts: list[str] = []
        seen_low: set[str] = set()
        for s in seeds[:2]:
            low = s.lower()
            if low not in seen_low:
                parts.append(s)
                seen_low.add(low)
        if base:
            base_low = base.lower()
            if not any(s.lower() in base_low for s in parts):
                parts.append(base)
        return "; ".join(parts)[:120].strip()
    return base[:120].strip()


def build_sqlite(
    enriched_rows: list[tuple],
    lexicon_rows: list[tuple[str, str, str, int]],
    variant_rows: list[tuple[str, str, str]],
) -> None:
    if RAW_DB_PATH.exists():
        RAW_DB_PATH.unlink()
    conn = sqlite3.connect(str(RAW_DB_PATH))
    try:
        cur = conn.cursor()
        cur.execute("PRAGMA journal_mode=OFF;")
        cur.execute("PRAGMA synchronous=OFF;")
        cur.execute("PRAGMA page_size=4096;")
        cur.execute(
            """
            CREATE TABLE entries (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                dir INTEGER NOT NULL,
                ug TEXT NOT NULL,
                uly_ascii TEXT NOT NULL,
                zh_sc TEXT NOT NULL,
                pinyin TEXT NOT NULL DEFAULT '',
                body TEXT NOT NULL,
                pos TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                rank_score INTEGER NOT NULL DEFAULT 50,
                note_key TEXT NOT NULL DEFAULT '',
                en TEXT NOT NULL DEFAULT ''
            )
            """
        )
        cur.execute(
            """
            CREATE TABLE cultural_notes (
                key TEXT PRIMARY KEY,
                zh_hans TEXT NOT NULL,
                zh_hant TEXT NOT NULL,
                en TEXT NOT NULL,
                ja TEXT NOT NULL,
                ug TEXT NOT NULL,
                ug_latn TEXT NOT NULL
            )
            """
        )
        cur.execute(
            """
            CREATE TABLE lexicon (
                word TEXT PRIMARY KEY,
                pos TEXT NOT NULL,
                poss_hint TEXT NOT NULL DEFAULT '',
                is_archaic INTEGER NOT NULL DEFAULT 0
            )
            """
        )
        cur.execute(
            """
            CREATE TABLE lexicon_variants (
                surface TEXT PRIMARY KEY,
                lemma TEXT NOT NULL,
                tag_id TEXT NOT NULL
            )
            """
        )
        cur.executemany(
            """
            INSERT INTO entries (dir, ug, uly_ascii, zh_sc, pinyin, body, pos, tags, rank_score, note_key, en)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            enriched_rows,
        )
        cur.executemany(
            """
            INSERT INTO cultural_notes (key, zh_hans, zh_hant, en, ja, ug, ug_latn)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """,
            [
                (k, v["zh_hans"], v["zh_hant"], v["en"], v["ja"], v["ug"], v["ug_latn"])
                for k, v in CULTURAL_NOTES.items()
            ],
        )
        cur.executemany(
            """
            INSERT INTO lexicon (word, pos, poss_hint, is_archaic)
            VALUES (?, ?, ?, ?)
            """,
            lexicon_rows,
        )
        cur.executemany(
            """
            INSERT INTO lexicon_variants (surface, lemma, tag_id)
            VALUES (?, ?, ?)
            """,
            variant_rows,
        )
        cur.execute("CREATE INDEX idx_entries_ug ON entries(ug)")
        cur.execute("CREATE INDEX idx_entries_uly_ascii ON entries(uly_ascii)")
        cur.execute("CREATE INDEX idx_entries_zh_sc ON entries(zh_sc)")
        cur.execute("CREATE INDEX idx_entries_en ON entries(en COLLATE NOCASE)")
        cur.execute('CREATE VIRTUAL TABLE entries_en_fts USING fts4(content="entries", en)')
        cur.execute("INSERT INTO entries_en_fts(docid, en) SELECT id, en FROM entries WHERE en != ''")
        cur.execute("PRAGMA optimize;")
        conn.commit()
        cur.execute("VACUUM;")
    finally:
        conn.close()


def verify_db() -> None:
    conn = sqlite3.connect(str(RAW_DB_PATH))
    try:
        cur = conn.cursor()
        total = cur.execute("SELECT COUNT(*) FROM entries").fetchone()[0]
        en_cnt = cur.execute("SELECT COUNT(*) FROM entries WHERE en != ''").fetchone()[0]
        lex_cnt = cur.execute("SELECT COUNT(*) FROM lexicon").fetchone()[0]
        var_cnt = cur.execute("SELECT COUNT(*) FROM lexicon_variants").fetchone()[0]
        print(f"\n=== DB v5 Audit & Verification ===")
        print(f"Total entries: {total:,} | with English: {en_cnt:,} ({en_cnt/total*100:.2f}%) | lexicon: {lex_cnt:,} | variants: {var_cnt:,}")
        for q in ("water", "pomegranate", "apple", "school", "good"):
            top = cur.execute(
                "SELECT dir, ug, zh_sc, en FROM entries WHERE en = ? COLLATE NOCASE ORDER BY rank_score ASC, dir DESC, length(ug) ASC LIMIT 2",
                (q,),
            ).fetchall()
            print(f"  EN exact '{q}': {top}")
        for q in ("silver", "five elements"):
            top = cur.execute(
                "SELECT e.dir, e.ug, e.zh_sc, e.en FROM entries e JOIN entries_en_fts f ON e.id = f.docid WHERE f.en MATCH ? ORDER BY e.rank_score ASC, length(e.en) ASC LIMIT 3",
                (q,),
            ).fetchall()
            print(f"  EN FTS '{q}': {top}")
        ja_bad = cur.execute("SELECT COUNT(*) FROM cultural_notes WHERE ja LIKE '%アナル%'").fetchone()[0]
        print(f"  cultural_notes remaining アナル: {ja_bad}")
    finally:
        conn.close()


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    ASSETS_DIR.mkdir(parents=True, exist_ok=True)

    t2s = opencc.OpenCC("t2s")
    imla_pos, archaic_set, lexicon_rows, variant_rows = load_imlalughet()
    zh_en, ug_en_lists = load_english_sources(t2s)

    dedup: dict[tuple[int, str, str], tuple] = {}
    total_parsed = total_skipped = 0

    def merge_rows(rows: list[tuple]) -> None:
        for row in rows:
            dir_val, ug, uly_ascii, zh_sc, pinyin, body = row
            key = (dir_val, ug, zh_sc)
            ex = dedup.get(key)
            if ex is None:
                dedup[key] = row
            else:
                _, _, _, _, ex_py, ex_body = ex
                new_py = ex_py or pinyin
                if body and body not in ex_body and len(ex_body) < 300:
                    sep = "؛ " if dir_val == 1 else "； "
                    new_body = f"{ex_body}{sep}{body}" if ex_body else body
                else:
                    new_body = ex_body
                dedup[key] = (dir_val, ug, uly_ascii, zh_sc, new_py, new_body)

    print("=== Parsing Uyghur -> Chinese ===")
    for repo, branch, fname in UY_TO_ZH_FILES:
        p = download_file(repo, branch, fname)
        rows, ok, sk = parse_uy_to_zh(p, t2s)
        total_parsed += ok; total_skipped += sk
        merge_rows(rows)

    print("=== Parsing Chinese -> Uyghur ===")
    for repo, branch, fname in ZH_TO_UY_FILES:
        p = download_file(repo, branch, fname)
        rows, ok, sk = parse_zh_to_uy(p, t2s)
        total_parsed += ok; total_skipped += sk
        merge_rows(rows)

    print(f"Parse summary: ok={total_parsed:,}, skipped={total_skipped:,}, unique={len(dedup):,}")
    print("=== Auditing, Classifying & Attaching English Glosses ===")
    enriched: list[tuple] = []
    has_anasir = False
    for dir_val, ug, uly_ascii, zh_sc, pinyin, body in dedup.values():
        if ug == "ئاناسىر":
            has_anasir = True
        pos, tags, rank_score, note_key = classify_entry(
            dir_val, ug, zh_sc, body, imla_pos, archaic_set
        )
        en_val = compose_entry_en(dir_val, ug, zh_sc, note_key, zh_en, ug_en_lists)
        enriched.append((dir_val, ug, uly_ascii, zh_sc, pinyin, body, pos, tags, rank_score, note_key, en_val))

    if not has_anasir:
        enriched.append((
            0, "ئاناسىر", "anasir", "元素", "",
            "元素；要素（源自阿拉伯语 عناصر，常用于“五行” بەش ئاناسىر、“四行” تۆت ئاناسىر）",
            "noun", "culture", 10, "five_elements",
            "element; constituent (esp. Five Elements)",
        ))

    enriched.sort(key=lambda r: (r[0], r[8], r[3] if r[0] == 1 else r[1]))

    print("=== Building SQLite DB v5 ===")
    build_sqlite(enriched, lexicon_rows, variant_rows)
    raw_mb = RAW_DB_PATH.stat().st_size / 1024 / 1024
    with open(RAW_DB_PATH, "rb") as f_in, gzip.open(GZ_DB_PATH, "wb", compresslevel=9) as f_out:
        shutil.copyfileobj(f_in, f_out, length=1024 * 1024)
    gz_mb = GZ_DB_PATH.stat().st_size / 1024 / 1024
    print(f"Final DB v5: raw={raw_mb:.2f} MB, gzip={gz_mb:.2f} MB")

    verify_db()
    copy_opencc_assets()
    print(f"\nDONE! {GZ_DB_PATH} ({gz_mb:.2f} MB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
