package com.example.logic.navigation


sealed class Routes(val route: String) {
    object Home : Routes("home")
    object Detail : Routes("detail/{imageUri}") {
        fun createRoute(imageUri: String) = "detail/$imageUri"
    }
}