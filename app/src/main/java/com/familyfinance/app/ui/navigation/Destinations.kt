package com.familyfinance.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.ui.graphics.vector.ImageVector

/** Все маршруты навигации приложения. */
object Routes {
    const val DASHBOARD = "dashboard"
    const val TRANSACTIONS = "transactions"
    const val STATISTICS = "statistics"
    const val BUDGETS = "budgets"
    const val GOALS = "goals"
    const val CATEGORIES = "categories"
    const val MEMBERS = "members"

    const val ADD_TRANSACTION = "add_transaction"
    const val ARG_TRANSACTION_ID = "transactionId"
    fun addTransaction(transactionId: Long? = null): String =
        if (transactionId == null) "$ADD_TRANSACTION?$ARG_TRANSACTION_ID=-1"
        else "$ADD_TRANSACTION?$ARG_TRANSACTION_ID=$transactionId"
}

/** Пункт нижней навигации. */
data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Routes.DASHBOARD, "Главная", Icons.Filled.Home),
    BottomNavItem(Routes.TRANSACTIONS, "Операции", Icons.AutoMirrored.Filled.ReceiptLong),
    BottomNavItem(Routes.STATISTICS, "Отчёты", Icons.Filled.PieChart),
    BottomNavItem(Routes.BUDGETS, "Бюджет", Icons.Filled.AccountBalanceWallet),
    BottomNavItem(Routes.GOALS, "Цели", Icons.Filled.Savings)
)
