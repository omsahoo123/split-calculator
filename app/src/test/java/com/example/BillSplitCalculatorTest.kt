package com.example

import com.example.domain.BillSplitCalculator
import com.example.model.CurrencyOption
import com.example.model.ExtraChargeMode
import com.example.model.FriendEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BillSplitCalculatorTest {

    @Test
    fun exactSplitDistributesRemainderCentsEvenly() {
        val friends = listOf(
            FriendEntry(1L, "Alice", isPaid = true),
            FriendEntry(2L, "Ben", isPaid = false),
            FriendEntry(3L, "Cara", isPaid = false),
        )
        val summary = BillSplitCalculator.calculate(
            billAmountInput = "100.00",
            extraChargeInput = "",
            extraChargeMode = ExtraChargeMode.FLAT_AMOUNT,
            currency = CurrencyOption.USD,
            friends = friends,
        )

        assertEquals(10000L, summary.totalMinorUnits)
        assertEquals(3334L, summary.shares[0].shareMinorUnits)
        assertEquals(3333L, summary.shares[1].shareMinorUnits)
        assertEquals(3333L, summary.shares[2].shareMinorUnits)
        assertEquals(10000L, summary.shares.sumOf { it.shareMinorUnits })
        assertTrue(summary.shares[0].hasRoundingBump)
        assertEquals(3334L, summary.collectedMinorUnits)
        assertEquals(6666L, summary.remainingMinorUnits)
        assertEquals(1, summary.paidCount)
    }

    @Test
    fun percentageExtraChargeCalculatesCorrectTotal() {
        val friends = listOf(
            FriendEntry(1L, "Maya"),
            FriendEntry(2L, "Leo"),
        )
        val summary = BillSplitCalculator.calculate(
            billAmountInput = "80.00",
            extraChargeInput = "15",
            extraChargeMode = ExtraChargeMode.PERCENTAGE,
            currency = CurrencyOption.USD,
            friends = friends,
        )

        assertEquals(8000L, summary.subtotalMinorUnits)
        assertEquals(1200L, summary.extraMinorUnits)
        assertEquals(9200L, summary.totalMinorUnits)
        assertEquals(4600L, summary.shares[0].shareMinorUnits)
        assertEquals(4600L, summary.shares[1].shareMinorUnits)
    }

    @Test
    fun zeroDecimalCurrencyFormatsWithoutDecimals() {
        val friends = listOf(
            FriendEntry(1L, "Ken"),
            FriendEntry(2L, "Sora"),
        )
        val summary = BillSplitCalculator.calculate(
            billAmountInput = "5001",
            extraChargeInput = "",
            extraChargeMode = ExtraChargeMode.FLAT_AMOUNT,
            currency = CurrencyOption.JPY,
            friends = friends,
        )

        assertEquals("¥2,501", BillSplitCalculator.formatMoney(summary.shares[0].shareMinorUnits, CurrencyOption.JPY))
        assertEquals("¥2,500", BillSplitCalculator.formatMoney(summary.shares[1].shareMinorUnits, CurrencyOption.JPY))
    }

    @Test
    fun whatsAppMessageIncludesNamesAmountsAndPaidStatuses() {
        val friends = listOf(
            FriendEntry(1L, "Priya", isPaid = true),
            FriendEntry(2L, "", isPaid = false),
        )
        val summary = BillSplitCalculator.calculate(
            billAmountInput = "60.00",
            extraChargeInput = "10.00",
            extraChargeMode = ExtraChargeMode.FLAT_AMOUNT,
            currency = CurrencyOption.USD,
            friends = friends,
        )
        val msg = BillSplitCalculator.formatWhatsAppMessage(
            billTitle = "Pizza Night",
            extraChargeInput = "10.00",
            extraChargeMode = ExtraChargeMode.FLAT_AMOUNT,
            currency = CurrencyOption.USD,
            summary = summary,
        )

        assertTrue(msg.contains("*Bill Split: Pizza Night*"))
        assertTrue(msg.contains("*Total: $70.00*"))
        assertTrue(msg.contains("✅ Priya: $35.00 (Paid)"))
        assertTrue(msg.contains("⏳ Friend 2: $35.00 (Owes)"))
    }
}
