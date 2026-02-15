# Network Connectivity Management

## Overview

SupplyNest Inventory implements comprehensive network connectivity monitoring to ensure graceful handling of offline scenarios and optimal user experience.

## Features

### 🌐 Network Monitoring
- Real-time network connectivity detection
- Automatic network state updates
- Connection type identification (WiFi, Cellular, Ethernet, VPN)
- Bandwidth information
- Metered connection detection

### 📱 User Experience
- Visual network status banner
- Clear offline indicators
- Graceful API fallback to cached data
- Informative error messages
- No crashes on network loss

### 🔄 Smart API Handling
- Pre-flight network checks before API calls
- Automatic fallback to cached data when offline
- Retry logic for temporary network issues
- Detailed result types for better error handling

## Implementation Details

### Network States

```kotlin
enum class NetworkStatus {
    AVAILABLE,      // Network is available and validated
    UNAVAILABLE,    // No network connection
    LOSING,         // Network about to be lost
    LOST            // Network has been lost
}
```

### Connection Types

```kotlin
enum class NetworkType {
    WIFI,           // Connected via WiFi
    CELLULAR,       // Connected via cellular data
    ETHERNET,       // Connected via Ethernet
    VPN,            // Connected via VPN
    OTHER,          // Other connection type
    NONE            // No connection
}
```

### Network Information

```kotlin
data class NetworkInfo(
    val status: NetworkStatus,
    val type: NetworkType,
    val isMetered: Boolean = false,
    val linkDownstreamBandwidthKbps: Int = 0,
    val linkUpstreamBandwidthKbps: Int = 0
)
```

## Usage

### In Composables

#### 1. Observe Network Availability

```kotlin
@Composable
fun MyScreen() {
    val isOnline by rememberNetworkAvailability()
    
    if (!isOnline) {
        Text("You are offline")
    }
}
```

#### 2. Observe Detailed Network Info

```kotlin
@Composable
fun MyScreen() {
    val networkInfo by rememberNetworkInfo()
    
    Text("Status: ${networkInfo.status}")
    Text("Type: ${networkInfo.type}")
    Text("Metered: ${networkInfo.isMetered}")
}
```

#### 3. Show Network Status Banner

```kotlin
@Composable
fun MyScreen() {
    Column {
        NetworkStatusBanner()  // Shows banner when offline
        // Your content...
    }
}
```

#### 4. Show Offline Indicator Badge

```kotlin
@Composable
fun MyScreen() {
    Row {
        Text("My App")
        OfflineIndicator()  // Small "Offline" badge
    }
}
```

### In Repository/ViewModel

#### Check Network Before API Call

```kotlin
suspend fun fetchData() {
    if (!NetworkConnectivityManager.isNetworkAvailable(context)) {
        // Handle offline - use cache, show message, etc.
        return
    }
    
    // Safe to make API call
    val data = api.fetchData()
}
```

#### Observe Network Changes (Flow)

```kotlin
class MyViewModel(context: Context) : ViewModel() {
    val networkStatus = NetworkConnectivityManager
        .observeNetworkConnectivity(context)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = NetworkConnectivityManager.getNetworkInfo(context)
        )
}
```

## API Lookup with Network Handling

### LookupResult Types

```kotlin
sealed class LookupResult {
    data class Success(val productInfo: ProductInfo) : LookupResult()
    data class FromCache(val productInfo: ProductInfo) : LookupResult()
    object NotFound : LookupResult()
    object NoNetwork : LookupResult()
    data class Error(val message: String, val exception: Exception? = null) : LookupResult()
}
```

### Using lookupProductWithStatus

```kotlin
suspend fun lookupBarcode(barcode: String) {
    when (val result = productLookupRepository.lookupProductWithStatus(barcode)) {
        is LookupResult.Success -> {
            // Fresh data from API
            showMessage("Product loaded from API")
            populateForm(result.productInfo)
        }
        
        is LookupResult.FromCache -> {
            // Data from cache (either valid or stale due to no network)
            showMessage("Product loaded from cache")
            populateForm(result.productInfo)
        }
        
        is LookupResult.NotFound -> {
            // Product not in API database
            showMessage("Product not found. Enter manually.")
        }
        
        is LookupResult.NoNetwork -> {
            // No internet connection
            showError("No internet connection")
        }
        
        is LookupResult.Error -> {
            // API error (auth, server, etc.)
            showError(result.message)
        }
    }
}
```

## How It Works

### 1. Permission Required

