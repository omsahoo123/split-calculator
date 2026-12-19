package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.BillSplitCalculator
import com.example.model.BillSummary
import com.example.model.CurrencyOption
import com.example.ui.theme.NumericSummaryStyle

@Composable
fun HeroReceiptCard(
    summary: BillSummary,
    currency: CurrencyOption,
    billTitle: String,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = summary.progressFraction,
        animationSpec = spring(stiffness = 280f),
        label = "collection_progress",
    )
    val baseFormatted = BillSplitCalculator.formatMoney(summary.baseShareMinorUnits, currency)
    val perPersonDisplay = if (summary.remainderUnits > 0 && summary.shares.isNotEmpty()) {
        val bumpedFormatted = BillSplitCalculator.formatMoney(summary.baseShareMinorUnits + 1L, currency)
        "$baseFormatted–$bumpedFormatted"
    } else {
        baseFormatted
    }

    val backgroundColor = MaterialTheme.colorScheme.background

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
        color = Color(0xFF057D5A),
        shadowElevation = 6.dp,
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Subtle generated emerald wave backdrop
                Image(
                    painter = painterResource(id = R.drawable.img_receipt_hero_bg_1797694757244),
                    contentDescription = stringResource(R.string.cd_hero_background),
                    contentScale = ContentScale.Crop,
                    alpha = 0.28f,
                    modifier = Modifier.matchParentSize(),
                )
                // Protective scrim gradient ensuring crisp white text contrast
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF04684B).copy(alpha = 0.88f),
                                    Color(0xFF034E38).copy(alpha = 0.94f),
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.hero_per_person_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFA7F3D0),
                            )
                            if (billTitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = billTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Paid count pill
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (summary.allPaid && summary.hasAmount) {
                                Color(0xFFD1FAE5)
                            } else {
                                Color.White.copy(alpha = 0.16f)
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (summary.allPaid && summary.hasAmount) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF065F46),
                                        modifier = Modifier.size(14.dp),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFFCD34D))
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        R.string.hero_paid_count,
                                        summary.paidCount,
                                        summary.shares.size,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (summary.allPaid && summary.hasAmount) {
                                        Color(0xFF065F46)
                                    } else {
                                        Color.White
                                    },
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    AnimatedContent(
                        targetState = perPersonDisplay,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "per_person_amount",
                    ) { amountText ->
                        Text(
                            text = amountText,
                            style = if (amountText.length > 10) {
                                MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp, lineHeight = 36.sp)
                            } else {
                                MaterialTheme.typography.displayLarge
                            },
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    AnimatedVisibility(visible = !summary.hasAmount) {
                        Text(
                            text = stringResource(R.string.hero_empty_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    AnimatedVisibility(visible = summary.remainderUnits > 0 && summary.hasAmount) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(top = 6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (summary.remainderUnits == 1) {
                                    stringResource(R.string.hero_rounding_note_one)
                                } else {
                                    stringResource(R.string.hero_rounding_note_many, summary.remainderUnits)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFEF3C7),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Subtotal / Extra / Total Breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        BreakdownColumn(
                            label = stringResource(R.string.hero_subtotal),
                            value = BillSplitCalculator.formatMoney(summary.subtotalMinorUnits, currency),
                            alignment = Alignment.Start,
                        )
                        BreakdownColumn(
                            label = stringResource(R.string.hero_extra),
                            value = BillSplitCalculator.formatMoney(summary.extraMinorUnits, currency),
                            alignment = Alignment.CenterHorizontally,
                        )
                        BreakdownColumn(
                            label = stringResource(R.string.hero_grand_total),
                            value = BillSplitCalculator.formatMoney(summary.totalMinorUnits, currency),
                            alignment = Alignment.End,
                            emphasize = true,
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Animated collection progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF6EE7B7), Color(0xFFD1FAE5))
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.hero_collected,
                                BillSplitCalculator.formatMoney(summary.collectedMinorUnits, currency),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD1FAE5),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                R.string.hero_remaining,
                                BillSplitCalculator.formatMoney(summary.remainingMinorUnits, currency),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            // Signature serrated perforated receipt bottom edge
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .background(Color(0xFF034E38))
            ) {
                val toothWidth = 18.dp.toPx()
                val toothHeight = size.height
                val count = (size.width / toothWidth).toInt().coerceAtLeast(1)
                val step = size.width / count
                val path = Path().apply {
                    moveTo(0f, toothHeight)
                    for (i in 0 until count) {
                        val startX = i * step
                        val midX = startX + step / 2f
                        val endX = startX + step
                        lineTo(midX, 0f)
                        lineTo(endX, toothHeight)
                    }
                    lineTo(size.width, toothHeight)
                    close()
                }
                drawPath(path = path, color = backgroundColor)
                // Tiny subtle perforation guide dots above edge
                for (i in 0 until count) {
                    val x = i * step + step / 2f
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = 1.4.dp.toPx(),
                        center = Offset(x, -6.dp.toPx()),
                    )
                }
            }
        }
    }
}

private val Number.sp get() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)

@Composable
private fun BreakdownColumn(
    label: String,
    value: String,
    alignment: Alignment.Horizontal,
    emphasize: Boolean = false,
) {
    Column(horizontalAlignment = alignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = NumericSummaryStyle.copy(
                fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (emphasize) Color.White else Color.White.copy(alpha = 0.92f),
            maxLines = 1,
        )
    }
}
