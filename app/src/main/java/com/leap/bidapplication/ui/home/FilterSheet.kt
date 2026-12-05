package com.leap.bidapplication.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Accent = Color(0xFF3B9AE1)
private val Ink = Color(0xFF111827)
private val Gray = Color(0xFF6B7280)
private val TrackInactive = Color(0xFFE5E7EB)

const val MAX_PRICE = 200_000f

enum class SortOption(val label: String) {
    EndingSoon("Ending soon"),
    PriceLow("Price: low to high"),
    PriceHigh("Price: high to low"),
}

/** The filter the user picked. Add more fields here as the app grows. */
data class AuctionFilter(
    val category: String = "All",
    val minPrice: Float = 0f,
    val maxPrice: Float = MAX_PRICE,
    val sort: SortOption = SortOption.EndingSoon,
) {
    val isDefault: Boolean get() = this == AuctionFilter()
}

/** Lets the filter survive screen rotation (use with rememberSaveable). */
val AuctionFilterSaver: Saver<AuctionFilter, Any> = listSaver(
    save = { listOf(it.category, it.minPrice, it.maxPrice, it.sort.name) },
    restore = {
        AuctionFilter(
            category = it[0] as String,
            minPrice = it[1] as Float,
            maxPrice = it[2] as Float,
            sort = SortOption.valueOf(it[3] as String),
        )
    }
)

/** Applies category + price range, then sorts. */
fun List<AuctionItem>.applyFilter(criteria: AuctionFilter): List<AuctionItem> {
    val matching = filter {
        (criteria.category == "All" || it.category == criteria.category) &&
                it.priceValue.toFloat() in criteria.minPrice..criteria.maxPrice
    }
    return when (criteria.sort) {
        SortOption.EndingSoon -> matching.sortedBy { it.minutesLeft }
        SortOption.PriceLow -> matching.sortedBy { it.priceValue }
        SortOption.PriceHigh -> matching.sortedByDescending { it.priceValue }
    }
}

private fun formatPrice(value: Float) = "\$" + "%,d".format(value.toInt())

/**
 * Bottom-sheet filter popup.
 * [onApply] gets the chosen filter; the sheet closes itself afterwards.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSheet(
    initial: AuctionFilter,
    categories: List<String>,
    onApply: (AuctionFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var draft by remember { mutableStateOf(initial) }

    fun closeSheet() {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding()
        ) {
            // title + reset
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Filter", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Text(
                    "Reset",
                    color = Accent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable { draft = AuctionFilter() }
                        .padding(8.dp)
                )
            }

            SheetLabel("Category")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                categories.forEach { category ->
                    CategoryChip(
                        text = category,
                        selected = draft.category == category,
                        onClick = { draft = draft.copy(category = category) }
                    )
                }
            }

            SheetLabel("Price range")
            Text(
                "${formatPrice(draft.minPrice)} - ${formatPrice(draft.maxPrice)}",
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            RangeSlider(
                value = draft.minPrice..draft.maxPrice,
                onValueChange = { range ->
                    draft = draft.copy(minPrice = range.start, maxPrice = range.endInclusive)
                },
                valueRange = 0f..MAX_PRICE,
                steps = 39, // $5,000 per step
                colors = SliderDefaults.colors(
                    thumbColor = Accent,
                    activeTrackColor = Accent,
                    inactiveTrackColor = TrackInactive,
                )
            )

            SheetLabel("Sort by")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SortOption.entries.forEach { option ->
                    CategoryChip(
                        text = option.label,
                        selected = draft.sort == option,
                        onClick = { draft = draft.copy(sort = option) }
                    )
                }
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = {
                    onApply(draft)
                    closeSheet()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Color.White)
            ) {
                Text("Apply filters", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SheetLabel(text: String) {
    Spacer(Modifier.height(22.dp))
    Text(text, color = Gray, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
}