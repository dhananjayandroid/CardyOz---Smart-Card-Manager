package com.apprerum.creditcardtracker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.apprerum.creditcardtracker.ui.navigation.Screen
import com.apprerum.creditcardtracker.ui.theme.BackgroundDark

import com.apprerum.creditcardtracker.ui.theme.TextSecondary
import com.apprerum.creditcardtracker.ui.components.AdBanner
import com.apprerum.creditcardtracker.ui.screens.WebViewScreen
import com.apprerum.creditcardtracker.ui.screens.BankSpendScreen

@Composable
fun MainScreen(startDestination: String = Screen.Dashboard.route) {
    val navController = rememberNavController()

    val items = listOf(
        Screen.Dashboard,
        Screen.StatementManagement,
        Screen.Analytics,
        Screen.Settings
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = items.any { it.route == currentDestination?.route }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            if (showBottomBar) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp) // Maintain visual spacing from bottom edge
                ) {
                    // Ad Banner
                    AdBanner(modifier = Modifier.padding(bottom = 16.dp))

                    // Bottom Bar
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(36.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(36.dp))
                    ) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceEvenly,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            items.forEach { screen ->
                                val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                
                                androidx.compose.foundation.layout.Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable(
                                            interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                            indication = androidx.compose.material.ripple.rememberRipple(bounded = false, color = MaterialTheme.colorScheme.primary),
                                            onClick = {
                                                navController.navigate(screen.route) {
                                                    popUpTo(navController.graph.findStartDestination().id) {
                                                        saveState = true
                                                    }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            }
                                        ),
                                    contentAlignment = androidx.compose.ui.Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (screen) {
                                            Screen.Dashboard -> Icons.Default.Dashboard
                                            Screen.StatementManagement -> Icons.Default.Description
                                            Screen.Analytics -> Icons.Default.Analytics
                                            Screen.Settings -> Icons.Default.Settings
                                            else -> Icons.Default.Dashboard
                                        },
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Permission.route) {
                PermissionScreen(navController)
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(navController)
            }
            composable(Screen.StatementManagement.route) {
                StatementManagementScreen(navController)
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen(navController)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(navController)
            }
            composable(Screen.BankManagement.route) {
                BankManagementScreen(navController)
            }
            composable(Screen.CardManagement.route) {
                CardManagementScreen(navController)
            }
            composable(Screen.UnlinkedPayments.route) {
                UnlinkedPaymentsScreen(navController)
            }
            composable(Screen.StatementDetail.route) {
                StatementDetailScreen(navController)
            }
            composable(
                route = Screen.BankSpend.route,
                arguments = listOf(
                    androidx.navigation.navArgument("month") { type = androidx.navigation.NavType.IntType },
                    androidx.navigation.navArgument("year") { type = androidx.navigation.NavType.IntType },
                    androidx.navigation.navArgument("financial") { type = androidx.navigation.NavType.BoolType },
                    androidx.navigation.navArgument("tab") { type = androidx.navigation.NavType.IntType }
                )
            ) { backStackEntry ->
                val month = backStackEntry.arguments?.getInt("month") ?: 0
                val year = backStackEntry.arguments?.getInt("year") ?: 2024
                val financial = backStackEntry.arguments?.getBoolean("financial") ?: false
                val tab = backStackEntry.arguments?.getInt("tab") ?: 0
                BankSpendScreen(navController, month, year, financial, tab)
            }
            composable(
                route = Screen.WebView.route,
                arguments = listOf(
                    androidx.navigation.navArgument("url") { type = androidx.navigation.NavType.StringType },
                    androidx.navigation.navArgument("title") { type = androidx.navigation.NavType.StringType }
                )
            ) { backStackEntry ->
                val url = backStackEntry.arguments?.getString("url") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: ""
                WebViewScreen(navController, url, title)
            }
        }
    }
}
