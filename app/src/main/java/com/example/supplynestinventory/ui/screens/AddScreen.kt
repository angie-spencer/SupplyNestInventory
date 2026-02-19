package com.example.supplynestinventory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.supplynestinventory.SupplyNestApplication
import com.example.supplynestinventory.data.LookupResult
import com.example.supplynestinventory.model.InventoryItem
import com.example.supplynestinventory.ui.components.BarcodeScanner
import com.example.supplynestinventory.ui.components.NetworkStatusBanner
import com.example.supplynestinventory.ui.components.SupplyNestBottomNavigation
import com.example.supplynestinventory.ui.components.SupplyNestHeader
import com.example.supplynestinventory.ui.theme.DarkGrey
import com.example.supplynestinventory.ui.theme.Teal
import kotlinx.coroutines.launch

// Helper function to get color for color name
private fun getColorForTag(colorName: String): Color {
    return when (colorName) {
        "Red" -> Color(0xFFE53935)
        "Orange" -> Color(0xFFFB8C00)
        "Yellow" -> Color(0xFFFDD835)
        "Green" -> Color(0xFF43A047)
        "Blue" -> Color(0xFF1E88E5)
        "Purple" -> Color(0xFF8E24AA)
        "Pink" -> Color(0xFFEC407A)
        "Brown" -> Color(0xFF6D4C41)
        "Black" -> Color(0xFF212121)
        "White" -> Color(0xFFFFFFFF)
        "Gray" -> Color(0xFF9E9E9E)
        "Beige" -> Color(0xFFD7CCC8)
        "Cream" -> Color(0xFFFFF8E1)
        "Multicolor" -> Color(0xFFFF6F00) // Orange-ish for gradient effect
        else -> Color.Gray
    }
}

// Helper function to determine if text should be dark or light based on background
private fun shouldUseDarkText(color: Color): Boolean {
    // Calculate luminance using relative luminance formula
    val red = color.red
    val green = color.green
    val blue = color.blue
    val luminance = (0.299 * red + 0.587 * green + 0.114 * blue)
    return luminance > 0.5
}

// Helper function to get gradient for multicolor
private fun getMulticolorGradient(): Brush {
    return Brush.linearGradient(
        colors = listOf(
            Color(0xFFE53935), // Red
            Color(0xFFFB8C00), // Orange
            Color(0xFFFDD835), // Yellow
            Color(0xFF43A047), // Green
            Color(0xFF1E88E5), // Blue
            Color(0xFF8E24AA)  // Purple
        )
    )
}

