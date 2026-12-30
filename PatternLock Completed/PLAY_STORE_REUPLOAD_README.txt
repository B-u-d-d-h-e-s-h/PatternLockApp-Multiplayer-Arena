===================================================================
   PATTERN LOCK - GOOGLE PLAY STORE UPDATE & RE-UPLOAD GUIDE
===================================================================

This zip contains all original source code, signing keys, and assets
required to manage, update, or re-upload PatternLock to Google Play Store.

-------------------------------------------------------------------
1. CRITICAL FILES TO KEEP SAFE
-------------------------------------------------------------------
- patternlock-release-key.jks : Your Production Signing Keystore
- key.properties             : Contains key alias and passwords
- app/build.gradle.kts       : App package name (applicationId) & version

Owner Name   : Buddheshwar Borkar
Organization : Codebreakers Technology
City / State : Nagpur, Maharashtra, IN
Key Alias    : patternlock_key
Store Pass   : MyNutan

-------------------------------------------------------------------
2. HOW TO PUBLISH AN UPDATE TO GOOGLE PLAY STORE IN THE FUTURE
-------------------------------------------------------------------
When you want to publish an update or new version to Google Play Store:

Step 1: Open app/build.gradle.kts and increment the version numbers:
        versionCode = 2          (Increase by 1: 1 -> 2 -> 3)
        versionName = "1.1"      (e.g., "1.0" -> "1.1")

Step 2: Build a new signed App Bundle (.aab):
        Run command:  ./gradlew bundleRelease
        or in Android Studio: Build -> Generate Signed Bundle / APK -> Android App Bundle

Step 3: Find your new signed .aab file at:
        app/build/outputs/bundle/release/app-release.aab

Step 4: Go to Google Play Console -> Production -> Create New Release,
        upload your new app-release.aab file, and submit for review!

===================================================================
