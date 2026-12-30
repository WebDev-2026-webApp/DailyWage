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
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.TableRows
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
import com.example.data.WageEntry
import com.example.ui.SummaryStats
import com.example.ui.theme.LocalSheetPalette
import com.example.ui.theme.MonoCellStyle
import com.example.util.CurrencyFormatter

private object ColWidths {
    val Index = 46.dp
    val Date = 124.dp
    val Driver = 150.dp
    val SqFt = 96.dp
    val Loading = 150.dp
    val Shop = 150.dp
    val Unloading = 150.dp
    val Rate = 84.dp
    val Total = 122.dp
    val People = 104.dp
    val PerPerson = 128.dp
    val Status = 114.dp
    val Repeat = 62.dp
    val Delete = 64.dp
}

@Composable
fun ExcelSheetTable(
    entries: List<WageEntry>,
    summary: SummaryStats,
    isFiltered: Boolean,
    editingEntryId: Long? = null,
    onEditEntry: (WageEntry) -> Unit = {},
    onTogglePaid: (WageEntry) -> Unit = {},
    onRepeatEntry: (WageEntry) -> Unit = {},
    onDeleteEntry: (WageEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current

    if (entries.isEmpty()) {
        EmptySheetState(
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
        // Clean stacked hints for narrow phone screens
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
                .testTag("excel_sheet_table"),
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
                    // Header Row (Excel dark green bar)
                    TableHeaderRow()

                    // Data Rows
                    entries.forEachIndexed { index, entry ->
                        val rowBg = when {
                            entry.id == editingEntryId -> palette.rateTwoBg.copy(alpha = 0.65f)
                            index % 2 == 0 -> MaterialTheme.colorScheme.surface
                            else -> palette.stripeAlt
                        }
                        TableDataRow(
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

                    // Excel Totals Footer Row
                    TableTotalsRow(summary = summary)
                }
            }
        }
    }
}

@Composable
private fun TableHeaderRow() {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(palette.headerBg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderCell(stringResource(R.string.col_index), ColWidths.Index, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_date), ColWidths.Date, TextAlign.Start)
        HeaderCell(stringResource(R.string.col_driver), ColWidths.Driver, TextAlign.Start)
        HeaderCell(stringResource(R.string.col_sqft), ColWidths.SqFt, TextAlign.End)
        HeaderCell(stringResource(R.string.col_loading), ColWidths.Loading, TextAlign.Start)
        HeaderCell(stringResource(R.string.col_shop), ColWidths.Shop, TextAlign.Start)
        HeaderCell(stringResource(R.string.col_unloading), ColWidths.Unloading, TextAlign.Start)
        HeaderCell(stringResource(R.string.col_rate), ColWidths.Rate, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_total), ColWidths.Total, TextAlign.End)
        HeaderCell(stringResource(R.string.col_people), ColWidths.People, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_per_person), ColWidths.PerPerson, TextAlign.End)
        HeaderCell(stringResource(R.string.col_status), ColWidths.Status, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_repeat), ColWidths.Repeat, TextAlign.Center)
        HeaderCell(stringResource(R.string.col_delete), ColWidths.Delete, TextAlign.Center, showRightBorder = false)
    }
}

