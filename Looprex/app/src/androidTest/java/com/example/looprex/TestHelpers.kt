package com.example.looprex


import android.content.Context
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import com.example.looprex.data.repository.*
import com.example.looprex.fakes.FakeProductsApi
import com.example.looprex.fakes.FakeUsersApi
import com.example.looprex.storage.SessionManager
import com.example.looprex.ui.viewmodel.auth.AuthViewModel
import com.example.looprex.ui.viewmodel.cart.CartViewModel
import com.example.looprex.ui.viewmodel.product.ProductViewModel

// Crear NavController de test
fun createTestNavController(): TestNavHostController {
    val context = ApplicationProvider.getApplicationContext<Context>()
    return TestNavHostController(context).apply {
        navigatorProvider.addNavigator(ComposeNavigator())
    }
}

// Crear repositorios con APIs fake
fun createTestUserRepository(): UserRepository {
    return UserRepository(api = FakeUsersApi())
}

fun createTestProductRepository(): ProductRepository {
    return ProductRepository(api = FakeProductsApi())
}

fun createTestCategoryRepository(): CategoryRepository {
    return CategoryRepository(api = FakeProductsApi())
}

// Crear ViewModels de test
fun createTestAuthViewModel(): AuthViewModel {
    return AuthViewModel(createTestUserRepository())
}

fun createTestProductViewModel(): ProductViewModel {
    return ProductViewModel(
        createTestProductRepository(),
        createTestCategoryRepository()
    )
}

fun createTestCartViewModel(): CartViewModel {
    return CartViewModel()
}

// Crear SessionManager de test (usa Context de test)
fun createTestSessionManager(): SessionManager {
    val context = ApplicationProvider.getApplicationContext<Context>()
    return SessionManager(context)
}