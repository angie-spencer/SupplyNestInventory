package com.example.supplynestinventory.data

import android.content.Context
import android.util.Log
import com.example.supplynestinventory.BuildConfig
import com.example.supplynestinventory.api.UpcItemDbClient
import com.example.supplynestinventory.model.CachedBarcodeInfo
import com.example.supplynestinventory.utils.NetworkConnectivityManager
import com.google.gson.Gson
import io.realm.kotlin.Realm
import io.realm.kotlin.ext.query
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException

/**
 * Result of a product lookup operation
 */
sealed class LookupResult {
    data class Success(val productInfo: ProductInfo) : LookupResult()
    data class FromCache(val productInfo: ProductInfo) : LookupResult()
    object NotFound : LookupResult()
    object NoNetwork : LookupResult()
    data class Error(val message: String, val exception: Exception? = null) : LookupResult()
}

data class ProductInfo(
    val name: String,
    val brand: String,
    val description: String?,
    val additionalInfo: String?
)

class ProductLookupRepository(
    private val realm: Realm,
    private val context: Context
) {
    private val TAG = "ProductLookupRepository"
    private val gson = Gson()
    
    companion object {
        private const val MAX_RETRIES = 3
        private const val INITIAL_RETRY_DELAY_MS = 1000L
        private const val CACHE_VALIDITY_DAYS = 30
    }
    
    /**
     * Log only in debug builds
     */
    private fun logDebug(message: String) {
        if (BuildConfig.ENABLE_LOGGING) {
            Log.d(TAG, message)
        }
    }
    
    private fun logWarning(message: String) {
        if (BuildConfig.ENABLE_LOGGING) {
            Log.w(TAG, message)
        }
    }
    
    private fun logError(message: String, throwable: Throwable? = null) {
        if (BuildConfig.ENABLE_LOGGING) {
            if (throwable != null) {
                Log.e(TAG, message, throwable)
            } else {
                Log.e(TAG, message)
            }
        }
    }

    /**
     * Check if cached data is still valid
     */
    private fun isCacheValid(cachedInfo: CachedBarcodeInfo): Boolean {
        val cacheAge = System.currentTimeMillis() - cachedInfo.lookupDate
        val maxAgeMs = CACHE_VALIDITY_DAYS * 24 * 60 * 60 * 1000L
        return cacheAge < maxAgeMs
    }
    
    /**
     * Lookup product by barcode with caching and retry logic
     * Returns LookupResult with detailed status
     */
    suspend fun lookupProductWithStatus(barcode: String): LookupResult {
        // Step 1: Check cache first
        val cachedInfo = realm.query<CachedBarcodeInfo>("barcode == $0", barcode).first().find()
        if (cachedInfo != null && isCacheValid(cachedInfo)) {
            logDebug("Found valid cached data for barcode $barcode")
            val productInfo = ProductInfo(
                name = cachedInfo.productName,
                brand = cachedInfo.brand,
                description = cachedInfo.description,
                additionalInfo = cachedInfo.additionalInfo
            )
            return LookupResult.FromCache(productInfo)
        }
        
        if (cachedInfo != null && !isCacheValid(cachedInfo)) {
            logDebug("Cached data for barcode $barcode is stale, will refresh if network available")
        }

        // Step 2: Check network connectivity before API call
        if (!NetworkConnectivityManager.isNetworkAvailable(context)) {
            logWarning("No network connection available for API lookup")
            
            // If we have stale cached data, return it with a note
            if (cachedInfo != null) {
                logDebug("Using stale cached data for barcode $barcode due to no network")
                val productInfo = ProductInfo(
                    name = cachedInfo.productName,
                    brand = cachedInfo.brand,
                    description = cachedInfo.description,
                    additionalInfo = cachedInfo.additionalInfo
                )
                return LookupResult.FromCache(productInfo)
            }
            
            return LookupResult.NoNetwork
        }

        // Step 3: Network available, try API lookup with retry
        logDebug("Barcode $barcode not in cache or stale, calling API")
        return lookupWithRetry(barcode)
    }
    
    /**
     * Lookup product by barcode with caching and retry logic
     * Legacy method for backward compatibility - returns ProductInfo or null
     * 
     * @deprecated Use lookupProductWithStatus() for detailed result information
     */
    suspend fun lookupProduct(barcode: String): ProductInfo? {
        return when (val result = lookupProductWithStatus(barcode)) {
            is LookupResult.Success -> result.productInfo
            is LookupResult.FromCache -> result.productInfo
            is LookupResult.NotFound -> null
            is LookupResult.NoNetwork -> null
            is LookupResult.Error -> null
        }
    }
    
    /**
     * Perform API lookup with exponential backoff retry
     */
    private suspend fun lookupWithRetry(barcode: String): LookupResult {
        var lastException: Exception? = null
        
        repeat(MAX_RETRIES) { attempt ->
            try {
                val response = UpcItemDbClient.service.lookupBarcode(barcode)
                
                // Check if we got valid results
                if (response.items.isNullOrEmpty()) {
                    logDebug("API returned no items for barcode $barcode")
                    return LookupResult.NotFound
                }

                val firstItem = response.items.first()
                
                // Ensure we have at least a title
                if (firstItem.title.isNullOrBlank()) {
                    logDebug("API returned item without title for barcode $barcode")
                    return LookupResult.NotFound
                }

                // Extract and process the product data
                val productInfo = processAndCacheProduct(barcode, firstItem)
                return LookupResult.Success(productInfo)
                
            } catch (e: HttpException) {
                lastException = e
                when (e.code()) {
                    404 -> {
                        // Product not found - don't retry
                        logDebug("Barcode $barcode not found in API (404)")
                        return LookupResult.NotFound
                    }
                    429 -> {
                        // Rate limit - retry with backoff
                        logWarning("API rate limit exceeded (429), attempt ${attempt + 1}/$MAX_RETRIES")
                        if (attempt < MAX_RETRIES - 1) {
                            val delayMs = INITIAL_RETRY_DELAY_MS * (1 shl attempt) // Exponential backoff
                            delay(delayMs)
                            // Continue to next retry
                        }
                    }
                    401, 403 -> {
                        // Authentication error - don't retry
                        logError("API authentication failed (${e.code()}). Check your API key.", e)
                        return LookupResult.Error("API authentication failed. Check your API key.", e)
                    }
                    500, 502, 503, 504 -> {
                        // Server error - retry
                        logWarning("API server error (${e.code()}), attempt ${attempt + 1}/$MAX_RETRIES")
                        if (attempt < MAX_RETRIES - 1) {
                            val delayMs = INITIAL_RETRY_DELAY_MS * (1 shl attempt)
                            delay(delayMs)
                        }
                    }
                    else -> {
                        logError("HTTP error ${e.code()} for barcode $barcode", e)
                        return LookupResult.Error("HTTP error ${e.code()}", e)
                    }
                }
            } catch (e: IOException) {
                lastException = e
                // Network error - check if network is still available
                if (!NetworkConnectivityManager.isNetworkAvailable(context)) {
                    logWarning("Network became unavailable during API call")
                    return LookupResult.NoNetwork
                }
                // Network available but connection failed - retry
                logWarning("Network error for barcode $barcode, attempt ${attempt + 1}/$MAX_RETRIES")
                if (attempt < MAX_RETRIES - 1) {
                    val delayMs = INITIAL_RETRY_DELAY_MS * (1 shl attempt)
                    delay(delayMs)
                }
            } catch (e: Exception) {
                lastException = e
                logError("Unexpected error looking up barcode $barcode", e)
                return LookupResult.Error("Unexpected error: ${e.message}", e)
            }
        }
        
        // All retries exhausted
        logError("Failed to lookup barcode $barcode after $MAX_RETRIES attempts", lastException)
        return LookupResult.Error(
            "Failed after $MAX_RETRIES attempts",
            lastException as? Exception
        )
    }
    
    /**
     * Process API response and cache the product data
     */
    private suspend fun processAndCacheProduct(barcode: String, item: com.example.supplynestinventory.api.UpcItem): ProductInfo {
        // Extract mapped and additional fields
        val productName = item.title ?: ""
        val brand = item.brand ?: ""
        val description = item.description?.take(500) // Truncate to 500 chars
        
        // Build map of additional fields (non-null, non-empty values not already mapped)
        val additionalFields = mutableMapOf<String, Any>()
        
        item.ean?.let { if (it.isNotBlank()) additionalFields["ean"] = it }
        item.upc?.let { if (it.isNotBlank()) additionalFields["upc"] = it }
        item.gtin?.let { if (it.isNotBlank()) additionalFields["gtin"] = it }
        item.elid?.let { if (it.isNotBlank()) additionalFields["elid"] = it }
        item.model?.let { if (it.isNotBlank()) additionalFields["model"] = it }
        item.color?.let { if (it.isNotBlank()) additionalFields["color"] = it }
        item.size?.let { if (it.isNotBlank()) additionalFields["size"] = it }
        item.dimension?.let { if (it.isNotBlank()) additionalFields["dimension"] = it }
        item.weight?.let { if (it.isNotBlank()) additionalFields["weight"] = it }
        item.category?.let { if (it.isNotBlank()) additionalFields["category"] = it }
        item.currency?.let { if (it.isNotBlank()) additionalFields["currency"] = it }
        item.lowestRecordedPrice?.let { additionalFields["lowest_recorded_price"] = it }
        item.highestRecordedPrice?.let { additionalFields["highest_recorded_price"] = it }
        item.asin?.let { if (it.isNotBlank()) additionalFields["asin"] = it }
        item.parentCategory?.let { if (it.isNotBlank()) additionalFields["parent_category"] = it }
        item.subCategory?.let { if (it.isNotBlank()) additionalFields["sub_category"] = it }
        item.cpid?.let { if (it.isNotBlank()) additionalFields["cpid"] = it }
        item.manufacturer?.let { if (it.isNotBlank()) additionalFields["manufacturer"] = it }
        item.ageGroup?.let { if (it.isNotBlank()) additionalFields["age_group"] = it }
        item.ingredients?.let { if (it.isNotBlank()) additionalFields["ingredients"] = it }
        item.nutritionFacts?.let { if (it.isNotBlank()) additionalFields["nutrition_facts"] = it }
        item.energyEfficiencyClass?.let { if (it.isNotBlank()) additionalFields["energy_efficiency_class"] = it }
        item.colorCategory?.let { if (it.isNotBlank()) additionalFields["color_category"] = it }
        item.material?.let { if (it.isNotBlank()) additionalFields["material"] = it }
        item.pattern?.let { if (it.isNotBlank()) additionalFields["pattern"] = it }
        
        if (!item.images.isNullOrEmpty()) {
            additionalFields["images"] = item.images
        }
        
        // Serialize additional fields to JSON
        val additionalInfoJson = if (additionalFields.isNotEmpty()) {
            gson.toJson(additionalFields)
        } else {
            null
        }

        // Save to cache (or update if stale)
        realm.write {
            // Delete old cache entry if exists
            val existing = query<CachedBarcodeInfo>("barcode == $0", barcode).first().find()
            if (existing != null) {
                delete(existing)
            }
            
            // Create new cache entry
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

        logDebug("Successfully cached barcode $barcode with ${additionalFields.size} additional fields")

        // Return product info
        return ProductInfo(
            name = productName,
            brand = brand,
            description = description,
            additionalInfo = additionalInfoJson
        )
    }
}

