package com.example.supplynestinventory.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.supplynestinventory.model.sampleCategories
import com.example.supplynestinventory.ui.components.CategoryItem
import com.example.supplynestinventory.ui.components.SearchBar
import com.example.supplynestinventory.ui.components.SupplyNestBottomNavigation
import com.example.supplynestinventory.ui.components.SupplyNestHeader

@Composable
fun HomeScreen(
    currentRoute: String = "home",
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                SearchBar(
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            items(sampleCategories) { category ->
                CategoryItem(category = category)
            }
        }
    }
}

