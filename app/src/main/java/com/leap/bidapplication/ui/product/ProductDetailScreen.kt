package com.leap.bidapplication.ui.product

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.leap.bidapplication.data.BidStore
import com.leap.bidapplication.data.asPrice
import com.leap.bidapplication.data.bidIncrement
import com.leap.bidapplication.data.findProduct
import com.leap.bidapplication.data.minBid

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)
private val Gray = Color(0xFF6B7280)
private val CardBorder = Color(0xFFE5E7EB)
private val Green = Color(0xFF1F8A4C)

/**
 * Detail page for one product.
 * The user picks a bid with the - / + buttons: higher or lower, but never below the
 * minimum bid. Once a bid is placed it can be updated (raised or lowered) or withdrawn.
 */
@Composable
fun ProductDetailScreen(productId: Int, onBack: () -> Unit) {
    val product = remember(productId) { findProduct(productId) }
    if (product == null) {
        ProductNotFound(onBack)
        return
    }

    val step = product.bidIncrement()
    val minBid = product.minBid
    val myBid = BidStore.myBid(product.id)            // null when the user has not bid yet
    var amount by rememberSaveable(product.id) { mutableIntStateOf(myBid ?: minBid) }
    val currentBid = maxOf(product.price, myBid ?: 0)

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // top bar
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Ink)
            }
            Text(
                "Product details",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(48.dp)) // balances the back button so the title stays centered
        }

        // scrolling content
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            ProductTile(
                product,
                Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                iconSize = 110.dp,
                corner = 28.dp
            )

            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE8F3FC))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(product.category, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Outlined.AccessTime, null, tint = Ink, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(product.timeLeft, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }

            Spacer(Modifier.height(10.dp))
            Text(product.name, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)

            // current bid summary
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF5F7FB))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Current bid", color = Gray, fontSize = 12.sp)
                    Text(currentBid.asPrice(), color = Ink, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${product.bids + if (myBid != null) 1 else 0} bids", color = Gray, fontSize = 12.sp)
                    if (myBid != null) {
                        Text("You are leading", color = Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // bid selector
            Spacer(Modifier.height(20.dp))
            Text("Your bid", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StepButton(Icons.Filled.Remove, "Lower bid", enabled = amount - step >= minBid) {
                    amount -= step
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(amount.asPrice(), color = Ink, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Minimum bid: ${minBid.asPrice()}", color = Gray, fontSize = 12.sp)
                }
                StepButton(Icons.Filled.Add, "Raise bid", enabled = true) {
                    amount += step
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Each step is ${step.asPrice()}. You can raise or lower your bid, but not below the minimum.",
                color = Gray,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(22.dp))
            Text("Description", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(product.description, color = Gray, fontSize = 14.sp, lineHeight = 21.sp)

            Spacer(Modifier.height(22.dp))
            Text("Details", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            DetailRow("Condition", product.condition)
            DetailRow("Location", product.location)
            DetailRow("Category", product.category)
            DetailRow("Lot number", "#${1000 + product.id}")

            Spacer(Modifier.height(24.dp))
        }

        // bottom action bar
        Column {
            HorizontalDivider(color = CardBorder)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (myBid != null) {
                    OutlinedButton(
                        onClick = {
                            BidStore.withdraw(product.id)   // TODO: also tell your server
                            amount = minBid
                        },
                        modifier = Modifier.height(54.dp),
                        shape = RoundedCornerShape(27.dp),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Text("Withdraw", color = Ink, fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = { BidStore.place(product.id, amount) },   // TODO: also send to your server
                    enabled = myBid == null || amount != myBid,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Ink,
                        contentColor = Color.White,
                        disabledContainerColor = Ink.copy(alpha = 0.35f),
                        disabledContentColor = Color.White
                    )
                ) {
                    val verb = when {
                        myBid == null -> "Place bid"
                        amount > myBid -> "Raise bid"
                        amount < myBid -> "Lower bid"
                        else -> "Bid placed"
                    }
                    Text("$verb  •  ${amount.asPrice()}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StepButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(52.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .clip(CircleShape)
            .border(1.5.dp, Ink, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Ink, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Gray, fontSize = 14.sp)
            Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        HorizontalDivider(color = CardBorder)
    }
}

@Composable
private fun ProductNotFound(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("This product could not be found.", color = Gray, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onBack) { Text("Go back") }
    }
}
