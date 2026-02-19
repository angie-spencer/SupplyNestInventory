package com.example.supplynestinventory

import android.app.Application
import android.util.Log
import com.example.supplynestinventory.data.InventoryRepository
import com.example.supplynestinventory.data.ProductLookupRepository
import com.example.supplynestinventory.data.RealmDatabase
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics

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
         */
        fun logException(throwable: Throwable, message: String? = null) {
            if (BuildConfig.ENABLE_LOGGING) {
                Log.e(TAG, message ?: "Non-fatal exception", throwable)
            }
            try {
                message?.let { FirebaseCrashlytics.getInstance().log(it) }
                FirebaseCrashlytics.getInstance().recordException(throwable)
            } catch (e: Exception) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.w(TAG, "Failed to log exception to Crashlytics", e)
                }
            }
        }
        
        /**
         * Log a custom message to Crashlytics
         * This will appear in crash reports to help with debugging
         */
        fun logMessage(message: String) {
            if (BuildConfig.ENABLE_LOGGING) {
                Log.d(TAG, message)
            }
            try {
                FirebaseCrashlytics.getInstance().log(message)
            } catch (e: Exception) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.v(TAG, "Crashlytics unavailable, message not logged to remote: $message", e)
                }
            }
        }
        
        /**
         * Set a custom key-value pair for crash reports
         * Useful for tracking app state at time of crash
         */
        fun setCustomKey(key: String, value: String) {
            try {
                FirebaseCrashlytics.getInstance().setCustomKey(key, value)
            } catch (e: Exception) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.v(TAG, "Crashlytics unavailable, custom key not set: $key=$value", e)
                }
            }
        }
        
        /**
         * Set a custom key-value pair (boolean) for crash reports
         */
        fun setCustomKey(key: String, value: Boolean) {
            try {
                FirebaseCrashlytics.getInstance().setCustomKey(key, value)
            } catch (e: Exception) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.v(TAG, "Crashlytics unavailable, custom key not set: $key=$value", e)
                }
            }
        }
        
        /**
         * Set a custom key-value pair (int) for crash reports
         */
        fun setCustomKey(key: String, value: Int) {
            try {
                FirebaseCrashlytics.getInstance().setCustomKey(key, value)
            } catch (e: Exception) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.v(TAG, "Crashlytics unavailable, custom key not set: $key=$value", e)
                }
            }
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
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
        
        // Initialize Realm Database
        RealmDatabase.initialize(this)
    }
    
    val repository by lazy { InventoryRepository(RealmDatabase.getRealm()) }
    val productLookupRepository by lazy { ProductLookupRepository(RealmDatabase.getRealm(), this) }
}

