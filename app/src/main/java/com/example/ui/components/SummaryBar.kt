package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.SummaryStats
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LedgerGreen
import com.example.ui.theme.LedgerGreenDark
import com.example.ui.theme.MonoNumberLarge
import com.example.util.CurrencyFormatter

@Composable
fun SummaryHeader(
    summary: SummaryStats,
    activeFilterLabel: String,
    modifier: Modifier = Modifier,
) {
    val headerBrush = Brush.linearGradient(
        colors = listOf(LedgerGreenDark, LedgerGreen),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(headerBrush)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TableChart,
                        contentDescription = stringResource(R.string.app_name),
                        tint = GoldAccent,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                color = GoldAccent,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .widthIn(max = 132.dp),
            ) {
                Text(
                    text = activeFilterLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = LedgerGreenDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Crisp 3-cell Excel-style summary bar
        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 330.dp || fontScale > 1.2f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            ) {
                SummaryCell(
                    label = stringResource(R.string.summary_total_entries),
                    value = summary.entryCount.toString(),
                    valueColor = LedgerGreenDark,
                    isCompact = isCompact,
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("summary_total_entries"),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFC5D1CA)),
                )
                SummaryCell(
                    label = stringResource(R.string.summary_total_sqft),
                    value = CurrencyFormatter.formatNumber(summary.totalSqFt),
                    valueColor = LedgerGreenDark,
                    isCompact = isCompact,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("summary_total_sqft"),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFC5D1CA)),
                )
                SummaryCell(
                    label = stringResource(R.string.summary_total_amount),
                    value = CurrencyFormatter.formatInr(summary.totalAmount),
                    valueColor = LedgerGreen,
                    highlight = true,
                    isCompact = isCompact,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("summary_total_amount"),
                )
            }
        }
    }
}

@Composable
fun TonSummaryHeader(
    summary: com.example.ui.TonSummaryStats,
    activeFilterLabel: String,
    modifier: Modifier = Modifier,
) {
    val headerBrush = Brush.linearGradient(
        colors = listOf(LedgerGreenDark, LedgerGreen),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(headerBrush)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TableChart,
                        contentDescription = stringResource(R.string.tab_ton_wise),
                        tint = GoldAccent,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.ton_app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                color = GoldAccent,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .widthIn(max = 132.dp),
            ) {
                Text(
                    text = activeFilterLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = LedgerGreenDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 330.dp || fontScale > 1.2f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            ) {
                SummaryCell(
                    label = stringResource(R.string.summary_total_entries),
                    value = summary.entryCount.toString(),
                    valueColor = LedgerGreenDark,
                    isCompact = isCompact,
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("ton_summary_total_entries"),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFC5D1CA)),
                )
                SummaryCell(
                    label = stringResource(R.string.ton_summary_total_tons),
                    value = CurrencyFormatter.formatNumber(summary.totalTons),
                    valueColor = LedgerGreenDark,
                    isCompact = isCompact,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ton_summary_total_tons"),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFC5D1CA)),
                )
                SummaryCell(
                    label = stringResource(R.string.ton_summary_total_amount),
                    value = CurrencyFormatter.formatInr(summary.totalAmount),
                    valueColor = LedgerGreen,
                    highlight = true,
                    isCompact = isCompact,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("ton_summary_total_amount"),
                )
            }
        }
    }
}

@Composable
fun SlabSummaryHeader(
    summary: com.example.ui.SlabSummaryStats,
    activeFilterLabel: String,
    modifier: Modifier = Modifier,
) {
    val headerBrush = Brush.linearGradient(
        colors = listOf(LedgerGreenDark, LedgerGreen),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(headerBrush)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, GoldAccent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TableChart,
                        contentDescription = stringResource(R.string.tab_slab_italian),
                        tint = GoldAccent,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.slab_app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                color = GoldAccent,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .widthIn(max = 132.dp),
            ) {
                Text(
                    text = activeFilterLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = LedgerGreenDark,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Crisp 2x2 Excel summary grid so all 4 metrics have generous space & large fonts
        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 330.dp || fontScale > 1.2f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    SummaryCell(
                        label = stringResource(R.string.summary_total_entries),
                        value = summary.entryCount.toString(),
                        valueColor = LedgerGreenDark,
                        isCompact = isCompact,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slab_summary_total_entries"),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(Color(0xFFC5D1CA)),
                    )
                    SummaryCell(
                        label = stringResource(R.string.slab_summary_total_slabs),
                        value = summary.totalSlabs.toString(),
                        valueColor = LedgerGreenDark,
                        isCompact = isCompact,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slab_summary_total_slabs"),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFC5D1CA)),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                ) {
                    SummaryCell(
                        label = stringResource(R.string.slab_summary_total_sqft),
                        value = CurrencyFormatter.formatNumber(summary.totalSqFt),
                        valueColor = LedgerGreenDark,
                        isCompact = isCompact,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slab_summary_total_sqft"),
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(Color(0xFFC5D1CA)),
                    )
                    SummaryCell(
                        label = stringResource(R.string.summary_total_amount),
                        value = CurrencyFormatter.formatInr(summary.totalAmount),
                        valueColor = LedgerGreen,
                        highlight = true,
                        isCompact = isCompact,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("slab_summary_total_amount"),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    isCompact: Boolean = false,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(if (highlight) Color(0xFFE6F5EC) else Color.White)
            .padding(horizontal = if (isCompact) 8.dp else 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
            ),
            color = Color(0xFF3E5246),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MonoNumberLarge.copy(
                fontSize = when {
                    isCompact && highlight -> 16.sp
                    isCompact -> 15.sp
                    highlight -> 19.sp
                    else -> 17.sp
                },
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
