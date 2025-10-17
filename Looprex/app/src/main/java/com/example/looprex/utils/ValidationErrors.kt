package com.example.looprex.utils


object ValidationErrors {
    object Email {
        const val EMPTY = "El correo no puede estar vacío."
        const val INVALID_FORMAT = "El formato del correo no es válido."
        const val EXIST = "El correo ya está registrado."
    }

    object Password {
        const val EMPTY = "La contraseña no puede estar vacía."
        const val INVALID_FORMAT = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número."
        const val NOT_MATCH = "Las contraseñas no coinciden."
        const val EMPTY_NEW_PASSWORD = "La nueva contraseña no puede estar vacía."
    }

    object Name {
        const val EMPTY = "El nombre no puede estar vacío."
        const val INVALID_LENGTH = "El nombre debe tener al menos 3 caracteres."
    }

    object LastName {
        const val EMPTY = "El apellido no puede estar vacío."
        const val INVALID_LENGTH = "El apellido debe tener al menos 3 caracteres."
    }

    const val PHONE_EMPTY = "El teléfono no puede estar vacío."
    const val PHONE_INVALID = "El teléfono debe tener 9 dígitos."
    const val ADDRESS_EMPTY = "La dirección no puede estar vacía."
    const val CITY_EMPTY = "La ciudad no puede estar vacía."
    const val REGION_EMPTY = "La región no puede estar vacía."
}