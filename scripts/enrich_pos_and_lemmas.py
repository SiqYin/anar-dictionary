#!/usr/bin/env python3
"""Upgrade scripts/.cache/anar_dict.db to DB v6:
  1. Full bilingual POS tagging (`zh_pos` for Chinese + `pos` for Uyghur 12+ word classes)
     across all 713,628 entries (zero empty strings).
  2. Full-corpus inflected-headword audit (`base_lemma`): flags already-inflected
     single-word entries (irregulars, official imlalughet possessive variants, and
     phonotactically-verified plural/possessive/case/verbal chains whose base root
     exists in `lexicon`) so the app NEVER mechanically double-inflects them.
  3. Preserves all existing English glosses, FTS4 index, `lexicon`, `lexicon_variants`,
     and `cultural_notes` verbatim. Re-compresses to `app/src/main/assets/anar_dict.db.gz`.
"""

from __future__ import annotations

import gzip
import os
import re
import shutil
import sqlite3
import time
from collections import Counter
from pathlib import Path

import jieba
import jieba.posseg as pseg

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
RAW_DB_PATH = SCRIPT_DIR / ".cache" / "anar_dict.db"
GZ_DB_PATH = PROJECT_ROOT / "app" / "src" / "main" / "assets" / "anar_dict.db.gz"

# ───────────────────── CHINESE POS CONFIGURATION ─────────────────────

PROPN_TAGS = ("维吾尔人名", "地名", "新疆各地", "世界各国", "国内省市", "美国各州")
RE_BRACKET_TAGS = re.compile(r"【([^】]{1,16})】")
RE_PUNCT_ZH = re.compile(r"[，。、；：！？（）()\[\]“”‘’—…《》·/]")

ICTCLAS_MAP: dict[str, str] = {
    "n": "noun", "ng": "noun", "s": "noun", "f": "noun", "t": "noun", "tg": "noun",
    # Unverified jieba `nr`/`nrfg`/`nrt`/`nz` produces false positives on common nouns (e.g. 马匹 -> nr);
    # only explicit bracket tags (维吾尔人名/地名/فامىلە) mark person names as propn.
    "nr": "noun", "nrfg": "noun", "nrt": "noun", "ns": "propn", "nt": "propn", "nz": "noun",
    "v": "verb", "vd": "verb", "vn": "verb", "vg": "verb", "vshi": "verb", "vyou": "verb", "vi": "verb",
    "a": "adj", "ad": "adj", "an": "adj", "ag": "adj", "b": "adj",
    "d": "adv", "df": "adv", "dg": "adv",
    "m": "num", "mq": "num",
    "q": "clf",
    "r": "pronoun", "rr": "pronoun", "rz": "pronoun", "ry": "pronoun",
    "rzt": "pronoun", "rzs": "pronoun", "rzv": "pronoun", "rg": "pronoun",
    "p": "prep", "pba": "prep", "pbei": "prep",
    "c": "conj",
    "u": "particle", "ud": "particle", "ug": "particle", "uj": "particle",
    "ul": "particle", "uv": "particle", "uz": "particle", "y": "particle", "yg": "particle",
    "e": "interjection",
    "o": "onomatopoeia",
    "i": "idiom",
    "l": "proverb",
}

