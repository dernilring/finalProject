package com.example.finalproject.navigation

sealed class Routes(val route: String) {
    object Profile: Routes("profile")
    object Favorite: Routes("favorite")
    object Catalog: Routes("catalog")

    object HairstyleDetails : Routes("hairstyle/{hairstyleId}") {
        const val ARG_ID = "hairstyleId"
    }

        fun createRoute(id: String) = "hairstyle/$id"


}