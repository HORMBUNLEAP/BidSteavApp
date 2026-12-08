package com.leap.bidapplication.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.data.Product
import com.leap.bidapplication.data.sampleProducts
import com.leap.bidapplication.ui.product.ProductRow
import com.leap.bidapplication.ui.product.productCategories

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)
private val Gray = Color(0xFF6B7280)
private val CardBorder = Color(0xFFE5E7EB)
private val PageBg = Color(0xFFFAFAFC)
private val LogoGreen = Color(0xFF00551F)
private val IconButtonBg = Color(0xFFEEF0FA)

/**
 * One auction row.
 * [imageRes] is a drawable such as R.drawable.bmw_m5. While it is null a gradient
 * placeholder with a car icon is shown, so you can add real photos later.
 */
data class AuctionItem(
    val title: String,
    val priceLabel: String,
    val timeLabel: String,
    val imageRes: Int? = null,
    val placeholderTint: Color = Color(0xFF9CA3AF),
    val category: String = "Car",
    val priceValue: Int = 0,
    val minutesLeft: Int = 0,
)

private const val MORE_CHIP = "More"
private val categories = listOf("All", "Car", "Bed", "Electronic", "Other", MORE_CHIP)
private val filterCategories = categories - MORE_CHIP

private val currentAuctions = listOf(
    AuctionItem("2022 BMW M5", "Current Bid: $85,000", "Ending in 2h 15m", placeholderTint = Color(0xFF8E959E), category = "Car", priceValue = 85_000, minutesLeft = 135),
    AuctionItem("Wireless Headphones Pro", "Current Bid: $320", "Ending in 1h 05m", placeholderTint = Color(0xFF5A68E1), category = "Electronic", priceValue = 320, minutesLeft = 65),
    AuctionItem("2021 Porsche 911 GT3", "Current Bid: $140,000", "Ending in 8h 45m", placeholderTint = Color(0xFF2F7FD8), category = "Car", priceValue = 140_000, minutesLeft = 525),
    AuctionItem("Queen Bed Frame", "Current Bid: $760", "Ending in 1d 4h", placeholderTint = Color(0xFFE0762B), category = "Bed", priceValue = 760, minutesLeft = 1680),
)

private val featuredVehicles = listOf(
    AuctionItem("2020 Lamborghini Huracan Evo", "Reserve Price: $180,000", "Starts in 1d 4h", placeholderTint = Color(0xFFE8731C), category = "Car"),
)

private val upcomingAuctions = listOf(
    AuctionItem("2022 Ferrari Roma", "Starts at $200,000", "Starts in 3d 12h", placeholderTint = Color(0xFF9AA0A8), category = "Car"),
)

@Composable
fun HomeScreen(
    onFilterClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onViewAllClick: () -> Unit = {},
    onAuctionClick: (AuctionItem) -> Unit = {},
    onProductClick: (Product) -> Unit = {},
) {
    var filter by rememberSaveable(stateSaver = AuctionFilterSaver) { mutableStateOf(AuctionFilter()) }
    var showFilter by rememberSaveable { mutableStateOf(false) }

    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val visibleAuctions = remember(filter, selectedCategory) {
        currentAuctions
            .filter { selectedCategory == "All" || it.category == selectedCategory }
            .applyFilter(filter)
    }

    val filteredProducts = remember(selectedCategory) {
        sampleProducts.filter { selectedCategory == "All" || it.category == selectedCategory }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(PageBg)
            .statusBarsPadding()
    ) {
        HomeHeader(
            filterActive = !filter.isDefault,
            onFilterClick = {
                showFilter = true
                onFilterClick()
            },
            onSearchClick = onSearchClick,
            onNotificationsClick = onNotificationsClick,
        )
        HorizontalDivider(color = CardBorder)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    HeroBanner()
                }
            }

            item(key = "top_deals_header") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader("Top Deals", onViewAll = onViewAllClick)
                }
            }

            item(key = "category_chips") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(productCategories, key = { it }) { name ->
                        CategoryChip(
                            text = name,
                            selected = name == selectedCategory,
                            onClick = { selectedCategory = name }
                        )
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item(key = "empty_products") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No products in this category", color = Gray, fontSize = 14.sp)
                    }
                }
            } else {
                items(filteredProducts, key = { "product_${it.id}" }) { product ->
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        ProductRow(product = product, onClick = onProductClick)
                    }
                }
            }

            item(key = "current_auctions_header") {
                Box(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader("Current Auctions", onViewAll = onViewAllClick)
                }
            }

            if (visibleAuctions.isEmpty()) {
                item(key = "empty_auctions") {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        EmptyResults(onReset = {
                            filter = AuctionFilter()
                            selectedCategory = "All"
                        })
                    }
                }
            } else {
                items(visibleAuctions, key = { "auction_${it.title}" }) { item ->
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        AuctionCard(item, onAuctionClick)
                    }
                }
            }

            val filteredFeatured = featuredVehicles.filter { selectedCategory == "All" || it.category == selectedCategory }
            if (filteredFeatured.isNotEmpty()) {
                item(key = "featured_header") {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader("Featured Vehicles")
                    }
                }
                items(filteredFeatured, key = { "featured_${it.title}" }) { item ->
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        AuctionCard(item, onAuctionClick)
                    }
                }
            }

            val filteredUpcoming = upcomingAuctions.filter { selectedCategory == "All" || it.category == selectedCategory }
            if (filteredUpcoming.isNotEmpty()) {
                item(key = "upcoming_header") {
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader("Upcoming Auctions")
                    }
                }
                items(filteredUpcoming, key = { "upcoming_${it.title}" }) { item ->
                    Box(Modifier.padding(horizontal = 20.dp)) {
                        AuctionCard(item, onAuctionClick)
                    }
                }
            }
        }
    }

    if (showFilter) {
        FilterSheet(
            initial = filter,
            categories = filterCategories,
            onApply = { filter = it },
            onDismiss = { showFilter = false },
        )
    }
}

