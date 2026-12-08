package com.leap.bidapplication.Components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.Model.AuctionItem
import com.leap.bidapplication.Model.formatPrice
import com.leap.bidapplication.Model.formatTimeLeftShort

val SurfaceGray = Color(0xFFF4F4F4)
val BidRed = Color(0xFFE5173F)

enum class BottomTab(val route: String, val label: String, val selected: ImageVector, val unselected: ImageVector) {
    Home("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    Browse("browse", "Browse", Icons.Filled.Search, Icons.Outlined.Search),
    Bids("bids", "My bids", Icons.Filled.Gavel, Icons.Outlined.Gavel),
    Profile("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun BidBottomBar(currentRoute: String?, onSelect: (BottomTab) -> Unit) {
    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
        BottomTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = { Icon(if (selected) tab.selected else tab.unselected, tab.label) },
                label = { Text(tab.label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent,
                    selectedIconColor = Color.Black,
                    selectedTextColor = Color.Black,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}

/** Placeholder product image – swap for Coil AsyncImage(item.imageUrl) */
@Composable
fun ItemImage(modifier: Modifier = Modifier, iconSize: Int = 72) {
    Box(modifier.clip(RoundedCornerShape(20.dp)).background(SurfaceGray), contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.Headphones, null, Modifier.size(iconSize.dp), tint = Color(0xFF2B2B2B))
    }
}

@Composable
fun FavoriteButton(isFav: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier.size(28.dp).clip(CircleShape).background(Color.White).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            "Favorite", Modifier.size(16.dp)
        )
    }
}

@Composable
fun AuctionCard(item: AuctionItem, onClick: () -> Unit, onFavorite: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clickable(onClick = onClick)) {
        Box {
            ItemImage(Modifier.fillMaxWidth().aspectRatio(1f))
            FavoriteButton(item.isFavorite, onFavorite, Modifier.align(Alignment.TopEnd).padding(8.dp))
            TimeChip(item.endsInSeconds, Modifier.align(Alignment.BottomStart).padding(8.dp))
        }
        Spacer(Modifier.height(8.dp))
        PriceRow(item)
        Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text("Model: ${item.model}", fontSize = 10.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${item.bidCount} bids", fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
fun PriceRow(item: AuctionItem, size: Int = 14) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            formatPrice(item.currentBid), fontSize = size.sp, fontWeight = FontWeight.Bold,
            color = if (item.previousBid != null) BidRed else Color.Black
        )
        item.previousBid?.let {
            Spacer(Modifier.width(6.dp))
            Text(formatPrice(it), fontSize = (size - 4).sp, color = Color.Gray, textDecoration = TextDecoration.LineThrough)
        }
    }
}

@Composable
fun TimeChip(seconds: Long, modifier: Modifier = Modifier) {
    Text(
        formatTimeLeftShort(seconds),
        modifier = modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.75f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        color = Color.White, fontSize = 10.sp
    )
}

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (action != null) Text(action, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.clickable(onClick = onAction))
    }
}