package com.example.supplynestinventory.data

import android.content.Context
import android.util.Log
import com.example.supplynestinventory.BuildConfig
import com.example.supplynestinventory.model.InventoryItem
import com.example.supplynestinventory.model.CachedBarcodeInfo
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.migration.AutomaticSchemaMigration

object RealmDatabase {
    private const val TAG = "RealmDatabase"
    private const val CURRENT_SCHEMA_VERSION = 5L
    
    private var realmInstance: Realm? = null
    
    fun initialize(context: Context) {
        if (realmInstance == null) {
            val config = RealmConfiguration.Builder(
                schema = setOf(InventoryItem::class, CachedBarcodeInfo::class)
            )
                .schemaVersion(CURRENT_SCHEMA_VERSION)
                .migration(AutomaticSchemaMigration { migrationContext ->
                    val oldVersion = migrationContext.oldRealm.schemaVersion()
                    val newVersion = migrationContext.newRealm.schemaVersion()
                    
                    if (BuildConfig.ENABLE_LOGGING) {
                        Log.d(TAG, "Migrating Realm schema from version $oldVersion to $newVersion")
                    }
                    
                    // Migration logic for different schema versions
                    // Realm Kotlin's AutomaticSchemaMigration handles most changes automatically:
                    // - Adding new fields (with default values)
                    // - Removing fields
                    // - Changing field nullability
                    
                    // For complex migrations (like renaming fields), we would need manual handling here
                    // Example migration from version 4 to 5 (color -> colorName + colors):
                    if (oldVersion < 5) {
                        // The old 'color' field has been removed and replaced with 'colorName' and 'colors'
                        // AutomaticSchemaMigration will handle this by:
                        // 1. Setting colorName to empty string (default value)
                        // 2. Setting colors to empty string (default value)
                        // Note: Old data in 'color' field will be lost, but this is acceptable
                        // as the field structure has fundamentally changed
                        
                        if (BuildConfig.ENABLE_LOGGING) {
                            Log.d(TAG, "Migrating from schema version $oldVersion: color field replaced with colorName and colors")
                        }
                    }
                    
                    // Future migrations would go here:
                    // if (oldVersion < 6) { ... }
                    // if (oldVersion < 7) { ... }
                    
                    if (BuildConfig.ENABLE_LOGGING) {
                        Log.d(TAG, "Schema migration completed successfully")
                    }
                })
                .build()
            
            try {
                realmInstance = Realm.open(config)
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.d(TAG, "Realm database initialized successfully with schema version $CURRENT_SCHEMA_VERSION")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize Realm database", e)
                throw e
            }
        }
    }
    
    fun getRealm(): Realm {
        return realmInstance ?: throw IllegalStateException("Realm not initialized. Call initialize() first.")
    }
    
    fun close() {
        realmInstance?.close()
        realmInstance = null
    }
}

