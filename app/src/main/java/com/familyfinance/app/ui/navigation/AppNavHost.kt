package com.familyfinance.app.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.familyfinance.app.ui.screens.budgets.BudgetsScreen
import com.familyfinance.app.ui.screens.categories.CategoriesScreen
import com.familyfinance.app.ui.screens.dashboard.DashboardScreen
import com.familyfinance.app.ui.screens.goals.GoalsScreen
import com.familyfinance.app.ui.screens.members.MembersScreen
import com.familyfinance.app.ui.screens.statistics.StatisticsScreen
import com.familyfinance.app.ui.screens.transaction.AddEditTransactionScreen
import com.familyfinance.app.ui.screens.transactions.TransactionsScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD
    ) {
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                contentPadding = contentPadding,
                onAddTransaction = { navController.navigate(Routes.addTransaction()) },
                onEditTransaction = { id -> navController.navigate(Routes.addTransaction(id)) },
                onSeeAllTransactions = { navController.navigate(Routes.TRANSACTIONS) },
                onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                onOpenMembers = { navController.navigate(Routes.MEMBERS) }
            )
        }
        composable(Routes.TRANSACTIONS) {
            TransactionsScreen(
                contentPadding = contentPadding,
                onAddTransaction = { navController.navigate(Routes.addTransaction()) },
                onEditTransaction = { id -> navController.navigate(Routes.addTransaction(id)) }
            )
        }
        composable(Routes.STATISTICS) {
            StatisticsScreen(contentPadding = contentPadding)
        }
        composable(Routes.BUDGETS) {
            BudgetsScreen(contentPadding = contentPadding)
        }
        composable(Routes.GOALS) {
            GoalsScreen(contentPadding = contentPadding)
        }
        composable(
            route = "${Routes.ADD_TRANSACTION}?${Routes.ARG_TRANSACTION_ID}={${Routes.ARG_TRANSACTION_ID}}",
            arguments = listOf(
                navArgument(Routes.ARG_TRANSACTION_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) {
            AddEditTransactionScreen(
                contentPadding = contentPadding,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.CATEGORIES) {
            CategoriesScreen(
                contentPadding = contentPadding,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.MEMBERS) {
            MembersScreen(
                contentPadding = contentPadding,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
