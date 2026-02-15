# 🔥 Firebase Setup Required

Firebase Crashlytics is currently **temporarily disabled** to allow the app to build without `google-services.json`.

## Current Status
❌ Firebase Crashlytics: **DISABLED**  
✅ All other features: **WORKING**

## To Enable Firebase Crashlytics

### Step 1: Get google-services.json

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create a project or select existing
3. Add Android app with package: `com.example.supplynestinventory`
4. Download `google-services.json`
5. Move to: `app/google-services.json`

```bash
mv ~/Downloads/google-services.json app/
```

### Step 2: Uncomment Code

**In `app/build.gradle.kts`** (lines 1-7):
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.realm.kotlin)
    alias(libs.plugins.google.services)  // UNCOMMENT THIS
    alias(libs.plugins.firebase.crashlytics)  // UNCOMMENT THIS
}
```

**In `app/build.gradle.kts`** (lines 149-152):
```kotlin
// Firebase Crashlytics
implementation(platform(libs.firebase.bom))  // UNCOMMENT THESE
implementation(libs.firebase.crashlytics)
implementation(libs.firebase.analytics)
```

**In `app/src/main/java/.../SupplyNestApplication.kt`**:
1. Uncomment Firebase imports (lines 9-10)
2. Uncomment Firebase initialization block in `onCreate()` (lines 107-134)
3. Uncomment Firebase calls in helper methods (`logException`, `logMessage`, `setCustomKey`)

### Step 3: Rebuild

```bash
./gradlew clean assembleDebug
```

## Detailed Instructions

See **`CRASH_REPORTING.md`** for complete step-by-step setup with screenshots.

## What Works Without Firebase

✅ All app functionality  
✅ Barcode scanning  
✅ API lookups with caching  
✅ Database operations  
✅ Network connectivity checks  
✅ Camera permissions  

❌ Crash reporting (disabled)  
❌ Analytics (disabled)  

## Why Disabled?

Firebase requires `google-services.json` which contains your Firebase project configuration. This file is **gitignored** for security and is unique to your Firebase project.

The app is designed to work with or without Firebase, so you can develop and test without it. Add it later when you're ready to deploy to production.

---

**Next:** See `CRASH_REPORTING.md` for full Firebase setup instructions.