@Composable
private fun EmptyResults(onReset: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No auctions match your filters", color = Gray, fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            "Reset filters",
            color = Accent,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable(onClick = onReset)
                .padding(8.dp)
        )
    }
}

// ───────────────────────── header ─────────────────────────

@Composable
private fun HomeHeader(
    filterActive: Boolean,
    onFilterClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LogoGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Gavel, null, tint = Color.Black, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text("Steav", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.weight(1f))
        RoundIconButton(Icons.Outlined.Tune, "Filter", onFilterClick, showBadge = filterActive)
        Spacer(Modifier.width(10.dp))
        RoundIconButton(Icons.Outlined.Search, "Search", onSearchClick)
        Spacer(Modifier.width(10.dp))
        RoundIconButton(Icons.Outlined.NotificationsNone, "Notifications", onNotificationsClick)
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
    showBadge: Boolean = false,
) {
    Box(Modifier.size(40.dp)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(IconButtonBg)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = description, tint = Color(0xFF1F2340), modifier = Modifier.size(22.dp))
        }
        if (showBadge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Accent)
                    .border(1.5.dp, Color.White, CircleShape)
            )
        }
    }
}

// ───────────────────────── hero banner ─────────────────────────

/** Pass a drawable (e.g. R.drawable.live_auctions) as [imageRes] to use a real photo. */
@Composable
private fun HeroBanner(imageRes: Int? = null) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(136.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF0B1226), Color(0xFF1E4FA0))))
    ) {
        if (imageRes != null) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Filled.DirectionsCar, null,
                tint = Color.White.copy(alpha = 0.25f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 24.dp)
                    .size(110.dp)
            )
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB3000000))))
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 18.dp, bottom = 16.dp)
        ) {
            Text("Live Auctions", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text("Bid on premium vehicles now", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
        }
    }
}

// ───────────────────────── sections ─────────────────────────

@Composable
private fun SectionHeader(title: String, onViewAll: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (onViewAll != null) {
            Text(
                "View all",
                color = Accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onViewAll)
            )
        }
    }
}

@Composable
internal fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(if (selected) Color.Black else Color.White)
            .border(1.dp, if (selected) Color.Black else CardBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = if (selected) Color.White else Ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ───────────────────────── auction card ─────────────────────────

@Composable
private fun AuctionCard(item: AuctionItem, onClick: (AuctionItem) -> Unit) {
    Surface(
        onClick = { onClick(item) },
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuctionImage(item)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 19.sp)
                Spacer(Modifier.height(4.dp))
                Text(item.priceLabel, color = Gray, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccessTime, null, tint = Ink, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(item.timeLabel, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun AuctionImage(item: AuctionItem) {
    val shape = RoundedCornerShape(10.dp)
    if (item.imageRes != null) {
        Image(
            painter = painterResource(item.imageRes),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 84.dp, height = 68.dp)
                .clip(shape)
        )
    } else {
        Box(
            Modifier
                .size(width = 84.dp, height = 68.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(item.placeholderTint.copy(alpha = 0.55f), item.placeholderTint)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.DirectionsCar, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(34.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen(
            onFilterClick = {},
            onSearchClick = {},
            onNotificationsClick = {},
            onViewAllClick = {},
            onAuctionClick = {},
            onProductClick = {},
        )
    }
}