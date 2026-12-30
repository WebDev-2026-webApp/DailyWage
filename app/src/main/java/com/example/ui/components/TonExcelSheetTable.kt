package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.TonWageEntry
import com.example.ui.TonSummaryStats
import com.example.ui.theme.LocalSheetPalette
import com.example.ui.theme.MonoCellStyle
import com.example.util.CurrencyFormatter

private object TonColWidths {
    val Index = 46.dp
    val Date = 124.dp
    val Driver = 150.dp
    val Tons = 92.dp
    val Rate = 114.dp
    val Loading = 150.dp
    val Shop = 150.dp
    val Unloading = 150.dp
    val Total = 126.dp
    val People = 104.dp
    val PerPerson = 128.dp
    val Status = 114.dp
    val Repeat = 62.dp
    val Delete = 64.dp
}

@Composable
fun TonExcelSheetTable(
    entries: List<TonWageEntry>,
    summary: TonSummaryStats,
    isFiltered: Boolean,
    editingEntryId: Long? = null,
    onEditEntry: (TonWageEntry) -> Unit = {},
    onTogglePaid: (TonWageEntry) -> Unit = {},
    onRepeatEntry: (TonWageEntry) -> Unit = {},
    onDeleteEntry: (TonWageEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current

    if (entries.isEmpty()) {
        TonEmptySheetState(
            isFiltered = isFiltered,
            modifier = modifier,
        )
        return
    }

    val horizontalScrollState = rememberScrollState()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(R.string.tap_to_edit_hint),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwipeRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = stringResource(R.string.scroll_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ton_excel_sheet_table"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, palette.gridBorder),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScrollState),
            ) {
                Column {
                    TonTableHeaderRow()

                    entries.forEachIndexed { index, entry ->
                        val rowBg = when {
                            entry.id == editingEntryId -> palette.rateTwoBg.copy(alpha = 0.65f)
                            index % 2 == 0 -> MaterialTheme.colorScheme.surface
                            else -> palette.stripeAlt
                        }
                        TonTableDataRow(
                            rowNumber = index + 1,
                            entry = entry,
                            backgroundColor = rowBg,
                            onEdit = { onEditEntry(entry) },
                            onTogglePaid = { onTogglePaid(entry) },
                            onRepeat = { onRepeatEntry(entry) },
                            onDelete = { onDeleteEntry(entry) },
                        )
                        HorizontalDivider(thickness = 1.dp, color = palette.gridBorder)
                    }

                    TonTableTotalsRow(summary = summary)
                }
            }
        }
    }
}

@Composable
private fun TonTableHeaderRow() {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(palette.headerBg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TonHeaderCell(stringResource(R.string.col_index), TonColWidths.Index, TextAlign.Center)
        TonHeaderCell(stringResource(R.string.col_date), TonColWidths.Date, TextAlign.Start)
        TonHeaderCell(stringResource(R.string.col_driver), TonColWidths.Driver, TextAlign.Start)
        TonHeaderCell(stringResource(R.string.ton_col_tons), TonColWidths.Tons, TextAlign.End)
        TonHeaderCell(stringResource(R.string.ton_col_rate), TonColWidths.Rate, TextAlign.End)
        TonHeaderCell(stringResource(R.string.col_loading), TonColWidths.Loading, TextAlign.Start)
        TonHeaderCell(stringResource(R.string.col_shop), TonColWidths.Shop, TextAlign.Start)
        TonHeaderCell(stringResource(R.string.col_unloading), TonColWidths.Unloading, TextAlign.Start)
        TonHeaderCell(stringResource(R.string.col_total), TonColWidths.Total, TextAlign.End)
        TonHeaderCell(stringResource(R.string.col_people), TonColWidths.People, TextAlign.Center)
        TonHeaderCell(stringResource(R.string.col_per_person), TonColWidths.PerPerson, TextAlign.End)
        TonHeaderCell(stringResource(R.string.col_status), TonColWidths.Status, TextAlign.Center)
        TonHeaderCell(stringResource(R.string.col_repeat), TonColWidths.Repeat, TextAlign.Center)
        TonHeaderCell(stringResource(R.string.col_delete), TonColWidths.Delete, TextAlign.Center, showRightBorder = false)
    }
}

@Composable
private fun TonHeaderCell(
    text: String,
    width: Dp,
    align: TextAlign,
    showRightBorder: Boolean = true,
) {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .width(width)
            .fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = when (align) {
                TextAlign.End -> Alignment.CenterEnd
                TextAlign.Center -> Alignment.Center
                else -> Alignment.CenterStart
            },
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                ),
                color = palette.headerText,
                textAlign = align,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showRightBorder) {
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.22f)),
            )
        }
    }
}

