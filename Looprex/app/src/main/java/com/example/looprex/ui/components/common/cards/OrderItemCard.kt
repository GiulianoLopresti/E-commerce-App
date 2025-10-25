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
import androidx.compose.ui.unit.dp
import com.example.looprex.R
import com.example.looprex.data.local.model.buy.BuyEntity // La entidad de Compra
import com.example.looprex.data.local.model.product.ProductEntity // La entidad de Producto
import com.example.looprex.utils.PriceFormatter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OrderStatusBadge(status: String) {
    val (backgroundColor, textColor, text) = when (status) {
        "Pendiente" -> Triple(Color(0xFFFFA726), Color.White, "Pendiente")
        "Completado" -> Triple(Color(0xFF66BB6A), Color.White, "Completado")
        "En envío" -> Triple(Color(0xFF42A5F5), Color.White, "En envío")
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
            containerColor = MaterialTheme.colorScheme.tertiary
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
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val formattedDate =
                            SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale.getDefault()).format(
                                Date(buy.buyDate)
                            )
                        OrderDetailRow(label = "N° de compra:", value = buy.orderNumber)
                        OrderDetailRow(label = "Fecha:", value = formattedDate)
                        OrderDetailRow(label = "Producto:", value = firstProduct.name, maxLines = 2)
                        OrderDetailRow(label = "Productos:", value = productCount.toString())
                        OrderDetailRow(label = "Total:", value = PriceFormatter.format(buy.total), isHighlight = true)
                    }
                }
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
            color = MaterialTheme.colorScheme.primary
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