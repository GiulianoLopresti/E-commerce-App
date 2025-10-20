package com.example.looprex.ui.components.common.cards

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.looprex.R
import com.example.looprex.ui.theme.LooprexTheme
import com.example.looprex.data.local.model.product.ProductEntity

@Composable
fun ProductGridItem(
    product: ProductEntity,
    onProductClick: (ProductEntity) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick(product) }
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ){
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hardware),
                // CAMBIO 2: Accede a las propiedades de ProductEntity
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color = MaterialTheme.colorScheme.primary),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(40.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$${product.price}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}
//
//
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartItemCard(
    product: ProductEntity
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.hardware),
                contentDescription = product.name,
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color = MaterialTheme.colorScheme.primary),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "$${product.price}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Envolvemos el TextField en una Box para limitar su tamaño
                Box(modifier = Modifier.width(100.dp)) {
                    TextField(
                        value = "1 u.",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .height(48.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            //  color del borde
                            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            disabledIndicatorColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(5.dp),
                    )
                }
            }

            // Alineamos el botón de borrar abajo a la derecha
            Column(
                modifier = Modifier.height(100.dp), // Damos altura a la columna para que el Space se expanda
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Spacer(modifier = Modifier.weight(1f)) // Empuja el botón hacia abajo
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
@Preview(showBackground = true, widthDp = 200)
@Composable
private fun ProductGridItemPreview() {
    LooprexTheme {

        val sampleProduct = ProductEntity(
            productId = 1L,
            name = "ASUS Prime Radeon RX 9060 XT 16GB GDDR6 OC",
            price = 559.59,
            description = "Una descripción de ejemplo para el producto que se muestra en la tarjeta.",
            stock = 50,
            productPhoto = null,
            statusId = 1L,
            categoryId = 2L
        )
        ProductGridItem(product = sampleProduct, onProductClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun CartItemCardPreview() {
    LooprexTheme {

        val sampleProduct = ProductEntity(
            productId = 1L,
            name = "ASUS Prime Radeon RX 9060 XT 16GB GDDR6 OC.",
            price = 559.59,
            description = "Descripción de ejemplo para el producto dentro del carrito de compras.",
            stock = 10,
            productPhoto = null,
            statusId = 1L,
            categoryId = 2L
        )
        CartItemCard(
            product = sampleProduct
        )
    }
}