ZH_POS_FIXES: dict[str, str] = {
    # Adjectives often mistagged as ns/b/n/v in jieba's dict.txt
    "美丽": "adj", "光明": "adj", "和平": "noun", "自由": "adj", "大方": "adj",
    "文明": "adj", "幸福": "adj", "青春": "noun", "团结": "verb", "友好": "adj",
    "成功": "verb", "进步": "verb", "平安": "adj", "健康": "adj", "安宁": "adj",
    "温暖": "adj", "清楚": "adj", "明白": "verb", "自然": "adj", "普通": "adj",
    "一般": "adj", "正式": "adj", "特别": "adj", "重要": "adj", "安全": "adj",
    "快乐": "adj", "高兴": "adj", "简单": "adj", "容易": "adj", "困难": "adj",
    "干净": "adj", "新鲜": "adj", "聪明": "adj", "勇敢": "adj", "温柔": "adj",
    "认真": "adj", "仔细": "adj", "正确": "adj", "错误": "adj", "丰富": "adj",
    "完整": "adj", "正常": "adj", "具体": "adj", "明显": "adj", "直接": "adj",
    "主要": "adj", "基本": "adj", "严重": "adj", "紧张": "adj", "热情": "adj",
    "积极": "adj", "主动": "adj", "漂亮": "adj", "伟大": "adj", "新": "adj",
    "大": "adj", "小": "adj", "好": "adj", "坏": "adj", "长": "adj", "短": "adj",
    "高": "adj", "低": "adj", "红": "adj", "白": "adj", "黑": "adj", "绿": "adj",
    "黄": "adj", "蓝": "adj", "快": "adj", "慢": "adj", "冷": "adj", "热": "adj",
    # Particles
    "的": "particle", "了": "particle", "着": "particle", "过": "particle",
    "吗": "particle", "呢": "particle", "吧": "particle", "啊": "particle",
    "呀": "particle", "得": "particle", "地": "particle",
    # Prepositions
    "在": "prep", "从": "prep", "向": "prep", "把": "prep", "被": "prep",
    "对": "prep", "给": "prep", "为": "prep", "往": "prep", "朝": "prep",
    "按": "prep", "据": "prep", "由": "prep", "自": "prep", "跟": "prep",
    "来自": "verb", "当": "prep",
    # Conjunctions
    "和": "conj", "与": "conj", "或": "conj", "及": "conj", "并": "conj",
    "且": "conj", "但": "conj", "而": "conj", "因": "conj", "虽": "conj",
    "若": "conj", "因为": "conj", "所以": "conj", "但是": "conj", "虽然": "conj",
    "如果": "conj", "或者": "conj", "并且": "conj", "而且": "conj",
    # Classifiers
    "个": "clf", "只": "clf", "条": "clf", "本": "clf", "张": "clf", "件": "clf",
    "位": "clf", "辆": "clf", "次": "clf", "遍": "clf", "斤": "clf", "两": "clf",
    "克": "clf", "米": "clf", "寸": "clf", "尺": "clf", "亩": "clf", "元": "clf",
    "块": "clf", "杯": "clf", "碗": "clf", "瓶": "clf", "双": "clf", "群": "clf",
    "批": "clf", "套": "clf", "座": "clf", "栋": "clf", "棵": "clf", "朵": "clf",
    "颗": "clf", "粒": "clf", "根": "clf", "支": "clf", "枝": "clf", "架": "clf",
    "台": "clf", "艘": "clf", "列": "clf", "场": "clf", "顿": "clf", "番": "clf",
    "趟": "clf", "号": "noun",
    # Numerals
    "一": "num", "二": "num", "三": "num", "四": "num", "五": "num",
    "六": "num", "七": "num", "八": "num", "九": "num", "十": "num",
    "百": "num", "千": "num", "万": "num", "亿": "num", "零": "num",
    "半": "num",
    # Pronouns
    "我": "pronoun", "你": "pronoun", "您": "pronoun", "他": "pronoun",
    "她": "pronoun", "它": "pronoun", "咱": "pronoun", "这": "pronoun",
    "那": "pronoun", "谁": "pronoun", "哪": "pronoun", "我们": "pronoun",
    "你们": "pronoun", "他们": "pronoun", "她们": "pronoun", "它们": "pronoun",
    # Core nouns
    "水": "noun", "火": "noun", "风": "noun", "石榴": "noun", "苹果": "noun",
}

# ───────────────────── UYGHUR POS & MORPHOLOGY CONFIG ─────────────────────

CORE_PRONOUNS = {
    "مەن", "سەن", "سىز", "ئۇ", "بىز", "سىلەر", "سىزلەر", "ئۇلار",
    "بۇ", "شۇ", "بۇلار", "شۇلار", "كىم", "نېمە", "قانداق", "قەيەر", "قاچان",
    "قايسى", "ئۆز", "بارلىق", "ھەممە", "ھېچكىم", "ھېچنېمە", "مانا", "ئاشۇ",
    "ماۋۇ", "ئاۋۇ",
}

CORE_NUMERALS = {
    "نۆل", "بىر", "ئىككى", "ئۈچ", "تۆت", "بەش", "ئالتە", "يەتتە", "سەككىز",
    "توققۇز", "ئون", "يىگىرمە", "ئوتتۇز", "قىرىق", "ئەللىك", "ئاتمىش",
    "يەتمىش", "سەكسەن", "توقسان", "يۈز", "مىڭ", "تۈمەن", "مىليون", "مىليارد",
    "يېرىم", "چارەك",
}

CORE_CONJUNCTIONS = {
    "ۋە", "ھەم", "ھەمدە", "ياكى", "يا", "لېكىن", "ئەمما", "بىراق", "چۈنكى",
    "شۇڭا", "شۇڭلاشقا", "ئەگەر", "گەرچە", "يەنى", "بەلكى", "بولمىسا", "ھەتتا",
}

