# Firebase Crashlytics Setup & Usage

## Overview

SupplyNest Inventory uses **Firebase Crashlytics** for comprehensive crash reporting and analytics. Crashlytics provides:

- 🔥 Real-time crash reporting
- 📊 Detailed crash analytics and trends
- 🐛 Non-fatal error tracking
- 👥 User impact metrics
- 📱 Device and OS information
- 🔍 Custom keys and logs for debugging
- ⚡ Automatic ANR (Application Not Responding) detection
- 🎯 Stack traces with line numbers

## Benefits

| Feature | Description |
|---------|-------------|
| **Real-time Alerts** | Get notified immediately when crashes occur |
| **Detailed Reports** | Stack traces with line numbers and variable values |
| **User Impact** | See how many users are affected by each crash |
| **Priority Ranking** | Crashes ranked by severity and frequency |
| **Version Tracking** | Track crashes across different app versions |
| **Custom Context** | Add custom logs and keys for better debugging |
| **Free Forever** | Firebase Crashlytics is completely free |

## Setup Instructions

### Step 1: Create Firebase Project

1. **Go to Firebase Console**
   - Visit [https://console.firebase.google.com](https://console.firebase.google.com)
   - Sign in with your Google account

2. **Create New Project**
   - Click "Add project" or "Create a project"
   - Enter project name: `SupplyNest Inventory` (or your preferred name)
   - Optional: Enable Google Analytics (recommended for enhanced insights)
   - Click "Create project"

3. **Wait for Setup**
   - Firebase will create your project (takes ~30 seconds)
   - Click "Continue" when ready

### Step 2: Add Android App to Firebase

1. **Register Your App**
   - In Firebase Console, click the Android icon (or "Add app")
   - Enter your package name: `com.example.supplynestinventory`
   - Optional: Enter app nickname (e.g., "SupplyNest Android")
   - Optional: Enter SHA-1 signing certificate (required for some features)

2. **Download google-services.json**
   - Click "Register app"
   - Click "Download google-services.json"
   - **IMPORTANT**: Save this file securely!

3. **Add File to Your Project**
   ```bash
   # Move the downloaded file to:
   mv ~/Downloads/google-services.json /path/to/SupplyNestInventory/app/
   ```
   
   The file should be located at:
   ```
   SupplyNestInventory/
   └── app/
       └── google-services.json  ← HERE
   ```

4. **Verify File Location**
   - The `google-services.json` must be in the `app/` directory
   - It should NOT be in `app/src/` or `app/src/main/`
   - Android Studio will show it at the same level as `build.gradle.kts`

### Step 3: Enable Crashlytics in Firebase

1. **Navigate to Crashlytics**
   - In Firebase Console, click "Crashlytics" in the left sidebar
   - Click "Get started" or "Enable Crashlytics"

2. **Confirm Configuration**
   - Firebase will verify your setup
   - SDK should show as "configured" (thanks to our Gradle setup)

3. **Wait for First Run**
   - Build and run your app (see Step 4)
   - Crashlytics will activate after first app launch
   - This may take a few minutes to show in console

### Step 4: Build and Test

1. **Clean and Rebuild**
   ```bash
   ./gradlew clean
   ./gradlew assembleDebug
   ```

2. **Install on Device**
   ```bash
   ./gradlew installDebug
   ```

3. **Launch the App**
   - Open SupplyNest Inventory on your device
   - Navigate through a few screens
   - Firebase will register the app instance

4. **Verify in Console**
   - Return to Firebase Console → Crashlytics
   - You should see "Receiving data" status
   - May take 5-10 minutes for first connection

## Testing Crash Reporting

### Test Method 1: Force a Test Crash

Add a test button to trigger a crash (for development only):

```kotlin
// In your screen composable (temporary, for testing)
Button(onClick = {
    throw RuntimeException("Test Crash")
}) {
    Text("Test Crash")
}
```

**Steps:**
1. Add test button to a screen
2. Build and install app
3. Tap the test button
4. App will crash
5. Reopen the app (crashes are sent on next launch)
6. Check Firebase Console in 5-10 minutes

### Test Method 2: Test Non-Fatal Exception

```kotlin
import com.example.supplynestinventory.SupplyNestApplication

// Test non-fatal exception logging
try {
    // Some operation that might fail
    throw IllegalStateException("Test non-fatal exception")
} catch (e: Exception) {
    SupplyNestApplication.logException(e, "Testing exception logging")
}
```

**Steps:**
1. Add this code to any screen or function
2. Trigger the code path
3. Check Firebase Console → Crashlytics → "Non-fatals" tab
4. Should appear within a few minutes

### Test Method 3: Use Crashlytics Testing Command

```bash
# Force send test crash (requires running debug build)
adb shell am start -n com.example.supplynestinventory/com.example.supplynestinventory.MainActivity
adb shell am crash com.example.supplynestinventory
```

## Using Crashlytics in Your Code

### Log Custom Messages

Add context to crash reports with custom log messages:

```kotlin
import com.example.supplynestinventory.SupplyNestApplication

// Log user actions
SupplyNestApplication.logMessage("User added new item to inventory")

// Log API calls
SupplyNestApplication.logMessage("API: Looking up barcode 123456789")

// Log navigation
SupplyNestApplication.logMessage("User navigated to settings screen")
```

**These logs appear in crash reports to show what happened before the crash!**

### Set Custom Keys

Add custom key-value pairs to understand app state during crashes:

```kotlin
import com.example.supplynestinventory.SupplyNestApplication

// Track important state
SupplyNestApplication.setCustomKey("total_items", itemCount)
SupplyNestApplication.setCustomKey("current_category", selectedCategory)
SupplyNestApplication.setCustomKey("api_enabled", true)
SupplyNestApplication.setCustomKey("user_logged_in", false)
```

**Custom keys appear in every crash report for that session!**

### Log Non-Fatal Exceptions

Track errors that don't crash the app but should be monitored:

```kotlin
import com.example.supplynestinventory.SupplyNestApplication

fun saveItem(item: InventoryItem) {
    try {
        repository.insertItem(item)
    } catch (e: Exception) {
        // Log to Crashlytics without crashing
        SupplyNestApplication.logException(
            e,
            "Failed to save inventory item: ${item.name}"
        )
        // Show error to user
        showError("Unable to save item")
    }
}
```

### Example: Comprehensive Error Tracking

```kotlin
import com.example.supplynestinventory.SupplyNestApplication

fun performComplexOperation() {
    // Set context before operation
    SupplyNestApplication.setCustomKey("operation", "batch_update")
    SupplyNestApplication.logMessage("Starting batch update of 50 items")
    
    try {
        // Perform operation
        items.forEach { item ->
            SupplyNestApplication.setCustomKey("current_item_id", item.id)
            updateItem(item)
        }
        
        SupplyNestApplication.logMessage("Batch update completed successfully")
        
    } catch (e: Exception) {
        SupplyNestApplication.logException(
            e,
            "Batch update failed at item ${currentItemId}"
        )
        // Handle error...
    }
}
```

## Viewing Crash Reports

### Firebase Console

1. **Open Crashlytics Dashboard**
   - Go to [Firebase Console](https://console.firebase.google.com)
   - Select your project
   - Click "Crashlytics" in left sidebar

2. **Dashboard Overview**
   - See crash-free users percentage
   - View trending crashes
   - See velocity (crashes over time)
   - Filter by version, device, OS

3. **Crash Details**
   - Click any crash to see details
   - View stack trace with line numbers
   - See custom keys and logs
   - Review user impact metrics
   - See device and OS information

4. **Non-Fatal Errors**
   - Click "Non-fatals" tab
   - View caught exceptions you logged
   - Track frequency and trends
   - See which errors affect most users

### Understanding Crash Reports

#### Stack Trace
```
Exception: java.lang.RuntimeException: Test Crash
  at com.example.supplynestinventory.ui.screens.HomeScreenKt.HomeScreen(HomeScreen.kt:45)
  at com.example.supplynestinventory.MainActivity.onCreate(MainActivity.kt:32)
  at android.app.Activity.performCreate(Activity.java:8000)
```

**Line 2 shows exact file and line number where crash occurred!**

#### Custom Keys
```
total_items: 127
current_category: Yarn
api_enabled: true
app_version: 1.0
version_code: 1
build_type: release
```

**Shows app state at time of crash**

#### Custom Logs
```
[12:34:56] User navigated to home screen
[12:35:02] User added new item to inventory
[12:35:05] API: Looking up barcode 123456789
[12:35:08] CRASH
```

**Shows sequence of events leading to crash**

## Best Practices

### 1. Log Important User Actions

```kotlin
// Good ✅
SupplyNestApplication.logMessage("User scanned barcode: $barcode")
SupplyNestApplication.logMessage("Item saved successfully")

// Avoid ❌
// Don't log too frequently or with sensitive data
```

### 2. Set Meaningful Custom Keys

```kotlin
// Good ✅
SupplyNestApplication.setCustomKey("inventory_count", items.size)
SupplyNestApplication.setCustomKey("has_network", isNetworkAvailable)

// Avoid ❌
// Don't set personal information (names, emails, etc.)
```

### 3. Log Non-Fatal Exceptions

```kotlin
// Good ✅
catch (e: IOException) {
    SupplyNestApplication.logException(e, "Network error loading data")
}

// Avoid ❌
catch (e: Exception) {
    // Don't silently catch without logging
}
```

### 4. Update Custom Keys Before Important Operations

```kotlin
// Good ✅
fun deleteAllItems() {
    SupplyNestApplication.setCustomKey("operation", "delete_all")
    SupplyNestApplication.setCustomKey("item_count", items.size)
    // Perform deletion
}
```

### 5. Use Clear, Descriptive Messages

```kotlin
// Good ✅
"Failed to parse API response for barcode: $barcode"

// Avoid ❌
"Error" or "Something went wrong"
```

## Privacy & Security

### What Crashlytics Collects

**Automatically Collected:**
- Crash stack traces
- Device model and OS version
- App version and build number
- Timestamp of crash
- Free memory and storage
- Screen orientation

**What You Control:**
- Custom keys you set
- Custom logs you write
- Non-fatal exceptions you report

### Privacy Compliance

**GDPR / Data Protection:**
- Crashlytics data is anonymized
- No personally identifiable information (PII) by default
- You control what custom data to send
- Data stored in Firebase (Google Cloud)

**Best Practices:**
- ❌ Never log user names, emails, phone numbers
- ❌ Never log passwords or tokens
- ❌ Never log credit card or payment info
- ✅ Use anonymous identifiers only
- ✅ Log app state, not user data
- ✅ Review Firebase's data policies

### Disabling for Debug Builds

Crashlytics is **automatically disabled** in debug builds:

```kotlin
// In SupplyNestApplication.kt
crashlytics.setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)
```

**Why?**
- Avoids debug crashes cluttering production reports
- Saves Firebase quota
- Faster debug builds
- Use Android Studio debugger instead

To test Crashlytics in debug builds, temporarily change to:
```kotlin
crashlytics.setCrashlyticsCollectionEnabled(true)
```

## Troubleshooting

### Issue: "Crashlytics not receiving data"

**Solution:**
1. Verify `google-services.json` is in `app/` directory
2. Clean and rebuild: `./gradlew clean assembleDebug`
3. Launch app and trigger a test crash
4. Wait 5-10 minutes (not instant)
5. Check Firebase Console for "Receiving data" status

### Issue: "Could not find google-services.json"

**Solution:**
```bash
# Check file location
ls app/google-services.json

# Should print: app/google-services.json
# If not found, download from Firebase Console
```

### Issue: "Crashlytics disabled in debug builds"

**This is normal!** Debug crashes use Android Studio debugger.

**To test Crashlytics:**
1. Change to `setCrashlyticsCollectionEnabled(true)` in `SupplyNestApplication.kt`
2. Or build a release build: `./gradlew assembleRelease`

### Issue: Stack traces missing line numbers

**Solution:**
1. Verify `proguard-rules.pro` has: `-keepattributes SourceFile,LineNumberTable`
2. Check Firebase Console → Crashlytics → Settings → Upload mapping files
3. Gradle plugin automatically uploads mapping files for release builds

### Issue: Custom keys not appearing

**Solution:**
```kotlin
// Set keys BEFORE the crash/exception
SupplyNestApplication.setCustomKey("my_key", "my_value")

// Then trigger crash or log exception
throw RuntimeException("Test")
```

### Issue: "Firebase not initialized"

**Solution:**
1. Check `google-services.json` exists in `app/` directory
2. Verify package name in `google-services.json` matches `com.example.supplynestinventory`
3. Clean and rebuild project

## Advanced Features

### Crash Velocity Alerts

1. Go to Firebase Console → Crashlytics → Settings
2. Click "Add New Alert"
3. Configure threshold (e.g., "Alert when crash-free users drops below 99%")
4. Add email recipients
5. Save alert

**You'll receive emails when crash rates spike!**

### Version Tracking

View crashes by version:
1. Firebase Console → Crashlytics
2. Filter dropdown → Select version
3. Compare crash rates across versions
4. Identify regressions

### Device Trends

See which devices crash most:
1. Firebase Console → Crashlytics
2. Click any crash
3. Scroll to "Devices" section
4. See breakdown by manufacturer, model, OS

### Integration with BigQuery

Export crash data for advanced analysis:
1. Firebase Console → Project Settings
2. Click "Integrations"
3. Enable BigQuery
4. Query crash data with SQL

## CI/CD Integration

### Upload Mapping Files Automatically

For release builds with ProGuard/R8, mapping files upload automatically.

**Verify:**
```bash
./gradlew assembleRelease
# Should see: "Uploading mapping file to Crashlytics..."
```

### Environment Variables

For CI/CD, set environment variable to disable Crashlytics during tests:

```bash
export FIREBASE_CRASHLYTICS_COLLECTION_ENABLED=false
```

## Cost & Limits

### Pricing
- **FREE** forever
- Unlimited crashes and users
- Unlimited crash reports
- No storage limits

### Rate Limits
- No practical limits for most apps
- Can handle millions of crashes
- Real-time processing

## Support & Resources

### Documentation
- [Firebase Crashlytics Docs](https://firebase.google.com/docs/crashlytics)
- [Android Setup Guide](https://firebase.google.com/docs/crashlytics/get-started?platform=android)
- [Best Practices](https://firebase.google.com/docs/crashlytics/best-practices)

### Community
- [Stack Overflow](https://stackoverflow.com/questions/tagged/firebase-crash-reporting)
- [Firebase Slack](https://firebase.community)
- [GitHub Issues](https://github.com/firebase/firebase-android-sdk/issues)

### Firebase Support
- Console: Help button in bottom-right corner
- Email: firebase-support@google.com
- Twitter: [@Firebase](https://twitter.com/Firebase)

## Summary

✅ **Setup Complete** - Firebase Crashlytics is configured  
✅ **Custom Logging** - Use `SupplyNestApplication.logMessage()`  
✅ **Custom Keys** - Use `SupplyNestApplication.setCustomKey()`  
✅ **Exception Tracking** - Use `SupplyNestApplication.logException()`  
✅ **Privacy Safe** - No PII collected by default  
✅ **Production Ready** - Disabled in debug, enabled in release  

**Next Step:** Download `google-services.json` from Firebase Console and place in `app/` directory!

---

**Last Updated:** February 12, 2026  
**Firebase SDK Version:** 33.7.0  
**Status:** Production-Ready ✅
