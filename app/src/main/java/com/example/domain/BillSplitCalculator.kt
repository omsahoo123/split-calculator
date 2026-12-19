package com.example.domain

import com.example.model.BillSummary
import com.example.model.CurrencyOption
import com.example.model.ExtraChargeMode
import com.example.model.FriendEntry
import com.example.model.FriendShare
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object BillSplitCalculator {

    const val MIN_FRIENDS = 1
    const val MAX_FRIENDS = 50
    private val MAX_MINOR_UNITS = 999_999_999_99L // ~999 million cap prevents overflow

    /**
     * Restricts user input to valid non-negative decimal numbers matching currency precision.
     */
    fun sanitizeDecimalInput(raw: String, maxDecimals: Int): String {
        val cleaned = raw.filter { it.isDigit() || it == '.' }
        if (cleaned.isEmpty()) return ""
        if (maxDecimals == 0) {
            return cleaned.substringBefore('.').take(10)
        }
        val firstDot = cleaned.indexOf('.')
        if (firstDot == -1) {
            val trimmed = cleaned.trimStart('0')
            return if (trimmed.isEmpty()) "0" else trimmed.take(9)
        }
        val intPartRaw = cleaned.substring(0, firstDot).trimStart('0')
        val intPart = if (intPartRaw.isEmpty()) "0" else intPartRaw.take(9)
        val fracPart = cleaned.substring(firstDot + 1)
            .filter { it.isDigit() }
            .take(maxDecimals)
        return "$intPart.$fracPart"
    }

    /**
     * Parses a decimal string into exact integer minor units (e.g., cents for USD).
     */
    fun parseToMinorUnits(input: String, decimals: Int): Long {
        if (input.isBlank() || input == ".") return 0L
        return try {
            val bd = BigDecimal(input).max(BigDecimal.ZERO)
            val scaled = bd.movePointRight(decimals).setScale(0, RoundingMode.HALF_UP)
            scaled.min(BigDecimal.valueOf(MAX_MINOR_UNITS)).toLong()
        } catch (_: NumberFormatException) {
            0L
        }
    }

    /**
     * Calculates exact per-person shares using minor-unit division and remainder distribution
     * so the sum of individual shares ALWAYS equals the exact grand total.
     */
    fun calculate(
        billAmountInput: String,
        extraChargeInput: String,
        extraChargeMode: ExtraChargeMode,
        currency: CurrencyOption,
        friends: List<FriendEntry>,
    ): BillSummary {
        val subtotal = parseToMinorUnits(billAmountInput, currency.decimals)
        val extra = when (extraChargeMode) {
            ExtraChargeMode.FLAT_AMOUNT -> parseToMinorUnits(extraChargeInput, currency.decimals)
            ExtraChargeMode.PERCENTAGE -> {
                val pct = parsePercentage(extraChargeInput)
                if (subtotal == 0L || pct.compareTo(BigDecimal.ZERO) <= 0) {
                    0L
                } else {
                    BigDecimal.valueOf(subtotal)
                        .multiply(pct)
                        .divide(BigDecimal(100), 0, RoundingMode.HALF_UP)
                        .toLong()
                }
            }
        }
        val total = (subtotal + extra).coerceAtMost(MAX_MINOR_UNITS)
        val count = friends.size.coerceAtLeast(1)
        val baseShare = total / count
        val remainder = (total % count).toInt()

        val shares = friends.mapIndexed { index, friend ->
            val bumped = remainder > 0 && index < remainder
            val shareMinor = if (bumped) baseShare + 1L else baseShare
            val displayName = friend.name.trim().ifEmpty { "Friend ${index + 1}" }
            FriendShare(
                id = friend.id,
                index = index,
                displayName = displayName,
                shareMinorUnits = shareMinor,
                hasRoundingBump = bumped,
                isPaid = friend.isPaid,
            )
        }

        val paidCount = shares.count { it.isPaid }
        val collected = shares.filter { it.isPaid }.sumOf { it.shareMinorUnits }
        val remaining = (total - collected).coerceAtLeast(0L)

        return BillSummary(
            subtotalMinorUnits = subtotal,
            extraMinorUnits = extra,
            totalMinorUnits = total,
            baseShareMinorUnits = baseShare,
            remainderUnits = remainder,
            shares = shares,
            paidCount = paidCount,
            collectedMinorUnits = collected,
            remainingMinorUnits = remaining,
        )
    }

    private fun parsePercentage(input: String): BigDecimal {
        if (input.isBlank() || input == ".") return BigDecimal.ZERO
        return try {
            BigDecimal(input).coerceIn(BigDecimal.ZERO, BigDecimal(200))
        } catch (_: NumberFormatException) {
            BigDecimal.ZERO
        }
    }

    /**
     * Formats integer minor units with currency symbol and proper decimal grouping.
     */
    fun formatMoney(minorUnits: Long, currency: CurrencyOption): String {
        val bd = BigDecimal.valueOf(minorUnits).movePointLeft(currency.decimals)
        val symbols = DecimalFormatSymbols(Locale.US)
        val pattern = if (currency.decimals == 0) {
            "#,##0"
        } else {
            "#,##0." + "0".repeat(currency.decimals)
        }
        val df = DecimalFormat(pattern, symbols)
        return "${currency.symbol}${df.format(bd)}"
    }

    fun formatSingleMinorUnit(currency: CurrencyOption): String = formatMoney(1L, currency)

    /**
     * Formats a clean, bold-styled summary message ready to paste directly into WhatsApp.
     */
    fun formatWhatsAppMessage(
        billTitle: String,
        extraChargeInput: String,
        extraChargeMode: ExtraChargeMode,
        currency: CurrencyOption,
        summary: BillSummary,
    ): String {
        val sb = StringBuilder()
        val header = if (billTitle.isNotBlank()) {
            "*Bill Split: ${billTitle.trim()}*"
        } else {
            "*Bill Split Summary*"
        }
        sb.appendLine(header)
        sb.appendLine("------------------------")
        sb.appendLine("Bill: ${formatMoney(summary.subtotalMinorUnits, currency)}")
        if (summary.extraMinorUnits > 0L) {
            val extraLabel = if (extraChargeMode == ExtraChargeMode.PERCENTAGE && extraChargeInput.isNotBlank()) {
                "Extra (${extraChargeInput}%)"
            } else {
                "Extra"
            }
            sb.appendLine("$extraLabel: ${formatMoney(summary.extraMinorUnits, currency)}")
        }
        sb.appendLine("*Total: ${formatMoney(summary.totalMinorUnits, currency)}*")
        sb.appendLine("Split between: ${summary.shares.size} ${if (summary.shares.size == 1) "person" else "people"}")
        sb.appendLine()
        summary.shares.forEach { share ->
            val icon = if (share.isPaid) "✅" else "⏳"
            val status = if (share.isPaid) "Paid" else "Owes"
            sb.appendLine("$icon ${share.displayName}: ${formatMoney(share.shareMinorUnits, currency)} ($status)")
        }
        sb.appendLine()
        sb.appendLine(
            "Collected: ${formatMoney(summary.collectedMinorUnits, currency)} | " +
                "Remaining: ${formatMoney(summary.remainingMinorUnits, currency)}"
        )
        sb.append("(${summary.paidCount}/${summary.shares.size} paid)")
        return sb.toString()
    }
}