CORE_POSTPOSITIONS = {
    "بىلەن", "ئۈچۈن", "ئارقىلىق", "توغرىسىدا", "توغرۇلۇق", "ھەققىدە",
    "قارىغاندا", "قارىتا", "بويىچە", "كۆرە", "قەدەر", "كەبى", "سىمان",
    "خۇددى", "تەرەپ", "بۇرۇن", "كېيىن", "ئالدىدا", "ئارقىسىدا", "ئۈستىدە",
    "ئاستىدا", "ئىچىدە", "سىرتىدا", "يېنىدا",
}

CORE_PARTICLES = {
    "مۇ", "لا", "غۇ", "دە", "زە", "چۇ", "قۇ", "مەيلى", "پەقەت", "خالاس",
    "ئەلۋەتتە", "بەلكىم",
}

CORE_ADVERBS = {
    "ناھايىتى", "ئىنتايىن", "بەك", "تازا", "ئەڭ", "تېخى", "يەنە", "ھازىر",
    "بۈگۈن", "ئەتە", "تۈنۈگۈن", "دائىم", "ھەمىشە", "ھەرگىز", "ئاساسەن",
    "دەرھال", "تېز", "ئاستا", "بىللە", "ئايرىم", "تامامەن", "پۈتۈنلەي",
    "ئاللىقاچان", "ئاران", "تەخمىنەن", "چوقۇم", "ئەسلا", "ئادەتتە",
    "ئەزەلدە", "ئەزەلدىن", "ئالدىن", "ئالغا",
}

CORE_ADJECTIVES = {
    "ياخشى", "يامان", "چوڭ", "كىچىك", "يېڭى", "كونا", "گۈزەل", "چىرايلىق",
    "ئۇزۇن", "قىسقا", "ئېگىز", "پەس", "ئاق", "قارا", "قىزىل", "كۆك",
    "يېشىل", "سېرىق", "تاتلىق", "ئاچچىق", "ئىسسىق", "سوغۇق", "ئاسان",
    "قىيىن", "توغرا", "خاتا", "مۇھىم", "ئەرزان", "قىممەت", "باي", "كەمبەغەل",
    "پاكىز", "كەڭ", "تار", "قېلىن", "نېپىز", "ئېغىر", "يېنىك", "قاتتىق",
    "يۇمشاق", "يورۇق", "قاراڭغۇ", "خۇشال", "ساق", "ساغلام", "ئېنىق", "ئەركىن",
}

CORE_CLASSIFIERS = {
    "دانە", "تال", "جۈپ", "پارچە", "كىلو", "گىرام", "مېتىر", "لىتىر",
    "قېتىم", "رەت", "نەپەر", "تۈپ", "چىنە", "قاچا", "ئىستاكان", "بوتۇلكا",
    "يۈەن", "مو", "گېكتار",
}

# Verified irregular surface forms -> base lemma
IRREGULAR_LEMMA_MAP: dict[str, str] = {
    "مېنىڭ": "مەن", "ماڭا": "مەن", "مېنى": "مەن",
    "سېنىڭ": "سەن", "ساڭا": "سەن", "سېنى": "سەن",
    "ئۇنىڭ": "ئۇ", "ئۇنىڭغا": "ئۇ", "ئۇنى": "ئۇ",
    "بۇنىڭ": "بۇ", "بۇنىڭغا": "بۇ", "بۇنى": "بۇ",
    "شۇنىڭ": "شۇ", "شۇنى": "شۇ",
    "سۈيى": "سۇ", "سۈيۈم": "سۇ", "سۈيۈڭ": "سۇ",
    "سۇيۇم": "سۇ", "سۇيۇڭ": "سۇ",
    "بىرى": "بىر",
    "بېشى": "باش", "ئېتى": "ئات", "تېشى": "تاش",
    "خېتى": "خەت", "يېرى": "يەر", "ۋاقتى": "ۋاقىت",
    "بېرىمەن": "بەرمەك", "كېلىمەن": "كەلمەك", "كېتىمەن": "كەتمەك",
    "دەيمەن": "دېمەك", "يەيمەن": "يېمەك",
}

# Phonology sets matching UyghurMorphology.kt
BACK_VOWELS = set("\u0627\u0648\u06C7")   # ا و ۇ
FRONT_VOWELS = set("\u06D5\u06C6\u06C8")  # ە ۆ ۈ
NEUTRAL_VOWELS = set("\u06D0\u0649")      # ې ى
ALL_VOWELS = BACK_VOWELS | FRONT_VOWELS | NEUTRAL_VOWELS
UVULARS = set("\u0642\u063A\u062E")       # ق غ خ
VELARS = set("\u0643\u06AF")              # ك گ
VOICELESS = set("\u067E\u062A\u0686\u062E\u0633\u0634\u0641\u0642\u0643\u06BE")

