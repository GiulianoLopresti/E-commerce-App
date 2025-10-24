package com.example.looprex.domain.validations

//valida Rut
fun validateRut(rut: String): String? {
    if (rut.isEmpty()) return "El RUT es obligatorio"

    if (!rut.contains("-")) return "Formato inválido (ej: 12345678-9)"

    val parts = rut.split("-")
    if (parts.size != 2) return "Formato inválido"

    val number = parts[0]
    val dv = parts[1]

    if (!number.all { it.isDigit() } || number.length !in 7..8) {
        return "El rut debe tner 7-8 dígitos"
    }

    if (dv.length != 1 || (!dv[0].isDigit()) && dv[0].uppercaseChar() != 'K') {
        return "Digito verificador inválido"
    }
    return null
}
// validad contraseña actual (no vacia)
fun validateCurrentPassword(password: String): String? {
    if (password.isBlank()) return "Ingresa tu contraseña actual"
    return null
}

fun validateNewPassword(currentPassword: String, newPassword: String): String? {
    val strongError = validateStrongPassword(newPassword)
    if (strongError != null) return strongError

    if (newPassword == currentPassword) {
        return "La nueva contraseña no puede ser igual a la actual"
    }

    return null
}

fun validateConfirmNewPassword(newPassword: String, confirmPassword: String): String? {
    if (confirmPassword.isBlank()) return "Confirma tu contraseña"
    if (confirmPassword != newPassword) return "Las contraseñas no coinciden"
    return null
}