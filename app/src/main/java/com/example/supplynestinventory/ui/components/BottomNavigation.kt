package com.example.supplynestinventory.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.supplynestinventory.ui.theme.DarkGrey
import com.example.supplynestinventory.ui.theme.Green

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIconColor: Color? = null // Will use theme primary if null
) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home, Green)
    object Inventory : BottomNavItem("inventory", "Inventory", Icons.Default.Apps) // Grid icon for inventory
    object Add : BottomNavItem("add", "Add", Icons.Default.Add)
    object Settings : BottomNavItem("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun SupplyNestBottomNavigation(
    currentRoute: String,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Inventory,
        BottomNavItem.Add,
        BottomNavItem.Settings
    )
    
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            val selectedColor = item.selectedIconColor ?: MaterialTheme.colorScheme.primary
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (isSelected) selectedColor else DarkGrey
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        color = if (isSelected) selectedColor else DarkGrey
                    )
                },
                selected = isSelected,
                onClick = { onItemClick(item.route) }
            )
        }
    }
}