DERIVATIONAL_EXEMPT_SUFFIXES = (
    "غۇچى", "گۈچى", "قۇچى", "كۈچى",
    "لىق", "لىك", "لۇق", "لۈك",
    "سىز", "چان", "چەن", "چى",
)

CASE_SUFFIXES = (
    "غىچە", "گىچە", "قىچە", "كىچە",
    "دىكى", "تىكى",
    "نىڭ", "دىن", "تىن", "دەك", "تەك",
    "غا", "گە", "قا", "كە",
    "دا", "دە", "تا", "تە",
    "نى",
)

POSS_SUFFIXES = (
    "ىڭلار", "ڭلار",
    "ىمىز", "ۇمىز", "ۈمىز", "مىز",
    "ىم", "ۇم", "ۈم", "ىڭ", "ۇڭ", "ۈڭ",
    "سى", "ى",
)

PLURAL_SUFFIXES = ("لار", "لەر", "لىر")

VERBAL_INFLECTED_SUFFIXES = (
    "ىۋاتىدۇ", "ۇۋاتىدۇ", "ۈۋاتىدۇ", "ۋاتىدۇ",
    "ىۋاتىمەن", "ۇۋاتىمەن", "ۈۋاتىمەن", "ۋاتىمەن",
    "ىۋاتىسەن", "ۇۋاتىسەن", "ۈۋاتىسەن", "ۋاتىسەن",
    "ىۋاتىمىز", "ۇۋاتىمىز", "ۈۋاتىمىز", "ۋاتىمىز",
    "مايدۇ", "مەيدۇ", "ايدۇ", "ەيدۇ", "ىدۇ",
    "ىمەن", "ىسەن", "ىمىز",
    "غان", "گەن", "قان", "كەن",
    "دۇق", "دۈك", "تۇق", "تۈك",
    "دى", "تى",
    "ىپ", "ۇپ", "ۈپ",
    "سا", "سە",
)

# ───────────────────── HELPER FUNCTIONS ─────────────────────

def load_jieba_static_dict() -> dict[str, str]:
    dict_path = Path(jieba.__file__).resolve().parent / "dict.txt"
    static_map: dict[str, str] = {}
    with open(dict_path, encoding="utf-8") as f:
        for ln in f:
            parts = ln.strip().split()
            if len(parts) >= 3:
                static_map[parts[0]] = parts[2]
    print(f"Loaded jieba static dict: {len(static_map):,} entries")
    return static_map


def classify_zh_pos(zh: str, static_dict: dict[str, str]) -> str:
    z = zh.strip()
    if not z:
        return "noun"
    if z in ZH_POS_FIXES:
        return ZH_POS_FIXES[z]
    if z in static_dict:
        raw_tag = static_dict[z]
        mapped = ICTCLAS_MAP.get(raw_tag)
        if mapped:
            return mapped
    # Single-character fallback
    if len(z) == 1:
        if z in "一二三四五六七八九十百千万亿零两半":
            return "num"
        return "noun"
    # Quick syntactic rules before jieba.posseg
    has_punct = bool(RE_PUNCT_ZH.search(z))
    if not has_punct:
        if z.endswith("的") and len(z) <= 6:
            return "adj"
        if z.endswith("地") and len(z) <= 5:
            return "adv"
    # Fall back to jieba.posseg
    toks = list(pseg.cut(z))
    if not toks:
        return "phrase"
    if len(toks) == 1:
        flag = toks[0].flag
        if toks[0].word in ZH_POS_FIXES:
            return ZH_POS_FIXES[toks[0].word]
        return ICTCLAS_MAP.get(flag, "noun" if len(z) <= 4 else "phrase")
    flags = [t.flag for t in toks]
    if len(z) == 4 and "i" in flags:
        return "idiom"
    if flags == ["m", "q"] or (len(flags) == 2 and flags[0] == "m" and flags[1] in ("q", "mq")):
        return "num"
    if not has_punct:
        last_flag = flags[-1]
        first_flag = flags[0]
        if len(z) <= 6 and last_flag in ("n", "ng", "vn", "nz", "nr", "ns", "nt"):
            return "propn" if last_flag in ("nr", "ns", "nt") else "noun"
        if len(z) <= 5 and first_flag in ("v", "vd", "vg") and last_flag in ("n", "ng", "v", "a", "r"):
            return "verb"
        if len(z) <= 4 and last_flag in ("a", "ag", "b"):
            return "adj"
    return "phrase"


