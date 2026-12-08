package com.leap.bidapplication.ui.favorites

import androidx.compose.runtime.mutableStateListOf
import com.leap.bidapplication.data.Product
import com.leap.bidapplication.data.sampleProducts

object FavoritesStore {

    // Stores favorite product IDs
    private val favoriteIds = mutableStateListOf<Int>()

    // Check favorite status
    fun isFavorite(productId: Int): Boolean {
        return productId in favoriteIds
    }

    // Add or remove favorite
    fun toggle(productId: Int) {
        if (isFavorite(productId)) {
            favoriteIds.remove(productId)
        } else {
            favoriteIds.add(productId)
        }
    }

    // Add favorite
    fun add(productId: Int) {
        if (!isFavorite(productId)) {
            favoriteIds.add(productId)
        }
    }

    // Remove favorite
    fun remove(productId: Int) {
        favoriteIds.remove(productId)
    }

    // Get all favorite products
    val products: List<Product>
        get() = sampleProducts.filter {
            it.id in favoriteIds
        }
}
