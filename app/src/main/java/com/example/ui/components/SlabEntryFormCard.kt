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
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Texture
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
import androidx.compose.ui.graphics.Color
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
import com.example.ui.SlabFormState
import com.example.ui.theme.LocalSheetPalette
import com.example.ui.theme.MonoNumberLarge
import com.example.ui.theme.MonoNumberMedium
import com.example.util.CurrencyFormatter
import com.example.util.SlabRateMode
import com.example.util.SlabUnit

@Composable
fun SlabEntryFormCard(
    form: SlabFormState,
    isExpanded: Boolean,
    showCollapseToggle: Boolean,
    onToggleExpanded: () -> Unit,
    onDateClick: () -> Unit,
    onDriverChange: (String) -> Unit,
    onMaterialChange: (String) -> Unit,
    onUnitChange: (SlabUnit) -> Unit,
    onWidthChange: (String) -> Unit,
    onHeightChange: (String) -> Unit,
    onSlabCountChange: (String) -> Unit,
    onStepSlabCount: (Int) -> Unit,
    onRateModeChange: (SlabRateMode) -> Unit,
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
                                .testTag("slab_toggle_form_button")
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
                        imageVector = Icons.Rounded.Layers,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.slab_form_title),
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
                                .testTag("slab_date_picker_button"),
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
                            .testTag("slab_driver_name_input"),
                    )

                    // 3. Material / Slab Name
                    OutlinedTextField(
                        value = form.materialName,
                        onValueChange = onMaterialChange,
                        label = { Text(stringResource(R.string.slab_field_material)) },
                        placeholder = { Text(stringResource(R.string.slab_field_material_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Texture,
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
                            .testTag("slab_material_input"),
                    )

                    // 4. Unit Toggle: Feet (ft) or Inches (in)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.slab_field_unit),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SegmentedToggleRow(
                            leftLabel = stringResource(R.string.slab_unit_feet),
                            rightLabel = stringResource(R.string.slab_unit_inches),
                            leftSelected = form.unit == SlabUnit.FEET,
                            onSelectLeft = { onUnitChange(SlabUnit.FEET) },
                            onSelectRight = { onUnitChange(SlabUnit.INCHES) },
                            leftTestTag = "slab_unit_ft_button",
                            rightTestTag = "slab_unit_in_button",
                        )
                        if (form.unit == SlabUnit.INCHES) {
                            Text(
                                text = stringResource(R.string.slab_unit_in_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(start = 4.dp),
                            )
                        }
                    }

                    // 5 & 6. Width & Height side by side
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val dimFontScale = LocalDensity.current.fontScale
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val stackDims = maxWidth < 300.dp || dimFontScale > 1.25f
                            if (stackDims) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedTextField(
                                        value = form.widthInput,
                                        onValueChange = onWidthChange,
                                        label = { Text("${stringResource(R.string.slab_field_width)} (${form.unit.code})") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Straighten,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        },
                                        isError = form.dimensionsError,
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
                                            .testTag("slab_width_input"),
                                    )

                                    OutlinedTextField(
                                        value = form.heightInput,
                                        onValueChange = onHeightChange,
                                        label = { Text("${stringResource(R.string.slab_field_height)} (${form.unit.code})") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Height,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        },
                                        isError = form.dimensionsError,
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
                                            .testTag("slab_height_input"),
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedTextField(
                                        value = form.widthInput,
                                        onValueChange = onWidthChange,
                                        label = { Text("${stringResource(R.string.slab_field_width)} (${form.unit.code})") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Straighten,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        },
                                        isError = form.dimensionsError,
                                        singleLine = true,
                                        textStyle = MonoNumberMedium,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next,
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("slab_width_input"),
                                    )

                                    OutlinedTextField(
                                        value = form.heightInput,
                                        onValueChange = onHeightChange,
                                        label = { Text("${stringResource(R.string.slab_field_height)} (${form.unit.code})") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Height,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        },
                                        isError = form.dimensionsError,
                                        singleLine = true,
                                        textStyle = MonoNumberMedium,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next,
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = fieldColors,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("slab_height_input"),
                                    )
                                }
                            }
                        }
                        if (form.dimensionsError) {
                            Text(
                                text = stringResource(R.string.slab_error_dimensions),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 12.dp),
                            )
                        }
                    }

                    // 7. Number of Slabs / Pieces (default 1, min 1 stepper)
                    StepperNumberField(
                        label = stringResource(R.string.slab_field_count),
                        value = form.slabCountInput,
                        isError = form.slabCountError,
                        errorText = stringResource(R.string.slab_error_slabs),
                        decreaseContentDesc = stringResource(R.string.slab_count_decrease),
                        increaseContentDesc = stringResource(R.string.slab_count_increase),
                        onValueChange = onSlabCountChange,
                        onStep = onStepSlabCount,
                        icon = Icons.Rounded.Layers,
                        inputTestTag = "slab_count_input",
                        decTestTag = "slab_count_decrease_button",
                        incTestTag = "slab_count_increase_button",
                        imeAction = ImeAction.Next,
                    )

                    // 8. Rate Mode Toggle: Per Sq.ft or Per Slab
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.slab_field_rate_mode),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SegmentedToggleRow(
                            leftLabel = stringResource(R.string.slab_rate_mode_sqft),
                            rightLabel = stringResource(R.string.slab_rate_mode_slab),
                            leftSelected = form.rateMode == SlabRateMode.PER_SQFT,
                            onSelectLeft = { onRateModeChange(SlabRateMode.PER_SQFT) },
                            onSelectRight = { onRateModeChange(SlabRateMode.PER_SLAB) },
                            leftTestTag = "slab_rate_mode_sqft_button",
                            rightTestTag = "slab_rate_mode_slab_button",
                        )
                    }

                    // 9. Manual Rate (₹)
                    OutlinedTextField(
                        value = form.manualRateInput,
                        onValueChange = onRateChange,
                        label = { Text(stringResource(R.string.slab_field_rate)) },
                        placeholder = { Text(stringResource(R.string.slab_field_rate_placeholder)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.CurrencyRupee,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        suffix = {
                            Text(
                                text = if (form.rateMode == SlabRateMode.PER_SQFT) "/ sq.ft" else "/ slab",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        isError = form.rateError,
                        supportingText = if (form.rateError) {
                            { Text(stringResource(R.string.slab_error_rate)) }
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
                            .testTag("slab_rate_input"),
                    )

                    // 10. Loading Place (optional)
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
                        supportingText = { Text(stringResource(R.string.ton_field_optional_hint)) },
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
                            .testTag("slab_loading_place_input"),
                    )

                    // 11. Shop Name for Unload (optional)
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
                        supportingText = { Text(stringResource(R.string.ton_field_optional_hint)) },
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
                            .testTag("slab_shop_name_input"),
                    )

                    // 12. Unloading Place (optional)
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
                        supportingText = { Text(stringResource(R.string.ton_field_optional_hint)) },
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
                            .testTag("slab_unloading_place_input"),
                    )

                    // 13. Number of People (minimum 1)
                    StepperNumberField(
                        label = stringResource(R.string.field_num_people),
                        value = form.peopleInput,
                        isError = form.peopleError,
                        errorText = stringResource(R.string.error_people_min),
                        decreaseContentDesc = stringResource(R.string.field_people_decrease),
                        increaseContentDesc = stringResource(R.string.field_people_increase),
                        onValueChange = onPeopleChange,
                        onStep = onStepPeople,
                        icon = Icons.Rounded.Groups,
                        inputTestTag = "slab_people_input",
                        decTestTag = "slab_people_decrease_button",
                        incTestTag = "slab_people_increase_button",
                        imeAction = ImeAction.Done,
                        onDone = { focusManager.clearFocus() },
                    )

                    // Live Area + Aggregate + Per Person Preview
                    SlabLiveCalculationPreview(form = form)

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
                                .testTag("slab_clear_form_button"),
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
                                .testTag("slab_save_entry_button"),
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
private fun SegmentedToggleRow(
    leftLabel: String,
    rightLabel: String,
    leftSelected: Boolean,
    onSelectLeft: () -> Unit,
    onSelectRight: () -> Unit,
    leftTestTag: String,
    rightTestTag: String,
) {
    val palette = LocalSheetPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.2.dp, palette.gridBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ToggleOptionButton(
                label = leftLabel,
                selected = leftSelected,
                onClick = onSelectLeft,
                modifier = Modifier
                    .weight(1f)
                    .testTag(leftTestTag),
            )
            ToggleOptionButton(
                label = rightLabel,
                selected = !leftSelected,
                onClick = onSelectRight,
                modifier = Modifier
                    .weight(1f)
                    .testTag(rightTestTag),
            )
        }
    }
}

