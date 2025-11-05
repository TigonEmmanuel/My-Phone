package com.example.myphone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myphone.navigation.BottomNavItem
import com.example.myphone.ui.permissions.HandlePermissions
import com.example.myphone.ui.theme.screen.ContactDetailScreen
import com.example.myphone.ui.screen.ContactListScreen
import com.example.myphone.ui.screen.MapScreen
import com.example.myphone.ui.screen.SettingsScreen
import com.example.myphone.ui.theme.MyPhoneTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyPhoneTheme {
                HandlePermissions {
                    ContactApp()
                }
            }
        }
    }
}

@Composable
fun ContactApp() {
    val navController = rememberNavController()

    // ✅ FIX 1: The "Map" item is now UNCOMMENTED and back in the navigation list.
    val navItems = listOf(
        BottomNavItem("Contact", Icons.Default.Person, "contact_detail"),
        BottomNavItem("List", Icons.Default.Home, "contact_list"),
        BottomNavItem("Map", Icons.Default.LocationOn, "map"), // This is back
        BottomNavItem("Settings", Icons.Default.Settings, "settings")
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                navItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavigation(
            modifier = Modifier.padding(innerPadding),
            navController = navController
        )
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier, navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = "contact_list",
        modifier = modifier
    ) {
        composable("contact_list") {
            ContactListScreen()
        }
        composable("contact_detail") {
            ContactDetailScreen()
        }
        // ✅ FIX 2: The "map" destination is now UNCOMMENTED.
        composable("map") {
            MapScreen()
        }
        composable("settings") {
            SettingsScreen()
        }
    }
}