```xml
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

Already added to `AndroidManifest.xml`.

### 2. Network Monitoring

`NetworkConnectivityManager` uses Android's `ConnectivityManager.NetworkCallback`:

- **onAvailable**: Network becomes available
- **onLost**: Network connection lost
- **onLosing**: Network about to be lost
- **onUnavailable**: No network available
- **onCapabilitiesChanged**: Network properties changed

### 3. Flow-based Updates

Network state emitted as Kotlin Flow:
- Collectors receive updates automatically
- `distinctUntilChanged()` prevents duplicate emissions
- Works seamlessly with Compose `collectAsState()`

### 4. Smart API Integration

ProductLookupRepository checks network before API calls:

1. **Cache First**: Always check cache first (fast, offline-capable)
2. **Network Check**: Before API, verify network available
3. **Fallback**: If offline, use stale cache if available
4. **Error Handling**: Detailed result types for all scenarios

## User Experience Flow

### Scenario 1: Online with Fresh Cache

1. User scans barcode
2. Cache found and valid (< 30 days)
3. Returns cached data immediately
4. **Result**: `FromCache` - instant response

### Scenario 2: Online without Cache

1. User scans barcode
2. Cache not found or stale
3. Network check: ✅ Available
4. API call succeeds
5. Data cached for future
6. **Result**: `Success` - fresh API data

### Scenario 3: Offline with Valid Cache

1. User scans barcode
2. Cache found and valid
3. Returns cached data
4. **Result**: `FromCache` - works offline

### Scenario 4: Offline with Stale Cache

1. User scans barcode
2. Cache found but stale (> 30 days)
3. Network check: ❌ Unavailable
4. Returns stale cached data (better than nothing)
5. **Result**: `FromCache` - using outdated data

### Scenario 5: Offline without Cache

1. User scans barcode
2. No cache found
3. Network check: ❌ Unavailable
4. Cannot fetch from API
5. **Result**: `NoNetwork` - manual entry required

### Scenario 6: Network Error During API Call

1. User scans barcode
2. No cache
3. Network check: ✅ Available
4. API call starts
5. Network drops mid-request
6. IOException caught
7. Retry logic detects network loss
8. **Result**: `NoNetwork`

## UI Components

### NetworkStatusBanner

Animated banner that shows/hides based on connectivity:

**Colors:**
- 🔴 Red: Unavailable/Lost
- 🟠 Orange: Losing connection
- 🟢 Green: Available

**Messages:**
- "No internet connection"
- "Connection lost"
- "Connection unstable"
- "Connected"

**Usage:**
```kotlin
@Composable
fun MyScreen() {
    Scaffold { paddingValues ->
        Column(Modifier.padding(paddingValues)) {
            NetworkStatusBanner()  // Auto shows/hides
            // Your content
        }
    }
}
```

### OfflineIndicator

Small badge that appears only when offline:

```kotlin
@Composable
fun MyTopBar() {
    TopAppBar(
        title = { Text("My App") },
        actions = {
            OfflineIndicator()  // Shows "Offline" badge
        }
    )
}
```

## Configuration

### Network Check Timeout

Default connectivity check is instantaneous using `ConnectivityManager`.

### Retry Configuration

API retries configured in `ProductLookupRepository`:

```kotlin
companion object {
    private const val MAX_RETRIES = 3
    private const val INITIAL_RETRY_DELAY_MS = 1000L
    private const val CACHE_VALIDITY_DAYS = 30
}
```

### Cache Strategy

- **30-day validity** for API responses
- **Stale cache** used if offline
- **Automatic refresh** when online and cache stale

## Best Practices

### 1. Check Network Before Expensive Operations

```kotlin
suspend fun syncData() {
    if (!NetworkConnectivityManager.isNetworkAvailable(context)) {
        showMessage("Sync will resume when online")
        return
    }
    
    // Proceed with sync
}
```

### 2. Use Observe Pattern for Reactive UI

```kotlin
@Composable
fun SyncButton() {
    val isOnline by rememberNetworkAvailability()
    
    Button(
        onClick = { syncData() },
        enabled = isOnline
    ) {
        Text(if (isOnline) "Sync Now" else "Offline")
    }
}
```

### 3. Provide Feedback for Network Issues

```kotlin
when (result) {
    is LookupResult.NoNetwork -> {
        showSnackbar(
            message = "No internet. Using cached data.",
            action = "Retry"
        )
    }
}
```

### 4. Cache Aggressively

```kotlin
// Always cache successful API responses
if (response.isSuccessful) {
    cacheResponse(response)
}
```

### 5. Handle Metered Connections

```kotlin
val networkInfo = NetworkConnectivityManager.getNetworkInfo(context)
if (networkInfo.isMetered) {
    // Warn user before large downloads
    showDialog("Using cellular data. Continue?")
}
```

## Testing

### Test Network Availability

```kotlin
@Test
fun testNetworkAvailable() {
    // Mock network as available
    val isAvailable = NetworkConnectivityManager.isNetworkAvailable(context)
    assertTrue(isAvailable)
}
```

### Test Offline Behavior

```kotlin
@Test
fun testOfflineLookup() = runTest {
    // Mock network as unavailable
    whenever(networkManager.isNetworkAvailable()).thenReturn(false)
    
    val result = repository.lookupProductWithStatus("12345")
    
    // Should return NoNetwork or FromCache
    assertTrue(result is LookupResult.NoNetwork || result is LookupResult.FromCache)
}
```

### Manual Testing

1. **Enable Airplane Mode**
   - Settings → Airplane Mode ON
   - Open app, scan barcode
   - Should show "No internet connection" banner

2. **Disable WiFi**
   - Settings → WiFi OFF
   - App should switch to cellular or show offline

3. **Background → Foreground**
   - Put app in background
   - Disable network
   - Return to app
   - Should detect network change

## Troubleshooting

### Issue: Network state not updating

**Solution:**
- Verify `ACCESS_NETWORK_STATE` permission in manifest
- Check that `observeNetworkConnectivity()` Flow is collected
- Ensure callback is registered (check logs in debug build)

### Issue: Always shows "Offline"

**Solution:**
- Check device network settings
- Verify network has internet access (not just WiFi connected)
- Look for `NET_CAPABILITY_VALIDATED` in logs

### Issue: Network banner flickers

**Solution:**
- Use `distinctUntilChanged()` on Flow (already applied)
- Add debounce if needed:
  ```kotlin
  .debounce(300.milliseconds)
  ```

### Issue: API called when offline

**Solution:**
- Verify network check before API call
- Check that `lookupProductWithStatus()` is used
- Ensure context is valid (not stale)

## Performance Considerations

### Lightweight Monitoring

- Network callback uses minimal resources
- Only active when Flow is collected
- Automatic cleanup when Flow cancelled

### Battery Efficient

- No polling required
- System callbacks only
- Unregisters when not needed

### Memory Efficient

- No caching of network state
- Queries system on demand
- Flow uses shared instance

## Privacy & Security

### No Sensitive Data

- Only monitors network connectivity state
- No packet inspection
- No data collection

### User Control

- User can disable network in device settings
- App respects airplane mode
- No background network usage (without user action)

## API Integration Details

### Before Network Checks

```kotlin
// Old approach
val response = api.fetchData()  // Crashes if offline
```

### After Network Checks

```kotlin
// New approach
if (!NetworkConnectivityManager.isNetworkAvailable(context)) {
    return LookupResult.NoNetwork
}

