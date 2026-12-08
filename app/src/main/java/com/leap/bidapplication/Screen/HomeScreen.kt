package com.leap.bidapplication.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.Components.AuctionCard
import com.leap.bidapplication.Components.FavoriteButton
import com.leap.bidapplication.Components.ItemImage
import com.leap.bidapplication.Components.PriceRow
import com.leap.bidapplication.Components.SectionHeader
import com.leap.bidapplication.Components.SurfaceGray
import com.leap.bidapplication.Model.AuctionItem
import com.leap.bidapplication.Model.formatTimeLeftShort
import com.leap.bidapplication.Model.homeTabs

@Composable
fun HomeScreen(
    items: List<AuctionItem>,
    username: String,
    onItemClick: (Int) -> Unit,
    onFavorite: (Int) -> Unit
) {
    var tab by remember { mutableStateOf("All") }
    val featured = items.maxByOrNull { it.bidCount }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text("Hello $username", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    items(homeTabs) { t ->
                        Column(Modifier.clickable { tab = t }) {
                            Text(
                                t, fontSize = 12.sp,
                                fontWeight = if (t == tab) FontWeight.Bold else FontWeight.Normal,
                                color = if (t == tab) Color.Black else Color.Gray
                            )
                            if (t == tab) Box(Modifier.padding(top = 4.dp).width(14.dp).height(2.dp).background(Color.Black))
                        }
                    }
                }
            }
        }

        if (featured != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    SectionHeader("Ending soon", "See all")
                    Spacer(Modifier.height(8.dp))
                    FeaturedCard(featured, { onItemClick(featured.id) }, { onFavorite(featured.id) })
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) { SectionHeader("Recommended for you") }

        items(items, key = { it.id }) { item ->
            AuctionCard(item, { onItemClick(item.id) }, { onFavorite(item.id) })
        }
    }
}

@Composable
private fun FeaturedCard(item: AuctionItem, onClick: () -> Unit, onFavorite: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(20.dp)).background(SurfaceGray).clickable(onClick = onClick)
    ) {
        ItemImage(Modifier.width(132.dp).fillMaxHeight(), 56)
        Column(Modifier.weight(1f).padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(item.category, fontSize = 10.sp, color = Color.Gray)
                FavoriteButton(item.isFavorite, onFavorite)
            }
            PriceRow(item)
            Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2)
            Spacer(Modifier.weight(1f))
            Text("${item.bidCount} bids · ${formatTimeLeftShort(item.endsInSeconds)}", fontSize = 10.sp, color = Color.Gray)
        }
    }
}