package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.TonFormState
import com.example.ui.theme.LocalSheetPalette
import com.example.ui.theme.MonoNumberLarge
import com.example.ui.theme.MonoNumberMedium
import com.example.util.CurrencyFormatter

@Composable
fun TonEntryFormCard(
    form: TonFormState,
    isExpanded: Boolean,
    showCollapseToggle: Boolean,
    onToggleExpanded: () -> Unit,
    onDateClick: () -> Unit,
    onDriverChange: (String) -> Unit,
    onTonsChange: (String) -> Unit,
    onRateChange: (String) -> Unit,
    onLoadingPlaceChange: (String) -> Unit,
    onShopNameChange: (String) -> Unit,
    onUnloadingPlaceChange: (String) -> Unit,
    onPeopleChange: (String) -> Unit,
    onStepPeople: (Int) -> Unit,
    onSave: () -> Unit,
    onClear: () -> Unit,
    onCancelEdit: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalSheetPalette.current
    val focusManager = LocalFocusManager.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = palette.gridBorder,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, palette.gridBorder),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                    .then(
                        if (showCollapseToggle) {
                            Modifier
                                .clickable(onClick = onToggleExpanded)
                                .testTag("ton_toggle_form_button")
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Scale,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.ton_form_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }

                if (showCollapseToggle) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, palette.gridBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(
                                    if (isExpanded) R.string.form_collapse else R.string.form_expand,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded || !showCollapseToggle,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (form.isEditing) {
                        EditingBanner(onCancelEdit = onCancelEdit)
                    }

                    // 1. Date Picker (YYYY-MM-DD)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.field_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            onClick = onDateClick,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.2.dp, palette.gridBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("ton_date_picker_button"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = stringResource(R.string.field_date_desc),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = form.date,
                                        style = MonoNumberMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.field_date_desc),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // 2. Driver's Name
                    OutlinedTextField(
                        value = form.driverName,
                        onValueChange = onDriverChange,
                        label = { Text(stringResource(R.string.field_driver_name)) },
                        placeholder = { Text(stringResource(R.string.field_driver_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ton_driver_name_input"),
                    )

                    // 3. Weight in Tons (decimal)
                    OutlinedTextField(
                        value = form.tonsInput,
                        onValueChange = onTonsChange,
                        label = { Text(stringResource(R.string.ton_field_weight)) },
                        placeholder = { Text(stringResource(R.string.ton_field_weight_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Scale,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        suffix = {
                            Text(
                                text = "tons",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        isError = form.tonsError,
                        supportingText = if (form.tonsError) {
                            { Text(stringResource(R.string.ton_error_weight_required)) }
                        } else {
                            null
                        },
                        singleLine = true,
                        textStyle = MonoNumberMedium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ton_weight_input"),
                    )

                    // 4. Rate per Ton (₹) - completely manual
                    OutlinedTextField(
                        value = form.ratePerTonInput,
                        onValueChange = onRateChange,
                        label = { Text(stringResource(R.string.ton_field_rate)) },
                        placeholder = { Text(stringResource(R.string.ton_field_rate_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CurrencyRupee,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        suffix = {
                            Text(
                                text = "/ ton",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        isError = form.rateError,
                        supportingText = if (form.rateError) {
                            { Text(stringResource(R.string.ton_error_rate_required)) }
                        } else {
                            null
                        },
                        singleLine = true,
                        textStyle = MonoNumberMedium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ton_rate_input"),
                    )

                    // 5. Loading Place (optional)
                    OutlinedTextField(
                        value = form.loadingPlace,
                        onValueChange = onLoadingPlaceChange,
                        label = { Text(stringResource(R.string.field_loading_place)) },
                        placeholder = { Text(stringResource(R.string.field_loading_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.LocalShipping,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        supportingText = {
                            Text(
                                text = stringResource(R.string.ton_field_optional_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ton_loading_place_input"),
                    )

                    // 6. Shop Name for Unload (optional)
                    OutlinedTextField(
                        value = form.shopName,
                        onValueChange = onShopNameChange,
                        label = { Text(stringResource(R.string.field_shop_name)) },
                        placeholder = { Text(stringResource(R.string.field_shop_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Store,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        supportingText = {
                            Text(
                                text = stringResource(R.string.ton_field_optional_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ton_shop_name_input"),
                    )

                    // 7. Unloading Place (optional)
                    OutlinedTextField(
                        value = form.unloadingPlace,
                        onValueChange = onUnloadingPlaceChange,
                        label = { Text(stringResource(R.string.field_unloading_place)) },
                        placeholder = { Text(stringResource(R.string.field_unloading_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        supportingText = {
                            Text(
                                text = stringResource(R.string.ton_field_optional_hint),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ton_unloading_place_input"),
                    )

                    // 8. Number of People with big +/- steppers (min 1)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.field_num_people),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.2.dp, palette.gridBorder),
                            ) {
                                IconButton(
                                    onClick = { onStepPeople(-1) },
                                    enabled = (form.peopleInput.toIntOrNull() ?: 1) > 1,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("ton_people_decrease_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = stringResource(R.string.field_people_decrease),
                                        tint = if ((form.peopleInput.toIntOrNull() ?: 1) > 1) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        },
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = form.peopleInput,
                                onValueChange = onPeopleChange,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                },
                                isError = form.peopleError,
                                singleLine = true,
                                textStyle = MonoNumberMedium.copy(textAlign = TextAlign.Center),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { focusManager.clearFocus() },
                                ),
                                shape = RoundedCornerShape(10.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ton_people_input"),
                            )

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            ) {
                                IconButton(
                                    onClick = { onStepPeople(1) },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("ton_people_increase_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.field_people_increase),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                        if (form.peopleError) {
                            Text(
                                text = stringResource(R.string.error_people_min),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }
                    }

                    // Live Aggregate Calculation Preview
                    TonLiveCalculationPreview(form = form)

                    // Save / Clear Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                focusManager.clearFocus()
                                onClear()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, palette.gridBorder),
                            modifier = Modifier
                                .heightIn(min = 54.dp)
                                .testTag("ton_clear_form_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_clear_form),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onSave()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .testTag("ton_save_entry_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    if (form.isEditing) R.string.action_update_entry else R.string.action_save_entry,
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TonLiveCalculationPreview(form: TonFormState) {
    val palette = LocalSheetPalette.current
    val calc = form.calculation

    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.previewBg)
            .border(1.5.dp, palette.rateTwoBorder.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(14.dp),
    ) {
        val stackLayout = maxWidth < 310.dp || fontScale > 1.2f
        val amountSize = if (maxWidth < 330.dp) 20.sp else 23.sp

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (stackLayout) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.calc_live_preview).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                        ),
                        color = palette.previewAccent,
                    )
                    Surface(
                        color = palette.rateTwoBg,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, palette.rateTwoBorder),
                        modifier = Modifier.testTag("ton_live_rate_badge"),
                    ) {
                        Text(
                            text = stringResource(R.string.ton_calc_badge),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.rateTwoFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.calc_live_preview).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                        ),
                        color = palette.previewAccent,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                    Surface(
                        color = palette.rateTwoBg,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, palette.rateTwoBorder),
                        modifier = Modifier.testTag("ton_live_rate_badge"),
                    ) {
                        Text(
                            text = stringResource(R.string.ton_calc_badge),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.rateTwoFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            HorizontalDivider(color = palette.rateTwoBorder.copy(alpha = 0.35f))

            if (stackLayout) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.calc_total_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.previewAccent.copy(alpha = 0.85f),
                        )
                        Text(
                            text = CurrencyFormatter.formatInr(calc.totalAmount),
                            style = MonoNumberLarge.copy(fontSize = amountSize),
                            color = palette.previewAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("ton_live_total_amount"),
                        )
                        Text(
                            text = "${CurrencyFormatter.compactDecimals(form.parsedTons)} t × ₹${CurrencyFormatter.compactDecimals(form.parsedRate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.previewAccent.copy(alpha = 0.78f),
                        )
                    }

                    HorizontalDivider(color = palette.rateTwoBorder.copy(alpha = 0.25f))

                    Column {
                        Text(
                            text = stringResource(R.string.calc_per_person_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.previewAccent.copy(alpha = 0.85f),
                        )
                        Text(
                            text = CurrencyFormatter.formatInr(calc.perPersonWage),
                            style = MonoNumberLarge.copy(fontSize = amountSize),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("ton_live_per_person_wage"),
                        )
                        Text(
                            text = "÷ ${form.parsedPeople} ${if (form.parsedPeople == 1) "person" else "people"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.previewAccent.copy(alpha = 0.78f),
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.calc_total_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.previewAccent.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = CurrencyFormatter.formatInr(calc.totalAmount),
                            style = MonoNumberLarge.copy(fontSize = amountSize),
                            color = palette.previewAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("ton_live_total_amount"),
                        )
                        Text(
                            text = "${CurrencyFormatter.compactDecimals(form.parsedTons)} t × ₹${CurrencyFormatter.compactDecimals(form.parsedRate)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.previewAccent.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(54.dp)
                            .background(palette.rateTwoBorder.copy(alpha = 0.35f)),
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.calc_per_person_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.previewAccent.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = CurrencyFormatter.formatInr(calc.perPersonWage),
                            style = MonoNumberLarge.copy(fontSize = amountSize),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("ton_live_per_person_wage"),
                        )
                        Text(
                            text = "÷ ${form.parsedPeople} ${if (form.parsedPeople == 1) "person" else "people"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.previewAccent.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
