package com.example.stylematch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.stylematch.ui.AddItemScreen
import com.example.stylematch.ui.CalendarScreen
import com.example.stylematch.ui.OutfitsScreen
import com.example.stylematch.ui.SettingsScreen
import com.example.stylematch.ui.StyleViewModel
import com.example.stylematch.ui.WardrobeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                StyleMatchApp()
            }
        }
    }
}

@Composable
fun StyleMatchApp() {
    val nav = rememberNavController()
    val vm: StyleViewModel = viewModel()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
            if (route != "add") {
                NavigationBar {
                    NavigationBarItem(
                        selected = route == "wardrobe",
                        onClick = {
                            nav.navigate("wardrobe") {
                                popUpTo("wardrobe")
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Garde-robe") },
                        label = { Text("Garde-robe") }
                    )
                    NavigationBarItem(
                        selected = route == "outfits",
                        onClick = {
                            nav.navigate("outfits") {
                                popUpTo("wardrobe")
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Tenues") },
                        label = { Text("Tenues") }
                    )
                    NavigationBarItem(
                        selected = route == "calendar",
                        onClick = {
                            nav.navigate("calendar") {
                                popUpTo("wardrobe")
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendrier") },
                        label = { Text("Calendrier") }
                    )
                    NavigationBarItem(
                        selected = route == "settings",
                        onClick = {
                            nav.navigate("settings") {
                                popUpTo("wardrobe")
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Réglages") },
                        label = { Text("Réglages") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "wardrobe", modifier = Modifier.padding(padding)) {
            composable("wardrobe") { WardrobeScreen(vm) { nav.navigate("add") } }
            composable("add") { AddItemScreen(vm) { nav.popBackStack() } }
            composable("outfits") { OutfitsScreen(vm) }
            composable("calendar") { CalendarScreen(vm) }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}
