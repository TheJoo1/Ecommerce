package com.example.myapplication


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Create ViewModel
            val viewModel: AppViewModel = viewModel()
            val navController = rememberNavController()

            NavHost(navController = navController, startDestination = "list") {
                // Screen 1: List
                composable("list") {
                    ProductListScreen(navController, viewModel)
                }

                // Screen 2: Details
                composable(
                    "details/{productId}",
                    arguments = listOf(navArgument("productId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val productId = backStackEntry.arguments?.getInt("productId") ?: 0
                    ProductDetailScreen(productId, viewModel, navController)
                }

                // Screen 3: Cart
                composable("cart") {
                    CartScreen(viewModel, navController)
                }
            }
        }
    }
}