def is_back_harmony(word: str) -> bool:
    for ch in reversed(word):
        if ch in BACK_VOWELS:
            return True
        if ch in FRONT_VOWELS:
            return False
        if ch in UVULARS:
            return True
        if ch in VELARS:
            return False
    return False


def ends_with_voiceless(word: str) -> bool:
    return bool(word) and word[-1] in VOICELESS


def is_valid_case_attach(stem: str, sfx: str) -> bool:
    if len(stem) < 2:
        return False
    back = is_back_harmony(stem)
    vl = ends_with_voiceless(stem)
    if sfx in ("غا", "گە", "قا", "كە"):
        if back and sfx not in ("غا", "قا"):
            return False
        if not back and sfx not in ("گە", "كە"):
            return False
        hard = vl or stem.endswith(("غ", "گ"))
        return sfx in ("قا", "كە") if hard else sfx in ("غا", "گە")
    if sfx in ("دا", "دە", "تا", "تە"):
        if back and sfx not in ("دا", "تا"):
            return False
        if not back and sfx not in ("دە", "تە"):
            return False
        return sfx in ("تا", "تە") if vl else sfx in ("دا", "دە")
    if sfx in ("غىچە", "گىچە", "قىچە", "كىچە"):
        if back and sfx not in ("غىچە", "قىچە"):
            return False
        if not back and sfx not in ("گىچە", "كىچە"):
            return False
        return sfx in ("قىچە", "كىچە") if vl else sfx in ("غىچە", "گىچە")
    if sfx in ("دىن", "تىن", "دىكى", "تىكى", "دەك", "تەك"):
        return sfx.startswith("ت") if vl else sfx.startswith("د")
    return True


def is_valid_plural_attach(stem: str, sfx: str) -> bool:
    if len(stem) < 2:
        return False
    if sfx == "لىر":
        return True
    back = is_back_harmony(stem)
    return sfx == ("لار" if back else "لەر")


def reverse_nominal_candidates(stem: str) -> list[str]:
    cands = [stem]
    if stem.endswith("ى") and len(stem) >= 3:
        base = stem[:-1]
        cands.append(base + "ا")
        cands.append(base + "ە")
    if "ې" in stem:
        cands.append(stem.replace("ې", "ا", 1))
        cands.append(stem.replace("ې", "ە", 1))
    return cands


def reverse_verb_candidates(stem: str) -> list[str]:
    cands = [stem + "ماق", stem + "مەك"]
    if "ې" in stem:
        cands.append(stem.replace("ې", "ا", 1) + "ماق")
        cands.append(stem.replace("ې", "ە", 1) + "مەك")
    if stem.endswith("ى") and len(stem) >= 3:
        b = stem[:-1]
        cands.append(b + "اماq".replace("q", "ق"))
        cands.append(b + "ەمەك")
    return cands


