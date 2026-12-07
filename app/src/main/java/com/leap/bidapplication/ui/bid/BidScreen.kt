package com.leap.bidapplication.ui.bid

import android.R.attr.onClick
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.data.BidStore
import com.leap.bidapplication.data.Product
import com.leap.bidapplication.data.asPrice
import com.leap.bidapplication.data.findProduct
import com.leap.bidapplication.ui.product.ProductTile

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)
private val Gray = Color(0xFF6B7280)
private val CardBorder = Color(0xFFE5E7EB)
private val PageBg = Color(0xFFFAFAFC)
private val Green = Color(0xFF1F8A4C)

/**
 * "Bid" tab: every product the user has placed a bid on.
 * Tapping one opens its detail page, where the bid can be raised, lowered or withdrawn.
 */
@Composable
fun BidScreen(
    onProductClick: (Product) -> Unit,
    onBrowse: () -> Unit,
) {
    // Reading BidStore.all here makes the list update when a bid changes.
    val myBids = BidStore.all.entries
        .mapNotNull { (id, amount) ->
            findProduct(id)?.let { product ->
                product to amount
            }
        }
        .sortedBy { it.first.id }


    Column(
        Modifier
            .fillMaxSize()
            .background(PageBg)
            .statusBarsPadding()
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text("My Bids", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                if (myBids.isEmpty()) "No active bids" else "${myBids.size} active bid" + if (myBids.size > 1) "s" else "",
                color = Gray,
                fontSize = 12.sp
            )
        }
        HorizontalDivider(color = CardBorder)

        if (myBids.isEmpty()) {
            EmptyBids(onBrowse)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myBids, key = { it.first.id }) { (product, amount) ->
                    BidCard(product, amount, onProductClick)
                }
            }
        }
    }
}

@Composable
private fun BidCard(product: com.leap.bidapplication.data.Product, myBid: Int, onClick: (Product) -> Unit) {
    Surface(
        onClick = { onClick(product) },
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProductTile(product, Modifier.size(84.dp), iconSize = 44.dp, corner = 16.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        product.name,
                        color = Ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFE4F5EB))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text("Leading", color = Green, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Your bid: ${myBid.asPrice()}", color = Accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Current price: ${product.price.asPrice()}", color = Gray, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AccessTime, null, tint = Ink, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(product.timeLeft, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}


@Composable
private fun EmptyBids(onBrowse: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Gavel, null, tint = Accent, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(14.dp))
        Text("You haven't placed any bids yet", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "Open a product and place a bid. It will show up here.",
            color = Gray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onBrowse,
            colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Browse products", fontWeight = FontWeight.SemiBold)
        }
    }
}