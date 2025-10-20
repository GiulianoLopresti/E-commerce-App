package com.example.looprex.ui.components.common.cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.looprex.R
import com.example.looprex.data.local.model.buy.BuyEntity // La entidad de Compra
import com.example.looprex.data.local.model.product.ProductEntity // La entidad de Producto
import com.example.looprex.ui.theme.LooprexTheme
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OrderStatusBadge(status: String) {
    val (backgroundColor, textColor, text) = when (status) {
        "Pendiente" -> Triple(Color(0xFFFFA726), Color.White, "Pendiente")
        "Completado" -> Triple(Color(0xFF66BB6A), Color.White, "Completado")
        "Cancelado" -> Triple(MaterialTheme.colorScheme.error, Color.White, "Cancelado")
        else -> Triple(Color.Gray, Color.White, status)
    }
    Surface(color = backgroundColor, shape = RoundedCornerShape(30)) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

// CAMBIO 1: La firma del Composable ahora refleja tus entidades
@Composable
fun OrderItemCard(
    buy: BuyEntity, // La compra general
    statusString: String,
    firstProduct: ProductEntity, // El primer producto para mostrar en la tarjeta
    productCount: Int, // El número total de productos en esta compra
) {
    Card(
        modifier = Modifier
            .width(375.dp)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                // Muestra la foto del primer producto
                Image(
                    painter = painterResource(id = R.drawable.hardware), // Placeholder
                    contentDescription = firstProduct.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.6f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color = Color.White),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OrderStatusBadge(status = statusString)

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val formattedDate = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale.getDefault()).format(Date(buy.buyDate))
                OrderDetailRow(label = "N° de compra:", value = buy.orderNumber)
                OrderDetailRow(label = "Fecha:", value = formattedDate)
                OrderDetailRow(label = "Producto:", value = firstProduct.name, maxLines = 2)
                OrderDetailRow(label = "Total:", value = "$${String.format("%,.2f", buy.total)}", isHighlight = true)
                OrderDetailRow(label = "Productos:", value = productCount.toString())
            }
        }
    }
}

@Composable
private fun OrderDetailRow(label: String, value: String, maxLines: Int = 1, isHighlight: Boolean = false) {
    Row {
        Text(
            text = "$label ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isHighlight) FontWeight.Bold else FontWeight.Normal,
            color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF0F0F0)
@Composable
private fun OrderItemCardPreview() {
    LooprexTheme {
        val sampleBuy = BuyEntity(
            buyId = 54321L,
            orderNumber = "LPX-102938",
            buyDate = System.currentTimeMillis(),
            subtotal = 1050.50,
            iva = 200.25,
            shipping = 0.0,
            total = 1250.75,
            paymentMethod = "Tarjeta de Crédito",
            statusId = 1L,
            addressId = 1L,
            userId = 1L
        )

        val sampleProduct = ProductEntity(
            productId = 1L,
            name = "ASUS Prime Radeon RX 9060 XT 16GB GDDR6 OC.",
            price = 559.59,
            description = "Descripción de ejemplo.",
            stock = 10,
            productPhoto = null,
            statusId = 1L,
            categoryId = 2L
        )

        val statusString = when(sampleBuy.statusId) {
            1L -> "Pendiente"
            2L -> "Completado"
            3L -> "Cancelado"
            else -> "Desconocido"
        }
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OrderItemCard(
                buy = sampleBuy,
                statusString = statusString,
                firstProduct = sampleProduct,
                productCount = 3,
            )
        }
    }
}