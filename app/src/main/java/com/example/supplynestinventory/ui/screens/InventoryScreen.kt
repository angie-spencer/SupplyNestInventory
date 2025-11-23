package com.example.supplynestinventory.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.supplynestinventory.ui.components.SupplyNestBottomNavigation
import com.example.supplynestinventory.ui.components.SupplyNestHeader
import com.example.supplynestinventory.ui.theme.DarkGrey

@Composable
fun InventoryScreen(
    currentRoute: String = "inventory",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Inventory Screen",
                fontSize = 24.sp,
                color = DarkGrey
            )
        }
    }
}

