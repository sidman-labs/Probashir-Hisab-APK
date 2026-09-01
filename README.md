<div align="center">

# 💰 প্রবাসীর হিসাব — Probashir Hisab

### প্রবাসী বাংলাদেশিদের জন্য সম্পূর্ণ অফলাইন আয়-খরচ-রেমিট্যান্স ট্র্যাকার অ্যাপ

**Income • Expense • Remittance tracker for expatriate Bangladeshis — 100% offline, built with Kotlin & Jetpack Compose**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Min SDK](https://img.shields.io/badge/minSdk-24-3DDC84)](https://developer.android.com/about/versions/nougat)
[![Target SDK](https://img.shields.io/badge/targetSdk-35-3DDC84)](https://developer.android.com/about/versions/15)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/badge/License-Proprietary-red)](LICENSE)

</div>

---

## 📖 পরিচিতি (Overview)

প্রবাসে থাকা বাংলাদেশিদের দৈনন্দিন আয়, খরচ ও দেশে পাঠানো রেমিট্যান্সের হিসাব রাখার জন্য একটি **সম্পূর্ণ অফলাইন** Android অ্যাপ। কোনো ইন্টারনেট কানেকশন, লগইন বা অ্যাকাউন্ট লাগে না — সব ডেটা শুধুমাত্র ব্যবহারকারীর ফোনে Room database-এ সংরক্ষিত থাকে।

ইন্টারফেস সম্পূর্ণ বাংলায়, **Hind Siliguri** ফন্টে (APK-তে বান্ডল করা — ইন্টারনেট ছাড়াই বাংলা দেখা যায়)।

---

## 🎨 ডিজাইন ডেমো (Design Demo)

এই অ্যাপটির UI/UX ডিজাইনের মূল রেফারেন্স হলো রিপো-র [`demo.html`](demo.html) ফাইলটি — অ্যাপের প্রতিটি স্ক্রিন, রঙ ও লেআউট এই HTML প্রোটোটাইপের **হুবহু রিপ্লিকা**।

**ডেমোটি দেখতে:**

- 💻 **লোকাল:** ফাইলটি ডাবল-ক্লিক করুন — যেকোনো ব্রাউজারে চলবে (কোনো ইন্টারনেট লাগে না)
- 🌐 **GitHub-এ:** [demo.html](demo.html) ফাইলটি খুলুন, তারপর লিংকের সামনে `https://htmlpreview.github.io/?` যোগ করে ব্রাউজারে প্রিভিউ দেখুন

| ডেমোতে যা আছে | অ্যাপে যেভাবে বাস্তবায়িত |
|---|---|
| CSS গ্র্যাডিয়েন্ট, glassmorphism কার্ড | Compose `Brush.linearGradient` + exact রঙ প্যালেট |
| localStorage-এ ডেটা সেভ | Room database (offline, reactive Flow) |
| HTML/CSS টোস্ট, মোডাল | Compose Toast overlay + EditTxnModal |
| Print বাটন (browser print) | বাংলা ফন্টে A4 PDF জেনারেশন |
| ডেস্কটপ/মোবাইল রেসপন্সিভ | Portrait mobile-first Compose লেআউট |

---

## ✨ ফিচারসমূহ (Features)

| ফিচার | বর্ণনা |
|---|---|
| 👋 **অনবোর্ডিং** | নাম, অবস্থান (১৪টি দেশ), মুদ্রা (৯টি) নির্বাচন — glassmorphism ডিজাইন |
| 🏠 **ড্যাশবোর্ড** | মোট সঞ্চয়ের হিরো কার্ড, আয়/খরচ/রেমিট্যান্স স্ট্যাট, quick actions, সাম্প্রতিক ৫টি লেনদেন |
| 💰 **আয় যোগ** | উৎস, তারিখ, নোট সহ — বাংলা ভ্যালিডেশন টোস্ট |
| 💸 **খরচ যোগ** | ৮টি ক্যাটাগরি (খাবার, ভাড়া, যানবাহন, চিকিৎসা, ইউটিলিটি, মোবাইল, পোশাক, অন্যান্য) |
| ✈️ **রেমিট্যান্স** | প্রাপক + মাধ্যম (Bank, bKash, Nagad, Rocket, Western Union) |
| 📋 **সব লেনদেন** | ফিল্টার পিল (সব/আয়/খরচ/রেমিট্যান্স), এডিট মোডাল, ডিলিট |
| 📊 **আর্থিক রিপোর্ট** | তারিখ ফিল্টার সহ মোট আয়/খরচ/রেমিট্যান্স/নেট সঞ্চয় |
| 🖨️ **PDF রিপোর্ট** | বাংলা ফন্টে A4 PDF তৈরি, শেয়ার ও প্রিন্ট (multi-page) |
| 👤 **প্রোফাইল** | নাম/দেশ/মুদ্রা পরিবর্তন |
| 🌙 **ডার্ক মোড** | সাইডবার টগল সহ সম্পূর্ণ ডার্ক প্যালেট |
| 🔢 **বাংলা সংখ্যা** | সব সংখ্যা বাংলা অঙ্কে + Indian-style grouping |
| 🔒 **১০০% অফলাইন** | কোনো নেটওয়ার্ক পারমিশন নেই, কোনো ডেটা কালেকশন নেই |

---

## 🛠️ টেকনোলজি (Tech Stack)

- **Language:** Kotlin 2.0
- **UI:** Jetpack Compose (BOM 2024.09) + Material 3
- **Database:** Room 2.6.1 (Flow-based reactive queries)
- **Architecture:** MVVM (ViewModel + Repository)
- **PDF:** Android `PdfDocument` + bundled Bengali Typeface
- **Fonts:** Hind Siliguri + Nunito (bundled in `res/font/`)
- **Build:** Gradle 8.9, AGP 8.7, R8 minify + resource shrink

---

## 📁 প্রজেক্ট স্ট্রাকচার (Project Structure)

```
ProbashirHisabApp/
├── demo.html                      # 🎨 ডিজাইন রেফারেন্স (HTML প্রোটোটাইপ — অ্যাপের হুবহু ডিজাইন)
├── setup_assets.ps1               # অ্যাসেট জেনারেটর (একবার রান)
├── app/src/main/java/com/sidmansolution/probashirhisab/
│   ├── SplashActivity.kt          # স্প্ল্যাশ স্ক্রিন
│   ├── MainActivity.kt            # Compose হোস্ট
│   ├── MainViewModel.kt           # Room + StateFlow
│   ├── data/                      # Models, DAOs, Database, Repository
│   ├── pdf/                       # PdfReportGenerator (A4, বাংলা)
│   ├── util/                      # BanglaDigits, CurrencyUtil, DateUtil
│   └── ui/
│       ├── AppRoot.kt             # হেডার + সাইডবার + বটম নেভ + রাউটিং
│       ├── theme/                 # ডেমোর exact রঙ প্যালেট (light+dark)
│       ├── components/            # TxnItem, Toast, GradientButton
│       ├── onboarding/ dashboard/ forms/
│       ├── transactions/ report/ printreport/ profile/
├── app/src/main/res/
│   ├── font/                      # Hind Siliguri + Nunito TTF
│   ├── mipmap-*/                  # লঞ্চার আইকন (সব ডেন্সিটি)
│   ├── drawable/                  # adaptive foreground, splash
│   └── xml/                       # backup rules, FileProvider paths
├── play-store/                    # listing, privacy policy, গ্রাফিক্স
└── screenshots/                   # (পরে অ্যাপের স্ক্রিনশট যোগ করবেন)
```

---

## 🚀 শুরু করুন (Getting Started)

### শর্তাবলি (Requirements)

- Android Studio Hedgehog+ (AGP 8.7 সাপোর্টেড)
- JDK 17 (Android Studio-র সাথে bundled)
- Windows (অ্যাসেট স্ক্রিপ্টের জন্য) / বা ম্যানুয়ালি অ্যাসেট জেনারেট

### ধাপ ০ — অ্যাসেট জেনারেট করুন (একবারই)

Gradle wrapper ও লঞ্চার আইকন ইত্যাদি জেনারেট করতে CMD-এ:

```bat
powershell -ExecutionPolicy Bypass -File "setup_assets.ps1"
```

> এটা তৈরি করে: `gradlew.bat`, `gradle-wrapper.jar`, সব density-র লঞ্চার আইকন,
> splash ইমেজ, Play Store গ্রাফিক্স (`play-store/icon-512.png`, `feature-graphic.png`)।

### ধাপ ১ — বিল্ড করুন

```bash
gradlew.bat assembleDebug     # Debug APK
gradlew.bat assembleRelease   # Release APK (signed)
gradlew.bat bundleRelease     # AAB (Play Store-এর জন্য)
```

Debug APK পাবেন: `app/build/outputs/apk/debug/app-debug.apk`

### রিলিজ APK (Play Store)

**Build → Generate Signed Bundle / APK** → নিজের keystore বানান:

```bash
keytool -genkey -v -keystore probashir-hisab.jks -keyalg RSA -keysize 2048 -validity 10000 -alias probashirhisab
```

> ⚠️ keystore + পাসওয়ার্ড হারাবেন না — অ্যাপ আপডেটে একই কী লাগবে।
> 📌 `*.jks` ফাইল `.gitignore`-এ রাখা আছে — GitHub-এ কখনো পুশ করবেন না।

---

## 🏪 Google Play Store-এ পাবলিশ

1. [Play Console](https://play.google.com/console)-এ $25 ফি দিয়ে অ্যাকাউন্ট খুলুন
2. **Create app** → নাম: `প্রবাসীর হিসাব`, ভাষা: বাংলা
3. **Store listing** → `play-store/listing-bn.txt` থেকে কপি-পেস্ট
4. **গ্রাফিক্স** → `play-store/icon-512.png` + `play-store/feature-graphic.png`
5. **Data safety** → "Data collected: None" (অ্যাপ সম্পূর্ণ অফলাইন)
6. **Privacy policy** → `play-store/privacy-policy-bn.md` টেমপ্লেট ব্যবহার করুন
7. **Production → Create release** → signed AAB আপলোড করুন

---

## 📸 স্ক্রিনশট (Screenshots)

| | | |
|:---:|:---:|:---:|
| অনবোর্ডিং | ড্যাশবোর্ড | খরচ যোগ |
| ডার্ক মোড | আর্থিক রিপোর্ট | PDF রিপোর্ট |

<!-- স্ক্রিনশট নিয়ে screenshots/ ফোল্ডারে রেখে এখানে লিংক দিন:
![Dashboard](screenshots/dashboard.png) -->

---

## 🤝 কন্ট্রিবিউশন

এটি একটি প্রাইভেট প্রজেক্ট। বাগ রিপোর্ট বা ফিচার সাজেশনের জন্য [Issues](../../issues) খুলুন।

## 📄 লাইসেন্স

```
Copyright © 2026 SidMan Solution. All rights reserved.

এই সোর্স কোডের মালিকানা SidMan Solution-এর।
অনুমতি ছাড়া কপি, পরিবর্তন বা পুনঃবিতরণ করা যাবে না।
```

---

<div align="center">

**Developed by ❤️ [SidMan Solution](https://github.com/sidman-labs/)**

`© ২০২৬ প্রবাসীর হিসাব | Developed by: SidMan Solution`

</div>
