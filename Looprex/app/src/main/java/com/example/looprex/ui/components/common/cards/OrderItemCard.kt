package com.example.looprex.ui.components.common.cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.looprex.data.model.Order
import com.example.looprex.data.model.OrderStatus
import com.example.looprex.ui.theme.LooprexTheme

@Composable
fun OrderStatusBadge(status: OrderStatus) {

    val (backgroundColor, textColor, text) = when (status) {
        OrderStatus.PENDING -> Triple(Color(0xFFFFA726), Color.White, "Pendiente")
        OrderStatus.COMPLETED -> Triple(Color(0xFF66BB6A), Color.White, "Completada")
        OrderStatus.CANCELLED -> Triple(MaterialTheme.colorScheme.error, Color.White, "Cancelada")
    }
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(30)
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelLarge, // Usar fontWeight directo del estilo
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun OrderItemCard(order: Order, onDetailsClick: () -> Unit) { // Mantenego el parámetro por si lo necesito en el futuro
    Card(
        modifier = Modifier
            .width(375.dp) // Ancho fijo para scroll horizontal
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
            modifier = Modifier
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Image(
                    painter = painterResource(id = R.drawable.hardware),
                    contentDescription = order.productName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.6f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(color = Color.White),
                    contentScale = ContentScale.Fit
                )
                if (order.productCount > 1) {
                    Surface(
                        modifier = Modifier.padding(8.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f)
                    ) {
                        Text(
                            text = "+${order.productCount - 1}",
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OrderStatusBadge(status = order.status)

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OrderDetailRow(label = "N° de pedido:", value = order.orderNumber)
                OrderDetailRow(label = "Fecha:", value = order.orderDate)
                OrderDetailRow(label = "Producto:", value = order.productName, maxLines = 2)
                OrderDetailRow(label = "Total:", value = "$${String.format("%,.3f", order.total)}", isHighlight = true)
                OrderDetailRow(label = "Productos:", value = order.productCount.toString())
            }
        }
    }
}

@Composable
private fun OrderDetailRow(
    label: String,
    value: String,
    maxLines: Int = 1,
    isHighlight: Boolean = false
) {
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

@Preview(showBackground = true, backgroundColor = 0xFF1A202C)
@Composable
private fun OrderItemCardPreview() {
    LooprexTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val pendingOrder = Order(
                id = "1",
                orderNumber = "123AABB",
                orderDate = "14 de enero de 2025",
                productName = "ASUS Prime Radeon RX 9060 XT 16GB GDDR6 OC.",
                total = 559.590,
                productCount = 3,
                imageUrl = "",
                status = OrderStatus.PENDING
            )
            OrderItemCard(order = pendingOrder, onDetailsClick = {})
        }
    }
}