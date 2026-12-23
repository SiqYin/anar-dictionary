<p align="center">
  <a href="README.md">简体中文</a> &nbsp;|&nbsp;
  <a href="README.zh-TW.md"><strong>[ 繁體中文 ]</strong></a> &nbsp;|&nbsp;
  <a href="README.en.md">English</a> &nbsp;|&nbsp;
  <a href="README.ug.md">ئۇيغۇرچە</a>
</p>

<p align="center">
  <img src="assets/logo-circle.png" width="140" alt="阿那禮維漢詞典 Logo" />
</p>

<h1 align="center">阿那禮維漢詞典 (Anar Uyghur-Chinese Dictionary)</h1>

<p align="center">
  <a href="https://github.com/SiqYin/anar-dictionary/releases/latest">
    <img src="https://img.shields.io/github/v/release/SiqYin/anar-dictionary?label=Release&color=EE1C25" alt="Latest Release" />
  </a>
</p>

一款基於開源詞庫建置的 **Android 離線維漢／漢維雙向詞典、傳統／拉丁維文互轉與 Index-Translate 翻譯應用程式**。採用 Kotlin + Jetpack Compose + Material 3 開發，無需登入，核心詞典與文字轉換完全離線可用。

---

## 核心特色

1. **離線雙向維漢／漢維詞典**
   - 資料源自 [@gheyret](https://github.com/gheyret) 開源的 `Uyghur-ChineseDictionary` 與 `Chinese-UyghurDictionary`，打包為本機 SQLite 壓縮資料庫，首次啟動自動解壓至裝置。
   - **中文查詢自動相容簡體與繁體**：內建 OpenCC 簡繁詞表，輸入簡體或繁體中文皆會自動識別並命中相同詞條，無需手動轉換。
   - **維吾爾語全相容顯示與發音指示**：支援傳統維文（阿拉伯字母）與拉丁維文（ULY）檢索，查到的每個維語詞條皆同時提供傳統維文、拉丁維文、國際音標（IPA）與音節劃分。
   - 支援本機收藏與搜尋紀錄（獨立使用者資料庫儲存，升級詞庫不遺失）。

2. **四語介面與系統語言自動識別**
   - 完整支援 **简体中文、繁體中文、English、ئۇيغۇرچە（RTL）** 四種介面語言。
   - 預設自動讀取系統語言（`zh-Hant` / `TW` / `HK` / `MO` → 繁體中文；其餘 `zh` → 簡體中文；`ug` → 維吾爾語；其他 → 英語），亦可於設定頁手動切換。

3. **三大核心介面 + 設定頁**
   - **詞典介面**：即時檢索、自動識別輸入文字類型、收藏與搜尋紀錄、詞條詳情視窗（同時顯示傳統維文／拉丁維文／音標／音節，支援一鍵複製或傳送至轉換／翻譯頁）。
   - **轉換介面**：自動識別輸入文字，**拉丁維文（ULY）⇄ 傳統維文（阿拉伯字母）** 即時雙向互轉，附帶 `é / ö / ü / ’` 快捷鍵與 IPA 預覽。
   - **翻譯介面**：內嵌開源翻譯專案 [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)，支援切換預設免費公共 API 或自架端點／模型（`35B-A3B` / `9B` / `2B`）。
     - **語言選擇約束**：介面分為「輸入語言」與「輸出語言」兩欄，**至少須有一個為維吾爾語**。
     - **輸入語言**：英語／中文（簡繁通用，直接輸入即可）／維吾爾語（可選傳統維文或拉丁維文）。
     - **輸出語言**：英語／中文（可額外選擇 **簡體中文** 或 **繁體中文**）／維吾爾語（可選傳統維文或拉丁維文，結果支援免重新請求即時切換）。
   - **設定介面**：
     - **維吾爾語詞彙顯示方式**：純拉丁維文／純傳統維文／**傳統維文與拉丁維文對照（預設）**。
     - 介面語言、發音指示開關、深色／淺色／跟隨系統主題、Index-Translate API 網址／模型／API Key 設定。

---

## 建置與執行

### 1. 產生離線詞庫與 OpenCC 資源

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
```

腳本會自動自 GitHub 下載開源詞庫至 `scripts/.cache/`，清洗並建置 `app/src/main/assets/anar_dict.db.gz`，同時複製 OpenCC 簡繁轉換詞表至 `app/src/main/assets/opencc/`。

### 2. 編譯與單元測試

需要 **JDK 17** 與 **Android SDK 35**：

```bash
./gradlew testDebugUnitTest assembleDebug
```

產物位置：`app/build/outputs/apk/debug/app-debug.apk`。

亦可直接前往本儲存庫的 **GitHub Actions** 頁面下載自動建置的 `anar-dictionary-debug` APK Artifact。

---

## 開源致謝與授權

- 本專案程式碼採用 **MIT License** 開源（詳見 [LICENSE](LICENSE)）。
- 維漢／漢維詞庫資料：[gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary)、[gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- 維吾爾文轉換規則參考：[gheyret/uls](https://github.com/gheyret/uls) (`uls_js/js/uls.js`)
- 中文簡繁轉換詞表：[OpenCC](https://github.com/BYVoid/OpenCC) (Apache-2.0)
- 翻譯介面整合：[bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)
