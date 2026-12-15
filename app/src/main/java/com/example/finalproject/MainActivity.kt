package com.example.finalproject


import android.R.attr.type
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.finalproject.navigation.Routes
import com.example.finalproject.navigation.bottomTabs
import com.example.finalproject.screens.CatalogScreen
import com.example.finalproject.screens.FavoriteScreen
import com.example.finalproject.screens.HairstyleDetailsScreen
import com.example.finalproject.screens.ProfileScreen
import com.example.finalproject.ui.theme.FinalProjectTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinalProjectTheme {
                HomeScreen()
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route ?: Routes.Profile.route
    val isTabScreen = bottomTabs.any { it.route == currentRoute}
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (isTabScreen){
                NavigationBar{
                     bottomTabs.forEach { tab ->
                         NavigationBarItem(
                             selected = currentRoute == tab.route,
                             onClick = {
                                 navController.navigate(tab.route){
                                     popUpTo(navController.graph.findStartDestination().id){
                                         saveState = true
                                     }
                                     launchSingleTop = true
                                     restoreState = true
                                 }
                             },
                             icon = {
                                 Icon(
                                     painter = painterResource(tab.icon),
                                     contentDescription = tab.title
                                 )
                             },
                             label ={
                                 Text(tab.title)
                             }
                         )
                     }
                 }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.Profile.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Profile.route) {
                ProfileScreen()
            }
            composable(Routes.Catalog.route){
                CatalogScreen(
                    onOpenHairstyle = { id ->
                        navController.navigate(Routes.HairstyleDetails.createRoute(id))
                    }
                )

            }
            composable(Routes.Favorite.route){
                FavoriteScreen()
            }
            composable(
                route = Routes.HairstyleDetails.route,
                arguments = listOf(
                    navArgument(Routes.HairstyleDetails.ARG_ID) {
                        type = NavType.StringType
                    }
                )
            ) { entry ->
                val hairstyleId = entry.arguments
                    ?.getString(Routes.HairstyleDetails.ARG_ID)
                    .orEmpty()
                HairstyleDetailsScreen(
                    hairstyleId = hairstyleId,
                    onBack = { navController.popBackStack() }
                )
            }

        }

    }



}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FinalProjectTheme {
        HomeScreen()
    }
}

