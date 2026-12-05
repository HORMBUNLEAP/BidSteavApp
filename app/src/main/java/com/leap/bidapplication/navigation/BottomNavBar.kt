package com.leap.bidapplication.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)

private class TabItem(
    val route: Route,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

// To add or remove a tab, edit this list (and tabRoutes in AppNavigator.kt).
private val tabs = listOf(
    TabItem(Route.Home, "Home", Icons.Outlined.Home, Icons.Filled.Home),
    TabItem(Route.Product, "Product", Icons.Outlined.ShoppingBag, Icons.Filled.ShoppingBag),
    TabItem(Route.Bid, "Bid", Icons.Outlined.Gavel, Icons.Filled.Gavel),
    TabItem(Route.Profile, "Profile", Icons.Outlined.Person, Icons.Filled.Person),
)

@Composable
fun BottomNavBar(
    current: Route,
    onSelect: (Route) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        HorizontalDivider(color = Color(0xFFE5E7EB))
        NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
            tabs.forEach { tab ->
                val selected = tab.route == current
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(tab.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.label
                        )
                    },
                    label = { Text(tab.label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Accent,
                        selectedTextColor = Accent,
                        unselectedIconColor = Ink,
                        unselectedTextColor = Ink,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}