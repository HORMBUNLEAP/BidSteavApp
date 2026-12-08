package com.leap.bidapplication.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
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
import com.leap.bidapplication.Components.SurfaceGray
import com.leap.bidapplication.Model.AuctionItem
import com.leap.bidapplication.Model.browseCategories

// ───────────────────────── BrowsePage ─────────────────────────
@Composable
fun BrowseScreen(onCategory: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = browseCategories.filter { it.contains(query, ignoreCase = true) }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(12.dp))
        TextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Search", color = Color.Gray) },
            trailingIcon = { Icon(Icons.Outlined.Search, null, tint = Color.Gray) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = SurfaceGray, unfocusedContainerColor = SurfaceGray,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(filtered) { cat ->
                Column(Modifier.clickable { onCategory(cat) }) {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(cat, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Default.ChevronRight, null)
                    }
                    HorizontalDivider(color = SurfaceGray)
                }
            }
        }
    }
}

// ───────────────────────── Browse_Headphones (category list) ─────────────────────────
enum class SortOption(val label: String) { Relevance("Relevance"), PriceLow("Price: low"), PriceHigh("Price: high"), EndingSoon("Ending soon") }

@Composable
fun ItemListScreen(
    title: String,
    items: List<AuctionItem>,
    onBack: () -> Unit,
    onItemClick: (Int) -> Unit,
    onFavorite: (Int) -> Unit
) {
    var sort by remember { mutableStateOf(SortOption.Relevance) }
    var sortMenu by remember { mutableStateOf(false) }

    val sorted = remember(items, sort) {
        when (sort) {
            SortOption.Relevance -> items
            SortOption.PriceLow -> items.sortedBy { it.currentBid }
            SortOption.PriceHigh -> items.sortedByDescending { it.currentBid }
            SortOption.EndingSoon -> items.sortedBy { it.endsInSeconds }
        }
    }

    Column(Modifier.fillMaxSize()) {
        BidTopBar(title, onBack)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChipBox(icon = Icons.Default.Tune, label = null) }
                    items(listOf("Category", "Brand", "Price")) { FilterChipBox(label = it) }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${sorted.size} products", fontSize = 11.sp, color = Color.Gray)
                    Box {
                        Row(Modifier.clickable { sortMenu = true }, verticalAlignment = Alignment.CenterVertically) {
                            Text("Sort by ", fontSize = 11.sp)
                            Text(sort.label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                            SortOption.entries.forEach { o ->
                                DropdownMenuItem(text = { Text(o.label) }, onClick = { sort = o; sortMenu = false })
                            }
                        }
                    }
                }
            }
            items(sorted, key = { it.id }) { item ->
                AuctionCard(item, { onItemClick(item.id) }, { onFavorite(item.id) })
            }
        }
    }
}

@Composable
private fun FilterChipBox(label: String?, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).background(SurfaceGray).padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(16.dp))
        if (label != null) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(16.dp))
        }
    }
}

@Composable
fun BidTopBar(title: String, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        Text(title, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        IconButton({}) { Icon(Icons.Outlined.Search, "Search", Modifier.size(20.dp)) }
    }
}