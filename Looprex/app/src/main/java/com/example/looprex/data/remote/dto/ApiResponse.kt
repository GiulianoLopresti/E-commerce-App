package com.example.looprex.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Clase genérica que representa la respuesta estándar de todos los microservicios.
 *
 * Todos los endpoints del backend responden con esta estructura:
 * {
 *   "success": true/false,
 *   "statusCode": 200,
 *   "message": "Mensaje descriptivo",
 *   "data": { ... }, // Puede ser objeto o lista
 *   "count": 10 // Solo cuando data es una lista
 * }
 *
 * @param T Tipo de dato que viene en el campo "data"
 */
data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("statusCode")
    val statusCode: Int,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: T? = null,

    @SerializedName("count")
    val count: Int? = null
)