def find_inflected_base_lemma(
    ug: str,
    lexicon: dict[str, str],
    lex_variants: dict[str, str],
) -> str:
    """Return verified base lemma if `ug` is an already-inflected single-word surface form, else ''."""
    if not ug or " " in ug or ug.startswith(("-", "−")) or len(ug) < 3:
        return ""
    if ug in IRREGULAR_LEMMA_MAP:
        return IRREGULAR_LEMMA_MAP[ug]
    if ug in lex_variants:
        return lex_variants[ug]
    if ug in lexicon:
        return ""
    # Do not peel derivational agentive/adjective words into inflected lemmas
    if ug.endswith(DERIVATIONAL_EXEMPT_SUFFIXES):
        return ""

    # 1. Check nominal: [Stem] + [Plural]? + [Poss]? + [Case]?
    # 1a. Case only
    for c_sfx in CASE_SUFFIXES:
        if ug.endswith(c_sfx) and len(ug) - len(c_sfx) >= 2:
            st = ug[:-len(c_sfx)]
            if is_valid_case_attach(st, c_sfx):
                for cand in reverse_nominal_candidates(st):
                    if lexicon.get(cand) in ("noun", "pronoun"):
                        return cand
            # 1b. Poss + Case
            for p_sfx in POSS_SUFFIXES:
                if st.endswith(p_sfx) and len(st) - len(p_sfx) >= 2:
                    st2 = st[:-len(p_sfx)]
                    for cand in reverse_nominal_candidates(st2):
                        if lexicon.get(cand) in ("noun", "pronoun"):
                            return cand
                    # 1c. Plural (-لىر-) + Poss + Case
                    if st2.endswith("لىر") and len(st2) >= 5:
                        st3 = st2[:-3]
                        for cand in reverse_nominal_candidates(st3):
                            if lexicon.get(cand) in ("noun", "pronoun"):
                                return cand
            # 1d. Plural + Case
            for pl_sfx in PLURAL_SUFFIXES:
                if st.endswith(pl_sfx) and len(st) - len(pl_sfx) >= 2:
                    st2 = st[:-len(pl_sfx)]
                    if is_valid_plural_attach(st2, pl_sfx):
                        for cand in reverse_nominal_candidates(st2):
                            if lexicon.get(cand) in ("noun", "pronoun"):
                                return cand

    # 1e. Plural only
    for pl_sfx in ("لار", "لەر"):
        if ug.endswith(pl_sfx) and len(ug) - len(pl_sfx) >= 2:
            st = ug[:-len(pl_sfx)]
            if is_valid_plural_attach(st, pl_sfx):
                for cand in reverse_nominal_candidates(st):
                    if lexicon.get(cand) in ("noun", "pronoun"):
                        return cand

    # 1f. Plural (-لىر-) + Poss
    for p_sfx in POSS_SUFFIXES:
        if ug.endswith(p_sfx) and len(ug) - len(p_sfx) >= 2:
            st = ug[:-len(p_sfx)]
            if st.endswith("لىر") and len(st) >= 5:
                st2 = st[:-3]
                for cand in reverse_nominal_candidates(st2):
                    if lexicon.get(cand) in ("noun", "pronoun"):
                        return cand
            # Poss only (skip bare single-char ى on short 3-letter words to stay strict)
            if len(p_sfx) >= 2 or len(st) >= 3:
                if p_sfx == "ى" and st[-1] in ALL_VOWELS:
                    continue
                if p_sfx == "سى" and st[-1] not in ALL_VOWELS:
                    continue
                for cand in reverse_nominal_candidates(st):
                    if lexicon.get(cand) in ("noun", "pronoun"):
                        return cand

    # 2. Check verbal inflected forms (must map to an infinitive in lexicon)
    for v_sfx in VERBAL_INFLECTED_SUFFIXES:
        if ug.endswith(v_sfx) and len(ug) - len(v_sfx) >= 2:
            st = ug[:-len(v_sfx)]
            # Harmony check for 4-way participle / 2-way past/cond
            if v_sfx in ("غان", "گەن", "قان", "كەن"):
                back = is_back_harmony(st)
                vl = ends_with_voiceless(st)
                if back and v_sfx not in ("غان", "قان"):
                    continue
                if not back and v_sfx not in ("گەن", "كەن"):
                    continue
                if vl and v_sfx not in ("قان", "كەن"):
                    continue
                if not vl and v_sfx not in ("غان", "گەن"):
                    continue
            elif v_sfx in ("دى", "تى"):
                vl = ends_with_voiceless(st)
                if (vl and v_sfx != "تى") or (not vl and v_sfx != "دى"):
                    continue
            elif v_sfx in ("سا", "سە"):
                back = is_back_harmony(st)
                if (back and v_sfx != "سا") or (not back and v_sfx != "سە"):
                    continue
            for cand in reverse_verb_candidates(st):
                if lexicon.get(cand) == "verb":
                    return cand

    return ""


