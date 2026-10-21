package com.example.spendwise.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spendwise.data.AuthRepository
import com.example.spendwise.ui.analytics.AnalyticsScreen
import com.example.spendwise.ui.auth.LoginScreen
import com.example.spendwise.ui.auth.SignUpScreen
import com.example.spendwise.ui.expense.ExpenseScreen
import com.example.spendwise.ui.home.HomeScreen
import com.example.spendwise.ui.home.HomeViewModel
import com.example.spendwise.ui.profile.ProfileScreen
import com.example.spendwise.ui.theme.ThemeViewModel

@Composable
fun AppNavGraph(themeViewModel: ThemeViewModel = viewModel()) {
    val navController = rememberNavController()
    val isLoggedIn = AuthRepository().isLoggedIn
    val startDestination = if (isLoggedIn) Routes.HOME else Routes.LOGIN
    val isDarkMode by themeViewModel.isDarkMode.collectAsState()

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onSignUpClick = { navController.navigate(Routes.SIGNUP) },
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                })
        }

        composable(Routes.SIGNUP) {
            SignUpScreen(
                onLoginClick = { navController.popBackStack() },
                onSignUpSuccess = { navController.popBackStack() })
        }

        composable(Routes.PROFILE) {
            val logoutViewModel: HomeViewModel = viewModel()
            ProfileScreen(
                isDarkMode = isDarkMode,
                onThemeChanged = { enabled -> themeViewModel.setDarkMode(enabled) },
                onNavigateBack = { navController.popBackStack() },
                onLoggedOut = {
                    logoutViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0)
                    }
                }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onAddExpenseClick = {
                    navController.navigate(Routes.EXPENSE)
                },
                onExpenseClick = { expenseId ->
                    navController.navigate("${Routes.EXPENSE}?expenseId=$expenseId")
                },
                onAnalyticsClick = {
                    navController.navigate("analytics")
                },
                onProfileClick = {
                    navController.navigate(Routes.PROFILE)
                }
            )
        }

        composable("analytics") {
            val viewModel: HomeViewModel = viewModel()
            val state by viewModel.HomeUiState.collectAsState()

            AnalyticsScreen(
                state = state,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "${Routes.EXPENSE}?expenseId={expenseId}", arguments = listOf(
                navArgument("expenseId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getString("expenseId")

            ExpenseScreen(
                expenseId = expenseId, onNavigateBack = { navController.popBackStack() })
        }
    }
}