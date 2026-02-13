# Database Migration Guide

## Overview

This document explains how to safely migrate the Realm database schema without losing user data.

## ⚠️ Critical: Never Delete User Data

The app now uses **production-safe migrations** that preserve user data across app updates. The previous `.deleteRealmIfMigrationNeeded()` approach has been removed and replaced with `AutomaticSchemaMigration`.

## Current Schema Version

**Version**: 5

## Migration History

### Version 1-4
Initial schema versions during development.

### Version 5 (Current)
**Date**: 2026-01-24  
**Changes**: 
- Removed `color` field from `InventoryItem`
- Added `colorName` field (String) - manufacturer's color name
- Added `colors` field (String) - comma-separated basic color tags

**Migration Strategy**: AutomaticSchemaMigration handles this by setting default empty strings for new fields. Old `color` data is not migrated as the field structure fundamentally changed.

## How Migrations Work

### AutomaticSchemaMigration

Realm Kotlin's `AutomaticSchemaMigration` automatically handles:

✅ **Adding new fields** - Sets default values (empty string, 0, false, null)  
✅ **Removing fields** - Deletes old data  
✅ **Changing nullability** - Adds/removes null handling  
✅ **Changing types** - Some simple type conversions

### Manual Migration Needed For

❌ **Renaming fields** - Requires manual data copying  
❌ **Complex transformations** - Custom logic needed  
❌ **Data format changes** - Requires conversion logic

## Adding New Schema Changes

### Step 1: Update Your Model

Modify your model class (e.g., `InventoryItem.kt`):

```kotlin
open class InventoryItem : RealmObject {
    // ... existing fields ...
    var newField: String = "" // Add your new field with default value
    
    constructor() // Keep no-arg constructor
}
```

### Step 2: Increment Schema Version

Update `RealmDatabase.kt`:

```kotlin
private const val CURRENT_SCHEMA_VERSION = 6L // Increment from 5 to 6
```

### Step 3: Add Migration Logic (if needed)

For simple additions, AutomaticSchemaMigration handles it automatically. For complex changes:

```kotlin
.migration(AutomaticSchemaMigration { migrationContext ->
    val oldVersion = migrationContext.oldRealm.schemaVersion()
    
    if (oldVersion < 6) {
        // Your custom migration logic here
        // Example: Copy data from old field to new field
        val oldRealm = migrationContext.oldRealm
        val newRealm = migrationContext.newRealm
        
        // Access old and new objects
        // Perform data transformations
        
        if (BuildConfig.ENABLE_LOGGING) {
            Log.d(TAG, "Migrated to version 6: [describe changes]")
        }
    }
})
```

### Step 4: Test Migration

1. **Install old version** of app on test device
2. **Add test data** to ensure data exists
3. **Install new version** with schema change
4. **Verify data** is preserved and migrated correctly
5. **Check logs** in debug build for migration messages

## Migration Examples

### Example 1: Adding a Simple Field

**Old Schema (v5)**:
```kotlin
var name: String = ""
var category: String = ""
```

**New Schema (v6)**:
```kotlin
var name: String = ""
var category: String = ""
var tags: String = "" // NEW FIELD
```

**Migration Code**:
```kotlin
// No migration code needed!
// AutomaticSchemaMigration sets tags = "" for existing items
```

**Schema Version**: Increment to 6

### Example 2: Renaming a Field

**Old Schema (v5)**:
```kotlin
var price: Double = 0.0
```

**New Schema (v6)**:
```kotlin
var purchasePrice: Double = 0.0 // Renamed from 'price'
```

**Migration Code**:
```kotlin
if (oldVersion < 6) {
    // Manual migration needed to preserve data
    val oldItems = migrationContext.oldRealm.query<InventoryItem>().find()
    val newItems = migrationContext.newRealm.query<InventoryItem>().find()
    
    oldItems.forEachIndexed { index, oldItem ->
        val newItem = newItems[index]
        // Copy old 'price' to new 'purchasePrice'
        newItem.purchasePrice = oldItem.getValueForKey("price") as? Double ?: 0.0
    }
    
    Log.d(TAG, "Migrated ${oldItems.size} items: price -> purchasePrice")
}
```

**Schema Version**: Increment to 6

### Example 3: Splitting a Field

**Old Schema (v5)**:
```kotlin
var fullName: String = "" // e.g., "John Doe"
```

**New Schema (v6)**:
```kotlin
var firstName: String = ""
var lastName: String = ""
```

**Migration Code**:
```kotlin
if (oldVersion < 6) {
    migrationContext.enumerate<InventoryItem> { oldObject, newObject ->
        val fullName = oldObject?.getValueForKey("fullName") as? String ?: ""
        val parts = fullName.split(" ", limit = 2)
        
        newObject?.apply {
            firstName = parts.getOrNull(0) ?: ""
            lastName = parts.getOrNull(1) ?: ""
        }
    }
    
    Log.d(TAG, "Split fullName into firstName and lastName")
}
```

**Schema Version**: Increment to 6

### Example 4: Changing Data Format