@Composable
fun AddScreen(
    currentRoute: String = "add",
    onNavigate: (String) -> Unit = {},
    itemId: Long? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember {
        (context.applicationContext as SupplyNestApplication).repository
    }
    val productLookupRepository = remember {
        (context.applicationContext as SupplyNestApplication).productLookupRepository
    }
    val scope = rememberCoroutineScope()
    
    // Basic fields
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Yarn") }
    var colorName by remember { mutableStateOf("") }  // Manufacturer's color name
    var selectedColors by remember { mutableStateOf(setOf<String>()) }  // Basic color tags
    var size by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    
    // New fields
    var quantity by remember { mutableStateOf("1") }
    var currentStock by remember { mutableIntStateOf(0) }  // For existing items
    var quantityAdjustment by remember { mutableStateOf("") }  // +/- adjustment
    var brand by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var fiber by remember { mutableStateOf("") }
    var yardage by remember { mutableStateOf("") }
    var dyeLot by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var purchasePrice by remember { mutableStateOf("") }
    var material by remember { mutableStateOf("") }
    var additionalInfo by remember { mutableStateOf<String?>(null) }
    var dateAdded by remember { mutableStateOf(System.currentTimeMillis()) }
    
    // UI state
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var weightExpanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var isSearchingBarcode by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var existingItemId by remember { mutableStateOf(itemId) }
    var showCancelDialog by remember { mutableStateOf(false) }
    
    val categories = listOf("Yarn", "Hooks", "Needles", "Stitch Markers")
    val yarnWeights = listOf("Lace", "Fingering", "Sport", "DK", "Worsted", "Aran", "Bulky", "Super Bulky")
    val hookNeedleMaterials = listOf("Aluminum", "Steel", "Bamboo", "Wood", "Plastic", "Ergonomic", "Carbon Fiber")
    val availableColors = listOf("Red", "Orange", "Yellow", "Green", "Blue", "Purple", "Pink", "Brown", "Black", "White", "Gray", "Beige", "Cream", "Multicolor")
    
    // Determine which fields to show based on category
    val isYarn = category == "Yarn"
    val isHookOrNeedle = category == "Hooks" || category == "Needles"
    
    // Check if form has any data entered
    val hasFormData = name.isNotBlank() || 
                      barcode.isNotBlank() || 
                      brand.isNotBlank() || 
                      notes.isNotBlank() ||
                      selectedColors.isNotEmpty()
    
    // Handle cancel with confirmation if data entered
    fun handleCancel() {
        if (hasFormData && existingItemId == null) {
            showCancelDialog = true
        } else {
            onNavigate("home")
        }
    }
    
    // Helper function to reset form for new item
    fun resetFormForNewItem() {
        name = ""
        category = "Yarn"
        colorName = ""
        selectedColors = setOf()
        size = ""
        quantity = "1"
        brand = ""
        weight = ""
        fiber = ""
        yardage = ""
        dyeLot = ""
        location = ""
        notes = ""
        purchasePrice = ""
        material = ""
        additionalInfo = null
        dateAdded = System.currentTimeMillis()
        existingItemId = null
        currentStock = 0
        quantityAdjustment = ""
    }
    
    // Load item if editing
    LaunchedEffect(itemId) {
        itemId?.let { id ->
            repository.getItemById(id)?.let { item ->
                name = item.name
                category = item.category
                colorName = item.colorName
                selectedColors = item.colors.split(",").filter { it.isNotBlank() }.toSet()
                size = item.size
                barcode = item.barcode ?: ""
                quantity = item.quantity.toString()
                currentStock = item.quantity
                quantityAdjustment = ""
                brand = item.brand
                weight = item.weight
                fiber = item.fiber
                yardage = if (item.yardage > 0) item.yardage.toString() else ""
                dyeLot = item.dyeLot ?: ""
                location = item.location
                notes = item.notes ?: ""
                purchasePrice = if (item.purchasePrice > 0) item.purchasePrice.toString() else ""
                material = item.material
                additionalInfo = item.additionalInfo
                dateAdded = item.dateAdded
                existingItemId = id
            }
        }
    }
    
    // Handle barcode scan result
    fun handleBarcodeScanned(scannedBarcode: String) {
        barcode = scannedBarcode
        showBarcodeScanner = false
        isSearchingBarcode = true
        infoMessage = null
        errorMessage = null
        
        scope.launch {
            try {
                // Step 1: Check if item exists in inventory
                val existingItem = repository.getItemByBarcode(scannedBarcode)
                if (existingItem != null) {
                    // Auto-fill form with existing item data
                    name = existingItem.name
                    category = existingItem.category
                    colorName = existingItem.colorName
                    selectedColors = existingItem.colors.split(",").filter { it.isNotBlank() }.toSet()
                    size = existingItem.size
                    quantity = existingItem.quantity.toString()
                    currentStock = existingItem.quantity
                    quantityAdjustment = ""
                    brand = existingItem.brand
                    weight = existingItem.weight
                    fiber = existingItem.fiber
                    yardage = if (existingItem.yardage > 0) existingItem.yardage.toString() else ""
                    dyeLot = existingItem.dyeLot ?: ""
                    location = existingItem.location
                    notes = existingItem.notes ?: ""
                    purchasePrice = if (existingItem.purchasePrice > 0) existingItem.purchasePrice.toString() else ""
                    material = existingItem.material
                    additionalInfo = existingItem.additionalInfo
                    dateAdded = existingItem.dateAdded
                    existingItemId = existingItem.id
                    infoMessage = "Found in your inventory! You can update details or adjust quantity."
                } else {
                    // Step 2: Not in inventory, try API lookup
                    infoMessage = "Looking up product..."
                    val lookupResult = productLookupRepository.lookupProductWithStatus(scannedBarcode)
                    
                    when (lookupResult) {
                        is LookupResult.Success -> {
                            // Auto-fill with fresh API data
                            name = lookupResult.productInfo.name
                            brand = lookupResult.productInfo.brand
                            notes = lookupResult.productInfo.description ?: ""
                            additionalInfo = lookupResult.productInfo.additionalInfo
                            // Reset other fields
                            category = "Yarn"
                            colorName = ""
                            selectedColors = setOf()
                            size = ""
                            quantity = "1"
                            weight = ""
                            fiber = ""
                            yardage = ""
                            dyeLot = ""
                            location = ""
                            purchasePrice = ""
                            material = ""
                            dateAdded = System.currentTimeMillis()
                            existingItemId = null
                            currentStock = 0
                            quantityAdjustment = ""
                            infoMessage = "Product info loaded from API! Please complete remaining details."
                        }
                        
                        is LookupResult.FromCache -> {
                            // Auto-fill with cached data
                            name = lookupResult.productInfo.name
                            brand = lookupResult.productInfo.brand
                            notes = lookupResult.productInfo.description ?: ""
                            additionalInfo = lookupResult.productInfo.additionalInfo
                            // Reset other fields
                            category = "Yarn"
                            colorName = ""
                            selectedColors = setOf()
                            size = ""
                            quantity = "1"
                            weight = ""
                            fiber = ""
                            yardage = ""
                            dyeLot = ""
                            location = ""
                            purchasePrice = ""
                            material = ""
                            dateAdded = System.currentTimeMillis()
                            existingItemId = null
                            currentStock = 0
                            quantityAdjustment = ""
                            infoMessage = "Product info loaded from cache! Please complete remaining details."
                        }
                        
                        is LookupResult.NotFound -> {
                            // Clear form for new item (keep barcode)
                            resetFormForNewItem()
                            infoMessage = "Product not found in database. Please enter details manually."
                        }
                        
                        is LookupResult.NoNetwork -> {
                            // Clear form for new item (keep barcode)
                            resetFormForNewItem()
                            errorMessage = "No internet connection. Product lookup unavailable. Enter details manually."
                        }
                        
                        is LookupResult.Error -> {
                            // Clear form for new item (keep barcode)
                            resetFormForNewItem()
                            errorMessage = lookupResult.message
                        }
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message ?: "Unknown error occurred"}"
                // Log to Crashlytics
                SupplyNestApplication.logException(e, "Barcode lookup error: $scannedBarcode")
            } finally {
                isSearchingBarcode = false
            }
        }
    }
    
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            SupplyNestHeader()
        },
        bottomBar = {
            SupplyNestBottomNavigation(
                currentRoute = currentRoute,
                onItemClick = onNavigate
            )
        }
    ) { paddingValues ->
        if (showBarcodeScanner) {
            BarcodeScanner(
                onBarcodeScanned = { scannedBarcode ->
                    handleBarcodeScanned(scannedBarcode)
                },
                onDismiss = { showBarcodeScanner = false }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Network status banner
                NetworkStatusBanner()
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                
                // Title bar with cancel button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (existingItemId != null) "Edit Item" else "Add New Item",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGrey
                    )
                    
                    IconButton(
                        onClick = { handleCancel() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel and return",
                            tint = DarkGrey
                        )
                    }
                }
                
                // Cancel confirmation dialog
                if (showCancelDialog) {
                    AlertDialog(
                        onDismissRequest = { showCancelDialog = false },
                        title = { Text("Discard changes?") },
                        text = { Text("You have unsaved changes. Are you sure you want to discard them?") },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showCancelDialog = false
                                    onNavigate("home")
                                }
                            ) {
                                Text("Discard", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showCancelDialog = false }
                            ) {
                                Text("Keep Editing")
                            }
                        }
                    )
                }
                
                // Barcode Entry Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Teal.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Enter Barcode to Quick-Fill",
                            fontSize = 14.sp,
                            color = DarkGrey.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { barcode = it },
                            label = { Text("Barcode") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !isLoading && !isSearchingBarcode,
                            trailingIcon = {
                                if (barcode.isNotBlank()) {
                                    IconButton(
                                        onClick = { handleBarcodeScanned(barcode) },
                                        enabled = !isSearchingBarcode
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search barcode"
                                        )
                                    }
                                }
                            }
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = { showBarcodeScanner = true },
                            enabled = !isLoading && !isSearchingBarcode,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Teal)
                        ) {
                            if (isSearchingBarcode) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Searching...")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Scan with Camera")
                            }
                        }
                    }
                }
                
                // Info message
                infoMessage?.let { info ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Teal.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = info,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 14.sp,
                            color = DarkGrey
                        )
                    }
                }
                
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = DarkGrey.copy(alpha = 0.1f)
                )
                
                // === BASIC INFO SECTION ===
                Text(
                    text = "Basic Info",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGrey,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Name field
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSearchingBarcode
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Category dropdown
                Box {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        label = { Text("Category *") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        enabled = !isSearchingBarcode,
                        trailingIcon = {
                            IconButton(onClick = { categoryExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, "Select category")
                            }
                        }
                    )
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat) },
                                onClick = {
                                    category = cat
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Brand
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSearchingBarcode
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Quantity section - different for new vs existing items
                if (existingItemId != null) {
                    // Existing item: Show current stock and adjustment
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Teal.copy(alpha = 0.08f)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Current Stock:",
                                    fontSize = 14.sp,
                                    color = DarkGrey.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "$currentStock ${if (currentStock == 1) "item" else "items"}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Teal
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Adjustment field
                            OutlinedTextField(
                                value = quantityAdjustment,
                                onValueChange = { input ->
                                    // Allow empty, just digits, or minus followed by digits
                                    val filtered = when {
                                        input.isEmpty() -> ""
                                        input == "-" -> "-"
                                        input == "+" -> "+"
                                        input.startsWith("-") -> "-" + input.drop(1).filter { it.isDigit() }
                                        input.startsWith("+") -> "+" + input.drop(1).filter { it.isDigit() }
                                        else -> input.filter { it.isDigit() }
                                    }
                                    quantityAdjustment = filtered
                                },
                                label = { Text("Add/Remove Quantity") },
                                placeholder = { Text("e.g., +5 or -2") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                enabled = !isSearchingBarcode,
                                supportingText = {
                                    val adjustment = quantityAdjustment.toIntOrNull() ?: 0
                                    val newTotal = currentStock + adjustment
                                    if (quantityAdjustment.isNotBlank()) {
                                        Text(
                                            text = "New total: $newTotal ${if (newTotal == 1) "item" else "items"}",
                                            color = if (newTotal < 0) MaterialTheme.colorScheme.error else Teal
                                        )
                                    }
                                }
                            )
                        }
                    }
                } else {
                    // New item: Simple quantity field
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it.filter { c -> c.isDigit() } },
                        label = { Text("Quantity *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        enabled = !isSearchingBarcode
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                // Color fields
                Text(
                    text = "Color Information",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGrey,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Color Name (manufacturer's name)
                OutlinedTextField(
                    value = colorName,
                    onValueChange = { colorName = it },
                    label = { Text("Color Name") },
                    placeholder = { Text("e.g., Sunset Orange, Ocean Blue") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSearchingBarcode,
                    supportingText = { Text("Manufacturer's color name") }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Color tags
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Basic Colors *",
                        fontSize = 14.sp,
                        color = DarkGrey.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    // Custom flow layout for chips
                    Column(modifier = Modifier.fillMaxWidth()) {
                        availableColors.chunked(4).forEach { rowColors ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowColors.forEach { colorTag ->
                                    val isSelected = selectedColors.contains(colorTag)
                                    
                                    // Special handling for Multicolor with gradient
                                    if (colorTag == "Multicolor") {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 32.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(getMulticolorGradient())
                                                .border(
                                                    width = if (isSelected) 3.dp else 1.dp,
                                                    color = Color.White,
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable(enabled = !isSearchingBarcode) {
                                                    selectedColors = if (isSelected) {
                                                        selectedColors - colorTag
                                                    } else {
                                                        selectedColors + colorTag
                                                    }
                                                }
                                                .padding(vertical = 6.dp, horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        modifier = Modifier.size(14.dp),
                                                        tint = Color.White
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                }
                                                Text(
                                                    text = colorTag,
                                                    fontSize = 12.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    } else {
                                        // Regular color chips
                                        val chipColor = getColorForTag(colorTag)
                                        val useDarkText = shouldUseDarkText(chipColor)
                                        val textColor = if (useDarkText) Color.Black else Color.White
                                        
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedColors = if (selectedColors.contains(colorTag)) {
                                                    selectedColors - colorTag
                                                } else {
                                                    selectedColors + colorTag
                                                }
                                            },
                                            label = { 
                                                Row(
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    if (isSelected) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Selected",
                                                            modifier = Modifier.size(14.dp),
                                                            tint = textColor
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                    }
                                                    Text(
                                                        text = colorTag, 
                                                        fontSize = 12.sp,
                                                        color = textColor,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            },
                                            enabled = !isSearchingBarcode,
                                            modifier = Modifier.weight(1f),
                                            colors = FilterChipDefaults.filterChipColors(
                                                containerColor = chipColor,
                                                selectedContainerColor = chipColor,
                                                labelColor = textColor,
                                                selectedLabelColor = textColor
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                borderColor = if (useDarkText) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.3f),
                                                selectedBorderColor = if (useDarkText) Color.Black else Color.White,
                                                borderWidth = 1.dp,
                                                selectedBorderWidth = 3.dp,
                                                enabled = !isSearchingBarcode,
                                                selected = isSelected
                                            )
                                        )
                                    }
                                }
                                // Fill remaining space if row has fewer than 4 items
                                repeat(4 - rowColors.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    
                    if (selectedColors.isEmpty()) {
                        Text(
                            text = "Select at least one color",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 4.dp, start = 16.dp)
                        )
                    } else {
                        Text(
                            text = "Selected: ${selectedColors.joinToString(", ")}",
                            fontSize = 12.sp,
                            color = Teal,
                            modifier = Modifier.padding(top = 4.dp, start = 16.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // === YARN-SPECIFIC SECTION ===
                if (isYarn) {
                    Text(
                        text = "Yarn Details",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkGrey,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    // Weight dropdown
                    Box {
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("Yarn Weight") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = !isSearchingBarcode,
                            trailingIcon = {
                                IconButton(onClick = { weightExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, "Select weight")
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = weightExpanded,
                            onDismissRequest = { weightExpanded = false }
                        ) {
                            yarnWeights.forEach { w ->
                                DropdownMenuItem(
                                    text = { Text(w) },
                                    onClick = {
                                        weight = w
                                        weightExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Fiber
                    OutlinedTextField(
                        value = fiber,
                        onValueChange = { fiber = it },
                        label = { Text("Fiber Content") },
                        placeholder = { Text("e.g., 100% Merino Wool") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isSearchingBarcode
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Yardage and Dye Lot
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = yardage,
                            onValueChange = { yardage = it.filter { c -> c.isDigit() } },
                            label = { Text("Yardage") },
                            placeholder = { Text("per skein") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            enabled = !isSearchingBarcode
                        )
                        OutlinedTextField(
                            value = dyeLot,
                            onValueChange = { dyeLot = it },
                            label = { Text("Dye Lot") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            enabled = !isSearchingBarcode
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // === HOOKS/NEEDLES SECTION ===
                if (isHookOrNeedle) {
                    Text(
                        text = if (category == "Hooks") "Hook Details" else "Needle Details",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkGrey,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    // Size
                    OutlinedTextField(
                        value = size,
                        onValueChange = { size = it },
                        label = { Text("Size *") },
                        placeholder = { Text("e.g., 5.0mm, US 8, G/6") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isSearchingBarcode
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Material dropdown
                    var materialExpanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedTextField(
                            value = material,
                            onValueChange = { material = it },
                            label = { Text("Material") },
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = !isSearchingBarcode,
                            trailingIcon = {
                                IconButton(onClick = { materialExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, "Select material")
                                }
                            }
                        )
                        DropdownMenu(
                            expanded = materialExpanded,
                            onDismissRequest = { materialExpanded = false }
                        ) {
                            hookNeedleMaterials.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m) },
                                    onClick = {
                                        material = m
                                        materialExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // === SIZE FOR NON-HOOK/NEEDLE ===
                if (!isHookOrNeedle) {
                    OutlinedTextField(
                        value = size,
                        onValueChange = { size = it },
                        label = { Text("Size") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isSearchingBarcode
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // === STORAGE & NOTES SECTION ===
                Text(
                    text = "Storage & Notes",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkGrey,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Location
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Storage Location") },
                    placeholder = { Text("e.g., Bin A, Closet Shelf 2") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isSearchingBarcode
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Purchase Price
                OutlinedTextField(
                    value = purchasePrice,
                    onValueChange = { purchasePrice = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Purchase Price") },
                    placeholder = { Text("per unit") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    leadingIcon = { Text("$", color = DarkGrey.copy(alpha = 0.6f)) },
                    enabled = !isSearchingBarcode
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    maxLines = 4,
                    enabled = !isSearchingBarcode
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // === ADDITIONAL INFORMATION SECTION ===
                val additionalFields = remember(additionalInfo) {
                    additionalInfo?.let { jsonString ->
                        try {
                            val type = object : com.google.gson.reflect.TypeToken<Map<String, Any>>() {}.type
                            com.google.gson.Gson().fromJson<Map<String, Any>>(jsonString, type)
                        } catch (e: Exception) {
                            // Log JSON parsing failure for debugging
                            SupplyNestApplication.logException(
                                e,
                                "Failed to parse additional info JSON for item (length: ${jsonString.length})"
                            )
                            null
                        }
                    }
                }
                
                if (!additionalFields.isNullOrEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Additional Information",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkGrey,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            
                            HorizontalDivider(
                                modifier = Modifier.padding(bottom = 12.dp),
                                color = DarkGrey.copy(alpha = 0.2f)
                            )
                            
                            additionalFields.forEach { (key, value) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = key.replace("_", " ").split(" ")
                                            .joinToString(" ") { word ->
                                                word.replaceFirstChar { it.uppercase() }
                                            },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = DarkGrey.copy(alpha = 0.7f),
                                        modifier = Modifier.weight(0.4f)
                                    )
                                    
                                    Text(
                                        text = when (value) {
                                            is List<*> -> value.joinToString(", ")
                                            is Double -> String.format("%.2f", value)
                                            else -> value.toString()
                                        },
                                        fontSize = 14.sp,
                                        color = DarkGrey,
                                        modifier = Modifier.weight(0.6f),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Text(
                                text = "This information was automatically retrieved from the product database.",
                                fontSize = 12.sp,
                                color = DarkGrey.copy(alpha = 0.5f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
                
                // Error message
                errorMessage?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cancel Button
                    OutlinedButton(
                        onClick = { handleCancel() },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !isLoading
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 16.sp
                        )
                    }
                    
                    // Save button
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !isLoading && !isSearchingBarcode,
                    onClick = {
                        // Calculate final quantity
                        val finalQty = if (existingItemId != null) {
                            // Existing item: apply adjustment
                            val adjustment = quantityAdjustment.toIntOrNull() ?: 0
                            currentStock + adjustment
                        } else {
                            // New item: use entered quantity
                            quantity.toIntOrNull() ?: 0
                        }
                        
                        if (name.isBlank()) {
                            errorMessage = "Please fill in Item Name"
                            return@Button
                        }
                        if (selectedColors.isEmpty()) {
                            errorMessage = "Please select at least one color"
                            return@Button
                        }
                        if (finalQty <= 0) {
                            errorMessage = "Quantity must be greater than 0"
                            return@Button
                        }
                        if (isHookOrNeedle && size.isBlank()) {
                            errorMessage = "Please enter the size"
                            return@Button
                        }
                        
                        errorMessage = null
                        infoMessage = null
                        isLoading = true
                        
                        scope.launch {
                            try {
                                val item = InventoryItem(
                                    id = existingItemId ?: 0L,
                                    name = name.trim(),
                                    dateAdded = dateAdded,
                                    colorName = colorName.trim(),
                                    colors = selectedColors.joinToString(","),
                                    category = category,
                                    size = size.trim(),
                                    barcode = barcode.takeIf { it.isNotBlank() },
                                    quantity = finalQty,
                                    brand = brand.trim(),
                                    weight = weight,
                                    fiber = fiber.trim(),
                                    yardage = yardage.toIntOrNull() ?: 0,
                                    dyeLot = dyeLot.takeIf { it.isNotBlank() },
                                    location = location.trim(),
                                    notes = notes.takeIf { it.isNotBlank() },
                                    purchasePrice = purchasePrice.toDoubleOrNull() ?: 0.0,
                                    material = material,
                                    additionalInfo = additionalInfo
                                )
                                
                                if (existingItemId != null) {
                                    repository.updateItem(item)
                                } else {
                                    repository.insertItem(item)
                                }
                                
                                onNavigate("inventory")
                            } catch (e: Exception) {
                                errorMessage = "Error saving item: ${e.message}"
                                // Log to Crashlytics for monitoring
                                SupplyNestApplication.logException(
                                    e,
                                    "Failed to save inventory item: ${if (existingItemId != null) "update" else "insert"}"
                                )
                            } finally {
                                isLoading = false
                            }
                        }
                    }
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = if (existingItemId != null) "Update Item" else "Save Item",
                            fontSize = 16.sp
                        )
                    }
                }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
