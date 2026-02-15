package com.example.supplynestinventory.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import com.example.supplynestinventory.BuildConfig
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Network connectivity states
 */
enum class NetworkStatus {
    AVAILABLE,      // Network is available
    UNAVAILABLE,    // Network is not available
    LOSING,         // Network is about to be lost
    LOST            // Network has been lost
}

/**
 * Network connection type
 */
enum class NetworkType {
    WIFI,           // Connected via WiFi
    CELLULAR,       // Connected via cellular data
    ETHERNET,       // Connected via Ethernet
    VPN,            // Connected via VPN
    OTHER,          // Other connection type
    NONE            // No connection
}

/**
 * Network connection details
 */
data class NetworkInfo(
    val status: NetworkStatus,
    val type: NetworkType,
    val isMetered: Boolean = false,
    val linkDownstreamBandwidthKbps: Int = 0,
    val linkUpstreamBandwidthKbps: Int = 0
)

/**
 * Singleton manager for monitoring network connectivity
 */
object NetworkConnectivityManager {
    private const val TAG = "NetworkConnectivity"
    
    /**
     * Check if network is currently available
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnected == true
        }
    }
    
    /**
     * Get current network type
     */
    fun getNetworkType(context: Context): NetworkType {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return NetworkType.NONE
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return NetworkType.NONE
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return NetworkType.NONE
            
            return when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkType.VPN
                else -> NetworkType.OTHER
            }
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo ?: return NetworkType.NONE
            
            @Suppress("DEPRECATION")
            return when (networkInfo.type) {
                ConnectivityManager.TYPE_WIFI -> NetworkType.WIFI
                ConnectivityManager.TYPE_MOBILE -> NetworkType.CELLULAR
                ConnectivityManager.TYPE_ETHERNET -> NetworkType.ETHERNET
                ConnectivityManager.TYPE_VPN -> NetworkType.VPN
                else -> if (networkInfo.isConnected) NetworkType.OTHER else NetworkType.NONE
            }
        }
    }
    
    /**
     * Get detailed network information
     */
    fun getNetworkInfo(context: Context): NetworkInfo {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return NetworkInfo(
                status = NetworkStatus.UNAVAILABLE,
                type = NetworkType.NONE
            )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork
            if (network == null) {
                return NetworkInfo(
                    status = NetworkStatus.UNAVAILABLE,
                    type = NetworkType.NONE
                )
            }
            
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            if (capabilities == null) {
                return NetworkInfo(
                    status = NetworkStatus.UNAVAILABLE,
                    type = NetworkType.NONE
                )
            }
            
            val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isValidated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            
            val status = when {
                hasInternet && isValidated -> NetworkStatus.AVAILABLE
                hasInternet -> NetworkStatus.LOSING
                else -> NetworkStatus.UNAVAILABLE
            }
            
            val type = when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> NetworkType.VPN
                else -> NetworkType.OTHER
            }
            
            val isMetered = !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            
            return NetworkInfo(
                status = status,
                type = type,
                isMetered = isMetered,
                linkDownstreamBandwidthKbps = capabilities.linkDownstreamBandwidthKbps,
                linkUpstreamBandwidthKbps = capabilities.linkUpstreamBandwidthKbps
            )
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            
            if (networkInfo == null || !networkInfo.isConnected) {
                return NetworkInfo(
                    status = NetworkStatus.UNAVAILABLE,
                    type = NetworkType.NONE
                )
            }
            
            @Suppress("DEPRECATION")
            val type = when (networkInfo.type) {
                ConnectivityManager.TYPE_WIFI -> NetworkType.WIFI
                ConnectivityManager.TYPE_MOBILE -> NetworkType.CELLULAR
                ConnectivityManager.TYPE_ETHERNET -> NetworkType.ETHERNET
                ConnectivityManager.TYPE_VPN -> NetworkType.VPN
                else -> NetworkType.OTHER
            }
            
            return NetworkInfo(
                status = NetworkStatus.AVAILABLE,
                type = type,
                isMetered = connectivityManager.isActiveNetworkMetered
            )
        }
    }
    
    /**
     * Observe network connectivity changes as a Flow
     * Emits NetworkInfo whenever the network state changes
     */
    fun observeNetworkConnectivity(context: Context): Flow<NetworkInfo> = callbackFlow {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.d(TAG, "Network available: $network")
                }
                trySend(getNetworkInfo(context))
            }
            
            override fun onLosing(network: Network, maxMsToLive: Int) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.d(TAG, "Network losing: $network, maxMs: $maxMsToLive")
                }
                val currentInfo = getNetworkInfo(context)
                trySend(currentInfo.copy(status = NetworkStatus.LOSING))
            }
            
            override fun onLost(network: Network) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.d(TAG, "Network lost: $network")
                }
                trySend(NetworkInfo(
                    status = NetworkStatus.LOST,
                    type = NetworkType.NONE
                ))
            }
            
            override fun onUnavailable() {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.d(TAG, "Network unavailable")
                }
                trySend(NetworkInfo(
                    status = NetworkStatus.UNAVAILABLE,
                    type = NetworkType.NONE
                ))
            }
            
            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                if (BuildConfig.ENABLE_LOGGING) {
                    Log.d(TAG, "Network capabilities changed: $network")
                }
                trySend(getNetworkInfo(context))
            }
        }
        
        // Register callback
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        
        connectivityManager.registerNetworkCallback(networkRequest, callback)
        
        // Send initial state
        trySend(getNetworkInfo(context))
        
        // Cleanup on close
        awaitClose {
            if (BuildConfig.ENABLE_LOGGING) {
                Log.d(TAG, "Unregistering network callback")
            }
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
    
    /**
     * Simple flow that emits true when network is available, false otherwise
     */
    fun observeNetworkAvailability(context: Context): Flow<Boolean> = callbackFlow {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }
            
            override fun onLost(network: Network) {
                trySend(false)
            }
            
            override fun onUnavailable() {
                trySend(false)
            }
        }
        
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        
        connectivityManager.registerNetworkCallback(networkRequest, callback)
        
        // Send initial state
        trySend(isNetworkAvailable(context))
        
        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
}
