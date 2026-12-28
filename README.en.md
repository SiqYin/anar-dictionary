<p align="center">
  <a href="README.md">简体中文</a> &nbsp;|&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;|&nbsp;
  <a href="README.en.md"><strong>[ English ]</strong></a> &nbsp;|&nbsp;
  <a href="README.ug.md">ئۇيغۇرچە</a>
</p>

<p align="center">
  <img src="assets/logo-circle.png" width="140" alt="Anar Dictionary Logo" />
</p>

<h1 align="center">Anar Uyghur-Chinese Dictionary (阿那礼维汉词典)</h1>

<p align="center">
  <a href="https://github.com/SiqYin/anar-dictionary/releases/latest">
    <img src="https://img.shields.io/github/v/release/SiqYin/anar-dictionary?label=Release&color=EE1C25" alt="Latest Release" />
  </a>
</p>

> **Origin of the Name**: “**Anar**” (阿那礼 / ئانار / アナール) means **pomegranate** in Uyghur. Both this dictionary and its sister project [Anar Keyboard](https://github.com/SiqYin/uyghur-keyboard) carry this name to symbolize that **“China’s 56 ethnic groups are held tightly together like pomegranate seeds.”**

An **offline Uyghur–Chinese / Chinese–Uyghur dictionary, bidirectional Uyghur script converter, and Index-Translate powered translator** for Android, built with Kotlin, Jetpack Compose, and Material You (Material 3). Dictionary search, morphological analysis, inflection tables, and script conversion work 100% offline.

### Anar Ecosystem (Sister Project)
- **[Anar Keyboard (`SiqYin/uyghur-keyboard`)](https://github.com/SiqYin/uyghur-keyboard)** · [Latest Release APK](https://github.com/SiqYin/uyghur-keyboard/releases/latest) — Clean offline Uyghur IME for Android (traditional UEY 30-key + Latin ULY QWERTY), bundled with all `231,700` shared Uyghur words and `77,000` phrase/sentence continuation rules from this dictionary, sharing the exact same logo and Material You design language.

---

## What's New in v1.2.0

- **Full-Corpus English Glosses & Offline English Search**: Added concise English annotations for all `713,628` entries (`330,454` unique headwords) using **Bilibili `Index-Translate-2B`** enriched with `@gheyret/uyghur-dictionary` and `@gheyret/atalghular`, indexed with SQLite FTS4. Search English words or phrases (`water`, `pomegranate`, `apple`, `school`, `silver`, `five elements`) completely offline; copy English glosses with one tap.
- **Inflection Copy Pills, Top-Bar Theme Switcher & Viewed History (v1.1.2)**: Added per-row Traditional & Latin copy pills in inflection tables, a Quick Light/Dark/System theme menu in the top bar, a viewed-entry History panel, and corrected Japanese transliteration to `アナール`.

## What's New in v1.1.0

- **Fixed Traditional Uyghur (RTL) UI Clipping**: Redesigned Translate language selectors into full-width stacked Material You cards with a rotating swap button and clean RTL/BiDi layout across all screens.
- **6 UI Languages**: Added **Japanese (`ja`)** and **Latin Uyghur (`ug-Latn`, ULY)** alongside Simplified Chinese, Traditional Chinese, English, and Traditional Uyghur (RTL), plus Follow System.
- **Uyghur Agglutinative Morphology & Color-Coded Inflection Tables**:
  - Searching inflected forms (e.g. `ئاناسىرنىڭ`, `مەكتەپلىرىمىزدە`, `ئالمىلار`, `بېرىمەن`, `ماڭا`, `سۈيى`) automatically resolves to base lemmas with a color-coded morpheme breakdown banner.
  - Collapsible verified **Inflection & Suffix Table** for single-word nouns, verbs, and pronouns (vowel harmony, consonant voicing, `غ→قا`/`گ→كە`, polysyllabic open-vowel raising, irregular overrides; omitted for particles/phrases).
  - Stem and suffixes use distinct colors — **tap any suffix** for a grammar explanation in your current UI language.
- **Full Corpus Audit, Hyperlinked Multi-Word Entries & Cultural Notes**:
  - Enriched all 713,627 entries using `gheyret/imlalughet` (POS & archaic tags) and relevance ranking (`سۇ` ranks #1 for `水`).
  - Tap any word inside a multi-word entry to open a **Mini Word Popup** showing its root, clickable suffixes, and offline definition.
  - Collapsible **"Why does it mean this?"** card combining curated 6-language cultural notes, word-by-word literal glosses, and optional locally cached AI explanations.
- **Material You Expressive UI**: Android 12+ dynamic colors, spring-animated pill selectors, smooth screen transitions, and rotating swap buttons.
- **In-App Auto-Update Checker**: Silently checks GitHub Releases on launch with **Update Now** and **Not Now** (skips only that release; newer releases prompt again), plus a **Check for Updates** button at the bottom of Settings. Signed with the same key as `v1.0.0` for seamless in-place upgrades.

---

## Build & Run

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
./gradlew testDebugUnitTest assembleRelease
```

Requires **JDK 17** and **Android SDK 35**.

---

## Credits & License

- Application code: **MIT License** (see [LICENSE](LICENSE)).
- Dictionary datasets: [gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary) & [gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- Orthography & POS tags: [gheyret/imlalughet](https://github.com/gheyret/imlalughet)
- Transliteration rules: [gheyret/uls](https://github.com/gheyret/uls)
- Chinese S/T conversion: [OpenCC](https://github.com/BYVoid/OpenCC) (Apache-2.0)
- Online translation: [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)
