
package com.leap.bidapplication.ui.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.data.Product
import com.leap.bidapplication.ui.product.ProductRow

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)
private val Gray = Color(0xFF6B7280)

@Composable
fun FavoritesScreen(
    onProductClick: (Product) -> Unit,
    onBrowse: () -> Unit
) {
    val favorites = FavoritesStore.products

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFC))
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                "My Favorites",
                color = Ink,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                "${favorites.size} saved products",
                color = Gray,
                fontSize = 12.sp
            )
        }

        HorizontalDivider(color = Color(0xFFE5E7EB))

        if (favorites.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = Accent,
                    modifier = Modifier.size(60.dp)
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    "No favorites yet",
                    color = Ink,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Save products you like by tapping the heart icon.",
                    color = Gray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onBrowse,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Ink
                    )
                ) {
                    Text("Browse products")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = 20.dp,
                    vertical = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.id }) { product ->
                    ProductRow(
                        product = product,
                        onClick = onProductClick
                    )
                }
            }
        }
    }
}
