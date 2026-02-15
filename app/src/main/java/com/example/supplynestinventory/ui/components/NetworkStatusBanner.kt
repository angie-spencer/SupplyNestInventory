package com.example.supplynestinventory.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.SignalWifiOff
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.supplynestinventory.utils.NetworkConnectivityManager
import com.example.supplynestinventory.utils.NetworkStatus
import com.example.supplynestinventory.utils.NetworkType

/**
 * Observe network connectivity as Compose State
 * Returns true if network is available, false otherwise
 */
@Composable
fun rememberNetworkAvailability(): State<Boolean> {
    val context = LocalContext.current
    return NetworkConnectivityManager.observeNetworkAvailability(context)
        .collectAsStateWithLifecycle(initialValue = NetworkConnectivityManager.isNetworkAvailable(context))
}

/**
 * Observe detailed network information as Compose State
 */
@Composable
fun rememberNetworkInfo() = NetworkConnectivityManager.observeNetworkConnectivity(
    LocalContext.current
).collectAsStateWithLifecycle(
    initialValue = NetworkConnectivityManager.getNetworkInfo(LocalContext.current)
)

/**
 * Display a banner when network is unavailable
 * Automatically shows/hides based on connectivity
 */
@Composable
fun NetworkStatusBanner(
    modifier: Modifier = Modifier,
    showWhenConnected: Boolean = false
) {
    val networkInfo by rememberNetworkInfo()
    val isOffline = networkInfo.status == NetworkStatus.UNAVAILABLE || 
                    networkInfo.status == NetworkStatus.LOST
    
    AnimatedVisibility(
        visible = isOffline || (showWhenConnected && networkInfo.status == NetworkStatus.AVAILABLE),
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier
    ) {
        val backgroundColor = when (networkInfo.status) {
            NetworkStatus.AVAILABLE -> Color(0xFF4CAF50) // Green
            NetworkStatus.LOSING -> Color(0xFFFFA726) // Orange
            else -> Color(0xFFF44336) // Red
        }
        
        val icon = when (networkInfo.type) {
            NetworkType.WIFI -> Icons.Default.WifiOff
            NetworkType.CELLULAR -> Icons.Default.SignalWifiOff
            else -> Icons.Default.CloudOff
        }
        
        val message = when (networkInfo.status) {
            NetworkStatus.AVAILABLE -> "Connected"
            NetworkStatus.LOSING -> "Connection unstable"
            NetworkStatus.LOST -> "Connection lost"
            NetworkStatus.UNAVAILABLE -> "No internet connection"
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Minimal offline indicator (small badge)
 */
@Composable
fun OfflineIndicator(
    modifier: Modifier = Modifier
) {
    val isOnline by rememberNetworkAvailability()
    
    if (!isOnline) {
        Row(
            modifier = modifier
                .background(
                    color = MaterialTheme.colorScheme.error,
                    shape = MaterialTheme.shapes.small
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CloudOff,
                contentDescription = "Offline",
                tint = MaterialTheme.colorScheme.onError,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Offline",
                color = MaterialTheme.colorScheme.onError,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Check if network is available (one-time check)
 */
@Composable
fun isNetworkAvailable(): Boolean {
    val context = LocalContext.current
    return remember { NetworkConnectivityManager.isNetworkAvailable(context) }
}
