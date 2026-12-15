package com.example.finalproject.navigation

import androidx.annotation.DrawableRes
import com.example.finalproject.R

data class NavBarItems(
    val title : String,
    @DrawableRes val icon: Int,
    val route : String
)

val bottomTabs = listOf(
    NavBarItems("Profile", R.drawable.profile, Routes.Profile.route),
    NavBarItems("Catalog", R.drawable.outline_image_search_24, Routes.Catalog.route),
    NavBarItems("Favorite", R.drawable.outline_favorite_24, Routes.Favorite.route)
)