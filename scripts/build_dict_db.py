#!/usr/bin/env python3
"""Build offline SQLite dictionary DB (anar_dict.db.gz) and copy OpenCC assets.

Data sources (open source by @gheyret / Kenjisoft):
  - gheyret/Uyghur-ChineseDictionary (master)
  - gheyret/Chinese-UyghurDictionary (master)
  - Presentation-form & ULY rules from gheyret/uls (uls_js/js/uls.js)
"""

from __future__ import annotations

import gzip
import html
import os
import re
import shutil
import sqlite3
import sys
import urllib.parse
import urllib.request
from pathlib import Path

import opencc

SCRIPT_DIR = Path(__file__).resolve().parent
PROJECT_ROOT = SCRIPT_DIR.parent
CACHE_DIR = SCRIPT_DIR / ".cache"
ASSETS_DIR = PROJECT_ROOT / "app" / "src" / "main" / "assets"
OPENCC_OUT_DIR = ASSETS_DIR / "opencc"
RAW_DB_PATH = CACHE_DIR / "anar_dict.db"
GZ_DB_PATH = ASSETS_DIR / "anar_dict.db.gz"

# Upper limit to stay safely under GitHub's 50 MB warning threshold
MAX_GZ_BYTES_WITH_FTS = 45 * 1024 * 1024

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

