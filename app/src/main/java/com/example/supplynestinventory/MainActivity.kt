package com.example.supplynestinventory

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.supplynestinventory.model.sampleCategories
import com.example.supplynestinventory.ui.components.BottomNavItem
import com.example.supplynestinventory.ui.screens.AddScreen
import com.example.supplynestinventory.ui.screens.CategoryDetailScreen
import com.example.supplynestinventory.ui.screens.HomeScreen
import com.example.supplynestinventory.ui.screens.InventoryScreen
import com.example.supplynestinventory.ui.screens.SettingsScreen
import com.example.supplynestinventory.ui.theme.SupplyNestInventoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SupplyNestInventoryTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SupplyNestNavigation()
                }
            }
        }
    }
}

@Composable
fun SupplyNestNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = BottomNavItem.Home.route
    ) {
        composable(BottomNavItem.Home.route) {
            HomeScreen(
                currentRoute = BottomNavItem.Home.route,
                onNavigate = { route ->
                    // Handle category navigation differently from bottom nav
                    if (route.startsWith("category/")) {
                        navController.navigate(route)
                    } else {
                        // Bottom navigation items
                        navController.navigate(route) {
                            // Pop up to the start destination of the graph to
                            // avoid building up a back stack of destinations
                            popUpTo(BottomNavItem.Home.route) {
                                saveState = true
                            }
                            // Avoid multiple copies of the same destination when
                            // reselecting the same item
                            launchSingleTop = true
                            // Restore state when reselecting a previously selected item
                            restoreState = true
                        }
                    }
                }
            )
        }
        composable(BottomNavItem.Inventory.route) {
            InventoryScreen(
                currentRoute = BottomNavItem.Inventory.route,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(BottomNavItem.Home.route) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable(BottomNavItem.Add.route) {
            AddScreen(
                currentRoute = BottomNavItem.Add.route,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(BottomNavItem.Home.route) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable(BottomNavItem.Settings.route) {
            SettingsScreen(
                currentRoute = BottomNavItem.Settings.route
            ) { route ->
                navController.navigate(route) {
                    popUpTo(BottomNavItem.Home.route) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
        
        // Category detail screen with category name as argument
        composable(
            route = "category/{categoryName}",
            arguments = listOf(
                navArgument("categoryName") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val categoryName = backStackEntry.arguments?.getString("categoryName") ?: ""
            val category = sampleCategories.find { it.name == categoryName }
            
            if (category != null) {
                CategoryDetailScreen(
                    category = category,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    SupplyNestInventoryTheme {
        HomeScreen()
    }
}