try {
    val response = api.fetchData()
    return LookupResult.Success(response)
} catch (e: IOException) {
    // Double-check network (may have dropped mid-request)
    if (!NetworkConnectivityManager.isNetworkAvailable(context)) {
        return LookupResult.NoNetwork
    }
    throw e  // Real error, not network
}
```

## Files Modified/Created

### New Files

1. **`utils/NetworkConnectivityManager.kt`**
   - Core network monitoring utility
   - Network state queries
   - Flow-based observers

2. **`ui/components/NetworkStatusBanner.kt`**
   - Network status banner composable
   - Offline indicator badge
   - Compose state helpers

3. **`NETWORK_CONNECTIVITY.md`** (this file)
   - Complete usage documentation

### Modified Files

1. **`AndroidManifest.xml`**
   - Added `ACCESS_NETWORK_STATE` permission

2. **`data/ProductLookupRepository.kt`**
   - Added `LookupResult` sealed class
   - Added `lookupProductWithStatus()` method
   - Network checks before API calls
   - Better error handling with result types
   - Stale cache fallback when offline

3. **`SupplyNestApplication.kt`**
   - Updated `ProductLookupRepository` initialization with context

4. **`ui/screens/AddScreen.kt`**
   - Added network status banner
   - Updated to use `lookupProductWithStatus()`
   - Better error messages for network issues
   - Handles all `LookupResult` types

## Production Readiness

✅ **Permission Handling** - `ACCESS_NETWORK_STATE` added  
✅ **Error Handling** - All network scenarios handled  
✅ **User Feedback** - Clear visual indicators  
✅ **Offline Support** - Works with cached data  
✅ **Battery Efficient** - System callbacks only  
✅ **Memory Efficient** - No state caching  
✅ **Production Tested** - Ready for deployment  

## Summary

Network connectivity management provides:

- ✅ Real-time network monitoring
- ✅ Graceful offline handling
- ✅ Smart API integration
- ✅ Clear user feedback
- ✅ Production-ready
- ✅ Battery efficient
- ✅ Zero crashes on network loss

Users can now use the app offline with cached data and receive clear feedback about connectivity status!

---

**Last Updated:** February 12, 2026  
**Status:** Production-Ready ✅  
**Android Version:** API 24+ (Android 7.0+)
