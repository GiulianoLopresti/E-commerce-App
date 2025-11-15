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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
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
import com.example.looprex.ui.viewmodel.cart.CartViewModel
import com.example.looprex.ui.viewmodel.product.ProductViewModel

@Composable
fun HomeScreen(
    navController: NavHostController,
    productViewModel: ProductViewModel,
    cartViewModel: CartViewModel
) {
    val uiState by productViewModel.uiState.collectAsStateWithLifecycle()
    val cartState by cartViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        productViewModel.refreshDataSilently()
    }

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
            navController.navigate("product/${product.productId}")
        },
        currentRoute = "home",
        onNavItemClick = { route ->
            if (route != "home") {
                navController.navigate(route) {
                    popUpTo("home") {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        },
        cartItemCount = cartState.quantities.values.sum()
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
    onNavItemClick: (String) -> Unit,
    cartItemCount: Int
) {
    Scaffold(
        topBar = {
            AppTopBarSearch(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onClearQuery = { onSearchQueryChange("") }
            )
        },
        bottomBar = {
            AppBottomBar(
                currentRoute = currentRoute,
                onNavItemClick = onNavItemClick,
                cartItemCount = cartItemCount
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