package com.example.supplynestinventory.data

import android.util.Log
import com.example.supplynestinventory.api.UpcItemDbClient
import com.example.supplynestinventory.model.CachedBarcodeInfo
import com.google.gson.Gson
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import retrofit2.HttpException
import java.io.IOException

data class ProductInfo(
    val name: String,
    val brand: String,
    val description: String?,
    val additionalInfo: String?
)

class ProductLookupRepository(private val realm: Realm) {
    private val TAG = "ProductLookupRepository"
    private val gson = Gson()

    suspend fun lookupProduct(barcode: String): ProductInfo? {
        // Step 1: Check cache first
        val cachedInfo = realm.query<CachedBarcodeInfo>("barcode == $0", barcode).first().find()
        if (cachedInfo != null) {
            Log.d(TAG, "Found barcode $barcode in cache")
            return ProductInfo(
                name = cachedInfo.productName,
                brand = cachedInfo.brand,
                description = cachedInfo.description,
                additionalInfo = cachedInfo.additionalInfo
            )
        }

        // Step 2: Not in cache, try API lookup
        Log.d(TAG, "Barcode $barcode not in cache, calling API")
        return try {
            val response = UpcItemDbClient.service.lookupBarcode(barcode)
            
            // Check if we got valid results
            if (response.items.isNullOrEmpty()) {
                Log.d(TAG, "API returned no items for barcode $barcode")
                return null
            }

            val firstItem = response.items.first()
            
            // Ensure we have at least a title
            if (firstItem.title.isNullOrBlank()) {
                Log.d(TAG, "API returned item without title for barcode $barcode")
                return null
            }

            // Step 3: Extract mapped and additional fields
            val productName = firstItem.title
            val brand = firstItem.brand ?: ""
            val description = firstItem.description?.take(500) // Truncate to 500 chars
            
            // Build map of additional fields (non-null, non-empty values not already mapped)
            val additionalFields = mutableMapOf<String, Any>()
            
            firstItem.ean?.let { if (it.isNotBlank()) additionalFields["ean"] = it }
            firstItem.upc?.let { if (it.isNotBlank()) additionalFields["upc"] = it }
            firstItem.gtin?.let { if (it.isNotBlank()) additionalFields["gtin"] = it }
            firstItem.elid?.let { if (it.isNotBlank()) additionalFields["elid"] = it }
            firstItem.model?.let { if (it.isNotBlank()) additionalFields["model"] = it }
            firstItem.color?.let { if (it.isNotBlank()) additionalFields["color"] = it }
            firstItem.size?.let { if (it.isNotBlank()) additionalFields["size"] = it }
            firstItem.dimension?.let { if (it.isNotBlank()) additionalFields["dimension"] = it }
            firstItem.weight?.let { if (it.isNotBlank()) additionalFields["weight"] = it }
            firstItem.category?.let { if (it.isNotBlank()) additionalFields["category"] = it }
            firstItem.currency?.let { if (it.isNotBlank()) additionalFields["currency"] = it }
            firstItem.lowestRecordedPrice?.let { additionalFields["lowest_recorded_price"] = it }
            firstItem.highestRecordedPrice?.let { additionalFields["highest_recorded_price"] = it }
            firstItem.asin?.let { if (it.isNotBlank()) additionalFields["asin"] = it }
            firstItem.parentCategory?.let { if (it.isNotBlank()) additionalFields["parent_category"] = it }
            firstItem.subCategory?.let { if (it.isNotBlank()) additionalFields["sub_category"] = it }
            firstItem.cpid?.let { if (it.isNotBlank()) additionalFields["cpid"] = it }
            firstItem.manufacturer?.let { if (it.isNotBlank()) additionalFields["manufacturer"] = it }
            firstItem.ageGroup?.let { if (it.isNotBlank()) additionalFields["age_group"] = it }
            firstItem.ingredients?.let { if (it.isNotBlank()) additionalFields["ingredients"] = it }
            firstItem.nutritionFacts?.let { if (it.isNotBlank()) additionalFields["nutrition_facts"] = it }
            firstItem.energyEfficiencyClass?.let { if (it.isNotBlank()) additionalFields["energy_efficiency_class"] = it }
            firstItem.colorCategory?.let { if (it.isNotBlank()) additionalFields["color_category"] = it }
            firstItem.material?.let { if (it.isNotBlank()) additionalFields["material"] = it }
            firstItem.pattern?.let { if (it.isNotBlank()) additionalFields["pattern"] = it }
            
            if (!firstItem.images.isNullOrEmpty()) {
                additionalFields["images"] = firstItem.images
            }
            
            // Serialize additional fields to JSON
            val additionalInfoJson = if (additionalFields.isNotEmpty()) {
                gson.toJson(additionalFields)
            } else {
                null
            }

            // Step 4: Save to cache
            realm.write {
                val cachedItem = CachedBarcodeInfo(
                    barcode = barcode,
                    productName = productName,
                    brand = brand,
                    description = description,
                    lookupDate = System.currentTimeMillis(),
                    source = "upcitemdb",
                    additionalInfo = additionalInfoJson
                )
                copyToRealm(cachedItem)
            }

            Log.d(TAG, "Successfully cached barcode $barcode with ${additionalFields.size} additional fields")

            // Step 5: Return product info
            ProductInfo(
                name = productName,
                brand = brand,
                description = description,
                additionalInfo = additionalInfoJson
            )

        } catch (e: HttpException) {
            when (e.code()) {
                404 -> {
                    Log.d(TAG, "Barcode $barcode not found in API (404)")
                }
                429 -> {
                    Log.w(TAG, "API rate limit exceeded (429)")
                }
                else -> {
                    Log.e(TAG, "HTTP error ${e.code()} for barcode $barcode", e)
                }
            }
            null
        } catch (e: IOException) {
            Log.e(TAG, "Network error looking up barcode $barcode", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error looking up barcode $barcode", e)
            null
        }
    }
}

