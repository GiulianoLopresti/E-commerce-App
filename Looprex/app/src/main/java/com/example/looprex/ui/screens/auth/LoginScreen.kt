package com.example.looprex.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.looprex.R
import com.example.looprex.storage.SessionManager
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.TextButtonRe
import com.example.looprex.ui.components.common.inputs.EmailField
import com.example.looprex.ui.components.common.inputs.PasswordField
import com.example.looprex.ui.theme.LooprexTheme
import com.example.looprex.ui.viewmodel.auth.AuthViewModel


@Composable
fun LoginScreen(
    vm: AuthViewModel,
    sessionManager: SessionManager,
    onLoginSuccess: (Long) -> Unit,
    onGoRegister: () -> Unit
) {

    val state by vm.login.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.success) {
        if (state.success) {
            val userId = state.userId ?: 1L
            sessionManager.saveSession(userId)
            vm.clearLoginResult()
            onLoginSuccess(userId)
        }
    }

    LaunchedEffect(state.errorMsg) {
        state.errorMsg?.let { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Short
            )
            kotlinx.coroutines.delay(2000)
            vm.clearLoginError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LoginContent(
            modifier = Modifier.padding(paddingValues),
            email = state.email,
            pass = state.pass,
            emailError = state.emailError,
            passError = state.passError,
            canSubmit = state.canSubmit,
            isSubmitting = state.isSubmitting,
            onEmailChange = vm::onLoginEmailChange,
            onPassChange = vm::onLoginPassChange,
            onSubmit = vm::submitLogin,
            onGoRegister = onGoRegister
        )
    }


    LoginContent(
        email = state.email,                                 // Valor de email
        pass = state.pass,                                   // Valor de password
        emailError = state.emailError,                       // Error de email
        passError = state.passError,                         // (Opcional) error de pass en login
        canSubmit = state.canSubmit,                         // Habilitar botón
        isSubmitting = state.isSubmitting,                   // Loading
        onEmailChange = vm::onLoginEmailChange,              // Handler email
        onPassChange = vm::onLoginPassChange,                // Handler pass
        onSubmit = vm::submitLogin,                          // Acción enviar
        onGoRegister = onGoRegister
    )
}

@Composable
private fun LoginContent(
    modifier: Modifier = Modifier,
    email: String,                                           // Campo email
    pass: String,                                            // Campo contraseña
    emailError: String?,                                     // Error de email
    passError: String?,                                      // Error de password (opcional)
    canSubmit: Boolean,                                      // Habilitar botón
    isSubmitting: Boolean,                                   // Flag loading
    onEmailChange: (String) -> Unit,                         // Handler cambio email
    onPassChange: (String) -> Unit,                          // Handler cambio password
    onSubmit: () -> Unit,                                    // Acción enviar
    onGoRegister: () -> Unit

) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Logo
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Looprex Logo",
                modifier = Modifier.size(80.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Título
            Text(
                text = "Looprex",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Normal
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Subtítulo
            Text(
                text = "Inicia sesión para continuar",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondary
            )

            Spacer(modifier = Modifier.height(80.dp))

            // Campo Email
            EmailField(
                value = email,
                onValueChange = onEmailChange,
                isError = emailError != null,
                errorText = emailError
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Campo Contraseña
            PasswordField(
                value = pass,
                onValueChange = onPassChange,
                isError = passError != null,
                errorText = passError
            )

            Spacer(modifier = Modifier.height(100.dp))

            // Botón Iniciar Sesión
            MainButton(
                modifier = Modifier,
                text = "Iniciar Sesión",
                onClick = onSubmit,
                enabled = canSubmit,
                isLoading = isSubmitting
            )

            Spacer(modifier = Modifier.weight(1f))

            // Texto inferior
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "¿No tienes cuenta?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondary
                )
                TextButtonRe(
                    modifier = Modifier,
                    text = "Regístrate",
                    onClick = onGoRegister
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LooprexTheme{
        LoginContent(
            email = "test@example.com",
            pass = "password",
            emailError = null,
            passError = null,
            canSubmit = true,
            isSubmitting = false,
            onEmailChange = {},
            onPassChange = {},
            onSubmit = {},
            onGoRegister = {}
        )
    }
}