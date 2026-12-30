package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TonWageEntry
import com.example.data.TonWageRepository
import com.example.util.CurrencyFormatter
import com.example.util.DateHelper
import com.example.util.TonWageCalculation
import com.example.util.TonWageCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TonFormState(
    val editingId: Long? = null,
    val editingCreatedAt: Long = 0L,
    val isPaid: Boolean = false,
    val date: String = DateHelper.todayIso(),
    val driverName: String = "",
    val tonsInput: String = "",
    val ratePerTonInput: String = "",
    val loadingPlace: String = "",
    val shopName: String = "",
    val unloadingPlace: String = "",
    val peopleInput: String = "1",
    val tonsError: Boolean = false,
    val rateError: Boolean = false,
    val peopleError: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null

    val parsedTons: Double
        get() = tonsInput.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val parsedRate: Double
        get() = ratePerTonInput.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val parsedPeople: Int
        get() = peopleInput.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1

    val calculation: TonWageCalculation
        get() = TonWageCalculator.calculate(
            tons = parsedTons,
            ratePerTon = parsedRate,
            numberOfPeople = parsedPeople,
        )
}

data class TonSummaryStats(
    val entryCount: Int = 0,
    val totalTons: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val pendingAmount: Double = 0.0,
)

data class TonWageUiState(
    val form: TonFormState = TonFormState(),
    val isFormExpanded: Boolean = true,
    val filterMode: FilterMode = FilterMode.All,
    val paymentFilter: PaymentFilter = PaymentFilter.ALL,
    val searchQuery: String = "",
    val allEntries: List<TonWageEntry> = emptyList(),
    val filteredEntries: List<TonWageEntry> = emptyList(),
    val totalEntryCountUnfiltered: Int = 0,
    val summary: TonSummaryStats = TonSummaryStats(),
    val lastDeletedEntry: TonWageEntry? = null,
    val eventMessage: UserMessage? = null,
    val isLoading: Boolean = true,
)

class TonWageViewModel(private val repository: TonWageRepository) : ViewModel() {

