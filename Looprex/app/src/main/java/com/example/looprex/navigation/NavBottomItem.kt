package com.example.looprex.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavBottomItem(
    val route: Routes,
    val title: String,
    val icon: ImageVector
) {
    object Home : NavBottomItem(Routes.Home, "Inicio", Icons.Outlined.Home)
    object Cart : NavBottomItem(Routes.Cart, "Carro", Icons.Outlined.ShoppingCart)
    object Profile : NavBottomItem(Routes.Profile, "Perfil", Icons.Outlined.PersonOutline)
}