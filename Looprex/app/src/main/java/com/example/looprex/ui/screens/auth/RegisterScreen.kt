package com.example.looprex.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.looprex.R
import com.example.looprex.ui.components.common.MainButton
import com.example.looprex.ui.components.common.TextButtonRe
import com.example.looprex.ui.components.common.inputs.AppOutlinedTextField
import com.example.looprex.ui.components.common.inputs.EmailField
import com.example.looprex.ui.components.common.inputs.PasswordField
import com.example.looprex.ui.theme.LooprexTheme
import com.example.looprex.ui.viewmodel.auth.AuthViewModel

@Composable
fun RegisterScreen(
    vm: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onGoLogin: () -> Unit
) {
    val state by vm.register.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMsg) {
        state.errorMsg?.let { error ->
            snackbarHostState.showSnackbar(
                message = error,
                duration = SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(state.success) {
        if (state.success) {
            snackbarHostState.showSnackbar(
                message = "Usuario creado exitosamente.",
                duration = SnackbarDuration.Short
            )
            onRegisterSuccess()
        }
    }

    RegisterContent(
        name = state.name,
        lastName = state.lastName,
        email = state.email,
        phone = state.phone,
        pass = state.pass,
        confirm = state.confirm,
        nameError = state.nameError,
        lastNameError = state.lastNameError,
        emailError = state.emailError,
        phoneError = state.phoneError,
        passError = state.passError,
        confirmError = state.confirmError,
        canSubmit = state.canSubmit,
        isSubmitting = state.isSubmitting,
        errorMsg = state.errorMsg,
        onNameChange = vm::onNameChange,
        onLastNameChange = vm::onLastNameChange,
        onEmailChange = vm::onRegisterEmailChange,
        onPhoneChange = vm::onPhoneChange,
        onPassChange = vm::onRegisterPassChange,
        onConfirmChange = vm::onConfirmChange,
        onSubmit = vm::submitRegister,
        onGoLogin = onGoLogin,
        snackbarHostState = snackbarHostState
    )
}
// El 'Stateless Composable' que se encarga solo de la UI.
@Composable
private fun RegisterContent(
    modifier: Modifier = Modifier,
    name: String,
    lastName: String,
    email: String,
    phone: String,
    pass: String,
    confirm: String,
    nameError: String?,
    lastNameError: String?,
    emailError: String?,
    phoneError: String?,
    passError: String?,
    confirmError: String?,
    canSubmit: Boolean,
    isSubmitting: Boolean,
    errorMsg: String?,
    onNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onPassChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onGoLogin: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    var showPass by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    )
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(60.dp))

                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Looprex Logo",
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Crear Cuenta",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Completa tus datos para registrarte",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AppOutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = name,
                        onValueChange = onNameChange,
                        label = "Nombre",
                        isError = nameError != null,
                        errorText = nameError
                    )
                    AppOutlinedTextField(
                        modifier = Modifier.weight(1f),
                        value = lastName,
                        onValueChange = onLastNameChange,
                        label = "Apellido",
                        isError = lastNameError != null,
                        errorText = lastNameError
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                EmailField(
                    value = email,
                    onValueChange = onEmailChange,
                    isError = emailError != null,
                    errorText = emailError
                )
                Spacer(modifier = Modifier.height(16.dp))

                AppOutlinedTextField(
                    value = phone,
                    onValueChange = onPhoneChange,
                    label = "Teléfono",
                    isError = phoneError != null,
                    errorText = phoneError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Spacer(modifier = Modifier.height(16.dp))

                PasswordField(
                    value = pass,
                    onValueChange = onPassChange,
                    label = "Contraseña",
                    isError = passError != null,
                    errorText = passError
                )
                Spacer(modifier = Modifier.height(16.dp))

                PasswordField(
                    value = confirm,
                    onValueChange = onConfirmChange,
                    label = "Confirmar Contraseña",
                    isError = confirmError != null,
                    errorText = confirmError
                )

                Spacer(modifier = Modifier.height(32.dp))

                MainButton(
                    text = "Registrarse",
                    onClick = onSubmit,
                    enabled = canSubmit,
                    isLoading = isSubmitting
                )

                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Row(
                modifier = Modifier
                    .padding(vertical = 24.dp)
                    .align(Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¿Ya tienes cuenta?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
                TextButtonRe(
                    modifier = Modifier,
                    text = "Inicia Sesión",
                    onClick = onGoLogin
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    LooprexTheme {
        RegisterContent(
            name = "", lastName = "", email = "", phone = "", pass = "", confirm = "",
            nameError = "El nombre es requerido.",
            lastNameError = null, emailError = null, phoneError = null,
            passError = null, confirmError = null, canSubmit = false, isSubmitting = false,
            errorMsg = null, onNameChange = {}, onLastNameChange = {}, onEmailChange = {},
            onPhoneChange = {}, onPassChange = {}, onConfirmChange = {}, onSubmit = {}, onGoLogin = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}