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

> **命名寓意**：「**阿那禮**」（ئانار / Anar / アナール）在維吾爾語中意為**石榴**。本倉庫與姊妹專案 [阿那禮輸入法 (Anar Keyboard)](https://github.com/SiqYin/uyghur-keyboard) 皆以此命名，寓意 **「中國 56 個民族像石榴籽一樣緊緊抱在一起」**。

一款基於開源詞庫建置的 **Android 離線維漢／漢維雙向詞典、傳統／拉丁維文互轉與 Index-Translate 翻譯應用程式**。採用 Kotlin + Jetpack Compose + Material You (Material 3) 開發，無需登入，核心詞典、形態分析、變位表與文字轉換完全離線可用。

### 阿那禮生態（姊妹專案）
- **[阿那禮輸入法 (Anar Keyboard)](https://github.com/SiqYin/uyghur-keyboard)** · [下載最新版 APK](https://github.com/SiqYin/uyghur-keyboard/releases/latest) — 純淨離線維吾爾語 Android 輸入法（傳統 UEY 30 鍵 + 拉丁 ULY QWERTY），已全量整合本詞典 `231,700` 詞與 `77,000` 條片語／例句聯想規則，共用同一石榴紅 + 金色五角星 Logo 與 Material You 設計語言。

---

## v1.2.0 更新亮點

- **全量英語釋義與離線英文檢索**：結合 Bilibili 開源 `Index-Translate-2B` 全量逐條翻譯（`330,454` 去重詞頭 / `713,628` 詞條）、`@gheyret/uyghur-dictionary` 與 `@gheyret/atalghular`，內建 FTS4 全文檢索。輸入英文即可離線直達維語詞條，詳情頁支援顯示並一鍵複製英語註解。
- **格變化複製按鈕、明暗主題快捷切換與瀏覽紀錄（v1.1.2）**：活用表每列右側新增傳統／拉丁維文雙複製按鈕；頂欄新增「跟隨系統／明／暗」切換選單；詞典頁新增僅記錄實際點開詞條的「歷史紀錄」面板；日語譯名統一修正為「アナール」。

## v1.1.0 更新亮點

- **修正傳統維文（RTL）介面遮擋與裁切問題**：翻譯頁改為全寬堆疊卡片 + 置中旋轉交換按鈕，全面最佳化 RTL/BiDi 版面。
- **新增日語（日本語）與拉丁維文（Uyghurche / ULY）介面**：完整支援 **6 種介面語言**（簡體中文、繁體中文、English、日本語、ئۇيغۇرچە、Uyghurche ULY）及跟隨系統。
- **維吾爾語黏著形態分析與彩色詞形變化表**：
  - 查詢帶有格位、複數、人稱、時態等尾綴的變體詞（如 `ئاناسىرنىڭ`、`مەكتەپلىرىمىزدە`、`ئالمىلار`、`بېرىمەن`、`ماڭا`、`سۈيى`）可自動還原並命中詞根詞條。
  - 單詞詳情內建可摺疊的 **詞形變化表**（嚴格遵循母音和諧、清濁同化、`غ→قا`/`گ→كە`、多音節尾母音高化 `ا/ە→ى` 及不規則變位；虛詞與短語不強行生成錯誤變化）。
  - 詞根與尾綴採不同顏色標示，**點擊任意尾綴**即可顯示目前介面語言的語法說明。
- **全庫稽核最佳化 + 多詞詞條超連結 + 文化解析**：
  - 結合 `gheyret/imlalughet` 為 713,627 筆詞條標註詞性與古語標籤，最佳化核心義項排序（如查「水」優先顯示 `سۇ`）。
  - 多詞詞條內每個詞皆可點擊展開 **小詞窗**（查看詞根、彩色尾綴拆解與獨立釋義）。
  - 內建可摺疊的 **「為什麼可以這麼理解」** 卡片，整合 6 語文化／典故註釋、逐詞字面拆解與選用 AI 深度解析（支援本機快取）。
- **Material You 靈動互動**：Android 12+ 動態配色、彈簧氣泡滑塊切換器、平滑頁面過渡與旋轉交換按鈕。
- **應用程式內自動檢測更新**：啟動時自動檢測最新版本，支援「立即更新」與「暫不更新」（目前版本永不再跳出，有更新版本會重新提醒）；設定頁最底部保留「檢查更新」按鈕。沿用 `v1.0.0` 簽章金鑰，可直接覆蓋升級。

---

## 核心特色

1. **離線雙向維漢／漢維詞典（713,627 詞條）**：內建 OpenCC 簡繁自動識別，支援傳統維文、拉丁維文（ULY）與黏著變體查詢，同步提供 IPA 音標與音節劃分。
2. **傳統 ⇄ 拉丁維文即時互轉**：附帶 `é / ö / ü / ’` 快捷鍵與 IPA 預覽。
3. **Index-Translate 線上翻譯**：維持「輸入與輸出語言至少須有一個為維吾爾語」約束，支援英語、中文（輸入簡繁通用，輸出可選簡／繁）、維吾爾語（傳統／拉丁）。

---

## 建置與執行

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
./gradlew testDebugUnitTest assembleRelease
```

---

## 開源致謝與授權

- 程式碼採用 **MIT License**（詳見 [LICENSE](LICENSE)）。
- 詞庫資料：[gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary)、[gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- 詞性與正字法：[gheyret/imlalughet](https://github.com/gheyret/imlalughet)
- 維吾爾文轉換規則：[gheyret/uls](https://github.com/gheyret/uls)
- 簡繁轉換詞表：[OpenCC](https://github.com/BYVoid/OpenCC) (Apache-2.0)
- 線上翻譯：[bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)
