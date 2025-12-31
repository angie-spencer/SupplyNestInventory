package com.example.supplynestinventory.data

import android.content.Context
import com.example.supplynestinventory.model.InventoryItem
import com.example.supplynestinventory.model.CachedBarcodeInfo
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration

object RealmDatabase {
    private var realmInstance: Realm? = null
    
    fun initialize(context: Context) {
        if (realmInstance == null) {
            val config = RealmConfiguration.Builder(
                schema = setOf(InventoryItem::class, CachedBarcodeInfo::class)
            )
                .schemaVersion(5) // Increment when schema changes (color -> colorName + colors)
                .deleteRealmIfMigrationNeeded() // For development - deletes old data on schema change
                .build()
            realmInstance = Realm.open(config)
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

