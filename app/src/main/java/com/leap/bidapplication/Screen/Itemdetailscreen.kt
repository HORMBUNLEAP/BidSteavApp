package com.leap.bidapplication.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.espresso.base.Default
import com.leap.bidapplication.Components.FavoriteButton
import com.leap.bidapplication.Components.ItemImage
import com.leap.bidapplication.Components.PriceRow
import com.leap.bidapplication.Model.AuctionItem
import com.leap.bidapplication.Model.formatCountdown
import com.leap.bidapplication.Model.formatPrice
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.res.painterResource
import com.leap.bidapplication.Components.BidRed
import com.leap.bidapplication.Components.SurfaceGray
import com.leap.bidapplication.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    item: AuctionItem,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onPlaceBid: (Double) -> String?   // returns error message or null
) {
    // live countdown
    var remaining by remember(item.id) { mutableLongStateOf(item.endsInSeconds) }
    LaunchedEffect(item.id) {
        while (remaining > 0) { delay(1000); remaining-- }
    }
    val ended = remaining <= 0

    var showSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            BidTopBar(item.category, onBack)

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                Box {
                    ItemImage(Modifier.fillMaxWidth().height(290.dp), 160)
                    FavoriteButton(item.isFavorite, onFavorite, Modifier.align(Alignment.BottomEnd).padding(16.dp))
                }
                Spacer(Modifier.height(16.dp))

                Text(if (item.bidCount == 0) "Starting bid" else "Current bid", fontSize = 12.sp, color = Color.Gray)
                PriceRow(item, size = 26)
                Text(item.title, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)
                Text("Model: ${item.model}", fontSize = 12.sp, color = Color.Gray)

                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoTile("Time left", formatCountdown(remaining), Modifier.weight(1f), highlight = remaining in 1..300)
                    InfoTile("Bids", item.bidCount.toString(), Modifier.weight(1f))
                }

                Spacer(Modifier.height(16.dp))
                Text(item.description, fontSize = 13.sp, color = Color.Gray, lineHeight = 18.sp)
                Spacer(Modifier.height(16.dp))
            }

            Button(
                onClick = { showSheet = true },
                enabled = !ended,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.icon_gavel),
                    contentDescription = null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (ended) "Auction ended" else "Place bid", fontWeight = FontWeight.SemiBold)
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp))
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }, sheetState = sheetState, containerColor = Color.White) {
            BidSheetContent(item) { amount ->
                val err = onPlaceBid(amount)
                if (err == null) {
                    scope.launch {
                        sheetState.hide()
                        showSheet = false
                        snackbar.showSnackbar("Bid of ${formatPrice(amount)} placed!")
                    }
                }
                err
            }
        }
    }
}

class Icons(gavel: Any, nothing: Nothing?, size: Modifier) {

}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(SurfaceGray).padding(14.dp)) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (highlight) BidRed else Color.Black)
    }
}

@Composable
private fun BidSheetContent(item: AuctionItem, onSubmit: (Double) -> String?) {
    val minBid = item.currentBid + 1
    var text by remember { mutableStateOf("%.2f".format(minBid)) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 32.dp).navigationBarsPadding()) {
        Text("Place your bid", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Current bid: ${formatPrice(item.currentBid)}", fontSize = 13.sp, color = Color.Gray)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it; error = null },
            label = { Text("Your max bid") },
            prefix = { Text("$") },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 25).forEach { inc ->
                AssistChip(
                    onClick = { text = "%.2f".format(item.currentBid + inc); error = null },
                    label = { Text("+$$inc") }
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val amount = text.toDoubleOrNull()
                error = if (amount == null) "Enter a valid amount" else onSubmit(amount)
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Confirm bid", fontWeight = FontWeight.SemiBold) }
    }
}