**Old Schema (v5)**:
```kotlin
var colors: String = "red,blue,green" // Comma-separated
```

**New Schema (v6)**:
```kotlin
var colors: RealmList<String> = realmListOf() // Proper list
```

**Migration Code**:
```kotlin
if (oldVersion < 6) {
    migrationContext.enumerate<InventoryItem> { oldObject, newObject ->
        val colorsString = oldObject?.getValueForKey("colors") as? String ?: ""
        val colorsList = colorsString.split(",").filter { it.isNotBlank() }
        
        newObject?.colors?.addAll(colorsList)
    }
    
    Log.d(TAG, "Converted colors from CSV string to RealmList")
}
```

**Schema Version**: Increment to 6

## Testing Migrations

### Manual Testing

1. **Setup**:
   ```bash
   # Install current production version
   adb install app-release.apk
   
   # Add test data via the app
   # Take note of specific items/data to verify later
   ```

2. **Test Migration**:
   ```bash
   # Build and install new version
   ./gradlew assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   
   # Launch app and verify:
   # - App doesn't crash
   # - Existing data is still there
   # - New fields have default values
   # - Data is correctly migrated
   ```

3. **Check Logs**:
   ```bash
   adb logcat -s RealmDatabase:*
   # Look for migration messages
   ```

### Automated Testing

Create migration tests:

```kotlin
@Test
fun testMigrationFromV5ToV6() {
    // Setup: Create database with v5 schema
    val v5Config = RealmConfiguration.Builder(schema = setOf(InventoryItem::class))
        .schemaVersion(5)
        .build()
    
    val v5Realm = Realm.open(v5Config)
    
    // Add test data with v5 schema
    v5Realm.writeBlocking {
        copyToRealm(InventoryItem().apply {
            name = "Test Item"
            // ... v5 fields
        })
    }
    v5Realm.close()
    
    // Test: Open with v6 schema (triggers migration)
    val v6Config = RealmConfiguration.Builder(schema = setOf(InventoryItem::class))
        .schemaVersion(6)
        .migration(AutomaticSchemaMigration { /* your migration */ })
        .build()
    
    val v6Realm = Realm.open(v6Config)
    
    // Verify: Check data is preserved and migrated
    val items = v6Realm.query<InventoryItem>().find()
    assertEquals(1, items.size)
    assertEquals("Test Item", items[0].name)
    // ... verify v6 fields
    
    v6Realm.close()
}
```

## Troubleshooting

### "RealmMigrationNeededException"

**Cause**: Schema changed but version wasn't incremented  
**Fix**: Increment `CURRENT_SCHEMA_VERSION` in `RealmDatabase.kt`

### "Migration didn't preserve my data"

**Cause**: Field was renamed or changed type without migration code  
**Fix**: Add manual migration logic in the migration block

### "App crashes on startup after update"

**Cause**: Migration logic has bugs  
**Fix**: 
1. Check Logcat for specific error
2. Test migration with debug build
3. Add try-catch in migration code
4. Consider rolling back the change

### "Can't test migration on my device"

**Cause**: Realm file already upgraded  
**Fix**:
```bash
# Clear app data to test migration again
adb shell pm clear com.example.supplynestinventory

# Or uninstall and reinstall old version
adb uninstall com.example.supplynestinventory
adb install old-version.apk
```

## Best Practices

### ✅ Do's

- ✅ Always increment schema version for ANY schema change
- ✅ Test migrations on devices with real data
- ✅ Add migration logic for field renames
- ✅ Log migration steps in debug builds
- ✅ Provide default values for new fields
- ✅ Document migration changes in this file
- ✅ Test migration from multiple old versions
- ✅ Keep migration code even after deploying

### ❌ Don'ts

- ❌ Never use `.deleteRealmIfMigrationNeeded()` in production
- ❌ Don't remove migration code after deploying
- ❌ Don't skip version numbers
- ❌ Don't change schema without updating version
- ❌ Don't assume users will reinstall the app
- ❌ Don't test only on fresh installs
- ❌ Don't forget to test on Android API < 28

## Production Deployment Checklist

Before releasing an app update with schema changes:

- [ ] Schema version incremented
- [ ] Migration logic added (if needed)
- [ ] Tested on device with old schema
- [ ] Verified data preservation
- [ ] Checked logs for errors
- [ ] Tested on multiple Android versions
- [ ] Tested with empty database (new installs)
- [ ] Tested with large database (performance)
- [ ] Updated this documentation
- [ ] Staged rollout planned (release to small percentage first)

## Resources

- [Realm Kotlin Migrations](https://www.mongodb.com/docs/realm/sdk/kotlin/realm-database/schemas/change-an-object-model/)
- [AutomaticSchemaMigration API](https://www.mongodb.com/docs/realm-sdks/kotlin/latest/library-base/io.realm.kotlin.migration/-automatic-schema-migration/)

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 5 | 2026-01-24 | Split color field into colorName + colors |
| 6+ | Future | [Document future changes here] |

---

**Remember**: User data is precious. Always test migrations thoroughly before releasing! 🛡️

