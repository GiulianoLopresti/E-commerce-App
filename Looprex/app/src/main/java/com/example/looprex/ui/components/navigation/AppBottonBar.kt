package com.example.looprex.ui.components.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.looprex.navigation.NavBottomItem
import androidx.compose.ui.unit.dp
import com.example.looprex.ui.theme.LooprexTheme

@Composable
fun AppBottomBar(
    currentRoute: String?,
    onNavItemClick: (String) -> Unit
) {
    val navItems = listOf(
        NavBottomItem.Home,
        NavBottomItem.Cart,
        NavBottomItem.Profile
    )

    NavigationBar(
        modifier = Modifier
            .padding(
                horizontal = 24.dp,
                vertical = 24.dp,
            )
            .clip(RoundedCornerShape(50.dp)),
        containerColor = MaterialTheme.colorScheme.surfaceVariant
    ) {
        navItems.forEach { item ->
            val isSelected = currentRoute == item.route.path

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavItemClick(item.route.path) },
                icon = {Icon(item.icon, contentDescription = item.title) },
                label = {
                    Text(item.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.secondary,
                    selectedTextColor = MaterialTheme.colorScheme.secondary,
                    unselectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppBottomBarPreview() {
    LooprexTheme {
        AppBottomBar(
            currentRoute = NavBottomItem.Home.route.path,
            onNavItemClick = {}
        )
    }
}