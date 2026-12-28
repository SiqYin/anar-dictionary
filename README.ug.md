<p align="center">
  <a href="README.md">简体中文</a> &nbsp;|&nbsp;
  <a href="README.zh-TW.md">繁體中文</a> &nbsp;|&nbsp;
  <a href="README.en.md">English</a> &nbsp;|&nbsp;
  <a href="README.ug.md"><strong>[ ئۇيغۇرچە ]</strong></a>
</p>

<p align="center">
  <img src="assets/logo-circle.png" width="140" alt="Anar Dictionary Logo" />
</p>

<p align="center">
  <a href="https://github.com/SiqYin/anar-dictionary/releases/latest">
    <img src="https://img.shields.io/github/v/release/SiqYin/anar-dictionary?label=Release&color=EE1C25" alt="Latest Release" />
  </a>
</p>

<div dir="rtl">

# ئانار ئۇيغۇرچە-خەنزۇچە لۇغەت (Anar Uyghur-Chinese Dictionary)

> **نامنىڭ مەنىسى**: «**ئانار**» (阿那礼 / Anar / アナール) — بۇ لۇغەت ۋە قېرىنداش تۈر [ئانار كىرگۈزگۈچ (Anar Keyboard)](https://github.com/SiqYin/uyghur-keyboard) مۇشۇ نام بىلەن ئاتالغان بولۇپ، **«جۇڭگودىكى 56 مىللەت ئانار دانىسىدەك زىچ ئۇيۇشۇپ بىرگە تۇرىدۇ»** دېگەن گۈزەل مەنىنى ئىپادىلەيدۇ.

ئوچۇق كودلۇق لۇغەت سانلىق مەلۇماتلىرى ئاساسىدا ياسالغان **Android تورسىز ئۇيغۇرچە-خەنزۇچە / خەنزۇچە-ئۇيغۇرچە لۇغەت، ئەنئەنىۋى/لاتىن يېزىق ئايلاندۇرغۇچ ۋە Index-Translate تەرجىمە پروگراممىسى**. Kotlin + Jetpack Compose + Material You (Material 3) ئارقىلىق ياسالغان.

### ئانار ئېكولوگىيىسى (قېرىنداش تۈر)
- **[ئانار كىرگۈزگۈچ (Anar Keyboard)](https://github.com/SiqYin/uyghur-keyboard)** · [ئەڭ يېڭى APK چۈشۈرۈش](https://github.com/SiqYin/uyghur-keyboard/releases/latest) — تورسىز ساپ ئۇيغۇرچە Android كىرگۈزگۈچ (UEY 30 كۇنۇپكا + ULY QWERTY)، بۇ لۇغەتنىڭ `231,700` سۆزلۈكى ۋە `77,000` سۆز بىرىكمىسى قائىدىسى تولۇق قوشۇلغان.

---

## v1.2.0 يېڭىلىقلىرى

- **تولۇق ئىنگلىزچە ئىزاھ ۋە تورسىز ئىنگلىزچە ئىزدەش**: `Index-Translate-2B` ئارقىلىق بارلىق `713,628` سۆزگە (`330,454` تۈپ سۆز بېشى) ئىنگلىزچە مەنە قوشۇلۇپ، FTS4 ئىندېكسى ئارقىلىق تورسىز ھالەتتە ئىنگلىزچە سۆز كىرگۈزۈپ ئۇيغۇرچە تېپىشنى قوللايدۇ؛ تەپسىلات بېتىدە ئىنگلىزچىنى بىر چېكىش بىلەن كۆچۈرگىلى بولىدۇ.
- **تۈرلىنىش كۆچۈرۈش كۇنۇپكىلىرى، يورۇق/قاراڭغۇ ئۇسلۇب ۋە كۆرۈش تارىخى (v1.1.2)**: تۈرلىنىش جەدۋىلىنىڭ ھەر قۇرىغا ئەنئەنىۋى/لاتىن كۆچۈرۈش كۇنۇپكىلىرى، ئۈستۈنكى بالداققا «سىستېما / يورۇق / قاراڭغۇ» تاللىغۇچ، ئېچىلغان سۆزلەر تارىخى قوشۇلدى.

## v1.1.0 يېڭىلىقلىرى

- **ئەنئەنىۋى ئۇيغۇرچە (RTL) كۆرۈنمە يۈز كېسىلىش مەسىلىسى تۈزىتىلدى**: تەرجىمە بېتىدىكى تىل تاللاش كارتىلىرى كەڭەيتىلىپ، خەتلەرنىڭ كېسىلىشى پۈتۈنلەي تۈزىتىلدى.
- **6 تىللىق كۆرۈنمە يۈز**: **ياپونچە (日本語)** ۋە **لاتىن ئۇيغۇرچە (Uyghurche / ULY)** قوشۇلۇپ، جەمئىي 6 خىل تىل قوللايدۇ.
- **ئۇيغۇرچە قوشۇمچە تەھلىلى ۋە رەڭلىك تۈرلىنىش جەدۋىلى**:
  - قوشۇمچىلىق سۆزلەرنى (مەسىلەن: `ئاناسىرنىڭ`، `مەكتەپلىرىمىزدە`، `ئالمىلار`، `بېرىمەن`، `ماڭا`، `سۈيى`) ئىزدىگەندە ئاپتوماتىك تۈپ سۆزنى تاپىدۇ.
  - سۆز تەپسىلاتىدا قاتلىنىدىغان **تۈرلىنىش جەدۋىلى** بار؛ سۆز ئۆزىكى بىلەن ھەر خىل قوشۇمچىلار ئوخشىمىغان رەڭدە كۆرسىتىلىدۇ، قوشۇمچىنى باسسىڭىز گرامماتىكىلىق ئىزاھى چىقىدۇ.
- **كۆپ سۆزلۈك ئۇلانمىلار ۋە مەدەنىيەت ئىزاھى**:
  - `gheyret/imlalughet` ئارقىلىق 713,627 سۆزنىڭ سۆز تۈركۈمى ۋە رەت تەرتىپى ئەلالاشتۇرۇلدى.
  - كۆپ سۆزلۈك بىرىكمىلەردە ھەر بىر سۆزنى بېسىپ كىچىك كۆزنەكتە تۈپ سۆز ۋە قوشۇمچە تەھلىلىنى كۆرگىلى بولىدۇ.
  - «نېمە ئۈچۈن مۇشۇنداق چۈشىنىمىز؟» كارتىسى 6 تىللىق مەدەنىيەت ئىزاھى ۋە سۆزمۇ-سۆز تەرجىمىسىنى كۆرسىتىدۇ.
- **Material You ئۇسلۇبى ۋە ئاپتوماتىك يېڭىلاش تەكشۈرۈش**: Android 12+ ھەرىكەتچان رەڭ، سىلىق كۆچۈش كارتىلىرى ۋە يېڭى نەشرنى ئاپتوماتىك تەكشۈرۈش ئىقتىدارى قوشۇلدى (`v1.0.0` بىلەن ئوخشاش ئىمزا ئاچقۇچى ئىشلىتىلگەن).

---

## قۇراشتۇرۇش ۋە ئىجرا قىلىش

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
./gradlew testDebugUnitTest assembleRelease
```

---

## ئوچۇق كود رەھمەت ۋە ئىجازەتنامە

- پروگرامما كودى **MIT License** ([LICENSE](LICENSE)).
- لۇغەت سانلىق مەلۇماتلىرى: [gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary)، [gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- ئىملا لۇغىتى: [gheyret/imlalughet](https://github.com/gheyret/imlalughet)
- يېزىق ئايلاندۇرۇش قائىدىسى: [gheyret/uls](https://github.com/gheyret/uls)
- خەنزۇچە ئاددىي/مۇرەككەپ ئايلاندۇرۇش: [OpenCC](https://github.com/BYVoid/OpenCC)
- تەرجىمە مودېلى: [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)

</div>
