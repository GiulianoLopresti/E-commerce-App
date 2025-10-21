package com.example.looprex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.looprex.data.local.model.category.CategoryEntity
import com.example.looprex.data.local.model.product.ProductEntity
import com.example.looprex.ui.components.common.CategoryButton
import com.example.looprex.ui.components.common.cards.ProductGridItem
import com.example.looprex.ui.components.navigation.AppBottomBar
import com.example.looprex.ui.components.navigation.AppTopBarSearch
import com.example.looprex.ui.components.state.LoadingState
import com.example.looprex.ui.theme.LooprexTheme
import com.example.looprex.ui.viewmodel.product.ProductViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    productViewModel: ProductViewModel
) {
    val uiState by productViewModel.uiState.collectAsStateWithLifecycle()

    HomeContent(
        searchQuery = uiState.searchQuery,
        onSearchQueryChange = productViewModel::onSearchQueryChange,
        categories = uiState.categories,
        selectedCategoryId = uiState.selectedCategoryId,
        onCategorySelected = productViewModel::onCategorySelected,
        products = uiState.filteredProducts,
        isLoading = uiState.isLoading,
        error = uiState.error,
        onProductClick = { product ->
            // TODO: Navegar a DetailScreen con el productId
            // navController.navigate("${Routes.Detail.path}/${product.productId}")
        },
        currentRoute = "home",
        onNavItemClick = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    )
}

@Composable
private fun HomeContent(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    categories: List<CategoryEntity>,
    selectedCategoryId: Long?,
    onCategorySelected: (Long?) -> Unit,
    products: List<ProductEntity>,
    isLoading: Boolean,
    error: String?,
    onProductClick: (ProductEntity) -> Unit,
    currentRoute: String,
    onNavItemClick: (String) -> Unit
) {
    Scaffold(
        topBar = {
            AppTopBarSearch(
                query = searchQuery,
                onQueryChange = onSearchQueryChange
            )
        },
        bottomBar = {
            AppBottomBar(
                currentRoute = currentRoute,
                onNavItemClick = onNavItemClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Sección de categorías
            CategorySection(
                categories = categories,
                selectedCategoryId = selectedCategoryId,
                onCategorySelected = onCategorySelected
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Contenido principal
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingState(message = "Cargando productos...")
                    }
                }
                error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
                products.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se encontraron productos",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                else -> {
                    ProductsGrid(
                        products = products,
                        onProductClick = onProductClick
                    )
                }
            }
        }
    }
}

@Composable
private fun CategorySection(
    categories: List<CategoryEntity>,
    selectedCategoryId: Long?,
    onCategorySelected: (Long?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        // Título "Categorías"
        Text(
            text = "Categorías",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Row de categorías
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Botón "Todas"
            item {
                CategoryButton(
                    modifier = Modifier,
                    text = "Todas",
                    isSelected = selectedCategoryId == null,
                    onClick = { onCategorySelected(null) }
                )
            }

            // Botones de categorías
            items(categories) { category ->
                CategoryButton(
                    modifier = Modifier,
                    text = category.name,
                    isSelected = selectedCategoryId == category.categoryId,
                    onClick = { onCategorySelected(category.categoryId) }
                )
            }
        }
    }
}

@Composable
private fun ProductsGrid(
    products: List<ProductEntity>,
    onProductClick: (ProductEntity) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Productos",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
        )

        // Grid de productos
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(products) { product ->
                ProductGridItem(
                    product = product,
                    onProductClick = onProductClick
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    LooprexTheme {
        val sampleCategories = listOf(
            CategoryEntity(categoryId = 1L, name = "Tarjetas de Graficas"),
            CategoryEntity(categoryId = 2L, name = "Ram"),
            CategoryEntity(categoryId = 3L, name = "Procesadores")
        )

        val sampleProducts = listOf(
            ProductEntity(
                productId = 1L,
                stock = 15,
                productPhoto = null,
                name = "ASUS ROG Strix RTX 4090",
                description = "Tarjeta gráfica de alto rendimiento",
                price = 1899990.0,
                statusId = 1L,
                categoryId = 1L
            ),
            ProductEntity(
                productId = 2L,
                stock = 30,
                productPhoto = null,
                name = "Ram DDR5 Corsair Vengeance",
                description = "32GB 5600MHz",
                price = 129990.0,
                statusId = 1L,
                categoryId = 2L
            ),
            ProductEntity(
                productId = 3L,
                stock = 20,
                productPhoto = null,
                name = "AMD Ryzen 9 7950X",
                description = "16 núcleos 32 hilos",
                price = 599990.0,
                statusId = 1L,
                categoryId = 3L
            )
        )

        HomeContent(
            searchQuery = "",
            onSearchQueryChange = {},
            categories = sampleCategories,
            selectedCategoryId = null,
            onCategorySelected = {},
            products = sampleProducts,
            isLoading = false,
            error = null,
            onProductClick = {},
            currentRoute = "home",
            onNavItemClick = {}
        )
    }
}