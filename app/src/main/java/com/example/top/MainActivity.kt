package com.example.top

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.top.ui.detail.DetailScreen
import com.example.top.ui.edit.EditScreen
import com.example.top.ui.list.ListScreen
import com.example.top.ui.stats.StatsScreen
import com.example.top.ui.theme.TopTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TopTheme {
                val nav = rememberNavController()
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            val current = nav.currentBackStackEntry?.destination?.route
                            NavigationBarItem(
                                selected = current == "list",
                                onClick = { nav.navigate("list") { launchSingleTop = true } },
                                icon = { Icon(Icons.Default.List, null) },
                                label = { Text("Коллекция") }
                            )
                            NavigationBarItem(
                                selected = current == "stats",
                                onClick = { nav.navigate("stats") { launchSingleTop = true } },
                                icon = { Icon(Icons.Default.Info, null) },
                                label = { Text("Статистика") }
                            )
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = nav,
                        startDestination = "list",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("list") {
                            ListScreen(
                                onAdd = { nav.navigate("edit/0") },
                                onOpen = { id -> nav.navigate("detail/$id") }
                            )
                        }
                        composable("detail/{id}") { back ->
                            val id = back.arguments?.getString("id")?.toLongOrNull() ?: 0L
                            DetailScreen(
                                id = id,
                                onBack = { nav.popBackStack() },
                                onEdit = { nav.navigate("edit/$id") }
                            )
                        }
                        composable("edit/{id}") { back ->
                            val id = back.arguments?.getString("id")?.toLongOrNull() ?: 0L
                            EditScreen(id = id, onDone = { nav.popBackStack() })
                        }
                        composable("stats") { StatsScreen() }
                    }
                }
            }
        }
    }
}