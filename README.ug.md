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

ئوچۇق كودلۇق لۇغەت سانلىق مەلۇماتلىرى ئاساسىدا ياسالغان **Android تورسىز ئۇيغۇرچە-خەنزۇچە / خەنزۇچە-ئۇيغۇرچە لۇغەت، ئەنئەنىۋى/لاتىن يېزىق ئايلاندۇرغۇچ ۋە Index-Translate تەرجىمە پروگراممىسى**. Kotlin + Jetpack Compose + Material 3 ئارقىلىق ياسالغان بولۇپ، كىرىش ھاجەتسىز، لۇغەت ئىزدەش ۋە يېزىق ئايلاندۇرۇش پۈتۈنلەي تورسىز ئىشلەيدۇ.

---

## ئاساسلىق ئالاھىدىلىكلەر

1. **تورسىز قوش يۆنىلىشلىك لۇغەت**
   - [@gheyret](https://github.com/gheyret) نىڭ ئوچۇق كودلۇق `Uyghur-ChineseDictionary` ۋە `Chinese-UyghurDictionary` لۇغەتلىرىنى SQLite سانلىق مەلۇمات ئامبىرىغا پىرىسلاپ قاچىلىغان.
   - **ئاددىي ۋە مۇرەككەپ خەنزۇچىنى ئاپتوماتىك تونۇيدۇ**: OpenCC جەدۋىلى ئىچىدە بولۇپ، ئاددىي ياكى مۇرەككەپ خەنزۇچە كىرگۈزسىڭىز قولدا ئايلاندۇرمايلا توغرا نەتىجىنى تاپىدۇ.
   - **ئەنئەنىۋى ۋە لاتىن ئۇيغۇرچە + تەلەپپۇز**: ھەر بىر تېپىلغان سۆزدە ئەنئەنىۋى ئۇيغۇرچە، لاتىن ئۇيغۇرچە (ULY)، خەلقئارا فونېتىكىلىق بەلگە (IPA) ۋە بوغۇم ئايرىمىسى كۆرسىتىلىدۇ.
   - يەرلىك ساقلانمىلار ۋە ئىزدەش تارىخىنى قوللايدۇ.

2. **تۆت تىللىق كۆرۈنمە يۈز**
   - **ئاددىي خەنزۇچە، مۇرەككەپ خەنزۇچە، ئىنگلىزچە، ئۇيغۇرچە (RTL)** نى تولۇق قوللايدۇ.
   - سىستېما تىلىنى ئاپتوماتىك ئوقۇپ ماس تىلنى تاللايدۇ؛ تەڭشەكلەر بېتىدىن قولدا ئالماشتۇرغىلى بولىدۇ.

3. **3 ئاساسلىق كۆرۈنمە + تەڭشەكلەر**
   - **لۇغەت كۆرۈنمىسى**: تېز سۆز ئىزدەش، ئىزدەش يېزىقىنى ئاپتوماتىك تونۇش، ساقلانما ۋە تارىخ، كۆچۈرۈش، ئايلاندۇرۇش/تەرجىمىگە يوللاش.
   - **ئايلاندۇرۇش كۆرۈنمىسى**: **ئەنئەنىۋى ئۇيغۇرچە ⇄ لاتىن ئۇيغۇرچە (ULY)** نى ئاپتوماتىك تونۇپ نەق مەيداندا ئايلاندۇرىدۇ (`é / ö / ü / ’` تېز كۇنۇپكىلىرى بار).
   - **تەرجىمە كۆرۈنمىسى**: ئوچۇق كودلۇق [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate) قىستۇرۇلغان (`35B-A3B` / `9B` / `2B`).
     - **تىل تاللاش شەرتى**: «كىرگۈزۈش تىلى» ۋە «چىقىرىش تىلى» دىن ئىبارەت ئىككى تۈۋرۈك بولۇپ، **ئاز دېگەندە بىرى چوقۇم ئۇيغۇرچە بولۇشى كېرەك**.
     - **كىرگۈزۈش تىلى**: ئىنگلىزچە / خەنزۇچە (ئاددىي-مۇرەككەپ ئورتاق) / ئۇيغۇرچە (ئەنئەنىۋى ياكى لاتىن).
     - **چىقىرىش تىلى**: ئىنگلىزچە / خەنزۇچە (**ئاددىي** ياكى **مۇرەككەپ** نى تاللاشقا بولىدۇ) / ئۇيغۇرچە (ئەنئەنىۋى ياكى لاتىن، نەتىجىنى قايتا چاقىرمايلا ئالماشتۇرغىلى بولىدۇ).
   - **تەڭشەكلەر**: ئۇيغۇرچە كۆرسىتىش ئۇسۇلى (**ئەنئەنىۋى ۋە لاتىن بىرگە [سۈكۈت]** / پەقەت ئەنئەنىۋى / پەقەت لاتىن)، پروگرامما تىلى، تەلەپپۇز كۆرسىتىش، يورۇق/قاراڭغۇ ئۇسلۇب، Index-Translate ئادرېسى.

---

## قۇراشتۇرۇش ۋە ئىجرا قىلىش

```bash
pip install opencc-python-reimplemented
python scripts/build_dict_db.py
./gradlew testDebugUnitTest assembleDebug
```

APK ھۆججىتى: `app/build/outputs/apk/debug/app-debug.apk`. شۇنداقلا **GitHub Actions** دىن تەييار APK نى چۈشۈرگىلى بولىدۇ.

---

## ئوچۇق كود رەھمەت ۋە ئىجازەتنامە

- پروگرامما كودى **MIT License** ئاستىدا ئېلان قىلىندى ([LICENSE](LICENSE)).
- لۇغەت سانلىق مەلۇماتلىرى: [gheyret/Uyghur-ChineseDictionary](https://github.com/gheyret/Uyghur-ChineseDictionary)، [gheyret/Chinese-UyghurDictionary](https://github.com/gheyret/Chinese-UyghurDictionary)
- يېزىق ئايلاندۇرۇش قائىدىسى: [gheyret/uls](https://github.com/gheyret/uls)
- خەنزۇچە ئاددىي/مۇرەككەپ ئايلاندۇرۇش: [OpenCC](https://github.com/BYVoid/OpenCC) (Apache-2.0)
- تەرجىمە مودېلى: [bilibili/Index-Translate](https://github.com/bilibili/Index-Translate)

</div>
