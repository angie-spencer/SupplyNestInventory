package com.example.supplynestinventory.data

import com.example.supplynestinventory.model.InventoryItem
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import io.realm.kotlin.query.Sort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class SortOption {
    NAME, DATE_ADDED, COLOR_NAME, CATEGORY, SIZE, BRAND, QUANTITY, LOCATION
}

class InventoryRepository(private val realm: Realm) {
    
    fun getAllItems(sortOption: SortOption = SortOption.NAME): Flow<List<InventoryItem>> {
        val query = realm.query<InventoryItem>()
        val sortedQuery = when (sortOption) {
            SortOption.NAME -> query.sort("name", Sort.ASCENDING)
            SortOption.DATE_ADDED -> query.sort("dateAdded", Sort.DESCENDING)
            SortOption.COLOR_NAME -> query.sort("colorName", Sort.ASCENDING)
            SortOption.CATEGORY -> query.sort("category", Sort.ASCENDING)
            SortOption.SIZE -> query.sort("size", Sort.ASCENDING)
            SortOption.BRAND -> query.sort("brand", Sort.ASCENDING)
            SortOption.QUANTITY -> query.sort("quantity", Sort.DESCENDING)
            SortOption.LOCATION -> query.sort("location", Sort.ASCENDING)
        }
        return sortedQuery.asFlow().map { it.list }
    }
    
    fun getItemsByCategory(
        category: String,
        sortOption: SortOption = SortOption.NAME
    ): Flow<List<InventoryItem>> {
        val query = realm.query<InventoryItem>("category == $0", category)
        val sortedQuery = when (sortOption) {
            SortOption.NAME -> query.sort("name", Sort.ASCENDING)
            SortOption.DATE_ADDED -> query.sort("dateAdded", Sort.DESCENDING)
            SortOption.COLOR_NAME -> query.sort("colorName", Sort.ASCENDING)
            SortOption.SIZE -> query.sort("size", Sort.ASCENDING)
            SortOption.CATEGORY -> query.sort("name", Sort.ASCENDING)
            SortOption.BRAND -> query.sort("brand", Sort.ASCENDING)
            SortOption.QUANTITY -> query.sort("quantity", Sort.DESCENDING)
            SortOption.LOCATION -> query.sort("location", Sort.ASCENDING)
        }
        return sortedQuery.asFlow().map { it.list }
    }
    
    fun getItemById(id: Long): InventoryItem? {
        return realm.query<InventoryItem>("id == $0", id).first().find()
    }
    
    fun getItemByBarcode(barcode: String): InventoryItem? {
        return realm.query<InventoryItem>("barcode == $0", barcode).first().find()
    }
    
    suspend fun insertItem(item: InventoryItem): Long {
        return realm.write {
            // Generate new ID if not provided
            val newId = if (item.id == 0L) {
                val maxId = query<InventoryItem>().max("id", Long::class).find() ?: 0L
                maxId + 1
            } else {
                item.id
            }
            
            val newItem = InventoryItem(
                id = newId,
                name = item.name,
                dateAdded = item.dateAdded,
                colorName = item.colorName,
                colors = item.colors,
                category = item.category,
                size = item.size,
                barcode = item.barcode,
                quantity = item.quantity,
                brand = item.brand,
                weight = item.weight,
                fiber = item.fiber,
                yardage = item.yardage,
                dyeLot = item.dyeLot,
                location = item.location,
                notes = item.notes,
                purchasePrice = item.purchasePrice,
                material = item.material,
                additionalInfo = item.additionalInfo
            )
            copyToRealm(newItem).id
        }
    }
    
    suspend fun updateItem(item: InventoryItem) {
        realm.write {
            val existingItem = query<InventoryItem>("id == $0", item.id).first().find()
            existingItem?.let {
                it.name = item.name
                it.dateAdded = item.dateAdded
                it.colorName = item.colorName
                it.colors = item.colors
                it.category = item.category
                it.size = item.size
                it.barcode = item.barcode
                it.quantity = item.quantity
                it.brand = item.brand
                it.weight = item.weight
                it.fiber = item.fiber
                it.yardage = item.yardage
                it.dyeLot = item.dyeLot
                it.location = item.location
                it.notes = item.notes
                it.purchasePrice = item.purchasePrice
                it.material = item.material
                it.additionalInfo = item.additionalInfo
            }
        }
    }
    
    suspend fun deleteItem(item: InventoryItem) {
        realm.write {
            val existingItem = query<InventoryItem>("id == $0", item.id).first().find()
            existingItem?.let { delete(it) }
        }
    }
    
    fun getCategoryCountsFlow(): Flow<List<CategoryCount>> {
        // Observe all items and compute counts reactively
        return realm.query<InventoryItem>().asFlow().map { results ->
            val items = results.list
            val categories = listOf("Yarn", "Hooks", "Needles", "Stitch Markers")
            categories.map { category ->
                CategoryCount(category, items.count { it.category == category })
            }
        }
    }
    
    suspend fun getCategoryCounts(): List<CategoryCount> {
        val categories = listOf("Yarn", "Hooks", "Needles", "Stitch Markers")
        return categories.map { category ->
            val count = realm.query<InventoryItem>("category == $0", category).count().find()
            CategoryCount(category, count.toInt())
        }
    }
    
    suspend fun getCategoryCount(category: String): Int {
        return realm.query<InventoryItem>("category == $0", category).count().find().toInt()
    }
}

data class CategoryCount(
    val category: String,
    val count: Int
)

