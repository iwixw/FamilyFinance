package com.familyfinance.app.ui.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Savings
import androidx.compose.ui.graphics.vector.ImageVector

/** Реестр иконок категорий: строковый ключ хранится в БД, здесь он связывается с вектором. */
object CategoryIcons {

    private val icons: Map<String, ImageVector> = mapOf(
        "groceries" to Icons.Filled.ShoppingCart,
        "transport" to Icons.Filled.DirectionsCar,
        "home" to Icons.Filled.Home,
        "restaurant" to Icons.Filled.Restaurant,
        "health" to Icons.Filled.Favorite,
        "entertainment" to Icons.Filled.Movie,
        "clothing" to Icons.Filled.Checkroom,
        "phone" to Icons.Filled.Smartphone,
        "child" to Icons.Filled.ChildCare,
        "salary" to Icons.Filled.Payments,
        "freelance" to Icons.Filled.Laptop,
        "gift" to Icons.Filled.CardGiftcard,
        "education" to Icons.Filled.School,
        "pets" to Icons.Filled.Pets,
        "travel" to Icons.Filled.FlightTakeoff,
        "savings" to Icons.Filled.Savings,
        "other" to Icons.Filled.Category
    )

    /** Список ключей для выбора иконки в редакторе категории. */
    val allKeys: List<String> = icons.keys.toList()

    fun forKey(key: String): ImageVector = icons[key] ?: Icons.Filled.Category
}
