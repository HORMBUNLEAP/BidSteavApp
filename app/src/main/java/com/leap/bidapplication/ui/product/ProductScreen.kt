package com.leap.bidapplication.ui.product

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.data.Product
import com.leap.bidapplication.data.asPrice
import com.leap.bidapplication.data.sampleProducts
import com.leap.bidapplication.ui.home.CategoryChip
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.IconButton
import com.leap.bidapplication.ui.favorites.FavoritesStore

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)
private val Gray = Color(0xFF6B7280)
private val CardBorder = Color(0xFFE5E7EB)
private val PageBg = Color(0xFFFAFAFC)

/** The two ways the user can look at the products. */
enum class ProductViewMode { List, Grid }

val productCategories = listOf("All", "Car", "Bed", "Electronic", "Other")

/**
 * Product tab: the user chooses between a list view and a grid view (top-right
 * toggle), and can filter by category. Tapping a product calls [onProductClick].
 */
@Composable
fun ProductScreen(onProductClick: (Product) -> Unit) {
    var mode by rememberSaveable { mutableStateOf(ProductViewMode.List) }
    var category by rememberSaveable { mutableStateOf("All") }
    val visible = remember(category) {
        sampleProducts.filter { category == "All" || it.category == category }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(PageBg)
            .statusBarsPadding()
    ) {
        // title + list/grid switch
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Product", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                Text("${visible.size} items", color = Gray, fontSize = 12.sp)
            }
            ViewModeToggle(mode = mode, onModeChange = { mode = it })
        }
        HorizontalDivider(color = CardBorder)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(productCategories) { name ->
                CategoryChip(name, selected = name == category, onClick = { category = name })
            }
        }

        if (visible.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Text("No products in this category", color = Gray, fontSize = 14.sp, modifier = Modifier.padding(top = 32.dp))
            }
        } else {
            Crossfade(
                targetState = mode,
                modifier = Modifier.weight(1f),
                animationSpec = tween(250),
                label = "productMode"
            ) { current ->
                when (current) {
                    ProductViewMode.List -> ProductList(visible, onProductClick)
                    ProductViewMode.Grid -> ProductGrid(visible, onProductClick)
                }
            }
        }
    }
}

// ───────────────────────── list / grid switch ─────────────────────────

@Composable
private fun ViewModeToggle(mode: ProductViewMode, onModeChange: (ProductViewMode) -> Unit) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(Color(0xFFEEF0FA))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ToggleButton(Icons.Filled.ViewList, "List view", mode == ProductViewMode.List) {
            onModeChange(ProductViewMode.List)
        }
        ToggleButton(Icons.Filled.GridView, "Grid view", mode == ProductViewMode.Grid) {
            onModeChange(ProductViewMode.Grid)
        }
    }
}

@Composable
private fun ToggleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (selected) Ink else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (selected) Color.White else Ink,
            modifier = Modifier.size(20.dp)
        )
    }
}

// ───────────────────────── list mode ─────────────────────────

@Composable
private fun ProductList(products: List<Product>, onClick: (Product) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products, key = { it.id }) { product -> ProductRow(product, onClick) }
    }
}

@Composable
fun ProductRow(product: Product, onClick: (Product) -> Unit) {
    Surface(
        onClick = { onClick(product) },
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductTile(
                product,
                Modifier.size(92.dp),
                iconSize = 48.dp,
                corner = 16.dp
            )

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    product.name,
                    color = Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    product.description,
                    color = Gray,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    product.price.asPrice(),
                    color = Accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(
                onClick = { FavoritesStore.toggle(product.id) }
            ) {
                Icon(
                    imageVector = if (FavoritesStore.isFavorite(product.id))
                        Icons.Filled.Favorite
                    else
                        Icons.Outlined.FavoriteBorder,
                    contentDescription = "Add to favorites",
                    tint = if (FavoritesStore.isFavorite(product.id))
                        Color(0xFFE53950)
                    else
                        Gray
                )
            }
        }
    }
}
// ───────────────────────── grid mode ─────────────────────────


@Composable
private fun ProductGrid(
    products: List<Product>,
    onClick: (Product) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            bottom = 20.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(products, key = { it.id }) { product ->

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                // Product image
                ProductTile(
                    product = product,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onClick(product) },
                    iconSize = 72.dp,
                    corner = 22.dp
                )

                // Favorite button
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {
                    IconButton(
                        onClick = {
                            FavoritesStore.toggle(product.id)
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (
                                FavoritesStore.isFavorite(product.id)
                            ) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },
                            contentDescription = if (
                                FavoritesStore.isFavorite(product.id)
                            ) {
                                "Remove from favorites"
                            } else {
                                "Add to favorites"
                            },
                            tint = if (
                                FavoritesStore.isFavorite(product.id)
                            ) {
                                Color(0xFFE53950)
                            } else {
                                Gray
                            },
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }
}

// ───────────────────────── shared picture ─────────────────────────

/** The product picture: a real photo if [Product.imageRes] is set, otherwise an icon on a colored tile. */
@Composable
internal fun ProductTile(
    product: Product,
    modifier: Modifier = Modifier,
    iconSize: Dp = 56.dp,
    corner: Dp = 16.dp,
) {
    val shape = RoundedCornerShape(corner)
    if (product.imageRes != null) {
        Image(
            painter = painterResource(product.imageRes),
            contentDescription = product.name,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(shape)
        )
    } else {
        Box(
            modifier
                .clip(shape)
                .background(product.tileColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(product.icon, contentDescription = product.name, tint = product.iconColor, modifier = Modifier.size(iconSize))
        }
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProductScreenPreview() {
    MaterialTheme {
        ProductScreen(
            onProductClick = {}
        )
    }
}