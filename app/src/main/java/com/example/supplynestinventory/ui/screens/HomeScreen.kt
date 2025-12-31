package com.example.supplynestinventory.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.supplynestinventory.SupplyNestApplication
import com.example.supplynestinventory.model.CategoryIcon
import com.example.supplynestinventory.model.InventoryCategory
import com.example.supplynestinventory.ui.components.CategoryItem
import com.example.supplynestinventory.ui.components.SearchBar
import com.example.supplynestinventory.ui.components.SupplyNestBottomNavigation
import com.example.supplynestinventory.ui.components.SupplyNestHeader
import com.example.supplynestinventory.ui.theme.Brown
import com.example.supplynestinventory.ui.theme.Orange
import com.example.supplynestinventory.ui.theme.Teal

@Composable
fun HomeScreen(
    currentRoute: String = "home",
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember {
        (context.applicationContext as SupplyNestApplication).repository
    }
    
    // Define base categories with their styling
    val categoryStyles = remember {
        mapOf(
            "Yarn" to (Teal to CategoryIcon.YARN),
            "Hooks" to (Brown to CategoryIcon.HOOK),
            "Needles" to (Brown to CategoryIcon.NEEDLE),
            "Stitch Markers" to (Orange to CategoryIcon.STITCH_MARKER)
        )
    }
    
    // Observe category counts reactively using Flow
    val categoryCounts by repository.getCategoryCountsFlow()
        .collectAsState(initial = emptyList())
    
    // Transform counts to InventoryCategory objects
    val categories = remember(categoryCounts) {
        categoryCounts.map { countData ->
            val (color, icon) = categoryStyles[countData.category] ?: (Teal to CategoryIcon.YARN)
            InventoryCategory(
                name = countData.category,
                count = countData.count,
                iconColor = color,
                iconType = icon
            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            SearchBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            )
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(
                    items = categories,
                    key = { it.name }
                ) { category ->
                    CategoryItem(
                        category = category,
                        onClick = { onNavigate("category/${category.name}") }
                    )
                }
            }
        }
    }
}


