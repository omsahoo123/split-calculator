package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.BillSplitterUiState
import com.example.model.CurrencyOption
import com.example.ui.components.BillDetailsCard
import com.example.ui.components.FriendsChecklistCard
import com.example.ui.components.HeroReceiptCard
import com.example.ui.components.WhatsAppPreviewCard
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BillSplitterScreen(
    viewModel: BillSplitterViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var justCopied by remember { mutableStateOf(false) }

    val copiedMessage = stringResource(R.string.snackbar_copied)
    val resetMessage = stringResource(R.string.snackbar_reset)
    val undoLabel = stringResource(R.string.action_undo)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800L)
            justCopied = false
        }
    }

    val onCopyForWhatsApp: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Splitly Bill Summary", uiState.whatsAppMessage))
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        justCopied = true
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = copiedMessage,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val onShareSummary = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, uiState.whatsAppMessage)
            type = "text/plain"
        }
        val chooser = Intent.createChooser(sendIntent, shareChooserTitle)
        context.startActivity(chooser)
    }

    val onResetClick = {
        if (uiState.hasAnyInput) {
            viewModel.resetAll()
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    message = resetMessage,
                    actionLabel = undoLabel,
                    duration = SnackbarDuration.Long,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoReset()
                }
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            CopyActionBottomBar(
                justCopied = justCopied,
                onCopyClick = onCopyForWhatsApp,
                onShareClick = onShareSummary,
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val isWide = maxWidth >= 840.dp

            Column(modifier = Modifier.fillMaxSize()) {
                TopHeaderBar(
                    selectedCurrency = uiState.currency,
                    hasAnyInput = uiState.hasAnyInput,
                    onCurrencySelected = viewModel::setCurrency,
                    onResetClick = onResetClick,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .widthIn(max = if (isWide) 1160.dp else 640.dp),
                )

                if (isWide) {
                    // Canonical 2-pane layout for tablets & wide windows
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1160.dp)
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            HeroReceiptCard(
                                summary = uiState.summary,
                                currency = uiState.currency,
                                billTitle = uiState.billTitle,
                            )
                            BillDetailsCard(
                                billTitle = uiState.billTitle,
                                billAmountInput = uiState.billAmountInput,
                                extraChargeInput = uiState.extraChargeInput,
                                extraChargeMode = uiState.extraChargeMode,
                                currency = uiState.currency,
                                friendCount = uiState.friendCount,
                                onBillTitleChange = viewModel::updateBillTitle,
                                onBillAmountChange = viewModel::updateBillAmount,
                                onExtraChargeChange = viewModel::updateExtraCharge,
                                onExtraModeChange = viewModel::setExtraChargeMode,
                                onQuickPercentClick = viewModel::applyQuickPercent,
                                onIncrementFriends = viewModel::incrementFriends,
                                onDecrementFriends = viewModel::decrementFriends,
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            FriendsChecklistCard(
                                friends = uiState.friends,
                                summary = uiState.summary,
                                currency = uiState.currency,
                                onTogglePaid = viewModel::toggleFriendPaid,
                                onNameChange = viewModel::updateFriendName,
                                onRemoveFriend = viewModel::removeFriend,
                                onAddFriend = viewModel::incrementFriends,
                                onToggleAllPaid = viewModel::toggleAllPaid,
                            )
                            WhatsAppPreviewCard(
                                message = uiState.whatsAppMessage,
                                isExpanded = uiState.isPreviewExpanded,
                                onToggleExpand = viewModel::togglePreviewExpanded,
                            )
                        }
                    }
                } else {
                    // Single-page vertical scroll layout for phones & compact windows
                    SingleColumnContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .align(Alignment.CenterHorizontally),
                    )
                }
            }
        }
    }
}

@Composable
private fun SingleColumnContent(
    uiState: BillSplitterUiState,
    viewModel: BillSplitterViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroReceiptCard(
            summary = uiState.summary,
            currency = uiState.currency,
            billTitle = uiState.billTitle,
        )

        BillDetailsCard(
            billTitle = uiState.billTitle,
            billAmountInput = uiState.billAmountInput,
            extraChargeInput = uiState.extraChargeInput,
            extraChargeMode = uiState.extraChargeMode,
            currency = uiState.currency,
            friendCount = uiState.friendCount,
            onBillTitleChange = viewModel::updateBillTitle,
            onBillAmountChange = viewModel::updateBillAmount,
            onExtraChargeChange = viewModel::updateExtraCharge,
            onExtraModeChange = viewModel::setExtraChargeMode,
            onQuickPercentClick = viewModel::applyQuickPercent,
            onIncrementFriends = viewModel::incrementFriends,
            onDecrementFriends = viewModel::decrementFriends,
        )

        FriendsChecklistCard(
            friends = uiState.friends,
            summary = uiState.summary,
            currency = uiState.currency,
            onTogglePaid = viewModel::toggleFriendPaid,
            onNameChange = viewModel::updateFriendName,
            onRemoveFriend = viewModel::removeFriend,
            onAddFriend = viewModel::incrementFriends,
            onToggleAllPaid = viewModel::toggleAllPaid,
        )

        WhatsAppPreviewCard(
            message = uiState.whatsAppMessage,
            isExpanded = uiState.isPreviewExpanded,
            onToggleExpand = viewModel::togglePreviewExpanded,
        )
    }
}

@Composable
private fun TopHeaderBar(
    selectedCurrency: CurrencyOption,
    hasAnyInput: Boolean,
    onCurrencySelected: (CurrencyOption) -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box {
                Surface(
                    onClick = { menuExpanded = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("currency_selector_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "${selectedCurrency.symbol} ${selectedCurrency.code}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_currency_selector),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    CurrencyOption.All.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option.label,
                                    fontWeight = if (option == selectedCurrency) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            trailingIcon = if (option == selectedCurrency) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else {
                                null
                            },
                            onClick = {
                                menuExpanded = false
                                onCurrencySelected(option)
                            },
                        )
                    }
                }
            }

            IconButton(
                onClick = onResetClick,
                enabled = hasAnyInput,
                modifier = Modifier.testTag("reset_bill_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = stringResource(R.string.cd_reset_bill),
                    tint = if (hasAnyInput) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    },
                )
            }
        }
    }
}

@Composable
private fun CopyActionBottomBar(
    justCopied: Boolean,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onCopyClick,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("copy_whatsapp_button"),
            ) {
                AnimatedContent(
                    targetState = justCopied,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "copy_btn_state",
                ) { copied ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_whatsapp),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (copied) R.string.btn_copied_whatsapp else R.string.btn_copy_whatsapp
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }

            FilledTonalIconButton(
                onClick = onShareClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("share_summary_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.cd_share_summary),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
