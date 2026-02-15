# Camera Permission Handling

## Overview

SupplyNest Inventory implements robust runtime camera permission handling to ensure a smooth user experience when scanning barcodes. The implementation handles all permission states including permanent denial scenarios.

## Implementation Details

### Permission States

The camera permission system recognizes three distinct states:

1. **GRANTED** - User has granted camera permission, camera preview is active
2. **DENIED** - User denied permission but can be asked again
3. **PERMANENTLY_DENIED** - User selected "Don't ask again" or denied permission multiple times

### User Experience Flow

#### First-Time Users
1. User taps the camera scan button on Add Screen
2. Permission dialog appears automatically
3. If granted → Camera preview opens immediately
4. If denied → Shows rationale screen with "Grant Permission" button

#### Subsequent Denials
1. Shows clear explanation of why camera is needed
2. "Grant Camera Permission" button to retry
3. "Cancel" button to dismiss

#### Permanent Denial ("Don't Ask Again")
1. Detects that permission cannot be requested again
2. Shows "Open Settings" button with deeplink to app settings
3. Provides step-by-step instructions:
   - Tap "Open Settings"
   - Go to Permissions
   - Enable Camera
4. User returns to app after enabling permission

### Key Features

✅ **Automatic Permission Request** - Requests permission immediately on first camera access  
✅ **Clear Rationale** - Explains why camera access is needed for inventory management  
✅ **Smart Detection** - Distinguishes between "denied" and "permanently denied" states  
✅ **Settings Deeplink** - Direct navigation to app settings when permanently denied  
✅ **Material 3 UI** - Beautiful, accessible interface matching app design  
✅ **Helpful Instructions** - Step-by-step guide for enabling permissions in settings  
✅ **Graceful Cancellation** - Users can dismiss scanner at any permission state  

## Technical Implementation

### Core Components

#### BarcodeScanner.kt
Primary composable handling camera permissions and barcode scanning.

**Permission Detection:**
```kotlin
// Check if permission is granted
val currentPermission = ContextCompat.checkSelfPermission(
    context,
    Manifest.permission.CAMERA
)

// Detect permanent denial
val canShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(
    activity,
    Manifest.permission.CAMERA
)
```

**State Management:**
- Uses `PermissionState` enum for clear state tracking
- Leverages `rememberLauncherForActivityResult` for permission requests
- Handles permission responses with proper state transitions

**Settings Deeplink:**
```kotlin
val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
    data = Uri.fromParts("package", context.packageName, null)
}
context.startActivity(intent)
```

### UI Components

#### CameraPreviewWithOverlay
Shows live camera preview with scanning guide:
- Translucent scanning frame
- Instruction text ("Position barcode within frame")
- Close button in top-right corner

#### PermissionDeniedContent
Displays permission request/settings UI:
- Large icon (Camera or Settings)
- Clear title and description
- Primary action button (Grant Permission or Open Settings)
- Cancel button for dismissal
- Step-by-step instructions for permanent denial

## Android Manifest

Camera permission is declared in `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera" android:required="false" />
<uses-feature android:name="android.hardware.camera.autofocus" android:required="false" />
```

**Note:** Camera features are marked as `required="false"` to allow app installation on devices without cameras (though camera scanning won't be available).

## Testing Scenarios

### Test Case 1: First-Time Permission
1. Fresh app install
2. Navigate to Add Screen
3. Tap camera scan button
4. **Expected:** System permission dialog appears
5. Grant permission
6. **Expected:** Camera preview opens immediately

### Test Case 2: Permission Denial (Can Ask Again)
1. Navigate to Add Screen
2. Tap camera scan button
3. Deny permission
4. **Expected:** Rationale screen appears with camera icon
5. Tap "Grant Camera Permission"
6. **Expected:** System dialog appears again

### Test Case 3: Permanent Denial
1. Navigate to Add Screen
2. Tap camera scan button
3. Deny permission and select "Don't ask again"
4. **Expected:** Settings deeplink screen appears
5. Tap "Open Settings"
6. **Expected:** Redirects to app settings page
7. Enable camera permission
8. Return to app
9. Tap camera scan button
10. **Expected:** Camera preview opens

### Test Case 4: Permission Revocation
1. Camera working normally
2. Go to device Settings → Apps → SupplyNest → Permissions
3. Disable camera permission
4. Return to app
5. Tap camera scan button
6. **Expected:** Shows rationale screen (can ask again)

### Test Case 5: Cancellation
1. At any permission screen, tap "Cancel"
2. **Expected:** Returns to Add Screen without errors

## User Benefits

### Clarity
- Users understand why camera access is needed
- Clear explanations prevent confusion

### Accessibility
- Works with TalkBack and other accessibility services
- Large touch targets for buttons
- High-contrast UI elements

### Flexibility
- Users can cancel at any time
- No forced permission requirements
- Manual barcode entry available as alternative

### Guidance
- Step-by-step instructions when settings required
- Visual cues (icons, colors) guide users
- Contextual help text

## Security & Privacy

### Permission Scope
- Only requests CAMERA permission (minimal scope)
- Camera access only when barcode scanner is active
- No background camera access

### Data Handling
- Barcode data processed locally on device
- Camera preview never saved or transmitted
- No external camera data sharing

### User Control
- Users can revoke permission any time via settings
- Camera indicator shows when camera is active (Android 12+)
- Permission dialog shown before any camera access

## Development Notes

### Adding New Camera Features

When adding camera features:
1. Check permission state before camera access
2. Handle all three permission states
3. Provide clear rationale for new camera uses
4. Test on Android 6.0+ (API 23+)

### Debugging

Enable verbose logging in debug builds to track permission state:
```kotlin
if (BuildConfig.ENABLE_LOGGING) {
    Log.d("BarcodeScanner", "Permission state: $permissionState")
}
```

### Common Issues

**Issue:** Permission dialog doesn't appear  
**Solution:** Check that app targets API 23+ and runs on Android 6.0+

**Issue:** Settings deeplink opens wrong page  
**Solution:** Verify package name matches `context.packageName`

**Issue:** Permission state not updating after settings change  
**Solution:** Check permission state in `onResume()` or use `DisposableEffect`

## Future Enhancements

Potential improvements for future versions:

1. **Permission State Persistence** - Remember if user permanently denied to avoid repeated checks
2. **In-App Tutorial** - Show first-time tutorial explaining camera features
3. **Fallback Mode** - Offer photo gallery selection as alternative to live camera
4. **Enhanced Feedback** - Haptic feedback when barcode detected
5. **Multiple Barcode Support** - Scan multiple items in single session

## References

- [Android Permissions Best Practices](https://developer.android.com/training/permissions/requesting)
- [CameraX Documentation](https://developer.android.com/training/camerax)
- [Material 3 Guidelines](https://m3.material.io/)
- [ML Kit Barcode Scanning](https://developers.google.com/ml-kit/vision/barcode-scanning)

## Related Documentation

- `APP_SIGNING.md` - App signing and keystore management
- `API_SETUP.md` - UPCitemdb API configuration
- `DATABASE_MIGRATIONS.md` - Database schema migrations
- `README.md` - Project overview and setup

## Support

For issues related to camera permissions:
1. Check device camera hardware works in other apps
2. Verify Android version is 6.0+ (API 23+)
3. Ensure camera permission in manifest
4. Test on physical device (emulator camera may be limited)

---

**Last Updated:** February 12, 2026  
**Android Version:** Targets API 34, Min API 24  
**Implementation:** BarcodeScanner.kt