    private val formFlow = MutableStateFlow(TonFormState())
    private val filterFlow = MutableStateFlow<FilterMode>(FilterMode.All)
    private val paymentFilterFlow = MutableStateFlow(PaymentFilter.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val isFormExpandedFlow = MutableStateFlow(true)
    private val lastDeletedFlow = MutableStateFlow<TonWageEntry?>(null)
    private val eventMessageFlow = MutableStateFlow<UserMessage?>(null)

    private data class QueryState(
        val filterMode: FilterMode,
        val paymentFilter: PaymentFilter,
        val searchQuery: String,
    )

    private data class LocalState(
        val form: TonFormState,
        val query: QueryState,
        val isFormExpanded: Boolean,
        val lastDeleted: TonWageEntry?,
        val eventMessage: UserMessage?,
    )

    private val queryStateFlow = combine(
        filterFlow,
        paymentFilterFlow,
        searchQueryFlow,
    ) { filter, payFilter, query ->
        QueryState(filter, payFilter, query)
    }

    private val localStateFlow = combine(
        formFlow,
        queryStateFlow,
        isFormExpandedFlow,
        lastDeletedFlow,
        eventMessageFlow,
    ) { form, query, expanded, deleted, msg ->
        LocalState(form, query, expanded, deleted, msg)
    }

    val uiState: StateFlow<TonWageUiState> = combine(
        repository.allEntries,
        localStateFlow,
    ) { entries, local ->
        val filtered = applyFilters(
            entries = entries,
            mode = local.query.filterMode,
            paymentFilter = local.query.paymentFilter,
            searchQuery = local.query.searchQuery,
        )
        val paidSum = filtered.filter { it.isPaid }.sumOf { it.totalAmount }
        val totalSum = filtered.sumOf { it.totalAmount }
        val summary = TonSummaryStats(
            entryCount = filtered.size,
            totalTons = filtered.sumOf { it.tons },
            totalAmount = totalSum,
            paidAmount = paidSum,
            pendingAmount = (totalSum - paidSum).coerceAtLeast(0.0),
        )
        TonWageUiState(
            form = local.form,
            isFormExpanded = local.isFormExpanded,
            filterMode = local.query.filterMode,
            paymentFilter = local.query.paymentFilter,
            searchQuery = local.query.searchQuery,
            allEntries = entries,
            filteredEntries = filtered,
            totalEntryCountUnfiltered = entries.size,
            summary = summary,
            lastDeletedEntry = local.lastDeleted,
            eventMessage = local.eventMessage,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TonWageUiState(),
    )

    private fun applyFilters(
        entries: List<TonWageEntry>,
        mode: FilterMode,
        paymentFilter: PaymentFilter,
        searchQuery: String,
    ): List<TonWageEntry> {
        val dateFiltered = when (mode) {
            FilterMode.All -> entries
            FilterMode.Today -> {
                val today = DateHelper.todayIso()
                entries.filter { it.date == today }
            }
            is FilterMode.Month -> entries.filter { it.date.startsWith(mode.yearMonth) }
            is FilterMode.ExactDate -> entries.filter { it.date == mode.date }
        }
        val statusFiltered = when (paymentFilter) {
            PaymentFilter.ALL -> dateFiltered
            PaymentFilter.PENDING -> dateFiltered.filter { !it.isPaid }
            PaymentFilter.PAID -> dateFiltered.filter { it.isPaid }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) return statusFiltered
        return statusFiltered.filter { e ->
            e.driverName.lowercase().contains(q) ||
                e.shopName.lowercase().contains(q) ||
                e.loadingPlace.lowercase().contains(q) ||
                e.unloadingPlace.lowercase().contains(q) ||
                e.date.contains(q)
        }
    }

    private fun filterDecimal(raw: String): String {
        return buildString {
            var dotSeen = false
            for (ch in raw) {
                if (ch.isDigit()) {
                    append(ch)
                } else if (ch == '.' && !dotSeen) {
                    dotSeen = true
                    append(ch)
                }
            }
        }
    }

    fun updateDate(isoDate: String) {
        formFlow.update { it.copy(date = isoDate) }
    }

    fun updateDriverName(value: String) {
        formFlow.update { it.copy(driverName = value) }
    }

    fun updateTons(value: String) {
        formFlow.update { it.copy(tonsInput = filterDecimal(value), tonsError = false) }
    }

    fun updateRatePerTon(value: String) {
        formFlow.update { it.copy(ratePerTonInput = filterDecimal(value), rateError = false) }
    }

    fun updateLoadingPlace(value: String) {
        formFlow.update { it.copy(loadingPlace = value) }
    }

    fun updateShopName(value: String) {
        formFlow.update { it.copy(shopName = value) }
    }

    fun updateUnloadingPlace(value: String) {
        formFlow.update { it.copy(unloadingPlace = value) }
    }

    fun updatePeopleInput(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(3)
        formFlow.update { it.copy(peopleInput = digitsOnly, peopleError = false) }
    }

    fun stepPeople(delta: Int) {
        formFlow.update { state ->
            val current = state.peopleInput.toIntOrNull() ?: 1
            val next = (current + delta).coerceIn(1, 999)
            state.copy(peopleInput = next.toString(), peopleError = false)
        }
    }

    fun startEdit(entry: TonWageEntry) {
        formFlow.value = TonFormState(
            editingId = entry.id,
            editingCreatedAt = entry.createdAt,
            isPaid = entry.isPaid,
            date = entry.date,
            driverName = entry.driverName,
            tonsInput = CurrencyFormatter.formatPlainDecimal(entry.tons),
            ratePerTonInput = CurrencyFormatter.formatPlainDecimal(entry.ratePerTon),
            loadingPlace = entry.loadingPlace,
            shopName = entry.shopName,
            unloadingPlace = entry.unloadingPlace,
            peopleInput = entry.numberOfPeople.toString(),
        )
        isFormExpandedFlow.value = true
    }

    fun duplicateAsNew(entry: TonWageEntry) {
        formFlow.value = TonFormState(
            editingId = null,
            date = DateHelper.todayIso(),
            driverName = entry.driverName,
            tonsInput = CurrencyFormatter.formatPlainDecimal(entry.tons),
            ratePerTonInput = CurrencyFormatter.formatPlainDecimal(entry.ratePerTon),
            loadingPlace = entry.loadingPlace,
            shopName = entry.shopName,
            unloadingPlace = entry.unloadingPlace,
            peopleInput = entry.numberOfPeople.toString(),
        )
        isFormExpandedFlow.value = true
        eventMessageFlow.value = UserMessage.EntryCopied
    }

    fun cancelEdit() {
        formFlow.update { TonFormState(date = it.date) }
    }

    fun clearForm() {
        formFlow.update { current ->
            TonFormState(date = current.date)
        }
    }

    fun toggleFormExpanded() {
        isFormExpandedFlow.update { !it }
    }

    fun togglePaid(entry: TonWageEntry) {
        viewModelScope.launch {
            repository.setPaidStatus(entry.id, !entry.isPaid)
        }
    }

    fun saveEntry() {
        val current = formFlow.value
        val tonsValue = current.tonsInput.trim().toDoubleOrNull() ?: 0.0
        val rateValue = current.ratePerTonInput.trim().toDoubleOrNull() ?: 0.0
        val peopleValue = current.peopleInput.trim().toIntOrNull() ?: 0

        val tonsInvalid = tonsValue <= 0.0
        val rateInvalid = rateValue <= 0.0
        val peopleInvalid = peopleValue < 1

        if (tonsInvalid || rateInvalid || peopleInvalid) {
            formFlow.update {
                it.copy(
                    tonsError = tonsInvalid,
                    rateError = rateInvalid,
                    peopleError = peopleInvalid,
                )
            }
            return
        }

        val calc = TonWageCalculator.calculate(
            tons = tonsValue,
            ratePerTon = rateValue,
            numberOfPeople = peopleValue,
        )

        val editingId = current.editingId
        val entry = TonWageEntry(
            id = editingId ?: 0L,
            date = current.date,
            driverName = current.driverName.trim(),
            tons = tonsValue,
            ratePerTon = rateValue,
            loadingPlace = current.loadingPlace.trim(),
            shopName = current.shopName.trim(),
            unloadingPlace = current.unloadingPlace.trim(),
            totalAmount = calc.totalAmount,
            numberOfPeople = peopleValue,
            perPersonWage = calc.perPersonWage,
            createdAt = if (editingId != null) current.editingCreatedAt else System.currentTimeMillis(),
            isPaid = if (editingId != null) current.isPaid else false,
        )

        viewModelScope.launch {
            if (editingId != null) {
                repository.updateEntry(entry)
                eventMessageFlow.value = UserMessage.EntryUpdated
            } else {
                repository.saveEntry(entry)
                eventMessageFlow.value = UserMessage.EntrySaved
            }
            formFlow.value = TonFormState(date = current.date)
        }
    }

    fun deleteEntry(entry: TonWageEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry.id)
            if (formFlow.value.editingId == entry.id) {
                formFlow.value = TonFormState(date = formFlow.value.date)
            }
            lastDeletedFlow.value = entry
            val label = entry.driverName.ifBlank { entry.date }
            eventMessageFlow.value = UserMessage.EntryDeleted(label)
        }
    }

    fun undoDelete() {
        val entry = lastDeletedFlow.value ?: return
        viewModelScope.launch {
            repository.saveEntry(entry.copy(id = 0))
            lastDeletedFlow.value = null
        }
    }

    fun setFilter(mode: FilterMode) {
        filterFlow.value = mode
    }

    fun setPaymentFilter(filter: PaymentFilter) {
        paymentFilterFlow.value = filter
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun clearEventMessage() {
        eventMessageFlow.value = null
    }

    fun reportExportResult(success: Boolean) {
        eventMessageFlow.value = if (success) UserMessage.ExportSaved else UserMessage.ExportFailed
    }

    fun reportExportEmpty() {
        eventMessageFlow.value = UserMessage.ExportEmpty
    }

    fun filterTagForFileName(mode: FilterMode): String {
        return when (mode) {
            FilterMode.All -> "all"
            FilterMode.Today -> DateHelper.todayIso()
            is FilterMode.Month -> mode.yearMonth
            is FilterMode.ExactDate -> mode.date
        }
    }

    class Factory(private val repository: TonWageRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TonWageViewModel::class.java)) {
                return TonWageViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
