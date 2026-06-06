package com.example.shopind

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.shopind.navigation.NavGraph
import com.example.shopind.ui.theme.ShopIndTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopIndTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}