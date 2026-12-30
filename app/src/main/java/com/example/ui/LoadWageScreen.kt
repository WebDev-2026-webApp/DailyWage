package com.example.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.BackupRestoreDialog
import com.example.ui.components.CombinedTotalsBar
import com.example.ui.components.EntryFormCard
import com.example.ui.components.ExcelSheetTable
import com.example.ui.components.FilterAndExportBar
import com.example.ui.components.MonthPickerDialog
import com.example.ui.components.RestoreConfirmDialog
import com.example.ui.components.SearchAndStatusRow
import com.example.ui.components.SheetModeTabs
import com.example.ui.components.SheetTab
import com.example.ui.components.SummaryHeader
import com.example.util.BackupManager
import com.example.util.CsvExporter
import com.example.util.DateHelper
import com.example.util.LoadWageBackup
import com.example.util.WhatsAppSummaryBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LoadWageScreen(
    viewModel: LoadWageViewModel,
    tonViewModel: TonWageViewModel,
    slabViewModel: SlabWageViewModel,
    onRestoreBackup: suspend (LoadWageBackup, Boolean) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(SheetTab.SQ_FT) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var pendingRestoreBackup by remember { mutableStateOf<LoadWageBackup?>(null) }

    val sqFtState by viewModel.uiState.collectAsStateWithLifecycle()
    val tonState by tonViewModel.uiState.collectAsStateWithLifecycle()
    val slabState by slabViewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val whatsappShareTitle = stringResource(R.string.whatsapp_share_title)
    val noShareAppMsg = stringResource(R.string.no_share_app_msg)
    val backupSavedFormat = stringResource(R.string.backup_saved_msg)
    val backupFailedMsg = stringResource(R.string.backup_failed_msg)
    val restoreInvalidMsg = stringResource(R.string.restore_invalid_msg)
    val restoreSuccessFormat = stringResource(R.string.restore_success_msg)

    val combinedSummary = remember(
        sqFtState.allEntries,
        tonState.allEntries,
        slabState.allEntries,
    ) {
        WhatsAppSummaryBuilder.buildCombinedSummary(
            sqFtEntries = sqFtState.allEntries,
            tonEntries = tonState.allEntries,
            slabEntries = slabState.allEntries,
        )
    }

    val saveBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val sqFtSnapshot = sqFtState.allEntries
            val tonSnapshot = tonState.allEntries
            val slabSnapshot = slabState.allEntries
            val totalCount = sqFtSnapshot.size + tonSnapshot.size + slabSnapshot.size
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    BackupManager.writeToUri(context, uri, sqFtSnapshot, tonSnapshot, slabSnapshot)
                }
                snackbarHostState.showSnackbar(
                    message = if (result.isSuccess) {
                        String.format(backupSavedFormat, totalCount)
                    } else {
                        backupFailedMsg
                    },
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    BackupManager.readFromUri(context, uri)
                }
                result.onSuccess { backup ->
                    pendingRestoreBackup = backup
                }.onFailure {
                    snackbarHostState.showSnackbar(
                        message = restoreInvalidMsg,
                        duration = SnackbarDuration.Long,
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding(),
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            val isExpandedLayout = maxWidth >= 840.dp
            val hPad = if (isExpandedLayout) 20.dp else 14.dp

            Column(modifier = Modifier.fillMaxSize()) {
                SheetModeTabs(
                    selectedTab = selectedTab,
                    onSelectTab = { selectedTab = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad, vertical = 8.dp),
                )

                val combinedTotalsContent: @Composable () -> Unit = {
                    CombinedTotalsBar(
                        summary = combinedSummary,
                        onShareWhatsAppClick = {
                            val intent = WhatsAppSummaryBuilder.createShareIntent(combinedSummary)
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, whatsappShareTitle))
                            }.onFailure {
                                scope.launch {
                                    snackbarHostState.showSnackbar(noShareAppMsg, duration = SnackbarDuration.Short)
                                }
                            }
                        },
                        onBackupClick = { showBackupDialog = true },
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        SheetTab.SQ_FT -> SqFtWageTabContent(
                            viewModel = viewModel,
                            isExpandedLayout = isExpandedLayout,
                            snackbarHostState = snackbarHostState,
                            combinedTotalsContent = combinedTotalsContent,
                        )
                        SheetTab.TON -> TonWageTabContent(
                            viewModel = tonViewModel,
                            isExpandedLayout = isExpandedLayout,
                            snackbarHostState = snackbarHostState,
                            combinedTotalsContent = combinedTotalsContent,
                        )
                        SheetTab.SLAB -> SlabWageTabContent(
                            viewModel = slabViewModel,
                            isExpandedLayout = isExpandedLayout,
                            snackbarHostState = snackbarHostState,
                            combinedTotalsContent = combinedTotalsContent,
                        )
                    }
                }
            }
        }
    }

    if (showBackupDialog) {
        BackupRestoreDialog(
            totalEntries = combinedSummary.totalEntries,
            onDismiss = { showBackupDialog = false },
            onSaveBackupClick = {
                showBackupDialog = false
                saveBackupLauncher.launch(BackupManager.suggestedBackupFileName())
            },
            onRestoreBackupClick = {
                showBackupDialog = false
                openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
        )
    }

    pendingRestoreBackup?.let { backup ->
        RestoreConfirmDialog(
            backup = backup,
            onDismiss = { pendingRestoreBackup = null },
            onMerge = {
                pendingRestoreBackup = null
                scope.launch {
                    onRestoreBackup(backup, false)
                    snackbarHostState.showSnackbar(
                        message = String.format(restoreSuccessFormat, backup.totalCount),
                        duration = SnackbarDuration.Short,
                    )
                }
            },
            onReplaceAll = {
                pendingRestoreBackup = null
                scope.launch {
                    onRestoreBackup(backup, true)
                    snackbarHostState.showSnackbar(
                        message = String.format(restoreSuccessFormat, backup.totalCount),
                        duration = SnackbarDuration.Short,
                    )
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SqFtWageTabContent(
    viewModel: LoadWageViewModel,
    isExpandedLayout: Boolean,
    snackbarHostState: SnackbarHostState,
    combinedTotalsContent: @Composable () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val verticalScroll = rememberScrollState()

    var showEntryDatePicker by remember { mutableStateOf(false) }
    var showFilterDatePicker by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }

    val msgEntrySaved = stringResource(R.string.msg_entry_saved)
    val msgEntryUpdated = stringResource(R.string.msg_entry_updated)
    val msgEntryCopied = stringResource(R.string.msg_entry_copied)
    val msgEntryDeleted = stringResource(R.string.msg_entry_deleted)
    val msgUndo = stringResource(R.string.action_undo)
    val msgExportSaved = stringResource(R.string.export_success)
    val msgExportFailed = stringResource(R.string.export_failed)
    val msgExportEmpty = stringResource(R.string.export_empty)
    val shareTitle = stringResource(R.string.export_share_title)
    val noShareAppMsg = stringResource(R.string.no_share_app_msg)

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            val entriesSnapshot = uiState.filteredEntries
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    CsvExporter.writeCsvToUri(context, uri, entriesSnapshot)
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
            createDocumentLauncher.launch(CsvExporter.suggestedFileName(tag))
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
                    CsvExporter.createShareIntent(context, snapshot, tag)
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

    val onEditRow: (com.example.data.WageEntry) -> Unit = { entry ->
        viewModel.startEdit(entry)
        scope.launch { verticalScroll.animateScrollTo(0) }
    }

    val onRepeatRow: (com.example.data.WageEntry) -> Unit = { entry ->
        viewModel.duplicateAsNew(entry)
        scope.launch { verticalScroll.animateScrollTo(0) }
    }

    if (isExpandedLayout) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .width(380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SummaryHeader(summary = uiState.summary, activeFilterLabel = activeFilterLabel)
                EntryFormCard(
                    form = uiState.form,
                    isExpanded = true,
                    showCollapseToggle = false,
                    onToggleExpanded = {},
                    onDateClick = { showEntryDatePicker = true },
                    onDriverChange = viewModel::updateDriverName,
                    onSqFtChange = viewModel::updateSqFt,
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
                )
                SearchAndStatusRow(
                    searchQuery = uiState.searchQuery,
                    paymentFilter = uiState.paymentFilter,
                    placeholderText = stringResource(R.string.search_placeholder),
                    onSearchChange = viewModel::updateSearchQuery,
                    onPaymentFilterChange = viewModel::setPaymentFilter,
                )
                ExcelSheetTable(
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
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(verticalScroll)
                .padding(PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 32.dp)),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryHeader(summary = uiState.summary, activeFilterLabel = activeFilterLabel)

            combinedTotalsContent()

            EntryFormCard(
                form = uiState.form,
                isExpanded = uiState.isFormExpanded,
                showCollapseToggle = true,
                onToggleExpanded = viewModel::toggleFormExpanded,
                onDateClick = { showEntryDatePicker = true },
                onDriverChange = viewModel::updateDriverName,
                onSqFtChange = viewModel::updateSqFt,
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
            )

            SearchAndStatusRow(
                searchQuery = uiState.searchQuery,
                paymentFilter = uiState.paymentFilter,
                placeholderText = stringResource(R.string.search_placeholder),
                onSearchChange = viewModel::updateSearchQuery,
                onPaymentFilterChange = viewModel::setPaymentFilter,
            )

            ExcelSheetTable(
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
