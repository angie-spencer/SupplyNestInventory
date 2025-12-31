package com.example.supplynestinventory.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.supplynestinventory.SupplyNestApplication
import com.example.supplynestinventory.data.InventoryRepository
import com.example.supplynestinventory.data.SortOption
import com.example.supplynestinventory.model.InventoryCategory
import com.example.supplynestinventory.ui.components.CategoryIcon
import com.example.supplynestinventory.ui.components.InventoryItemCard
import com.example.supplynestinventory.ui.theme.DarkGrey
import androidx.compose.runtime.collectAsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDetailScreen(
    category: InventoryCategory,
    onNavigateBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember {
        (context.applicationContext as SupplyNestApplication).repository
    }
    
    var sortOption by remember { mutableStateOf(SortOption.NAME) }
    var expanded by remember { mutableStateOf(false) }
    
    val items by repository.getItemsByCategory(category.name, sortOption)
        .collectAsState(initial = emptyList())
    
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CategoryIcon(
                            iconType = category.iconType,
                            color = category.iconColor
                        )
                        Text(
                            text = category.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGrey
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate("add") },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add item"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Sort dropdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${items.size} items",
                    fontSize = 16.sp,
                    color = DarkGrey.copy(alpha = 0.7f)
                )
                
                Box {
                    TextButton(
                        onClick = { expanded = true }
                    ) {
                        Text(
                            text = getSortOptionText(sortOption),
                            fontSize = 14.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Sort options"
                        )
                    }
                    
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        listOf(
                            SortOption.NAME,
                            SortOption.DATE_ADDED,
                            SortOption.COLOR_NAME,
                            SortOption.SIZE,
                            SortOption.BRAND,
                            SortOption.QUANTITY,
                            SortOption.LOCATION
                        ).forEach { option ->
                            DropdownMenuItem(
                                text = { Text(getSortOptionText(option)) },
                                onClick = {
                                    sortOption = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            
            // Items list
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No items in this category.\nAdd items to get started!",
                        fontSize = 16.sp,
                        color = DarkGrey.copy(alpha = 0.6f),
                        lineHeight = 24.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(
                        items = items,
                        key = { it.id }
                    ) { item ->
                        InventoryItemCard(
                            item = item,
                            onClick = { onNavigate("item/edit/${item.id}") }
                        )
                    }
                }
            }
        }
    }
}

private fun getSortOptionText(option: SortOption): String {
    return when (option) {
        SortOption.NAME -> "Name"
        SortOption.DATE_ADDED -> "Date Added"
        SortOption.COLOR_NAME -> "Color Name"
        SortOption.CATEGORY -> "Category"
        SortOption.SIZE -> "Size"
        SortOption.BRAND -> "Brand"
        SortOption.QUANTITY -> "Quantity"
        SortOption.LOCATION -> "Location"
    }
}

