package com.apprerum.creditcardtracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.apprerum.creditcardtracker.ui.screens.DashboardScreen

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object BankManagement : Screen("bank_management")
    object CardManagement : Screen("card_management")
    object StatementManagement : Screen("statement_management")
    object StatementDetail : Screen("statement_detail/{statementId}") {
        fun createRoute(statementId: String) = "statement_detail/$statementId"
    }
    object UnlinkedPayments : Screen("unlinked_payments")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")
    object Permission : Screen("permission")
    object BankSpend : Screen("bank_spend?month={month}&year={year}&financial={financial}&tab={tab}") {
        fun createRoute(month: Int, year: Int, financial: Boolean, tab: Int) = "bank_spend?month=$month&year=$year&financial=$financial&tab=$tab"
    }
    object WebView : Screen("webview?url={url}&title={title}") {
        fun createRoute(url: String, title: String) = "webview?url=$url&title=$title"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        // Other screens will be added as they are implemented
        composable(Screen.BankManagement.route) {
            // BankManagementScreen(navController)
        }
        composable(Screen.CardManagement.route) {
            // CardManagementScreen(navController)
        }
        composable(Screen.StatementManagement.route) {
            // StatementManagementScreen(navController)
        }
        composable(Screen.UnlinkedPayments.route) {
            // UnlinkedPaymentsScreen(navController)
        }
        composable(Screen.Analytics.route) {
            // AnalyticsScreen(navController)
        }
        composable(Screen.Settings.route) {
            // SettingsScreen(navController)
        }
    }
}
