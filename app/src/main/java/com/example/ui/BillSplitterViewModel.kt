package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.BillSplitCalculator
import com.example.model.BillSplitterUiState
import com.example.model.CurrencyOption
import com.example.model.ExtraChargeMode
import com.example.model.FriendEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BillSplitterViewModel : ViewModel() {

    private var nextFriendId = 4L
    private var undoSnapshot: BillSplitterUiState? = null

    private val _uiState = MutableStateFlow(recompute(BillSplitterUiState()))
    val uiState: StateFlow<BillSplitterUiState> = _uiState.asStateFlow()

    fun updateBillTitle(title: String) {
        _uiState.update { state ->
            recompute(state.copy(billTitle = title.take(40)))
        }
    }

    fun updateBillAmount(rawInput: String) {
        _uiState.update { state ->
            val sanitized = BillSplitCalculator.sanitizeDecimalInput(
                raw = rawInput,
                maxDecimals = state.currency.decimals,
            )
            recompute(state.copy(billAmountInput = sanitized))
        }
    }

    fun updateExtraCharge(rawInput: String) {
        _uiState.update { state ->
            val maxDecimals = when (state.extraChargeMode) {
                ExtraChargeMode.FLAT_AMOUNT -> state.currency.decimals
                ExtraChargeMode.PERCENTAGE -> 2
            }
            val sanitized = BillSplitCalculator.sanitizeDecimalInput(rawInput, maxDecimals)
            recompute(state.copy(extraChargeInput = sanitized))
        }
    }

    fun setExtraChargeMode(mode: ExtraChargeMode) {
        _uiState.update { state ->
            if (state.extraChargeMode == mode) return@update state
            recompute(
                state.copy(
                    extraChargeMode = mode,
                    extraChargeInput = "",
                )
            )
        }
    }

    fun applyQuickPercent(percent: Int) {
        _uiState.update { state ->
            recompute(
                state.copy(
                    extraChargeMode = ExtraChargeMode.PERCENTAGE,
                    extraChargeInput = if (percent == 0) "" else percent.toString(),
                )
            )
        }
    }

    fun setCurrency(currency: CurrencyOption) {
        _uiState.update { state ->
            val resanitizedBill = BillSplitCalculator.sanitizeDecimalInput(
                raw = state.billAmountInput,
                maxDecimals = currency.decimals,
            )
            val resanitizedExtra = if (state.extraChargeMode == ExtraChargeMode.FLAT_AMOUNT) {
                BillSplitCalculator.sanitizeDecimalInput(
                    raw = state.extraChargeInput,
                    maxDecimals = currency.decimals,
                )
            } else {
                state.extraChargeInput
            }
            recompute(
                state.copy(
                    currency = currency,
                    billAmountInput = resanitizedBill,
                    extraChargeInput = resanitizedExtra,
                )
            )
        }
    }

    fun incrementFriends() {
        _uiState.update { state ->
            if (state.friends.size >= BillSplitCalculator.MAX_FRIENDS) return@update state
            val updated = state.friends + FriendEntry(id = nextFriendId++)
            recompute(state.copy(friends = updated))
        }
    }

    fun decrementFriends() {
        _uiState.update { state ->
            if (state.friends.size <= BillSplitCalculator.MIN_FRIENDS) return@update state
            val updated = state.friends.dropLast(1)
            recompute(state.copy(friends = updated))
        }
    }

    fun removeFriend(friendId: Long) {
        _uiState.update { state ->
            if (state.friends.size <= BillSplitCalculator.MIN_FRIENDS) return@update state
            val updated = state.friends.filterNot { it.id == friendId }
            recompute(state.copy(friends = updated))
        }
    }

    fun updateFriendName(friendId: Long, name: String) {
        _uiState.update { state ->
            val updated = state.friends.map { friend ->
                if (friend.id == friendId) friend.copy(name = name.take(28)) else friend
            }
            recompute(state.copy(friends = updated))
        }
    }

    fun toggleFriendPaid(friendId: Long) {
        _uiState.update { state ->
            val updated = state.friends.map { friend ->
                if (friend.id == friendId) friend.copy(isPaid = !friend.isPaid) else friend
            }
            recompute(state.copy(friends = updated))
        }
    }

    fun toggleAllPaid() {
        _uiState.update { state ->
            val targetPaid = !state.summary.allPaid
            val updated = state.friends.map { it.copy(isPaid = targetPaid) }
            recompute(state.copy(friends = updated))
        }
    }

    fun togglePreviewExpanded() {
        _uiState.update { state ->
            state.copy(isPreviewExpanded = !state.isPreviewExpanded)
        }
    }

    fun resetAll() {
        val current = _uiState.value
        if (!current.hasAnyInput) return
        undoSnapshot = current
        nextFriendId = 4L
        _uiState.value = recompute(
            BillSplitterUiState(currency = current.currency)
        )
    }

    fun undoReset() {
        val saved = undoSnapshot ?: return
        undoSnapshot = null
        nextFriendId = (saved.friends.maxOfOrNull { it.id } ?: 0L) + 1L
        _uiState.value = recompute(saved)
    }

    private fun recompute(state: BillSplitterUiState): BillSplitterUiState {
        val summary = BillSplitCalculator.calculate(
            billAmountInput = state.billAmountInput,
            extraChargeInput = state.extraChargeInput,
            extraChargeMode = state.extraChargeMode,
            currency = state.currency,
            friends = state.friends,
        )
        val whatsAppMessage = BillSplitCalculator.formatWhatsAppMessage(
            billTitle = state.billTitle,
            extraChargeInput = state.extraChargeInput,
            extraChargeMode = state.extraChargeMode,
            currency = state.currency,
            summary = summary,
        )
        return state.copy(summary = summary, whatsAppMessage = whatsAppMessage)
    }
}