@Composable
private fun ToggleOptionButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier.heightIn(min = 48.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StepperNumberField(
    label: String,
    value: String,
    isError: Boolean,
    errorText: String,
    decreaseContentDesc: String,
    increaseContentDesc: String,
    onValueChange: (String) -> Unit,
    onStep: (Int) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    inputTestTag: String,
    decTestTag: String,
    incTestTag: String,
    imeAction: ImeAction,
    onDone: () -> Unit = {},
) {
    val palette = LocalSheetPalette.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = palette.gridBorder,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    )

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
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
                    onClick = { onStep(-1) },
                    enabled = (value.toIntOrNull() ?: 1) > 1,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag(decTestTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = decreaseContentDesc,
                        tint = if ((value.toIntOrNull() ?: 1) > 1) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        },
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                isError = isError,
                singleLine = true,
                textStyle = MonoNumberMedium.copy(textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = imeAction,
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                shape = RoundedCornerShape(10.dp),
                colors = fieldColors,
                modifier = Modifier
                    .weight(1f)
                    .testTag(inputTestTag),
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            ) {
                IconButton(
                    onClick = { onStep(1) },
                    modifier = Modifier
                        .size(52.dp)
                        .testTag(incTestTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = increaseContentDesc,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
        if (isError) {
            Text(
                text = errorText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

@Composable
private fun SlabLiveCalculationPreview(form: SlabFormState) {
    val palette = LocalSheetPalette.current
    val calc = form.calculation
    val isPerSqFt = form.rateMode == SlabRateMode.PER_SQFT

    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.previewBg)
            .border(1.5.dp, palette.rateOneBorder.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(14.dp),
    ) {
        val stackLayout = maxWidth < 310.dp || fontScale > 1.2f
        val amountSize = if (maxWidth < 330.dp) 20.sp else 22.sp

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
                        color = if (isPerSqFt) palette.rateOneBg else palette.rateTwoBg,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (isPerSqFt) palette.rateOneBorder else palette.rateTwoBorder),
                        modifier = Modifier.testTag("slab_live_rate_badge"),
                    ) {
                        Text(
                            text = stringResource(
                                if (isPerSqFt) R.string.slab_calc_badge_sqft else R.string.slab_calc_badge_slab,
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isPerSqFt) palette.rateOneFg else palette.rateTwoFg,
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
                        color = if (isPerSqFt) palette.rateOneBg else palette.rateTwoBg,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, if (isPerSqFt) palette.rateOneBorder else palette.rateTwoBorder),
                        modifier = Modifier.testTag("slab_live_rate_badge"),
                    ) {
                        Text(
                            text = stringResource(
                                if (isPerSqFt) R.string.slab_calc_badge_sqft else R.string.slab_calc_badge_slab,
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isPerSqFt) palette.rateOneFg else palette.rateTwoFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Total Sq.ft highlight row
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, palette.gridBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (stackLayout) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.slab_summary_total_sqft),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "${CurrencyFormatter.formatNumber(calc.totalSqFt)} sq.ft",
                            style = MonoNumberMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("slab_live_total_sqft"),
                        )
                        Text(
                            text = "${CurrencyFormatter.compactDecimals(calc.areaPerSlabSqFt)} sq.ft/slab × ${form.parsedSlabCount} ${if (form.parsedSlabCount == 1) "slab" else "slabs"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.slab_summary_total_sqft),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${CurrencyFormatter.compactDecimals(calc.areaPerSlabSqFt)} sq.ft/slab × ${form.parsedSlabCount} ${if (form.parsedSlabCount == 1) "slab" else "slabs"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "${CurrencyFormatter.formatNumber(calc.totalSqFt)} sq.ft",
                            style = MonoNumberMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("slab_live_total_sqft"),
                        )
                    }
                }
            }

            HorizontalDivider(color = palette.rateOneBorder.copy(alpha = 0.3f))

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
                            modifier = Modifier.testTag("slab_live_total_amount"),
                        )
                        Text(
                            text = if (isPerSqFt) {
                                "${CurrencyFormatter.compactDecimals(calc.totalSqFt)} sq.ft × ₹${CurrencyFormatter.compactDecimals(form.parsedRate)}"
                            } else {
                                "${form.parsedSlabCount} ${if (form.parsedSlabCount == 1) "slab" else "slabs"} × ₹${CurrencyFormatter.compactDecimals(form.parsedRate)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.previewAccent.copy(alpha = 0.78f),
                        )
                    }

                    HorizontalDivider(color = palette.rateOneBorder.copy(alpha = 0.25f))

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
                            modifier = Modifier.testTag("slab_live_per_person_wage"),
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
                            modifier = Modifier.testTag("slab_live_total_amount"),
                        )
                        Text(
                            text = if (isPerSqFt) {
                                "${CurrencyFormatter.compactDecimals(calc.totalSqFt)} sq.ft × ₹${CurrencyFormatter.compactDecimals(form.parsedRate)}"
                            } else {
                                "${form.parsedSlabCount} ${if (form.parsedSlabCount == 1) "slab" else "slabs"} × ₹${CurrencyFormatter.compactDecimals(form.parsedRate)}"
                            },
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
                            .background(palette.rateOneBorder.copy(alpha = 0.3f)),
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
                            modifier = Modifier.testTag("slab_live_per_person_wage"),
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
