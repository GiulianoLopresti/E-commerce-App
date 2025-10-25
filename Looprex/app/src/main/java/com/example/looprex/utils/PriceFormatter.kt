package com.example.looprex.utils

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {

    fun format(price: Int): String {
        val formatter = NumberFormat.getInstance(Locale("es", "CL"))
        return "$${formatter.format(price)}"
    }

    fun calculateIva(subtotal: Int): Int {
        return (subtotal * 0.19).toInt()
    }

    fun calculateTotal(subtotal: Int, shipping: Int): Int {
        val iva = calculateIva(subtotal)
        return subtotal + iva + shipping
    }
}