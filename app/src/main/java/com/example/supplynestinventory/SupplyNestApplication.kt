package com.example.supplynestinventory

import android.app.Application
import android.util.Log
import com.example.supplynestinventory.data.InventoryRepository
import com.example.supplynestinventory.data.ProductLookupRepository
import com.example.supplynestinventory.data.RealmDatabase

// Firebase imports - commented out until google-services.json is added
// import com.google.firebase.FirebaseApp
// import com.google.firebase.crashlytics.FirebaseCrashlytics

class SupplyNestApplication : Application() {
    
    companion object {
        private const val TAG = "SupplyNestApplication"
        private lateinit var instance: SupplyNestApplication
        
        /**
         * Get the application instance
         */
        fun getInstance(): SupplyNestApplication = instance
        
        /**
         * Log a non-fatal exception to Crashlytics
         * Use this for caught exceptions that shouldn't crash the app but should be tracked
         * Note: Crashlytics temporarily disabled until google-services.json is added
         */
        fun logException(throwable: Throwable, message: String? = null) {
            if (BuildConfig.ENABLE_LOGGING) {
                Log.e(TAG, message ?: "Non-fatal exception", throwable)
            }
            // Crashlytics disabled - uncomment when google-services.json is added
            // try {
            //     message?.let { FirebaseCrashlytics.getInstance().log(it) }
            //     FirebaseCrashlytics.getInstance().recordException(throwable)
            // } catch (e: Exception) {
            //     if (BuildConfig.ENABLE_LOGGING) {
            //         Log.w(TAG, "Failed to log exception to Crashlytics", e)
            //     }
            // }
        }
        
        /**
         * Log a custom message to Crashlytics
         * This will appear in crash reports to help with debugging
         * Note: Crashlytics temporarily disabled until google-services.json is added
         */
        fun logMessage(message: String) {
            if (BuildConfig.ENABLE_LOGGING) {
                Log.d(TAG, message)
            }
            // Crashlytics disabled - uncomment when google-services.json is added
            // try {
            //     FirebaseCrashlytics.getInstance().log(message)
            // } catch (e: Exception) {
            //     // Crashlytics not initialized, ignore
            // }
        }
        
        /**
         * Set a custom key-value pair for crash reports
         * Useful for tracking app state at time of crash
         * Note: Crashlytics temporarily disabled until google-services.json is added
         */
        fun setCustomKey(key: String, value: String) {
            // Crashlytics disabled - uncomment when google-services.json is added
            // try {
            //     FirebaseCrashlytics.getInstance().setCustomKey(key, value)
            // } catch (e: Exception) {
            //     // Crashlytics not initialized, ignore
            // }
        }
        
        /**
         * Set a custom key-value pair (boolean) for crash reports
         * Note: Crashlytics temporarily disabled until google-services.json is added
         */
        fun setCustomKey(key: String, value: Boolean) {
            // Crashlytics disabled - uncomment when google-services.json is added
            // try {
            //     FirebaseCrashlytics.getInstance().setCustomKey(key, value)
            // } catch (e: Exception) {
            //     // Crashlytics not initialized, ignore
            // }
        }
        
        /**
         * Set a custom key-value pair (int) for crash reports
         * Note: Crashlytics temporarily disabled until google-services.json is added
         */
        fun setCustomKey(key: String, value: Int) {
            // Crashlytics disabled - uncomment when google-services.json is added
            // try {
            //     FirebaseCrashlytics.getInstance().setCustomKey(key, value)
            // } catch (e: Exception) {
            //     // Crashlytics not initialized, ignore
            // }
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Firebase initialization temporarily disabled until google-services.json is added
        // Uncomment the block below when you add google-services.json
        /*
        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this)
            
            // Configure Crashlytics
            val crashlytics = FirebaseCrashlytics.getInstance()
            
            // Enable/disable collection based on build type
            crashlytics.setCrashlyticsCollectionEnabled(!BuildConfig.DEBUG)
            
            if (BuildConfig.ENABLE_LOGGING) {
                Log.d(TAG, "Firebase Crashlytics initialized successfully")
                Log.d(TAG, "Crashlytics collection enabled: ${!BuildConfig.DEBUG}")
            }
            
            // Set app version in custom keys for better crash reports
            crashlytics.setCustomKey("app_version", BuildConfig.VERSION_NAME)
            crashlytics.setCustomKey("version_code", BuildConfig.VERSION_CODE)
            crashlytics.setCustomKey("build_type", if (BuildConfig.DEBUG) "debug" else "release")
            
        } catch (e: Exception) {
            // Firebase not configured, log but continue
            if (BuildConfig.ENABLE_LOGGING) {
                Log.w(TAG, "Failed to initialize Firebase Crashlytics", e)
                Log.w(TAG, "Crash reporting will not be available. See CRASH_REPORTING.md for setup.")
            }
        }
        */
        
        if (BuildConfig.ENABLE_LOGGING) {
            Log.d(TAG, "Firebase Crashlytics temporarily disabled. Add google-services.json to enable.")
        }
        
        // Initialize Realm Database
        RealmDatabase.initialize(this)
    }
    
    val repository by lazy { InventoryRepository(RealmDatabase.getRealm()) }
    val productLookupRepository by lazy { ProductLookupRepository(RealmDatabase.getRealm(), this) }
}