def classify_ug_pos(
    ug: str,
    zh_pos: str,
    tags_str: str,
    body: str,
    lexicon: dict[str, str],
) -> str:
    """Assign a rich Modern Standard Uyghur POS tag."""
    if not ug:
        return "noun"
    if ug.startswith(("-", "−")):
        return "affix"

    words = [w for w in ug.split() if w]
    is_single = len(words) == 1 and not any(ch in ug for ch in ("،", "、", ",", "؛"))
    is_paren_gloss = "(" in ug or "（" in ug

    # Tag-driven overrides (proper nouns, idioms, proverbs)
    tag_set = set(t.strip() for t in tags_str.split(",") if t.strip())
    if any(pt in tag_set for pt in PROPN_TAGS) or "فامىلە" in ug or "surname" in tag_set:
        if len(words) <= 4 and not is_paren_gloss:
            return "propn"
    if "成语" in tag_set or "ئىدىئوم" in ug:
        return "idiom"
    if "谚语" in tag_set or "俗语" in tag_set or "ماقال-تەمسىل" in ug:
        return "proverb"

    if is_single:
        if ug in CORE_PRONOUNS:
            return "pronoun"
        if ug in CORE_NUMERALS or (len(ug) >= 5 and ug.endswith(("ىنچى", "ىنجى", "نچى")) and ug not in lexicon):
            return "num"
        if ug in CORE_CONJUNCTIONS:
            return "conj"
        if ug in CORE_POSTPOSITIONS:
            return "postp"
        if ug in CORE_PARTICLES:
            return "particle"
        if ug in CORE_ADVERBS:
            return "adv"
        if ug in CORE_ADJECTIVES:
            return "adj"
        if ug in CORE_CLASSIFIERS:
            return "clf"

        lex_p = lexicon.get(ug)
        if lex_p in ("verb", "onomatopoeia", "interjection", "pronoun", "particle"):
            return lex_p
        if (ug.endswith("ماق") or ug.endswith("مەك")) and len(ug) >= 4:
            return "verb"

        # Uyghur derivational adjective cues
        if ug.endswith(("سىز", "چان", "چەن", "ىي", "ۋىي", "راق", "رەك")) and len(ug) >= 4:
            return "adj"
        if ug.endswith(("لىق", "لىك", "لۇق", "لۈك")) and zh_pos == "adj":
            return "adj"

        # Refine single-word nominal entries (`تۇرغۇن` or unlisted) via Chinese POS
        if zh_pos == "prep":
            return "postp"
        if zh_pos in ("adj", "adv", "num", "clf", "propn", "conj", "particle", "interjection", "onomatopoeia"):
            return zh_pos
        return "noun"

    # Multi-word Uyghur entries
    has_clause_punct = any(ch in ug for ch in ("،", "؛", "。", "؟", "！", "!", "?"))
    if not is_paren_gloss and not has_clause_punct:
        last_w = words[-1]
        if len(words) <= 4 and len(last_w) >= 4 and (last_w.endswith("ماق") or last_w.endswith("مەك")):
            return "verb"
        if zh_pos == "idiom":
            return "idiom"
        if zh_pos == "proverb":
            return "proverb"
        if zh_pos == "propn" and len(words) <= 4:
            return "propn"
        if zh_pos == "noun" and len(words) <= 3:
            return "noun"
        if zh_pos == "adj" and len(words) <= 2:
            return "adj"

    if is_paren_gloss:
        return "gloss"
    return "phrase"


