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

An **offline Uyghur–Chinese / Chinese–Uyghur dictionary, bidirectional Uyghur script converter, and Index-Translate powered translator** for Android, built with Kotlin, Jetpack Compose, and Material 3. No login required; dictionary search and script conversion work 100% offline.

---

## Key Features

1. **Offline Bidirectional Dictionary**
   - Built from [@gheyret](https://github.com/gheyret)'s open-source `Uyghur-ChineseDictionary` and `Chinese-UyghurDictionary`, packaged as a compressed SQLite database extracted locally on first launch.
   - **Automatic Simplified & Traditional Chinese Search**: Powered by bundled OpenCC tables — type Simplified or Traditional Chinese directly and receive unified matches with no manual conversion needed.
   - **Dual-Script Uyghur & Pronunciation Guides**: Accepts both Traditional Uyghur (Arabic script) and Latin Uyghur (ULY). Every entry includes both Traditional and Latin forms alongside broad IPA transcription and hyphenated syllable breakdown.
   - Local bookmarks and search history stored separately from the read-only dictionary DB.

2. **Four-Language UI with Automatic System Detection**
   - Supports **Simplified Chinese, Traditional Chinese, English, and Uyghur (RTL)**.
   - Automatically detects the device language on startup and can be overridden anytime in Settings.

3. **Three Core Screens + Settings**
   - **Dictionary**: Instant offline search, detected-script badge, bookmarks & history, and a rich detail bottom sheet (Traditional Uyghur, Latin ULY, IPA, syllables, copy actions, and send-to-Converter / send-to-Translate shortcuts).
   - **Converter**: Auto-detecting live converter for **Traditional Uyghur (Arabic) ⇄ Latin Uyghur (ULY)** with quick-insert keys (`é`, `ö`, `ü`, `’`) and live IPA preview.
   - **Translate**: Integrated with the open-source [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate) API (default free public endpoint or custom self-hosted endpoint; supports `35B-A3B`, `9B`, and `2B`).
     - **Strict Language Constraint**: Two-column selector (`Input` and `Output`) where **at least one side MUST be Uyghur**.
     - **Input Options**: English / Chinese (auto-accepts Simplified & Traditional) / Uyghur (Traditional or Latin).
     - **Output Options**: English / Chinese (explicitly select **Simplified** or **Traditional**) / Uyghur (Traditional or Latin, switchable on the result without re-querying).
   - **Settings**:
     - **Uyghur Display Mode**: Latin only / Traditional only / **Traditional & Latin side-by-side (Default)**.
     - App language override, pronunciation guide toggle, Light/Dark/System theme, and Index-Translate endpoint/model/API key configuration.

---

## Build & Run

### 1. Build the Offline Database & OpenCC Assets

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
```

Downloads open-source wordlists into `scripts/.cache/`, cleans and builds `app/src/main/assets/anar_dict.db.gz`, and copies OpenCC tables into `app/src/main/assets/opencc/`.

### 2. Run Unit Tests & Compile APK

Requires **JDK 17** and **Android SDK 35**:

```bash
./gradlew testDebugUnitTest assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`. You can also download the pre-built `anar-dictionary-debug` artifact from **GitHub Actions**.

---

## Credits & License

- Application code is licensed under the **MIT License** (see [LICENSE](LICENSE)).
- Dictionary datasets: [gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary) & [gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- Uyghur transliteration rules: [gheyret/uls](https://github.com/gheyret/uls) (`uls_js/js/uls.js`)
- Simplified/Traditional Chinese tables: [OpenCC](https://github.com/BYVoid/OpenCC) (Apache-2.0)
- Online translation integration: [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)
