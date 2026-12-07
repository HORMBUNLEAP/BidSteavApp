package com.leap.bidapplication.Model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

data class AuctionItem(
    val id: Int,
    val title: String,
    val model: String,
    val category: String,
    val currentBid: Double,
    val previousBid: Double? = null,
    val bidCount: Int,
    val endsInSeconds: Long,
    val description: String,
    val isFavorite: Boolean = false,
    val imageUrl: String? = null // plug in Coil's AsyncImage later
)

val browseCategories = listOf(
    "Audio", "Drones + Electronics", "Photo + Video", "Gaming + VR",
    "Networking", "Notebooks + PCs", "PC components", "Peripherals",
    "Smartphones + Tablets", "Software solutions", "TV + Home cinema"
)

val homeTabs = listOf("All", "Car", "Motobike", "Phone", "Shoes", "Watch")

private val sonyDesc =
    "The technology with two noise sensors and two microphones on each ear cup detects " +
            "ambient noise and sends the data to the HD noise minimization processor QN1. " +
            "Using a new algorithm, the QN1 then processes and minimizes noise for different " +
            "acoustic environments in real time. Together with Bluetooth Audio SoC."

val sampleItems = listOf(
    AuctionItem(1, "SONY Premium Wireless Headphones", "WH-1000XM4, Black", "Audio",
        349.99, null, 14, 2 * 3600 + 15 * 60, sonyDesc, isFavorite = true),
    AuctionItem(2, "SONY Premium Wireless Headphones", "WH-1000XM4, Beige", "Audio",
        349.99, null, 9, 5 * 3600, sonyDesc),
    AuctionItem(3, "APPLE AirPods Pro MagSafe Case", "NC, 4 h, Wireless", "Audio",
        179.00, null, 22, 45 * 60, "Active noise cancellation, transparency mode and MagSafe charging case."),
    AuctionItem(4, "SAMSUNG Galaxy Buds 2 Pro", "NC, 6 h, Wireless", "Audio",
        119.99, 149.99, 7, 26 * 3600, "Intelligent ANC and 24-bit hi-fi audio in a compact fit."),
    AuctionItem(5, "Ford Model T", "Old Car, Dynamic", "Car",
        1080.20, 1999.99, 31, 3 * 3600 + 40 * 60, "Condition good, best for collector.")
)

class AuctionViewModel : ViewModel() {
    var items by mutableStateOf(sampleItems)
        private set

    /** ids of items the user has bid on */
    val myBidIds = mutableStateListOf<Int>()

    fun item(id: Int) = items.firstOrNull { it.id == id }

    fun toggleFavorite(id: Int) {
        items = items.map { if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it }
    }

    /** Returns null on success, or an error message. */
    fun placeBid(id: Int, amount: Double): String? {
        val current = item(id) ?: return "Item not found"
        if (amount <= current.currentBid) return "Bid must be higher than $%.2f".format(current.currentBid)
        items = items.map {
            if (it.id == id) it.copy(previousBid = it.currentBid, currentBid = amount, bidCount = it.bidCount + 1) else it
        }
        if (id !in myBidIds) myBidIds.add(id)
        return null
    }
}

fun formatPrice(v: Double) = "$%,.2f".format(v)

fun formatCountdown(totalSec: Long): String {
    if (totalSec <= 0) return "Ended"
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return "%02d:%02d:%02d".format(h, m, s)
}

fun formatTimeLeftShort(totalSec: Long): String = when {
    totalSec <= 0 -> "Ended"
    totalSec >= 3600 -> "${totalSec / 3600}h ${(totalSec % 3600) / 60}m left"
    else -> "${totalSec / 60}m left"
}