# Arabic presentation forms -> canonical base Uyghur Arabic letters (from gheyret/uls/uls_js/js/uls.js)
PRES_TO_BASE: dict[str, str] = {
    "\uFE8B": "\u0626", "\uFE8C": "\u0626",  # hemze
    "\uFE8D": "\u0627", "\uFE8E": "\u0627",  # a
    "\uFEE9": "\u06D5", "\uFEEA": "\u06D5",  # e
    "\uFE8F": "\u0628", "\uFE90": "\u0628", "\uFE91": "\u0628", "\uFE92": "\u0628",  # b
    "\uFB56": "\u067E", "\uFB57": "\u067E", "\uFB58": "\u067E", "\uFB59": "\u067E",  # p
    "\uFE95": "\u062A", "\uFE96": "\u062A", "\uFE97": "\u062A", "\uFE98": "\u062A",  # t
    "\uFE9D": "\u062C", "\uFE9E": "\u062C", "\uFE9F": "\u062C", "\uFEA0": "\u062C",  # j
    "\uFB7A": "\u0686", "\uFB7B": "\u0686", "\uFB7C": "\u0686", "\uFB7D": "\u0686",  # ch
    "\uFEA5": "\u062E", "\uFEA6": "\u062E", "\uFEA7": "\u062E", "\uFEA8": "\u062E",  # x
    "\uFEA9": "\u062F", "\uFEAA": "\u062F",  # d
    "\uFEAD": "\u0631", "\uFEAE": "\u0631",  # r
    "\uFEAF": "\u0632", "\uFEB0": "\u0632",  # z
    "\uFB8A": "\u0698", "\uFB8B": "\u0698",  # zh
    "\uFEB1": "\u0633", "\uFEB2": "\u0633", "\uFEB3": "\u0633", "\uFEB4": "\u0633",  # s
    "\uFEB5": "\u0634", "\uFEB6": "\u0634", "\uFEB7": "\u0634", "\uFEB8": "\u0634",  # sh
    "\uFECD": "\u063A", "\uFECE": "\u063A", "\uFECF": "\u063A", "\uFED0": "\u063A",  # gh
    "\uFED1": "\u0641", "\uFED2": "\u0641", "\uFED3": "\u0641", "\uFED4": "\u0641",  # f
    "\uFED5": "\u0642", "\uFED6": "\u0642", "\uFED7": "\u0642", "\uFED8": "\u0642",  # q
    "\uFED9": "\u0643", "\uFEDA": "\u0643", "\uFEDB": "\u0643", "\uFEDC": "\u0643",  # k
    "\uFB92": "\u06AF", "\uFB93": "\u06AF", "\uFB94": "\u06AF", "\uFB95": "\u06AF",  # g
    "\uFBD3": "\u06AD", "\uFBD4": "\u06AD", "\uFBD5": "\u06AD", "\uFBD6": "\u06AD",  # ng
    "\uFEDD": "\u0644", "\uFEDE": "\u0644", "\uFEDF": "\u0644", "\uFEE0": "\u0644",  # l
    "\uFEE1": "\u0645", "\uFEE2": "\u0645", "\uFEE3": "\u0645", "\uFEE4": "\u0645",  # m
    "\uFEE5": "\u0646", "\uFEE6": "\u0646", "\uFEE7": "\u0646", "\uFEE8": "\u0646",  # n
    "\uFBAA": "\u06BE", "\uFBAB": "\u06BE", "\uFBAC": "\u06BE", "\uFBAD": "\u06BE",  # h
    "\uFEEB": "\u06BE", "\uFEEC": "\u06BE",
    "\uFEED": "\u0648", "\uFEEE": "\u0648",  # o
    "\uFBD7": "\u06C7", "\uFBD8": "\u06C7",  # u
    "\uFBD9": "\u06C6", "\uFBDA": "\u06C6",  # ö
    "\uFBDB": "\u06C8", "\uFBDC": "\u06C8",  # ü
    "\uFBDE": "\u06CB", "\uFBDF": "\u06CB",  # w
    "\uFBE4": "\u06D0", "\uFBE5": "\u06D0", "\uFBE6": "\u06D0", "\uFBE7": "\u06D0",  # é
    "\uFEEF": "\u0649", "\uFEF0": "\u0649", "\uFBE8": "\u0649", "\uFBE9": "\u0649",  # i
    "\uFEF1": "\u064A", "\uFEF2": "\u064A", "\uFEF3": "\u064A", "\uFEF4": "\u064A",  # y
    "\uFEFB": "\u0644\u0627", "\uFEFC": "\u0644\u0627",  # la ligature
    "\uFBEA": "\u0626\u0627", "\uFBEB": "\u0626\u0627",
    "\uFBEC": "\u0626\u06D5", "\uFBED": "\u0626\u06D5",
    "\uFBEE": "\u0626\u0648", "\uFBEF": "\u0626\u0648",
    "\uFBF0": "\u0626\u06C7", "\uFBF1": "\u0626\u06C7",
    "\uFBF2": "\u0626\u06C6", "\uFBF3": "\u0626\u06C6",
    "\uFBF4": "\u0626\u06C8", "\uFBF5": "\u0626\u06C8",
    "\uFBF6": "\u0626\u06D0", "\uFBF7": "\u0626\u06D0", "\uFBF8": "\u0626\u06D0",
    "\uFBF9": "\u0626\u0649", "\uFBFA": "\u0626\u0649", "\uFBFB": "\u0626\u0649",
    # Common Arabic variants normalized to standard Uyghur codepoints
    "\u0647": "\u06D5",  # Arabic HEH -> AE (common legacy input)
    "\u0643": "\u0643",  # Arabic KAF
    "\u06A9": "\u0643",  # KEHEH -> KAF
    "\u06CC": "\u064A",  # FARSI YEH -> YEH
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
RE_MULTI_NL = re.compile(r"\n{2,}")
RE_PINYIN_TAIL = re.compile(
    r"^(.+?)\s+([a-zA-Zāáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜü0-9\s\-']+)$"
)
RE_HAS_TONE = re.compile(r"[āáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜ]")
RE_TRAILING_PINYIN_STRICT = re.compile(
    r"^([\u4E00-\u9FFF\u3400-\u4DBF0-9a-zA-Z（）()【】\[\]、，。：·\-]+?)\s+"
    r"((?:[a-zA-Zāáǎàēéěèīíǐìōóǒòūúǔùǖǘǚǜü]+\s*){1,12}[0-9]*)$"
)
RE_ZH_HEAD_WITH_UG_BODY_TAG = re.compile(r"<p[^>]*>(.*?)</p>", re.S | re.I)


def normalize_ug(text: str) -> str:
    return text.translate(PRES_TABLE).strip()


def ug_to_uly(text: str) -> str:
    """Exact port of convertU2L from gheyret/uls/uls_js/js/uls.js."""
    norm = text.translate(PRES_TABLE)
    out: list[str] = []
    aldi_n = False
    aldi_z = False
    skip = True
    for ch in norm:
        if ch == "\u0626":
            aldi_n = False
            aldi_z = False
            if not skip:
                out.append("’")
        elif ch == "\u0632":
            aldi_n = False
            aldi_z = True
            skip = False
            out.append("z")
        elif ch == "\u06BE":
            out.append("’h" if aldi_z else "h")
            aldi_n = False
            aldi_z = False
            skip = False
        elif ch == "\u063A":
            out.append("’gh" if aldi_n else "gh")
            aldi_n = False
            aldi_z = False
            skip = False
        elif ch == "\u06AF":
            out.append("’g" if aldi_n else "g")
            aldi_n = False
            aldi_z = False
            skip = False
        elif ch == "\u0646":
            out.append("n")
            aldi_n = True
            aldi_z = False
            skip = False
        else:
            aldi_n = False
            aldi_z = False
            mapped = UL_MAP.get(ch)
            if mapped is not None:
                out.append(mapped)
                skip = False
            else:
                out.append(BELGE_MAP.get(ch, ch))
                skip = True
    return "".join(out)


def fold_uly_ascii(uly: str) -> str:
    s = uly.lower()
    return (
        s.replace("é", "e")
        .replace("è", "e")
        .replace("ö", "o")
        .replace("ü", "u")
        .replace("’", "")
        .replace("'", "")
        .replace("ʼ", "")
        .strip()
    )


def strip_html_clean(raw: str) -> str:
    s = raw.replace("\\r\\n", "\n").replace("\\n", "\n").replace("\\t", " ")
    s = re.sub(r"<br\s*/?>", "\n", s, flags=re.I)
    s = re.sub(r"</p\s*>", "\n", s, flags=re.I)
    s = RE_HTML_TAG.sub("", s)
    s = html.unescape(s)
    lines = [RE_SPACES.sub(" ", ln).strip() for ln in s.splitlines()]
    lines = [ln for ln in lines if ln]
    return "\n".join(lines)


def has_arabic(s: str) -> bool:
    return bool(RE_ARABIC.search(s))


def has_cjk(s: str) -> bool:
    return bool(RE_CJK.search(s))


def strip_wrapping_quotes(s: str) -> str:
    return s.strip().strip("\"'“”").strip()


def dedup_ug_segments(text: str) -> tuple[str, str]:
    """Split on Arabic/Chinese/ASCII semicolons, strip quotes, and deduplicate."""
    parts = [strip_wrapping_quotes(p) for p in re.split(r"[؛；;]+", text)]
    unique = [p for p in dict.fromkeys(parts) if p and has_arabic(p)]
    if not unique:
        cleaned = strip_wrapping_quotes(text)
        return cleaned, cleaned
    return unique[0], "؛ ".join(unique)


def clean_pinyin_only(raw_py: str) -> str:
    """Keep only Latin/tone-marked pinyin segments, dropping CJK gloss noise."""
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
    # Split off trailing pinyin if present with tone marks or clear latin tail after CJK
    m = RE_TRAILING_PINYIN_STRICT.match(seg)
    if m and has_cjk(m.group(1)):
        zh_part = m.group(1).strip()
        py_part = RE_SPACES.sub(" ", m.group(2)).strip()
        if RE_HAS_TONE.search(py_part) or (
            len(py_part) >= 2 and all(c.isalpha() or c.isspace() or c.isdigit() for c in py_part)
        ):
            return zh_part, py_part
    # Also check pure pinyin prefix (used in Chinese-UyghurDictionary: "zh_head \t pinyin； \n<p>ug</p>")
    if not has_cjk(seg) and (RE_HAS_TONE.search(seg) or seg.replace(" ", "").isalpha()):
        return "", seg
    return seg, ""


def download_file(repo: str, branch: str, filename: str) -> Path:
    repo_cache = CACHE_DIR / repo.replace("/", "__")
    repo_cache.mkdir(parents=True, exist_ok=True)
    local_path = repo_cache / filename
    if local_path.exists() and local_path.stat().st_size > 0:
        return local_path

    quoted = urllib.parse.quote(filename, safe="")
    url = f"https://raw.githubusercontent.com/{repo}/{branch}/{quoted}"
    print(f"Downloading {repo}/{filename} ...")
    req = urllib.request.Request(url, headers={"User-Agent": "anar-dictionary-builder/1.0"})
    with urllib.request.urlopen(req, timeout=120) as resp, open(local_path, "wb") as out:
        shutil.copyfileobj(resp, out)
    print(f"  -> {local_path.stat().st_size / 1024 / 1024:.2f} MB")
    return local_path


def decode_text_bytes(raw: bytes) -> str:
    if raw.startswith(b"\xef\xbb\xbf"):
        return raw[3:].decode("utf-8", errors="replace")
    try:
        return raw.decode("utf-8")
    except UnicodeDecodeError:
        return raw.decode("gb18030", errors="replace")


def parse_uy_to_zh(path: Path, t2s: opencc.OpenCC) -> tuple[list[tuple], int, int]:
    """Parse Uyghur-ChineseDictionary text lines.

    Format varies across files:
      - `ug_word\tzh_def pinyin；\\n...`
      - Occasional reversed lines: `zh_word\tug_def\\n`
    """
    rows: list[tuple] = []
    parsed = 0
    skipped = 0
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
            ug_raw = normalize_ug(strip_wrapping_quotes(head))
            ug, _ = dedup_ug_segments(ug_raw)
            # Clean trailing punctuation from primary Chinese gloss
            first_seg = re.split(r"[；;\n]", body, maxsplit=1)[0].strip()
            zh_raw, pinyin = extract_zh_and_pinyin(first_seg)
            if not zh_raw:
                zh_raw = first_seg
            zh_sc = strip_wrapping_quotes(t2s.convert(zh_raw))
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

        uly_ascii = fold_uly_ascii(ug_to_uly(ug))
        rows.append((dir_val, ug, uly_ascii, zh_sc, pinyin, body_clean))
        parsed += 1
    return rows, parsed, skipped


def parse_zh_to_uy(path: Path, t2s: opencc.OpenCC) -> tuple[list[tuple], int, int]:
    """Parse Chinese-UyghurDictionary text lines.

    Common formats:
      - `zh_head\tpinyin； \\n<p ...>ug_text</p>\\n\\n`
      - `zh_head\tug_text ...`
    """
    rows: list[tuple] = []
    parsed = 0
    skipped = 0
    text = decode_text_bytes(path.read_bytes())
    for line in text.splitlines():
        if "\t" not in line:
            if line.strip():
                skipped += 1
            continue
        left, right = line.split("\t", 1)
        zh_raw = strip_html_clean(left).replace("\n", " ").strip()
        if not zh_raw or not has_cjk(zh_raw):
            # Sometimes Uyghur headword appears on the left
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
                uly_ascii = fold_uly_ascii(ug_to_uly(ug))
                rows.append((0, ug, uly_ascii, zh_sc, pinyin, body_clean))
                parsed += 1
                continue
            skipped += 1
            continue

        zh_sc = strip_wrapping_quotes(t2s.convert(zh_raw))
        right_unescaped = right.replace("\\r\\n", "\n").replace("\\n", "\n")

        # Extract <p>...</p> blocks if HTML formatted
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

        uly_ascii = fold_uly_ascii(ug_to_uly(ug))
        rows.append((1, ug, uly_ascii, zh_sc, pinyin, body_clean))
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
    needed = ["TSCharacters.txt", "TSPhrases.txt", "STCharacters.txt", "STPhrases.txt"]
    total = 0
    for fname in needed:
        src = src_dir / fname
        if not src.exists():
            raise FileNotFoundError(f"Missing OpenCC file: {src}")
        dst = OPENCC_OUT_DIR / fname
        shutil.copy2(src, dst)
        total += dst.stat().st_size
        print(f"Copied OpenCC asset: {fname} ({dst.stat().st_size / 1024:.1f} KB)")
    print(f"Total OpenCC assets: {total / 1024:.1f} KB")


def build_sqlite(all_rows: list[tuple]) -> None:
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
                body TEXT NOT NULL
            )
            """
        )
        cur.executemany(
            """
            INSERT INTO entries (dir, ug, uly_ascii, zh_sc, pinyin, body)
            VALUES (?, ?, ?, ?, ?, ?)
            """,
            all_rows,
        )
        cur.execute("CREATE INDEX idx_entries_ug ON entries(ug)")
        cur.execute("CREATE INDEX idx_entries_uly_ascii ON entries(uly_ascii)")
        cur.execute("CREATE INDEX idx_entries_zh_sc ON entries(zh_sc)")
        cur.execute("PRAGMA optimize;")
        conn.commit()
        cur.execute("VACUUM;")
    finally:
        conn.close()


def compress_db() -> int:
    ASSETS_DIR.mkdir(parents=True, exist_ok=True)
    with open(RAW_DB_PATH, "rb") as f_in, gzip.open(GZ_DB_PATH, "wb", compresslevel=9) as f_out:
        shutil.copyfileobj(f_in, f_out, length=1024 * 1024)
    return GZ_DB_PATH.stat().st_size


def verify_db() -> None:
    conn = sqlite3.connect(str(RAW_DB_PATH))
    try:
        cur = conn.cursor()
        total = cur.execute("SELECT COUNT(*) FROM entries").fetchone()[0]
        uy2zh = cur.execute("SELECT COUNT(*) FROM entries WHERE dir = 0").fetchone()[0]
        zh2uy = cur.execute("SELECT COUNT(*) FROM entries WHERE dir = 1").fetchone()[0]
        print(f"\n=== DB Verification ===")
        print(f"Total entries: {total:,} (uy->zh: {uy2zh:,}, zh->uy: {zh2uy:,})")

        samples = [
            ("Arabic 'سالام'", "SELECT dir, ug, uly_ascii, zh_sc, pinyin, substr(body,1,60) FROM entries WHERE ug = ? LIMIT 3", ("سالام",)),
            ("ULY 'kitab'", "SELECT dir, ug, uly_ascii, zh_sc, pinyin, substr(body,1,60) FROM entries WHERE uly_ascii = ? LIMIT 3", ("kitab",)),
            ("SC '你好'", "SELECT dir, ug, uly_ascii, zh_sc, pinyin, substr(body,1,60) FROM entries WHERE zh_sc = ? LIMIT 3", ("你好",)),
            ("SC '苹果'", "SELECT dir, ug, uly_ascii, zh_sc, pinyin, substr(body,1,60) FROM entries WHERE zh_sc = ? LIMIT 3", ("苹果",)),
            ("TC->SC '電腦'->'电脑'", "SELECT dir, ug, uly_ascii, zh_sc, pinyin, substr(body,1,60) FROM entries WHERE zh_sc = ? LIMIT 3", ("电脑",)),
            ("SC '图书馆'", "SELECT dir, ug, uly_ascii, zh_sc, pinyin, substr(body,1,60) FROM entries WHERE zh_sc = ? LIMIT 3", ("图书馆",)),
        ]
        for label, sql, params in samples:
            rows = cur.execute(sql, params).fetchall()
            print(f"  [{label}] -> {len(rows)} hits")
            for r in rows:
                print(f"     dir={r[0]} ug={r[1]} uly={ug_to_uly(r[1])} zh={r[3]} py={r[4]} body={r[5]}")
    finally:
        conn.close()


def main() -> int:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    ASSETS_DIR.mkdir(parents=True, exist_ok=True)

    t2s = opencc.OpenCC("t2s")

    dedup: dict[tuple[int, str, str], tuple] = {}
    total_parsed = 0
    total_skipped = 0

    def merge_rows(rows: list[tuple]) -> None:
        for row in rows:
            dir_val, ug, uly_ascii, zh_sc, pinyin, body = row
            key = (dir_val, ug, zh_sc)
            existing = dedup.get(key)
            if existing is None:
                dedup[key] = row
            else:
                _, _, _, _, ex_py, ex_body = existing
                new_py = ex_py or pinyin
                if body and body not in ex_body:
                    if len(ex_body) < 300:
                        sep = "؛ " if dir_val == 1 else "； "
                        new_body = f"{ex_body}{sep}{body}" if ex_body else body
                    else:
                        new_body = ex_body
                else:
                    new_body = ex_body
                dedup[key] = (dir_val, ug, uly_ascii, zh_sc, new_py, new_body)

    print("=== Downloading & Parsing Uyghur -> Chinese ===")
    for repo, branch, fname in UY_TO_ZH_FILES:
        p = download_file(repo, branch, fname)
        rows, parsed, skipped = parse_uy_to_zh(p, t2s)
        total_parsed += parsed
        total_skipped += skipped
        merge_rows(rows)
        print(f"  Parsed {fname}: ok={parsed:,}, skipped={skipped:,}")

    print("\n=== Downloading & Parsing Chinese -> Uyghur ===")
    for repo, branch, fname in ZH_TO_UY_FILES:
        p = download_file(repo, branch, fname)
        rows, parsed, skipped = parse_zh_to_uy(p, t2s)
        total_parsed += parsed
        total_skipped += skipped
        merge_rows(rows)
        print(f"  Parsed {fname}: ok={parsed:,}, skipped={skipped:,}")

    drop_rate = total_skipped / max(1, total_parsed + total_skipped)
    print(f"\nParse summary: ok={total_parsed:,}, skipped={total_skipped:,} (skip rate={drop_rate*100:.2f}%)")
    print(f"Unique deduplicated rows: {len(dedup):,}")

    # Sort deterministically: dir, shorter entries first, then alphabetical
    all_rows = sorted(dedup.values(), key=lambda r: (r[0], r[3] if r[0] == 1 else r[1], len(r[5])))

    print("\n=== Building SQLite DB (lean B-tree indexes, no redundant uly / FTS5) ===")
    build_sqlite(all_rows)
    raw_mb = RAW_DB_PATH.stat().st_size / 1024 / 1024
    gz_bytes = compress_db()
    gz_mb = gz_bytes / 1024 / 1024
    print(f"Final DB: raw={raw_mb:.2f} MB, gzip={gz_mb:.2f} MB")

    verify_db()
    print("\n=== Copying OpenCC Assets ===")
    copy_opencc_assets()

    print(f"\nDONE! Output: {GZ_DB_PATH} ({gz_mb:.2f} MB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
