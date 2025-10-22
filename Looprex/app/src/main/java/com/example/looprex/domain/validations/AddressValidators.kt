package com.example.looprex.domain.validations

fun validateStreet(street: String): String? {
    if (street.isBlank()) return "La calle es obligatoria"
    if (street.length < 3) return "Mínimo 3 caracteres"
    return null
}

// Valida número
fun validateNumber(number: String): String? {
    if (number.isBlank()) return "El número es obligatorio"
    return null
}

// Valida que se haya seleccionado una comuna
fun validateComuna(comunaId: Long?): String? {
    if (comunaId == null || comunaId == 0L) return "Selecciona una comuna"
    return null
}

// Valida que se haya seleccionado una región
fun validateRegion(regionId: Long?): String? {
    if (regionId == null || regionId == 0L) return "Selecciona una región"
    return null
}