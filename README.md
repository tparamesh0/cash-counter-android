# Cash Counter

**Count Indian currency notes and coins quickly. Developed by Parameshwaran.**

Cash Counter is a simple Android app for shops, cashiers and anyone handling cash:

- Enter how many notes you have of each denomination (₹500, ₹200, ₹100, ₹50, ₹20, ₹10). The app calculates each row and the grand total instantly.
- Coins (₹20, ₹10, ₹5, ₹2, ₹1) are in a fold-away section. Tap the arrow to show them and use **−** / **+** to count.
- A large total at the bottom also shows the number of notes and coins and the amount in words (for example, *Three Thousand Rupees Only*).
- **Save** a count to **History**, which keeps the last 24 hours. Load or delete past entries from there.
- Add an optional **note** to each count, such as "shop collection" or "given to Ravi".
- Works fully offline. There are no ads and no tracking, and data stays on your phone.

## Tech

- Kotlin and Jetpack Compose (Material 3), a single Activity and a ViewModel
- minSdk 26 (Android 8.0), target/compile SDK 37
- History is stored locally in SharedPreferences (JSON) and pruned after 24 h
- Package / application ID: `com.parameshwaran.cashcounter`

```
app/src/main/java/com/parameshwaran/cashcounter/
├── MainActivity.kt
├── model/        Denominations, Indian number formatting & amount-in-words
├── data/         HistoryRepository (24-hour local history)
└── ui/           CashCounterScreen (Compose UI), ViewModel, theme
```

## Build

Requires Android Studio (or JDK 17+ and the Android SDK).

```powershell
.\gradlew.bat test            # unit tests
.\gradlew.bat assembleDebug   # app\build\outputs\apk\debug\app-debug.apk
```

Install the debug APK on a phone with USB debugging turned on: `adb install app\build\outputs\apk\debug\app-debug.apk`.

## App icon

The icon artwork is `icon.png`, a square image of 1024×1024 or larger. To regenerate every launcher icon size, the in-app logo and the Play Store icon:

```powershell
powershell -ExecutionPolicy Bypass -File tools\make-icons.ps1
```

## Publishing to Google Play

The project is already set up for release:

- release builds shrink and optimise the code (R8) and resources
- there is no internet permission and no third-party SDKs
- edge-to-edge UI and the newest target SDK
- signing details are read from a `keystore.properties` file that is never committed

### 1. Create your upload key (once, and keep it safe)

```powershell
keytool -genkeypair -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```

Keep `upload-keystore.jks` and its passwords backed up somewhere safe outside the repo.

### 2. Create `keystore.properties` in the project root

It's git-ignored:

```properties
storeFile=upload-keystore.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=upload
keyPassword=YOUR_KEY_PASSWORD
```

### 3. Build the signed App Bundle

```powershell
.\gradlew.bat bundleRelease
```

Upload `app\build\outputs\bundle\release\app-release.aab` in the Play Console. Turn on **Play App Signing**, which is the default.

### 4. Play Console checklist

- **App icon:** `store/play-icon-512.png`
- **Feature graphic:** 1024×500. Phone screenshots: at least 2.
- **Privacy policy URL:** host [PRIVACY.md](PRIVACY.md), for example as a GitHub Pages page or the file's GitHub link
- **Data safety:** *No data collected, no data shared*
- **Content rating:** Utility, with no objectionable content. **Ads:** No.
- Before every new upload, increase `versionCode` (and `versionName`) in `app/build.gradle.kts`.

## License

© 2026 Parameshwaran. All rights reserved.