def main() -> None:
    t0 = time.time()
    assert RAW_DB_PATH.exists(), f"Missing {RAW_DB_PATH}"

    static_dict = load_jieba_static_dict()

    conn = sqlite3.connect(RAW_DB_PATH)
    conn.execute("PRAGMA journal_mode = WAL")
    conn.execute("PRAGMA synchronous = NORMAL")
    cur = conn.cursor()

    # Add new columns if missing
    cols = {r[1] for r in cur.execute("PRAGMA table_info(entries)").fetchall()}
    if "zh_pos" not in cols:
        cur.execute("ALTER TABLE entries ADD COLUMN zh_pos TEXT NOT NULL DEFAULT ''")
    if "base_lemma" not in cols:
        cur.execute("ALTER TABLE entries ADD COLUMN base_lemma TEXT NOT NULL DEFAULT ''")
    conn.commit()

    # Load lexicon and official possessive variants
    lexicon: dict[str, str] = dict(cur.execute("SELECT word, pos FROM lexicon").fetchall())
    lex_variants: dict[str, str] = dict(cur.execute("SELECT surface, lemma FROM lexicon_variants").fetchall())
    print(f"Loaded lexicon={len(lexicon):,}, lexicon_variants={len(lex_variants):,}")

    # 1. Pre-classify all distinct zh_sc headwords in memory (fast!)
    distinct_zh = [r[0] for r in cur.execute("SELECT DISTINCT zh_sc FROM entries").fetchall()]
    print(f"Classifying {len(distinct_zh):,} distinct zh_sc headwords ...")
    zh_pos_cache: dict[str, str] = {}
    for idx, z in enumerate(distinct_zh, 1):
        zh_pos_cache[z] = classify_zh_pos(z, static_dict)
        if idx % 100_000 == 0:
            print(f"  zh_pos progress: {idx:,}/{len(distinct_zh):,} ({time.time()-t0:.1f}s)")

    # 2. Pre-audit all distinct single-word ug strings for inflected base_lemma
    single_ugs = [r[0] for r in cur.execute("SELECT DISTINCT ug FROM entries WHERE ug NOT LIKE '% %'").fetchall()]
    print(f"Auditing {len(single_ugs):,} distinct single-word ug forms for inflected base_lemma ...")
    base_lemma_cache: dict[str, str] = {}
    for u in single_ugs:
        bl = find_inflected_base_lemma(u, lexicon, lex_variants)
        if bl:
            base_lemma_cache[u] = bl
    print(f"  Flagged {len(base_lemma_cache):,} distinct inflected single-word forms with base_lemma")

    # 3. Stream-update all 713,628 rows
    print("Updating entries (pos, zh_pos, base_lemma) ...")
    rows = cur.execute("SELECT id, ug, zh_sc, tags, body FROM entries").fetchall()
    updates: list[tuple[str, str, str, int]] = []
    ug_pos_dist: Counter[str] = Counter()
    zh_pos_dist: Counter[str] = Counter()
    flagged_rows = 0

    for eid, ug, zh_sc, tags_str, body in rows:
        tags_s = tags_str or ""
        body_s = body or ""
        zp = zh_pos_cache.get(zh_sc, "noun")

        # Override zh_pos with explicit bracket tags when available
        tag_set = set(t.strip() for t in tags_s.split(",") if t.strip())
        if any(pt in tag_set for pt in PROPN_TAGS) or "فامىلە" in (ug or ""):
            zp = "propn"
        elif "成语" in tag_set:
            zp = "idiom"
        elif "谚语" in tag_set or "俗语" in tag_set:
            zp = "proverb"

        up = classify_ug_pos(ug or "", zp, tags_s, body_s, lexicon)
        bl = base_lemma_cache.get(ug or "", "")
        has_explicit_propn_tag = any(pt in tag_set for pt in PROPN_TAGS) or "فامىلە" in (ug or "")
        # Do not flag explicitly tagged proper nouns or affixes as inflected common words
        if (has_explicit_propn_tag or up == "affix") and (ug or "") not in IRREGULAR_LEMMA_MAP:
            bl = ""
        if bl:
            flagged_rows += 1

        ug_pos_dist[up] += 1
        zh_pos_dist[zp] += 1
        updates.append((up, zp, bl, eid))

    cur.executemany("UPDATE entries SET pos = ?, zh_pos = ?, base_lemma = ? WHERE id = ?", updates)
    conn.commit()
    cur.execute("VACUUM")
    conn.commit()

    # Verify zero empty POS
    empty_pos = cur.execute("SELECT COUNT(*) FROM entries WHERE pos = '' OR pos IS NULL").fetchone()[0]
    empty_zh_pos = cur.execute("SELECT COUNT(*) FROM entries WHERE zh_pos = '' OR zh_pos IS NULL").fetchone()[0]
    print(f"\n=== AUDIT SUMMARY (total={len(rows):,}, elapsed={time.time()-t0:.1f}s) ===")
    print(f"empty pos={empty_pos}, empty zh_pos={empty_zh_pos}, inflected rows flagged={flagged_rows:,}")
    print("\nUyghur `pos` distribution:")
    for k, v in ug_pos_dist.most_common():
        print(f"  {k:14s}: {v:>9,}")
    print("\nChinese `zh_pos` distribution:")
    for k, v in zh_pos_dist.most_common():
        print(f"  {k:14s}: {v:>9,}")

    # Spot-check key words
    checks = [
        "ئاتلار", "ئادەملەر", "ئاسماندا", "ئاخىرغىچە", "سىستېمىسى", "بېشى",
        "ئاغزى", "ياخشى", "بىر", "ۋە", "بىلەن", "ئانار", "سۇ", "بەرمەك", "ئىش قىلماق",
    ]
    print("\n=== UYGHUR SPOT CHECKS ===")
    for w in checks:
        sample = cur.execute(
            "SELECT ug, zh_sc, pos, zh_pos, base_lemma FROM entries WHERE ug = ? LIMIT 2", (w,)
        ).fetchall()
        print(f"  {w}: {sample}")
    for z in ("乌鲁木齐", "美丽", "因为", "我们", "一帆风顺", "水", "吃"):
        sample = cur.execute(
            "SELECT ug, zh_sc, pos, zh_pos, base_lemma FROM entries WHERE zh_sc = ? LIMIT 2", (z,)
        ).fetchall()
        print(f"  zh={z}: {sample}")

    conn.close()

    # Re-compress to app/src/main/assets/anar_dict.db.gz
    print(f"\nCompressing {RAW_DB_PATH} -> {GZ_DB_PATH} ...")
    tmp_gz = GZ_DB_PATH.with_suffix(".gz.tmp")
    with open(RAW_DB_PATH, "rb") as src, gzip.open(tmp_gz, "wb", compresslevel=6) as dst:
        shutil.copyfileobj(src, dst, length=1024 * 1024)
    os.replace(tmp_gz, GZ_DB_PATH)
    # Verify gzip integrity
    total_read = 0
    with gzip.open(GZ_DB_PATH, "rb") as g:
        while True:
            chunk = g.read(1024 * 1024)
            if not chunk:
                break
            total_read += len(chunk)
    print(
        f"GZ READY: {GZ_DB_PATH.stat().st_size / (1024*1024):.2f} MB "
        f"(decompressed={total_read / (1024*1024):.2f} MB)"
    )


if __name__ == "__main__":
    main()
