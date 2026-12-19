package com.example.model

import androidx.compose.runtime.Immutable

enum class ExtraChargeMode {
    FLAT_AMOUNT,
    PERCENTAGE,
}

@Immutable
data class CurrencyOption(
    val code: String,
    val symbol: String,
    val label: String,
    val decimals: Int = 2,
) {
    companion object {
        val USD = CurrencyOption("USD", "$", "US Dollar ($)", 2)
        val EUR = CurrencyOption("EUR", "€", "Euro (€)", 2)
        val GBP = CurrencyOption("GBP", "£", "British Pound (£)", 2)
        val INR = CurrencyOption("INR", "₹", "Indian Rupee (₹)", 2)
        val JPY = CurrencyOption("JPY", "¥", "Japanese Yen (¥)", 0)
        val AUD = CurrencyOption("AUD", "A$", "Australian Dollar (A$)", 2)
        val CAD = CurrencyOption("CAD", "C$", "Canadian Dollar (C$)", 2)

        val All = listOf(USD, EUR, GBP, INR, JPY, AUD, CAD)
    }
}

@Immutable
data class FriendEntry(
    val id: Long,
    val name: String = "",
    val isPaid: Boolean = false,
)

@Immutable
data class FriendShare(
    val id: Long,
    val index: Int,
    val displayName: String,
    val shareMinorUnits: Long,
    val hasRoundingBump: Boolean,
    val isPaid: Boolean,
)

@Immutable
data class BillSummary(
    val subtotalMinorUnits: Long = 0L,
    val extraMinorUnits: Long = 0L,
    val totalMinorUnits: Long = 0L,
    val baseShareMinorUnits: Long = 0L,
    val remainderUnits: Int = 0,
    val shares: List<FriendShare> = emptyList(),
    val paidCount: Int = 0,
    val collectedMinorUnits: Long = 0L,
    val remainingMinorUnits: Long = 0L,
) {
    val hasAmount: Boolean get() = totalMinorUnits > 0L
    val allPaid: Boolean get() = shares.isNotEmpty() && paidCount == shares.size
    val progressFraction: Float
        get() = when {
            shares.isEmpty() -> 0f
            totalMinorUnits <= 0L -> paidCount.toFloat() / shares.size.toFloat()
            else -> (collectedMinorUnits.toFloat() / totalMinorUnits.toFloat()).coerceIn(0f, 1f)
        }
}

@Immutable
data class BillSplitterUiState(
    val billTitle: String = "",
    val billAmountInput: String = "",
    val extraChargeInput: String = "",
    val extraChargeMode: ExtraChargeMode = ExtraChargeMode.FLAT_AMOUNT,
    val currency: CurrencyOption = CurrencyOption.USD,
    val friends: List<FriendEntry> = listOf(
        FriendEntry(id = 1L),
        FriendEntry(id = 2L),
        FriendEntry(id = 3L),
    ),
    val summary: BillSummary = BillSummary(),
    val whatsAppMessage: String = "",
    val isPreviewExpanded: Boolean = true,
) {
    val friendCount: Int get() = friends.size
    val hasAnyInput: Boolean
        get() = billTitle.isNotBlank() ||
            billAmountInput.isNotBlank() ||
            extraChargeInput.isNotBlank() ||
            friends.any { it.name.isNotBlank() || it.isPaid }
}
