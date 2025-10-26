package com.example.looprex.ui.components.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.looprex.ui.theme.LooprexTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBarSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.padding(horizontal = 24.dp, vertical = 10.dp)) {

        SearchBar(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = {},

            active = false,
            onActiveChange = {},

            modifier = Modifier.fillMaxWidth(),

            // Placeholder y icono
            placeholder = { Text("Buscar...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Icono de búsqueda",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = onClearQuery) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Limpiar búsqueda",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else null,

            colors = SearchBarDefaults.colors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                inputFieldColors = SearchBarDefaults.inputFieldColors(
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    focusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    focusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            ),
            shape = SearchBarDefaults.dockedShape,
            ) {
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppTopBarSearchPreview() {
    LooprexTheme {
        AppTopBarSearch(
            query = "",
            onQueryChange = {}
        )
    }
}