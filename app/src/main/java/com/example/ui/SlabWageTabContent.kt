package com.example.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.FilterAndExportBar
import com.example.ui.components.MonthPickerDialog
import com.example.ui.components.SearchAndStatusRow
import com.example.ui.components.SlabEntryFormCard
import com.example.ui.components.SlabExcelSheetTable
import com.example.ui.components.SlabSummaryHeader
import com.example.util.CsvExporter
import com.example.util.DateHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlabWageTabContent(
    viewModel: SlabWageViewModel,
    isExpandedLayout: Boolean,
    snackbarHostState: SnackbarHostState,
    combinedTotalsContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val verticalScroll = rememberScrollState()

    var showEntryDatePicker by remember { mutableStateOf(false) }
    var showFilterDatePicker by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }

    val msgEntrySaved = stringResource(R.string.slab_msg_entry_saved)
    val msgEntryUpdated = stringResource(R.string.msg_entry_updated)
    val msgEntryCopied = stringResource(R.string.msg_entry_copied)
    val msgEntryDeleted = stringResource(R.string.msg_entry_deleted)
    val msgUndo = stringResource(R.string.action_undo)
    val msgExportSaved = stringResource(R.string.export_success)
    val msgExportFailed = stringResource(R.string.export_failed)
    val msgExportEmpty = stringResource(R.string.export_empty)
    val shareTitle = stringResource(R.string.slab_export_share_title)
    val noShareAppMsg = stringResource(R.string.no_share_app_msg)

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            val entriesSnapshot = uiState.filteredEntries
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    CsvExporter.writeSlabCsvToUri(context, uri, entriesSnapshot)
                }
                viewModel.reportExportResult(result.isSuccess)
            }
        }
    }

    LaunchedEffect(uiState.eventMessage) {
        val message = uiState.eventMessage ?: return@LaunchedEffect
        viewModel.clearEventMessage()
        when (message) {
            UserMessage.EntrySaved -> snackbarHostState.showSnackbar(msgEntrySaved, duration = SnackbarDuration.Short)
            UserMessage.EntryUpdated -> snackbarHostState.showSnackbar(msgEntryUpdated, duration = SnackbarDuration.Short)
            UserMessage.EntryCopied -> snackbarHostState.showSnackbar(msgEntryCopied, duration = SnackbarDuration.Short)
            is UserMessage.EntryDeleted -> {
                val result = snackbarHostState.showSnackbar(
                    message = "$msgEntryDeleted (${message.driverLabel})",
                    actionLabel = msgUndo,
                    duration = SnackbarDuration.Long,
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.undoDelete()
                }
            }
            UserMessage.ExportSaved -> snackbarHostState.showSnackbar(msgExportSaved, duration = SnackbarDuration.Short)
            UserMessage.ExportFailed -> snackbarHostState.showSnackbar(msgExportFailed, duration = SnackbarDuration.Long)
            UserMessage.ExportEmpty -> snackbarHostState.showSnackbar(msgExportEmpty, duration = SnackbarDuration.Short)
        }
    }

    val activeFilterLabel = when (val mode = uiState.filterMode) {
        FilterMode.All -> stringResource(R.string.filter_all)
        FilterMode.Today -> stringResource(R.string.filter_today)
        is FilterMode.Month -> DateHelper.formatMonthLabel(mode.yearMonth)
        is FilterMode.ExactDate -> mode.date
    }

    val onExportCsvClick: () -> Unit = {
        if (uiState.filteredEntries.isEmpty()) {
            viewModel.reportExportEmpty()
        } else {
            val tag = viewModel.filterTagForFileName(uiState.filterMode)
            createDocumentLauncher.launch(CsvExporter.suggestedSlabFileName(tag))
        }
    }

    val onShareCsvClick: () -> Unit = {
        if (uiState.filteredEntries.isEmpty()) {
            viewModel.reportExportEmpty()
        } else {
            val snapshot = uiState.filteredEntries
            val tag = viewModel.filterTagForFileName(uiState.filterMode)
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    CsvExporter.createSlabShareIntent(context, snapshot, tag)
                }
                result.onSuccess { intent ->
                    runCatching {
                        context.startActivity(Intent.createChooser(intent, shareTitle))
                    }.onFailure {
                        snackbarHostState.showSnackbar(noShareAppMsg, duration = SnackbarDuration.Short)
                    }
                }.onFailure {
                    viewModel.reportExportResult(false)
                }
            }
        }
    }

    val onEditRow: (com.example.data.SlabWageEntry) -> Unit = { entry ->
        viewModel.startEdit(entry)
        scope.launch { verticalScroll.animateScrollTo(0) }
    }

    val onRepeatRow: (com.example.data.SlabWageEntry) -> Unit = { entry ->
        viewModel.duplicateAsNew(entry)
        scope.launch { verticalScroll.animateScrollTo(0) }
    }

    if (isExpandedLayout) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .width(400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SlabSummaryHeader(summary = uiState.summary, activeFilterLabel = activeFilterLabel)
                SlabEntryFormCard(
                    form = uiState.form,
                    isExpanded = true,
                    showCollapseToggle = false,
                    onToggleExpanded = {},
                    onDateClick = { showEntryDatePicker = true },
                    onDriverChange = viewModel::updateDriverName,
                    onMaterialChange = viewModel::updateMaterialName,
                    onUnitChange = viewModel::updateUnit,
                    onWidthChange = viewModel::updateWidth,
                    onHeightChange = viewModel::updateHeight,
                    onSlabCountChange = viewModel::updateSlabCount,
                    onStepSlabCount = viewModel::stepSlabCount,
                    onRateModeChange = viewModel::updateRateMode,
                    onRateChange = viewModel::updateManualRate,
                    onLoadingPlaceChange = viewModel::updateLoadingPlace,
                    onShopNameChange = viewModel::updateShopName,
                    onUnloadingPlaceChange = viewModel::updateUnloadingPlace,
                    onPeopleChange = viewModel::updatePeopleInput,
                    onStepPeople = viewModel::stepPeople,
                    onSave = viewModel::saveEntry,
                    onClear = viewModel::clearForm,
                    onCancelEdit = viewModel::cancelEdit,
                )
                Spacer(Modifier.height(16.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                combinedTotalsContent()
                FilterAndExportBar(
                    filterMode = uiState.filterMode,
                    entryCount = uiState.filteredEntries.size,
                    onSelectFilter = viewModel::setFilter,
                    onPickMonthClick = { showMonthPicker = true },
                    onPickDateClick = { showFilterDatePicker = true },
                    onExportCsvClick = onExportCsvClick,
                    onShareCsvClick = onShareCsvClick,
                    titleText = stringResource(R.string.slab_sheet_title),
                    exportButtonLabel = stringResource(R.string.slab_action_export_csv),
                )
                SearchAndStatusRow(
                    searchQuery = uiState.searchQuery,
                    paymentFilter = uiState.paymentFilter,
                    placeholderText = stringResource(R.string.search_slab_placeholder),
                    onSearchChange = viewModel::updateSearchQuery,
                    onPaymentFilterChange = viewModel::setPaymentFilter,
                    testTagPrefix = "slab",
                )
                SlabExcelSheetTable(
                    entries = uiState.filteredEntries,
                    summary = uiState.summary,
                    isFiltered = uiState.filterMode !is FilterMode.All || uiState.paymentFilter != PaymentFilter.ALL || uiState.searchQuery.isNotBlank(),
                    editingEntryId = uiState.form.editingId,
                    onEditEntry = viewModel::startEdit,
                    onTogglePaid = viewModel::togglePaid,
                    onRepeatEntry = viewModel::duplicateAsNew,
                    onDeleteEntry = viewModel::deleteEntry,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(verticalScroll)
                .padding(PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 32.dp)),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SlabSummaryHeader(summary = uiState.summary, activeFilterLabel = activeFilterLabel)

            combinedTotalsContent()

            SlabEntryFormCard(
                form = uiState.form,
                isExpanded = uiState.isFormExpanded,
                showCollapseToggle = true,
                onToggleExpanded = viewModel::toggleFormExpanded,
                onDateClick = { showEntryDatePicker = true },
                onDriverChange = viewModel::updateDriverName,
                onMaterialChange = viewModel::updateMaterialName,
                onUnitChange = viewModel::updateUnit,
                onWidthChange = viewModel::updateWidth,
                onHeightChange = viewModel::updateHeight,
                onSlabCountChange = viewModel::updateSlabCount,
                onStepSlabCount = viewModel::stepSlabCount,
                onRateModeChange = viewModel::updateRateMode,
                onRateChange = viewModel::updateManualRate,
                onLoadingPlaceChange = viewModel::updateLoadingPlace,
                onShopNameChange = viewModel::updateShopName,
                onUnloadingPlaceChange = viewModel::updateUnloadingPlace,
                onPeopleChange = viewModel::updatePeopleInput,
                onStepPeople = viewModel::stepPeople,
                onSave = viewModel::saveEntry,
                onClear = viewModel::clearForm,
                onCancelEdit = viewModel::cancelEdit,
            )

            FilterAndExportBar(
                filterMode = uiState.filterMode,
                entryCount = uiState.filteredEntries.size,
                onSelectFilter = viewModel::setFilter,
                onPickMonthClick = { showMonthPicker = true },
                onPickDateClick = { showFilterDatePicker = true },
                onExportCsvClick = onExportCsvClick,
                onShareCsvClick = onShareCsvClick,
                titleText = stringResource(R.string.slab_sheet_title),
                exportButtonLabel = stringResource(R.string.slab_action_export_csv),
            )

            SearchAndStatusRow(
                searchQuery = uiState.searchQuery,
                paymentFilter = uiState.paymentFilter,
                placeholderText = stringResource(R.string.search_slab_placeholder),
                onSearchChange = viewModel::updateSearchQuery,
                onPaymentFilterChange = viewModel::setPaymentFilter,
                testTagPrefix = "slab",
            )

            SlabExcelSheetTable(
                entries = uiState.filteredEntries,
                summary = uiState.summary,
                isFiltered = uiState.filterMode !is FilterMode.All || uiState.paymentFilter != PaymentFilter.ALL || uiState.searchQuery.isNotBlank(),
                editingEntryId = uiState.form.editingId,
                onEditEntry = onEditRow,
                onTogglePaid = viewModel::togglePaid,
                onRepeatEntry = onRepeatRow,
                onDeleteEntry = viewModel::deleteEntry,
            )
        }
    }

    if (showEntryDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateHelper.isoToUtcMillis(uiState.form.date),
        )
        DatePickerDialog(
            onDismissRequest = { showEntryDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.updateDate(DateHelper.epochMillisToLocalIso(millis))
                        }
                        showEntryDatePicker = false
                    },
                ) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showEntryDatePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        ) { DatePicker(state = datePickerState) }
    }

    if (showFilterDatePicker) {
        val initialIso = (uiState.filterMode as? FilterMode.ExactDate)?.date ?: DateHelper.todayIso()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateHelper.isoToUtcMillis(initialIso),
        )
        DatePickerDialog(
            onDismissRequest = { showFilterDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.setFilter(FilterMode.ExactDate(DateHelper.epochMillisToLocalIso(millis)))
                        }
                        showFilterDatePicker = false
                    },
                ) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showFilterDatePicker = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        ) { DatePicker(state = datePickerState) }
    }

    if (showMonthPicker) {
        val initialYearMonth = (uiState.filterMode as? FilterMode.Month)?.yearMonth ?: DateHelper.currentMonthIso()
        MonthPickerDialog(
            initialYearMonth = initialYearMonth,
            onDismiss = { showMonthPicker = false },
            onMonthSelected = { ym ->
                viewModel.setFilter(FilterMode.Month(ym))
                showMonthPicker = false
            },
        )
    }
}
