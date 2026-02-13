package com.example.supplynestinventory.api

import com.example.supplynestinventory.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object UpcItemDbClient {
    private const val HEADER_USER_KEY = "user_key"
    private const val HEADER_KEY_TYPE = "key_type"
    
    /**
     * Interceptor to add API key to requests
     */
    private val apiKeyInterceptor = Interceptor { chain ->
        val original = chain.request()
        
        // Only add API key if it's configured
        val request = if (BuildConfig.UPC_API_KEY.isNotEmpty()) {
            original.newBuilder()
                .header(HEADER_USER_KEY, BuildConfig.UPC_API_KEY)
                .header(HEADER_KEY_TYPE, "3scale")
                .build()
        } else {
            original
        }
        
        chain.proceed(request)
    }
    
    /**
     * Logging interceptor - only enabled in debug builds
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.ENABLE_LOGGING) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    /**
     * OkHttp client with production-ready configuration
     */
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor)
        .apply {
            // Only add logging in debug builds
            if (BuildConfig.ENABLE_LOGGING) {
                addInterceptor(loggingInterceptor)
            }
        }
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    /**
     * Retrofit instance for UPCitemdb API
     */
    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.UPC_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val service: UpcItemDbService = retrofit.create(UpcItemDbService::class.java)
}

