package com.example.looprex

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginExitoso_muestraHomeContent() {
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
                startDestination = "login"
            )
        }

        // Ingresar credenciales válidas
        composeTestRule
            .onNodeWithTag("email_field")
            .performTextInput("admin@looprex.cl")

        composeTestRule
            .onNodeWithTag("password_field")
            .performTextInput("Admin123!")

        // Click en botón de login
        composeTestRule
            .onNodeWithText("Iniciar Sesión")
            .performClick()

        // Esperar y verificar que apareció el Home
        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule
                .onAllNodesWithText("Categorías")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Assert: Home está visible
        composeTestRule
            .onNodeWithText("Categorías")
            .assertIsDisplayed()
    }

    @Test
    fun loginFallido_muestraError() {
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
                startDestination = "login"
            )
        }

        // Ingresar credenciales inválidas usando testTag
        composeTestRule
            .onNodeWithTag("email_field")
            .performTextInput("invalido@test.com")

        composeTestRule
            .onNodeWithTag("password_field")
            .performTextInput("wrongpass")

        // Click en botón
        composeTestRule
            .onNodeWithText("Iniciar Sesión")
            .performClick()

        // Esperar que aparezca Snackbar con error
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodesWithText("Credenciales inválidas", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Assert: verificar mensaje de error
        composeTestRule
            .onNodeWithText("Credenciales inválidas", substring = true)
            .assertIsDisplayed()
    }
}