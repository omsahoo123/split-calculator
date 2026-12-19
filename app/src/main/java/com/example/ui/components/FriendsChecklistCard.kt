package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.PersonAddAlt1
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BillSplitCalculator
import com.example.model.BillSummary
import com.example.model.CurrencyOption
import com.example.model.FriendEntry
import com.example.model.FriendShare
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.NumericAmountStyle

@Composable
fun FriendsChecklistCard(
    friends: List<FriendEntry>,
    summary: BillSummary,
    currency: CurrencyOption,
    onTogglePaid: (Long) -> Unit,
    onNameChange: (Long, String) -> Unit,
    onRemoveFriend: (Long) -> Unit,
    onAddFriend: () -> Unit,
    onToggleAllPaid: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = LocalSemanticColors.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            // Section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.section_friends),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.hero_paid_count, summary.paidCount, friends.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                TextButton(
                    onClick = onToggleAllPaid,
                    modifier = Modifier.testTag("toggle_all_paid_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(
                            if (summary.allPaid) R.string.action_mark_all_unpaid else R.string.action_mark_all_paid
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                friends.forEachIndexed { index, friend ->
                    val share = summary.shares.getOrNull(index)
                    if (share != null) {
                        FriendShareRow(
                            friend = friend,
                            share = share,
                            currency = currency,
                            canRemove = friends.size > BillSplitCalculator.MIN_FRIENDS,
                            avatarColors = semantic.avatarPalette[index % semantic.avatarPalette.size],
                            onTogglePaid = { onTogglePaid(friend.id) },
                            onNameChange = { onNameChange(friend.id, it) },
                            onRemove = { onRemoveFriend(friend.id) },
                        )
                    }
                }
            }

            if (friends.size < BillSplitCalculator.MAX_FRIENDS) {
                Spacer(modifier = Modifier.height(14.dp))
                FilledTonalButton(
                    onClick = onAddFriend,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_friend_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAddAlt1,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_add_friend))
                }
            }
        }
    }
}

@Composable
private fun FriendShareRow(
    friend: FriendEntry,
    share: FriendShare,
    currency: CurrencyOption,
    canRemove: Boolean,
    avatarColors: Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color>,
    onTogglePaid: () -> Unit,
    onNameChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val semantic = LocalSemanticColors.current

    val rowBg by animateColorAsState(
        targetValue = if (friend.isPaid) {
            semantic.paidBg.copy(alpha = 0.42f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        label = "row_bg",
    )
    val rowBorder by animateColorAsState(
        targetValue = if (friend.isPaid) {
            semantic.paidFg.copy(alpha = 0.30f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        label = "row_border",
    )

    val checkboxCd = if (friend.isPaid) {
        stringResource(R.string.cd_mark_unpaid, share.displayName)
    } else {
        stringResource(R.string.cd_mark_paid, share.displayName)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = rowBg,
        border = BorderStroke(1.dp, rowBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("friend_row_${share.index}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Accessible 48dp paid/unpaid Checkbox
            Checkbox(
                checked = friend.isPaid,
                onCheckedChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onTogglePaid()
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = semantic.paidFg,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                    uncheckedColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .semantics { contentDescription = checkboxCd }
                    .testTag("friend_paid_checkbox_${share.index}"),
            )

            // Initials Avatar (switches to checkmark badge when paid)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (friend.isPaid) semantic.paidBg else avatarColors.first),
            ) {
                if (friend.isPaid) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = semantic.paidFg,
                        modifier = Modifier.size(18.dp),
                    )
                } else {
                    Text(
                        text = extractInitials(share.displayName, share.index + 1),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = avatarColors.second,
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Inline editable friend name + status badge
            Column(modifier = Modifier.weight(1f)) {
                Box(contentAlignment = Alignment.CenterStart) {
                    if (friend.name.isEmpty()) {
                        Text(
                            text = stringResource(R.string.placeholder_friend_name, share.index + 1),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = friend.name,
                        onValueChange = onNameChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.titleSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("friend_name_input_${share.index}"),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (friend.isPaid) semantic.paidBg else semantic.unpaidBg,
                    ) {
                        Text(
                            text = stringResource(if (friend.isPaid) R.string.status_paid else R.string.status_unpaid),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (friend.isPaid) semantic.paidFg else semantic.unpaidFg,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    if (share.hasRoundingBump) {
                        Text(
                            text = stringResource(
                                R.string.badge_rounding_plus,
                                BillSplitCalculator.formatSingleMinorUnit(currency),
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Exact amount owed
            Text(
                text = BillSplitCalculator.formatMoney(share.shareMinorUnits, currency),
                style = NumericAmountStyle.copy(
                    textDecoration = if (friend.isPaid) TextDecoration.LineThrough else TextDecoration.None,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (friend.isPaid) {
                    semantic.paidFg.copy(alpha = 0.85f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
                modifier = Modifier.testTag("friend_amount_text_${share.index}"),
            )

            if (canRemove) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("friend_remove_button_${share.index}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_remove_friend),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }
        }
    }
}

private fun extractInitials(displayName: String, fallbackNumber: Int): String {
    val trimmed = displayName.trim()
    if (trimmed.isEmpty() || trimmed.equals("Friend $fallbackNumber", ignoreCase = true)) {
        return "$fallbackNumber"
    }
    val parts = trimmed.split(" ").filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
        else -> parts[0].take(2).uppercase()
    }
}
