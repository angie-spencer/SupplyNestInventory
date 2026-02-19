package com.example.supplynestinventory.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.camera.core.ExperimentalGetImage
import com.example.supplynestinventory.BuildConfig
import com.example.supplynestinventory.SupplyNestApplication
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

/**
 * Permission states for camera access
 */
private enum class PermissionState {
    GRANTED,           // Permission is granted
    DENIED,            // Permission denied, can still ask
    PERMANENTLY_DENIED // User selected "Don't ask again"
}

@Composable
fun BarcodeScanner(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var permissionState by remember { mutableStateOf(PermissionState.DENIED) }
    var shouldShowRationale by remember { mutableStateOf(false) }
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            permissionState = PermissionState.GRANTED
        } else {
            // Check if we can still show rationale (means not permanently denied)
            val activity = context as? android.app.Activity
            val canShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it,
                    Manifest.permission.CAMERA
                )
            } ?: false
            
            permissionState = if (canShowRationale) {
                PermissionState.DENIED
            } else {
                PermissionState.PERMANENTLY_DENIED
            }
        }
    }
    
    // Check initial permission state
    LaunchedEffect(Unit) {
        val currentPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        )
        
        if (currentPermission == PackageManager.PERMISSION_GRANTED) {
            permissionState = PermissionState.GRANTED
        } else {
            // Check if we should show rationale
            val activity = context as? android.app.Activity
            shouldShowRationale = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it,
                    Manifest.permission.CAMERA
                )
            } ?: false
            
            // Auto-request on first open if no rationale needed yet
            if (!shouldShowRationale) {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
    
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        when (permissionState) {
            PermissionState.GRANTED -> {
                // Show camera preview
                CameraPreviewWithOverlay(
                    onBarcodeScanned = onBarcodeScanned,
                    onDismiss = onDismiss
                )
            }
            
            PermissionState.DENIED -> {
                // Show rationale and request button
                PermissionDeniedContent(
                    onRequestPermission = {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onDismiss = onDismiss,
                    isPermanent = false
                )
            }
            
            PermissionState.PERMANENTLY_DENIED -> {
                // Show settings deeplink
                PermissionDeniedContent(
                    onRequestPermission = {
                        // Open app settings
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                    onDismiss = onDismiss,
                    isPermanent = true
                )
            }
        }
    }
}

@Composable
private fun CameraPreviewWithOverlay(
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        CameraPreview(
            onBarcodeScanned = onBarcodeScanned,
            modifier = Modifier.fillMaxSize()
        )
        
        // Close button
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close scanner",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
        
        // Scanning guide overlay
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Scanning frame
            Box(
                modifier = Modifier.size(250.dp, 250.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    // Transparent center with border
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Instruction text
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                )
            ) {
                Text(
                    text = "Position barcode within frame",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun PermissionDeniedContent(
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit,
    isPermanent: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon
        Icon(
            imageVector = if (isPermanent) Icons.Default.Settings else Icons.Default.CameraAlt,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Title
        Text(
            text = if (isPermanent) {
                "Camera Permission Required"
            } else {
                "Allow Camera Access"
            },
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Description
        Text(
            text = if (isPermanent) {
                "Camera permission was denied. To scan barcodes, please enable camera access in your device settings."
            } else {
                "SupplyNest Inventory needs camera access to scan barcodes on your craft supplies. This helps you quickly add items to your inventory."
            },
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Action button
        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (isPermanent) Icons.Default.Settings else Icons.Default.CameraAlt,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isPermanent) {
                    "Open Settings"
                } else {
                    "Grant Camera Permission"
                }
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Cancel button
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
        
        // Additional help text for permanent denial
        if (isPermanent) {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "How to enable:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. Tap 'Open Settings'\n2. Go to Permissions\n3. Enable Camera",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    onBarcodeScanned: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val previewView = remember { PreviewView(context) }
    var scanned by remember { mutableStateOf(false) }
    
    // Create executor and clean it up when composable leaves composition
    val executor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose {
            executor.shutdown()
        }
    }
    
    LaunchedEffect(Unit) {
        val cameraProvider = cameraProviderFuture.get()
        
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        
        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        
        val barcodeScanner = BarcodeScanning.getClient()
        
        imageAnalysis.setAnalyzer(executor) { imageProxy ->
            if (!scanned) {
                val mediaImage = imageProxy.image
                if (mediaImage != null) {
                    val image = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )
                    
                    barcodeScanner.process(image)
                        .addOnSuccessListener { barcodes ->
                            for (barcode in barcodes) {
                                when (barcode.valueType) {
                                    Barcode.TYPE_TEXT,
                                    Barcode.TYPE_PRODUCT,
                                    Barcode.TYPE_ISBN -> {
                                        barcode.rawValue?.let { value ->
                                            if (!scanned) {
                                                scanned = true
                                                onBarcodeScanned(value)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                } else {
                    imageProxy.close()
                }
            } else {
                imageProxy.close()
            }
        }
        
        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )
        } catch (e: Exception) {
            // Log the error for debugging
            if (BuildConfig.ENABLE_LOGGING) {
                Log.e("BarcodeScanner", "Failed to bind camera lifecycle", e)
            }
            // Report to Crashlytics for production monitoring
            SupplyNestApplication.logException(e, "Camera binding failed in BarcodeScanner")
        }
    }
    
    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

