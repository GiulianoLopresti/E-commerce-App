package com.example.looprex

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_muestraProductosYCategorias() {
        // Arrange
        val navController = createTestNavController()
        val authViewModel = createTestAuthViewModel()
        val productViewModel = createTestProductViewModel()
        val cartViewModel = createTestCartViewModel()
        val sessionManager = createTestSessionManager()

        // Act: mostrar Home directamente
        composeTestRule.setContent {
            TestNavGraph(
                navController = navController,
                authViewModel = authViewModel,
                productViewModel = productViewModel,
                cartViewModel = cartViewModel,
                sessionManager = sessionManager,
                startDestination = "home" // Iniciamos directo en Home
            )
        }

        // Esperar a que carguen los datos
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Laptop HP")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Assert: verificar que se muestran las categorías
        composeTestRule
            .onNodeWithText("Categorías")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Todas")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Electrónica")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Ropa")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Hogar")
            .assertIsDisplayed()

        // Assert: verificar que se muestra el título de productos
        composeTestRule
            .onNodeWithText("Productos")
            .assertIsDisplayed()

        // Assert: verificar que se muestran los productos
        composeTestRule
            .onNodeWithText("Laptop HP")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Mouse Logitech")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_filtraPorCategoria() {
        // Arrange
        val navController = createTestNavController()
        val authViewModel = createTestAuthViewModel()
        val productViewModel = createTestProductViewModel()
        val cartViewModel = createTestCartViewModel()
        val sessionManager = createTestSessionManager()

        // Act
        composeTestRule.setContent {
            TestNavGraph(
                navController = navController,
                authViewModel = authViewModel,
                productViewModel = productViewModel,
                cartViewModel = cartViewModel,
                sessionManager = sessionManager,
                startDestination = "home"
            )
        }

        // Esperar carga inicial
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Laptop HP")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Verificar que ambos productos están visibles
        composeTestRule
            .onNodeWithText("Laptop HP")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Mouse Logitech")
            .assertIsDisplayed()

        // Click en categoría "Electrónica"
        composeTestRule
            .onNodeWithText("Electrónica")
            .performClick()

        // Los productos de Electrónica siguen visibles (ambos son de esa categoría)
        composeTestRule
            .onNodeWithText("Laptop HP")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Mouse Logitech")
            .assertIsDisplayed()

        // Click en categoría "Ropa" (no tiene productos)
        composeTestRule
            .onNodeWithText("Ropa")
            .performClick()

        // Esperar un momento para que se actualice la UI
        composeTestRule.waitForIdle()

        // Verificar que aparece mensaje de "No se encontraron productos"
        composeTestRule
            .onNodeWithText("No se encontraron productos")
            .assertIsDisplayed()
    }
}