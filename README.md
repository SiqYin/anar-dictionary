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

一款基于开源词库构建的 **Android 离线维汉 / 汉维双向词典、传统/拉丁维文互转与 Index-Translate 翻译应用**。采用 Kotlin + Jetpack Compose + Material 3 开发，无需登录、核心词典与文字转换完全离线可用。

---

## 核心特性

1. **离线双向维汉 / 汉维词典**
   - 数据源自 [@gheyret](https://github.com/gheyret) 开源的 `Uyghur-ChineseDictionary` 与 `Chinese-UyghurDictionary`，打包为本地 SQLite 压缩库，首次启动自动解压至设备。
   - **中文查询自动兼容简体与繁体**：内置 OpenCC 简繁词表，输入简体或繁体中文均自动识别并命中同一词条，无需手动转换。
   - **维吾尔语全兼容显示与发音指示**：支持传统维文（阿拉伯字母）与拉丁维文（ULY）检索，查到的每个维语词条均同时提供传统维文、拉丁维文、国际音标（IPA）与音节划分。
   - 支持本地收藏夹与搜索历史（独立用户库存储，升级词库不丢失）。

2. **四语界面与系统语言自动识别**
   - 完整支持 **简体中文、繁體中文、English、ئۇيغۇرچە（RTL）** 四种界面语言。
   - 默认自动读取系统语言（`zh-Hant` / `TW` / `HK` / `MO` → 繁体中文；其余 `zh` → 简体中文；`ug` → 维吾尔语；其他 → 英语），也可在设置页手动切换。

3. **三大核心界面 + 设置页**
   - **词典界面**：实时检索、自动识别输入文字类型、收藏夹与搜索历史、词条详情弹窗（同时展示传统维文/拉丁维文/音标/音节，支持一键复制或发送至转换/翻译页）。
   - **转换界面**：自动识别输入文字，**拉丁维文（ULY）⇄ 传统维文（阿拉伯字母）** 实时双向互转，附带 `é / ö / ü / ’` 快捷输入键与 IPA 预览。
   - **翻译界面**：内嵌开源翻译项目 [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)，支持切换默认免费公共 API 或自托管端点/模型（`35B-A3B` / `9B` / `2B`）。
     - **语言选择约束**：界面分为“输入语言”和“输出语言”两栏，**至少有一个必须是维吾尔语**（另一栏切换为非维语时自动约束保持）。
     - **输入语言**：英语 / 中文（简繁通用，直接输入即可） / 维吾尔语（可选传统维文或拉丁维文）。
     - **输出语言**：英语 / 中文（可额外选择 **简体中文** 或 **繁体中文**） / 维吾尔语（可选传统维文或拉丁维文，结果支持无重请求即时切换）。
   - **设置界面**：
     - **维吾尔语词汇显示方式**：纯拉丁维文 / 纯传统维文 / **传统维文与拉丁维文对照（默认）**。
     - 界面语言、发音指示开关、深色/浅色/跟随系统主题、Index-Translate 服务地址/模型/API Key 配置。

---

## 构建与运行

### 1. 生成离线词库与 OpenCC 资源

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
```

脚本会自动从 GitHub 下载开源词库到 `scripts/.cache/`，清洗并构建 `app/src/main/assets/anar_dict.db.gz`，同时拷贝 OpenCC 简繁转换词表到 `app/src/main/assets/opencc/`。

### 2. 编译与单元测试

需要 **JDK 17** 与 **Android SDK 35**：

```bash
./gradlew testDebugUnitTest assembleDebug
```

产物位于：`app/build/outputs/apk/debug/app-debug.apk`。

也可以直接前往本仓库的 **GitHub Actions** 页面下载自动构建的 `anar-dictionary-debug` APK Artifact。

---

## 开源致谢与许可证

- 本项目应用代码采用 **MIT License** 开源（见 [LICENSE](LICENSE)）。
- 维汉 / 汉维词库数据：[gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary)、[gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- 维吾尔文转换规则参考：[gheyret/uls](https://github.com/gheyret/uls) (`uls_js/js/uls.js`)
- 中文简繁转换词表：[OpenCC](https://github.com/BYVoid/OpenCC) (Apache-2.0)
- 翻译接口集成：[bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)