@Composable
private fun TonTableDataRow(
    rowNumber: Int,
    entry: TonWageEntry,
    backgroundColor: Color,
    onEdit: () -> Unit,
    onTogglePaid: () -> Unit,
    onRepeat: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalSheetPalette.current
    val entryLabel = entry.driverName.ifBlank { entry.date }
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(backgroundColor)
            .clickable(onClick = onEdit)
            .testTag("ton_sheet_row_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TonDataCell(rowNumber.toString(), TonColWidths.Index, TextAlign.Center, isMono = true, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TonDataCell(entry.date, TonColWidths.Date, TextAlign.Start, isMono = true)
        TonDataCell(entry.driverName.ifBlank { "—" }, TonColWidths.Driver, TextAlign.Start, fontWeight = FontWeight.SemiBold)
        TonDataCell(CurrencyFormatter.formatNumber(entry.tons), TonColWidths.Tons, TextAlign.End, isMono = true, fontWeight = FontWeight.SemiBold)
        TonDataCell(CurrencyFormatter.formatInr(entry.ratePerTon), TonColWidths.Rate, TextAlign.End, isMono = true, fontWeight = FontWeight.SemiBold, color = palette.rateTwoFg)
        TonDataCell(
            text = entry.loadingPlace.ifBlank { "—" },
            width = TonColWidths.Loading,
            align = TextAlign.Start,
            color = if (entry.loadingPlace.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
        )
        TonDataCell(
            text = entry.shopName.ifBlank { "—" },
            width = TonColWidths.Shop,
            align = TextAlign.Start,
            color = if (entry.shopName.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
        )
        TonDataCell(
            text = entry.unloadingPlace.ifBlank { "—" },
            width = TonColWidths.Unloading,
            align = TextAlign.Start,
            color = if (entry.unloadingPlace.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
        )
        TonDataCell(
            text = CurrencyFormatter.formatInr(entry.totalAmount),
            width = TonColWidths.Total,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        TonDataCell(entry.numberOfPeople.toString(), TonColWidths.People, TextAlign.Center, isMono = true, fontWeight = FontWeight.SemiBold)
        TonDataCell(
            text = CurrencyFormatter.formatInr(entry.perPersonWage),
            width = TonColWidths.PerPerson,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier
                .width(TonColWidths.Status)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                PaidStatusChip(
                    isPaid = entry.isPaid,
                    entryLabel = entryLabel,
                    onToggle = onTogglePaid,
                    testTag = "ton_status_chip_${entry.id}",
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.gridBorder),
            )
        }
        Row(
            modifier = Modifier
                .width(TonColWidths.Repeat)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                RepeatIconButton(
                    entryLabel = entryLabel,
                    onClick = onRepeat,
                    testTag = "ton_repeat_row_${entry.id}",
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.gridBorder),
            )
        }
        Box(
            modifier = Modifier
                .width(TonColWidths.Delete)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ton_delete_row_${entry.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(
                        R.string.delete_entry_desc,
                        entry.driverName.ifBlank { entry.date },
                    ),
                    tint = palette.dangerFg,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun TonDataCell(
    text: String,
    width: Dp,
    align: TextAlign,
    isMono: Boolean = false,
    fontWeight: FontWeight = FontWeight.Normal,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .width(width)
            .fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = when (align) {
                TextAlign.End -> Alignment.CenterEnd
                TextAlign.Center -> Alignment.Center
                else -> Alignment.CenterStart
            },
        ) {
            Text(
                text = text,
                style = if (isMono) {
                    MonoCellStyle.copy(fontWeight = fontWeight)
                } else {
                    MaterialTheme.typography.bodyMedium.copy(fontWeight = fontWeight)
                },
                color = color,
                textAlign = align,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(palette.gridBorder),
        )
    }
}

@Composable
private fun TonTableTotalsRow(summary: TonSummaryStats) {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(palette.totalBg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TonDataCell("", TonColWidths.Index, TextAlign.Center, isMono = true)
        TonDataCell(stringResource(R.string.row_totals_label), TonColWidths.Date, TextAlign.Start, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        TonDataCell("${summary.entryCount} ${if (summary.entryCount == 1) "entry" else "entries"}", TonColWidths.Driver, TextAlign.Start, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
        TonDataCell(CurrencyFormatter.formatNumber(summary.totalTons), TonColWidths.Tons, TextAlign.End, isMono = true, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        TonDataCell("", TonColWidths.Rate, TextAlign.End)
        TonDataCell("", TonColWidths.Loading, TextAlign.Start)
        TonDataCell("", TonColWidths.Shop, TextAlign.Start)
        TonDataCell("", TonColWidths.Unloading, TextAlign.Start)
        TonDataCell(CurrencyFormatter.formatInr(summary.totalAmount), TonColWidths.Total, TextAlign.End, isMono = true, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        TonDataCell("", TonColWidths.People, TextAlign.Center)
        TonDataCell("", TonColWidths.PerPerson, TextAlign.End)
        TonDataCell("", TonColWidths.Status, TextAlign.Center)
        TonDataCell("", TonColWidths.Repeat, TextAlign.Center)
        Box(modifier = Modifier.width(TonColWidths.Delete))
    }
}

@Composable
private fun TonEmptySheetState(
    isFiltered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ton_empty_sheet_state"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, palette.gridBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp))
                    .border(1.dp, palette.gridBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Scale,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    if (isFiltered) R.string.empty_filtered_title else R.string.ton_empty_title,
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(
                    if (isFiltered) R.string.empty_filtered_subtitle else R.string.ton_empty_subtitle,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
