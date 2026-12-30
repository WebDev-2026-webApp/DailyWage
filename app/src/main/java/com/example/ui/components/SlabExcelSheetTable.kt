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
import androidx.compose.material.icons.rounded.Layers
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
import com.example.data.SlabWageEntry
import com.example.ui.SlabSummaryStats
import com.example.ui.theme.LocalSheetPalette
import com.example.ui.theme.MonoCellStyle
import com.example.util.CurrencyFormatter
import com.example.util.SlabRateMode

private object SlabColWidths {
    val Index = 46.dp
    val Date = 124.dp
    val Driver = 144.dp
    val Material = 152.dp
    val Dimensions = 132.dp
    val Slabs = 74.dp
    val TotalSqFt = 110.dp
    val Rate = 134.dp
    val Loading = 144.dp
    val Shop = 144.dp
    val Unloading = 144.dp
    val Total = 126.dp
    val People = 104.dp
    val PerPerson = 128.dp
    val Status = 114.dp
    val Repeat = 62.dp
    val Delete = 64.dp
}

@Composable
fun SlabExcelSheetTable(
    entries: List<SlabWageEntry>,
    summary: SlabSummaryStats,
    isFiltered: Boolean,
    editingEntryId: Long? = null,
    onEditEntry: (SlabWageEntry) -> Unit = {},
    onTogglePaid: (SlabWageEntry) -> Unit = {},
    onRepeatEntry: (SlabWageEntry) -> Unit = {},
    onDeleteEntry: (SlabWageEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current

    if (entries.isEmpty()) {
        SlabEmptySheetState(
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
                .testTag("slab_excel_sheet_table"),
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
                    SlabTableHeaderRow()

                    entries.forEachIndexed { index, entry ->
                        val rowBg = when {
                            entry.id == editingEntryId -> palette.rateTwoBg.copy(alpha = 0.65f)
                            index % 2 == 0 -> MaterialTheme.colorScheme.surface
                            else -> palette.stripeAlt
                        }
                        SlabTableDataRow(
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

                    SlabTableTotalsRow(summary = summary)
                }
            }
        }
    }
}

@Composable
private fun SlabTableHeaderRow() {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(palette.headerBg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SlabHeaderCell(stringResource(R.string.col_index), SlabColWidths.Index, TextAlign.Center)
        SlabHeaderCell(stringResource(R.string.col_date), SlabColWidths.Date, TextAlign.Start)
        SlabHeaderCell(stringResource(R.string.col_driver), SlabColWidths.Driver, TextAlign.Start)
        SlabHeaderCell(stringResource(R.string.slab_col_material), SlabColWidths.Material, TextAlign.Start)
        SlabHeaderCell(stringResource(R.string.slab_col_dimensions), SlabColWidths.Dimensions, TextAlign.Center)
        SlabHeaderCell(stringResource(R.string.slab_col_slabs), SlabColWidths.Slabs, TextAlign.Center)
        SlabHeaderCell(stringResource(R.string.slab_col_total_sqft), SlabColWidths.TotalSqFt, TextAlign.End)
        SlabHeaderCell(stringResource(R.string.slab_col_rate), SlabColWidths.Rate, TextAlign.Center)
        SlabHeaderCell(stringResource(R.string.col_loading), SlabColWidths.Loading, TextAlign.Start)
        SlabHeaderCell(stringResource(R.string.col_shop), SlabColWidths.Shop, TextAlign.Start)
        SlabHeaderCell(stringResource(R.string.col_unloading), SlabColWidths.Unloading, TextAlign.Start)
        SlabHeaderCell(stringResource(R.string.col_total), SlabColWidths.Total, TextAlign.End)
        SlabHeaderCell(stringResource(R.string.col_people), SlabColWidths.People, TextAlign.Center)
        SlabHeaderCell(stringResource(R.string.col_per_person), SlabColWidths.PerPerson, TextAlign.End)
        SlabHeaderCell(stringResource(R.string.col_status), SlabColWidths.Status, TextAlign.Center)
        SlabHeaderCell(stringResource(R.string.col_repeat), SlabColWidths.Repeat, TextAlign.Center)
        SlabHeaderCell(stringResource(R.string.col_delete), SlabColWidths.Delete, TextAlign.Center, showRightBorder = false)
    }
}

@Composable
private fun SlabHeaderCell(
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
private fun SlabTableDataRow(
    rowNumber: Int,
    entry: SlabWageEntry,
    backgroundColor: Color,
    onEdit: () -> Unit,
    onTogglePaid: () -> Unit,
    onRepeat: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalSheetPalette.current
    val dimText = "${CurrencyFormatter.compactDecimals(entry.width)} × ${CurrencyFormatter.compactDecimals(entry.height)} ${entry.unit}"
    val isPerSlab = entry.rateMode == SlabRateMode.PER_SLAB.code
    val rateText = "₹${CurrencyFormatter.compactDecimals(entry.manualRate)} ${if (isPerSlab) "/slab" else "/sq.ft"}"
    val entryLabel = entry.materialName.ifBlank { entry.driverName.ifBlank { entry.date } }

    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(backgroundColor)
            .clickable(onClick = onEdit)
            .testTag("slab_sheet_row_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SlabDataCell(rowNumber.toString(), SlabColWidths.Index, TextAlign.Center, isMono = true, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SlabDataCell(entry.date, SlabColWidths.Date, TextAlign.Start, isMono = true)
        SlabDataCell(entry.driverName.ifBlank { "—" }, SlabColWidths.Driver, TextAlign.Start, fontWeight = FontWeight.SemiBold)
        SlabDataCell(entry.materialName.ifBlank { "—" }, SlabColWidths.Material, TextAlign.Start, fontWeight = FontWeight.SemiBold)
        SlabDataCell(dimText, SlabColWidths.Dimensions, TextAlign.Center, isMono = true)
        SlabDataCell(entry.slabCount.toString(), SlabColWidths.Slabs, TextAlign.Center, isMono = true, fontWeight = FontWeight.SemiBold)
        SlabDataCell(CurrencyFormatter.formatNumber(entry.totalSqFt), SlabColWidths.TotalSqFt, TextAlign.End, isMono = true, fontWeight = FontWeight.SemiBold)

        // Rate (Mode) badge cell
        Row(
            modifier = Modifier
                .width(SlabColWidths.Rate)
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = if (isPerSlab) palette.rateTwoBg else palette.rateOneBg,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (isPerSlab) palette.rateTwoBorder else palette.rateOneBorder),
                ) {
                    Text(
                        text = rateText,
                        style = MonoCellStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                        color = if (isPerSlab) palette.rateTwoFg else palette.rateOneFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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

        SlabDataCell(
            text = entry.loadingPlace.ifBlank { "—" },
            width = SlabColWidths.Loading,
            align = TextAlign.Start,
            color = if (entry.loadingPlace.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
        )
        SlabDataCell(
            text = entry.shopName.ifBlank { "—" },
            width = SlabColWidths.Shop,
            align = TextAlign.Start,
            color = if (entry.shopName.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
        )
        SlabDataCell(
            text = entry.unloadingPlace.ifBlank { "—" },
            width = SlabColWidths.Unloading,
            align = TextAlign.Start,
            color = if (entry.unloadingPlace.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
        )
        SlabDataCell(
            text = CurrencyFormatter.formatInr(entry.totalAmount),
            width = SlabColWidths.Total,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        SlabDataCell(entry.numberOfPeople.toString(), SlabColWidths.People, TextAlign.Center, isMono = true, fontWeight = FontWeight.SemiBold)
        SlabDataCell(
            text = CurrencyFormatter.formatInr(entry.perPersonWage),
            width = SlabColWidths.PerPerson,
            align = TextAlign.End,
            isMono = true,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier
                .width(SlabColWidths.Status)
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
                    testTag = "slab_status_chip_${entry.id}",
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
                .width(SlabColWidths.Repeat)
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
                    testTag = "slab_repeat_row_${entry.id}",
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
                .width(SlabColWidths.Delete)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("slab_delete_row_${entry.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(
                        R.string.delete_entry_desc,
                        entry.materialName.ifBlank { entry.driverName.ifBlank { entry.date } },
                    ),
                    tint = palette.dangerFg,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun SlabDataCell(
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
private fun SlabTableTotalsRow(summary: SlabSummaryStats) {
    val palette = LocalSheetPalette.current
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .background(palette.totalBg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SlabDataCell("", SlabColWidths.Index, TextAlign.Center, isMono = true)
        SlabDataCell(stringResource(R.string.row_totals_label), SlabColWidths.Date, TextAlign.Start, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        SlabDataCell("${summary.entryCount} ${if (summary.entryCount == 1) "entry" else "entries"}", SlabColWidths.Driver, TextAlign.Start, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
        SlabDataCell("", SlabColWidths.Material, TextAlign.Start)
        SlabDataCell("", SlabColWidths.Dimensions, TextAlign.Center)
        SlabDataCell(summary.totalSlabs.toString(), SlabColWidths.Slabs, TextAlign.Center, isMono = true, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        SlabDataCell(CurrencyFormatter.formatNumber(summary.totalSqFt), SlabColWidths.TotalSqFt, TextAlign.End, isMono = true, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        SlabDataCell("", SlabColWidths.Rate, TextAlign.Center)
        SlabDataCell("", SlabColWidths.Loading, TextAlign.Start)
        SlabDataCell("", SlabColWidths.Shop, TextAlign.Start)
        SlabDataCell("", SlabColWidths.Unloading, TextAlign.Start)
        SlabDataCell(CurrencyFormatter.formatInr(summary.totalAmount), SlabColWidths.Total, TextAlign.End, isMono = true, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        SlabDataCell("", SlabColWidths.People, TextAlign.Center)
        SlabDataCell("", SlabColWidths.PerPerson, TextAlign.End)
        SlabDataCell("", SlabColWidths.Status, TextAlign.Center)
        SlabDataCell("", SlabColWidths.Repeat, TextAlign.Center)
        Box(modifier = Modifier.width(SlabColWidths.Delete))
    }
}

@Composable
private fun SlabEmptySheetState(
    isFiltered: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("slab_empty_sheet_state"),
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
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    if (isFiltered) R.string.empty_filtered_title else R.string.slab_empty_title,
                ),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(
                    if (isFiltered) R.string.empty_filtered_subtitle else R.string.slab_empty_subtitle,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
