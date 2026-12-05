package com.leap.bidapplication.ui.bid

import androidx.compose.runtime.mutableStateMapOf

/**
 * Keeps the bids the user has placed: product id -> bid amount.
 * It lives in memory only (it is lost when the app process closes).
 * Replace the bodies of these functions with calls to your server or a local
 * database later; the screens only talk to this object.
 */
object BidStore {
    private val bids = mutableStateMapOf<Int, Int>()

    /** All bids (observable: screens update when it changes). */
    val all: Map<Int, Int> get() = bids

    fun myBid(productId: Int): Int? = bids[productId]

    /** Places a new bid, or replaces the user's earlier bid (higher or lower). */
    fun place(productId: Int, amount: Int) {
        bids[productId] = amount
    }

    fun withdraw(productId: Int) {
        bids.remove(productId)
    }
}