package com.example.looprex.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.looprex.R
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.TextButtonRe
import com.example.looprex.ui.components.common.inputs.EmailField
import com.example.looprex.ui.components.common.inputs.PasswordField
import com.example.looprex.ui.theme.LooprexTheme


@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    val isFormValid = email.isNotBlank() && password.isNotBlank()

    Box(
        modifier = Modifier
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
                onValueChange = {
                    email = it
                    emailError = false
                },
                isError = emailError
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Campo Contraseña
            PasswordField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = false
                },
                isError = passwordError
            )

            Spacer(modifier = Modifier.height(100.dp))

            // Botón Iniciar Sesión
            MainButton(
                modifier = Modifier,
                text = "Iniciar Sesión",
                onClick = {
                    if (isFormValid) {
                        onLoginSuccess()
                    } else {
                        if (email.isBlank()) emailError = true
                        if (password.isBlank()) passwordError = true
                    }
                },
                enabled = isFormValid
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
        LoginScreen(
            onLoginSuccess = {},
            onGoRegister = {}
        )
    }
}