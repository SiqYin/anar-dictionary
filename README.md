<p align="center">
  <a href="README.md"><strong>[ 简体中文 ]</strong></a> &nbsp;|&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;|&nbsp;
  <a href="README.en.md">English</a> &nbsp;|&nbsp;
  <a href="README.ug.md">ئۇيغۇرچە</a>
</p>

<p align="center">
  <img src="assets/logo-circle.png" width="140" alt="阿那礼维汉词典 Logo" />
</p>

<h1 align="center">阿那礼维汉词典 (Anar Uyghur-Chinese Dictionary)</h1>

<p align="center">
  <a href="https://github.com/SiqYin/anar-dictionary/releases/latest">
    <img src="https://img.shields.io/github/v/release/SiqYin/anar-dictionary?label=Release&color=EE1C25" alt="Latest Release" />
  </a>
</p>

> **命名寓意**：“**阿那礼**”（ئانار / Anar / アナール）在维吾尔语中意为**石榴**。本仓库与姊妹项目 [阿那礼输入法 (Anar Keyboard)](https://github.com/SiqYin/uyghur-keyboard) 皆以此命名，寓意 **“中国 56 个民族像石榴籽一样紧紧抱在一起”**。

一款基于开源词库构建的 **Android 离线维汉 / 汉维双向词典、传统/拉丁维文互转与 Index-Translate 翻译应用**。采用 Kotlin + Jetpack Compose + Material You (Material 3) 开发，无需登录，核心词典、形态分析、变位表与文字转换完全离线可用。

### 阿那礼生态（姊妹项目）
- **[阿那礼输入法 (Anar Keyboard)](https://github.com/SiqYin/uyghur-keyboard)** · [下载最新版 APK](https://github.com/SiqYin/uyghur-keyboard/releases/latest) — 纯净离线维吾尔语 Android 输入法（传统 UEY 30 键 + 拉丁 ULY QWERTY），已全量整合本词典 `231,700` 词与 `77,000` 条短语/例句联想规则，共享同一石榴红 + 金色五角星 Logo 与 Material You 设计语言。

---

## v1.2.0 更新亮点

- **全量英语释义与离线英文检索**：融合 Bilibili 开源 `Index-Translate-2B` 全量逐条翻译（`330,454` 去重词头 / `713,628` 词条）、`@gheyret/uyghur-dictionary`（8,158 条英→维）与 `@gheyret/atalghular`（6,800 条英汉维三语术语），内置 FTS4 全文检索索引。搜索框直接输入英文单词或短语（如 `water`、`pomegranate`、`apple`、`school`、`silver`、`five elements`）即可离线命中对应维语词汇，详情页支持展示并一键复制英语注解。
- **格变化复制按钮、明暗主题快捷切换与浏览历史（v1.1.2）**：活用表每行右侧新增传统/拉丁维文双复制按钮；顶栏新增「跟随系统 / 明 / 暗」切换菜单；词典页新增仅记录实际点开词条的「历史记录」面板；日语译名统一修正为「アナール」。

## v1.1.0 更新亮点

- **修复传统维文（RTL）界面遮挡与裁切问题**：翻译页改为全宽堆叠卡片 + 居中旋转交换按钮，全面优化 RTL/BiDi 布局，不再出现标签裁切或错位。
- **新增日语（日本語）与拉丁维文（Uyghurche / ULY）界面**：现已完整支持 **6 种界面语言**（简体中文、繁體中文、English、日本語、ئۇيغۇرچە、Uyghurche ULY）及跟随系统。
- **维吾尔语黏着形态分析与彩色词形变化表**：
  - 查询带格位、复数、从属人称、时态等尾缀的变体词（如 `ئاناسىرنىڭ`、`مەكتەپلىرىمىزدە`、`ئالمىلار`、`بېرىمەن`、`ماڭا`、`سۈيى`）可自动还原并命中词根词条。
  - 单词详情内提供可折叠的 **词形变化表**（遵循元音和谐、清浊同化、`غ→قا`/`گ→كە`、多音节尾元音高化 `ا/ە→ى`、单音节元音交替及不规则代词/动词表；虚词与短语不强行生成机械变位）。
  - 词根与不同语法尾缀以不同颜色区分，**点击任意尾缀**即弹出对应界面语言的语法解释。
- **全库审计优化 + 多词词条超链接 + 文化解析**：
  - 结合权威正字法词典 `gheyret/imlalughet` 对全库 713,627 条词条标注词性与古语标签，优化核心义项排序（如查「水」优先显示 `سۇ`）。
  - 多词词条内部每个词均支持点击弹出 **小词窗**，查看其词根、彩色尾缀拆解与独立释义（如点击 `بەش ئاناسىرنىڭ بىرى` 中的 `ئاناسىرنىڭ`）。
  - 内置可折叠的 **「为什么可以这么理解」** 卡片，整合 6 语文化/典故注释、逐词字面拆解，并支持按需调用 Index-Translate 生成并本地缓存深度解析。
- **Material You 灵动交互**：支持 Android 12+ 动态取色、弹簧气泡滑块切换器、平滑页面滑动渐变过渡与旋转交换按钮。
- **应用内自动检测更新**：启动时静默检测最新 Release，弹窗支持「立即更新」（跳转 GitHub Releases 最新版）与「暂不更新」（当前版本永不再弹，有更新版本时重新提醒）；设置页最底部保留「检查更新」按钮。使用与 `v1.0.0` 一致的签名密钥，支持无缝覆盖升级。

---

## 核心特性

1. **离线双向维汉 / 汉维词典（713,627 词条）**
   - 数据源自 [@gheyret](https://github.com/gheyret) 开源的 `Uyghur-ChineseDictionary`、`Chinese-UyghurDictionary` 与 `imlalughet`。
   - 内置 OpenCC 简繁转换词表，输入简体或繁体中文自动识别。
   - 支持传统维文（阿拉伯字母）、拉丁维文（ULY）及黏着变体词检索，同时输出双文字、IPA 国际音标与音节划分。
2. **传统 ⇄ 拉丁维文实时互转**
   - 自动识别输入文字，实时双向转换，附带 `é / ö / ü / ’` 快捷按键与 IPA 预览。
3. **Index-Translate 在线翻译**
   - 严格保持「输入语言与输出语言中至少有一个必须是维吾尔语」约束。
   - 支持英语、中文（输入简繁通用，输出可选简/繁）、维吾尔语（传统/拉丁可选），支持公共接口或自托管端点（`35B-A3B` / `9B` / `2B`）。

---

## 构建与运行

### 1. 生成离线词库 v2 与 OpenCC 资源

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
```

### 2. 编译与单元测试

需要 **JDK 17** 与 **Android SDK 35**：

```bash
./gradlew testDebugUnitTest assembleRelease
```

---

## 开源致谢与许可证

- 本项目应用代码采用 **MIT License** 开源（见 [LICENSE](LICENSE)）。
- 维汉 / 汉维词库数据：[gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary)、[gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- 词性与正字法参考：[gheyret/imlalughet](https://github.com/gheyret/imlalughet)
- 维吾尔文转换规则参考：[gheyret/uls](https://github.com/gheyret/uls)
- 中文简繁转换词表：[OpenCC](https://github.com/BYVoid/OpenCC) (Apache-2.0)
- 翻译接口集成：[bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)
