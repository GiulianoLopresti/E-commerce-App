package com.example.looprex.navigation

sealed class Routes(val path: String){

    object Home: Routes("home")
    object Cart: Routes("cart")
    object Checkout: Routes("checkout")
    object Profile: Routes("profile")
    object Login: Routes("login")
    object Register: Routes("register")
    object PersonalData: Routes("personalData")
    object Address: Routes("address")
    object Security: Routes("security")
    object Orders: Routes("orders")
    object Detail: Routes("detail")
    object Products: Routes("products")
    object OrderConfirmation: Routes("orderConfirmation")
    object ProductDetail: Routes("product")
    object Splash: Routes("splash")
}