package com.example.shopind.navigation

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object Detail : Screen("detail/{itemId}") {
        fun createRoute(itemId: String) = "detail/$itemId"
    }
    object Form : Screen("form?itemId={itemId}") {
        fun createRoute(itemId: String? = null) =
            if (itemId != null) "form?itemId=$itemId" else "form"
    }
}
