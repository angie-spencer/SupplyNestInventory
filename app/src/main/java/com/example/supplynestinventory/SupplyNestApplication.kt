package com.example.supplynestinventory

import android.app.Application
import com.example.supplynestinventory.data.InventoryRepository
import com.example.supplynestinventory.data.ProductLookupRepository
import com.example.supplynestinventory.data.RealmDatabase

class SupplyNestApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RealmDatabase.initialize(this)
    }
    
    val repository by lazy { InventoryRepository(RealmDatabase.getRealm()) }
    val productLookupRepository by lazy { ProductLookupRepository(RealmDatabase.getRealm()) }
}