@Composable
private fun HeaderCell(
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
private fun TableDataRow(
    rowNumber: Int,
    entry: WageEntry,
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
            .testTag("sheet_row_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DataTextCell(
            text = rowNumber.toString(),
            width = ColWidths.Index,
            align = TextAlign.Center,
            isMono = true,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DataTextCell(
            text = entry.date,
            width = ColWidths.Date,
            align = TextAlign.Start,
            isMono = true,
        )
        DataTextCell(
            text = entry.driverName.ifBlank { "—" },
            width = ColWidths.Driver,
            align = TextAlign.Start,
            fontWeight = FontWeight.SemiBold,
        )
        DataTextCell(
            text = CurrencyFormatter.formatNumber(entry.sqFt),
            width = ColWidths.SqFt,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.SemiBold,
        )
        DataTextCell(
            text = entry.loadingPlace.ifBlank { "—" },
            width = ColWidths.Loading,
            align = TextAlign.Start,
            color = if (entry.loadingPlace.isBlank()) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
        DataTextCell(
            text = entry.shopName.ifBlank { "—" },
            width = ColWidths.Shop,
            align = TextAlign.Start,
            color = if (entry.shopName.isBlank()) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
        DataTextCell(
            text = entry.unloadingPlace.ifBlank { "—" },
            width = ColWidths.Unloading,
            align = TextAlign.Start,
            color = if (entry.unloadingPlace.isBlank()) {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )

        // Rate Badge Cell
        Row(
            modifier = Modifier
                .width(ColWidths.Rate)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                val isDouble = entry.ratePerSqFt == 2
                Surface(
                    color = if (isDouble) palette.rateTwoBg else palette.rateOneBg,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (isDouble) palette.rateTwoBorder else palette.rateOneBorder),
                ) {
                    Text(
                        text = CurrencyFormatter.formatRate(entry.ratePerSqFt),
                        style = MonoCellStyle.copy(fontWeight = FontWeight.Bold),
                        color = if (isDouble) palette.rateTwoFg else palette.rateOneFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.gridBorder),
            )
        }

        // Total (₹)
        DataTextCell(
            text = CurrencyFormatter.formatInr(entry.totalAmount),
            width = ColWidths.Total,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )

        // No. of People
        DataTextCell(
            text = entry.numberOfPeople.toString(),
            width = ColWidths.People,
            align = TextAlign.Center,
            isMono = true,
            fontWeight = FontWeight.SemiBold,
        )

        // Per Person (₹)
        DataTextCell(
            text = CurrencyFormatter.formatInr(entry.perPersonWage),
            width = ColWidths.PerPerson,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Paid / Pending Status Chip
        Row(
            modifier = Modifier
                .width(ColWidths.Status)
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
                    testTag = "status_chip_${entry.id}",
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.gridBorder),
            )
        }

        // Repeat / Duplicate button
        Row(
            modifier = Modifier
                .width(ColWidths.Repeat)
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
                    testTag = "repeat_row_${entry.id}",
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.gridBorder),
            )
        }

        // Delete action button (full 48dp touch target)
        Box(
            modifier = Modifier
                .width(ColWidths.Delete)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_row_${entry.id}"),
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
private fun DataTextCell(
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
private fun TableTotalsRow(summary: SummaryStats) {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(palette.totalBg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DataTextCell(
            text = "",
            width = ColWidths.Index,
            align = TextAlign.Center,
            isMono = true,
        )
        DataTextCell(
            text = stringResource(R.string.row_totals_label),
            width = ColWidths.Date,
            align = TextAlign.Start,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        DataTextCell(
            text = "${summary.entryCount} ${if (summary.entryCount == 1) "entry" else "entries"}",
            width = ColWidths.Driver,
            align = TextAlign.Start,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        DataTextCell(
            text = CurrencyFormatter.formatNumber(summary.totalSqFt),
            width = ColWidths.SqFt,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        DataTextCell("", ColWidths.Loading, TextAlign.Start)
        DataTextCell("", ColWidths.Shop, TextAlign.Start)
        DataTextCell("", ColWidths.Unloading, TextAlign.Start)
        DataTextCell("", ColWidths.Rate, TextAlign.Center)
        DataTextCell(
            text = CurrencyFormatter.formatInr(summary.totalAmount),
            width = ColWidths.Total,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        DataTextCell("", ColWidths.People, TextAlign.Center)
        DataTextCell("", ColWidths.PerPerson, TextAlign.End)
        DataTextCell("", ColWidths.Status, TextAlign.Center)
        DataTextCell("", ColWidths.Repeat, TextAlign.Center)
        Box(modifier = Modifier.width(ColWidths.Delete))
    }
}

@Composable
private fun EmptySheetState(
    isFiltered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("empty_sheet_state"),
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
                    imageVector = Icons.Rounded.TableRows,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    if (isFiltered) R.string.empty_filtered_title else R.string.empty_title,
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(
                    if (isFiltered) R.string.empty_filtered_subtitle else R.string.empty_subtitle,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
