package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.PaymentFilter
import com.example.ui.theme.LocalSheetPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchAndStatusRow(
    searchQuery: String,
    paymentFilter: PaymentFilter,
    placeholderText: String,
    onSearchChange: (String) -> Unit,
    onPaymentFilterChange: (PaymentFilter) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "",
) {
    val palette = LocalSheetPalette.current
    val prefix = if (testTagPrefix.isNotEmpty()) "${testTagPrefix}_" else ""

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = {
                Text(
                    text = placeholderText,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${prefix}search_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.search_clear_desc),
                        )
                    }
                }
            } else {
                null
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = palette.gridBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${prefix}search_input"),
        )

        val fontScale = LocalDensity.current.fontScale
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useFlowRow = maxWidth < 330.dp || fontScale > 1.15f
            if (useFlowRow) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusFilterChip(
                        label = stringResource(R.string.filter_status_all),
                        selected = paymentFilter == PaymentFilter.ALL,
                        icon = null,
                        onClick = { onPaymentFilterChange(PaymentFilter.ALL) },
                        modifier = Modifier.testTag("${prefix}status_all_chip"),
                    )
                    StatusFilterChip(
                        label = stringResource(R.string.filter_status_pending),
                        selected = paymentFilter == PaymentFilter.PENDING,
                        icon = Icons.Rounded.Schedule,
                        onClick = { onPaymentFilterChange(PaymentFilter.PENDING) },
                        modifier = Modifier.testTag("${prefix}status_pending_chip"),
                    )
                    StatusFilterChip(
                        label = stringResource(R.string.filter_status_paid),
                        selected = paymentFilter == PaymentFilter.PAID,
                        icon = Icons.Rounded.CheckCircle,
                        onClick = { onPaymentFilterChange(PaymentFilter.PAID) },
                        modifier = Modifier.testTag("${prefix}status_paid_chip"),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusFilterChip(
                        label = stringResource(R.string.filter_status_all),
                        selected = paymentFilter == PaymentFilter.ALL,
                        icon = null,
                        onClick = { onPaymentFilterChange(PaymentFilter.ALL) },
                        modifier = Modifier
                            .weight(0.75f)
                            .testTag("${prefix}status_all_chip"),
                    )
                    StatusFilterChip(
                        label = stringResource(R.string.filter_status_pending),
                        selected = paymentFilter == PaymentFilter.PENDING,
                        icon = Icons.Rounded.Schedule,
                        onClick = { onPaymentFilterChange(PaymentFilter.PENDING) },
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("${prefix}status_pending_chip"),
                    )
                    StatusFilterChip(
                        label = stringResource(R.string.filter_status_paid),
                        selected = paymentFilter == PaymentFilter.PAID,
                        icon = Icons.Rounded.CheckCircle,
                        onClick = { onPaymentFilterChange(PaymentFilter.PAID) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("${prefix}status_paid_chip"),
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusFilterChip(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = palette.gridBorder,
        ),
        modifier = modifier.heightIn(min = 48.dp),
    )
}
