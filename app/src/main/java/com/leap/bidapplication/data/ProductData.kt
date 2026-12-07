package com.leap.bidapplication.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Watch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import android.R.attr.onClick

/**
 * One product for sale.
 * [imageRes] is an optional drawable (R.drawable.xxx). While it is null the app draws
 * the icon on a colored tile, so the screens work before you add real photos.
 */
data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Int,
    val description: String,
    val icon: ImageVector,
    val tileColor: Color,
    val iconColor: Color,
    val timeLeft: String,
    val condition: String,
    val bids: Int,
    val location: String,
    val imageRes: Int? = null,
)

/** Replace this list with data from your server / database later. */
val sampleProducts: List<Product> = listOf(
    Product(
        1, "Vintage Watch", "Other", 450,
        "Classic mechanical watch with a leather strap. Recently serviced and keeping accurate time.",
        Icons.Filled.Watch, Color(0xFFFFE0E8), Color(0xFFE0557A),
        "Ends in 3h 20m", "Very good", 14, "Phnom Penh"
    ),
    Product(
        2, "Sports Car", "Car", 140_000,
        "2021 performance coupe with low mileage, full service history and a clean title.",
        Icons.Filled.DirectionsCar, Color(0xFFD6E8FF), Color(0xFF2F7FD8),
        "Ends in 8h 45m", "Excellent", 32, "Siem Reap"
    ),
    Product(
        3, "Wireless Headphones", "Electronic", 320,
        "Over-ear noise-cancelling headphones with 30-hour battery life. Includes case and cable.",
        Icons.Filled.Headphones, Color(0xFFDDE0FF), Color(0xFF5A68E1),
        "Ends in 1h 05m", "Like new", 21, "Phnom Penh"
    ),
    Product(
        4, "Gaming Laptop", "Electronic", 1_850,
        "16-inch gaming laptop, 32 GB RAM, 1 TB SSD and a dedicated graphics card. Barely used.",
        Icons.Filled.Laptop, Color(0xFFB9E6E1), Color(0xFF1F8A7F),
        "Ends in 5h 30m", "Like new", 18, "Battambang"
    ),
    Product(
        5, "Smartphone Pro", "Electronic", 980,
        "Flagship smartphone, 256 GB, unlocked. Comes with the original box and charger.",
        Icons.Filled.Smartphone, Color(0xFFFFF0C2), Color(0xFFD99A00),
        "Ends in 2h 10m", "Excellent", 27, "Phnom Penh"
    ),
    Product(
        6, "Queen Bed Frame", "Bed", 760,
        "Solid oak queen-size bed frame with a padded headboard. Mattress not included.",
        Icons.Filled.Bed, Color(0xFFFFE3CC), Color(0xFFE0762B),
        "Ends in 1d 4h", "Good", 9, "Kampot"
    ),
    Product(
        7, "Leather Sofa", "Other", 1_200,
        "Three-seat genuine leather sofa in dark brown. Comfortable and in great condition.",
        Icons.Filled.Chair, Color(0xFFD9F0D0), Color(0xFF4C9A3A),
        "Ends in 2d 6h", "Good", 12, "Phnom Penh"
    ),
    Product(
        8, "Mirrorless Camera", "Electronic", 640,
        "24 MP mirrorless camera with a kit lens, two batteries and a carry bag.",
        Icons.Filled.CameraAlt, Color(0xFFE9DCFB), Color(0xFF7B4FD1),
        "Ends in 6h 50m", "Very good", 16, "Siem Reap"
    ),
)

fun findProduct(id: Int): Product? = sampleProducts.firstOrNull { it.id == id }

/** 1850 -> "$1,850" */
fun Int.asPrice(): String = "\$" + "%,d".format(this)

/** How much one step of the bid stepper changes the bid. */
fun Product.bidIncrement(): Int = when {
    price >= 100_000 -> 1_000
    price >= 1_000 -> 100
    else -> 10
}

/** The lowest amount a new bid may be: the current price plus one step. */
val Product.minBid: Int get() = price + bidIncrement()


fun onClick(p1: com.leap.bidapplication.data.Product) {}