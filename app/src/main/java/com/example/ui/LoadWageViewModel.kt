package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.WageEntry
import com.example.data.WageRepository
import com.example.util.CurrencyFormatter
import com.example.util.DateHelper
import com.example.util.WageCalculation
import com.example.util.WageCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface FilterMode {
    data object All : FilterMode
    data object Today : FilterMode
    data class Month(val yearMonth: String) : FilterMode // YYYY-MM
    data class ExactDate(val date: String) : FilterMode // YYYY-MM-DD
}

enum class PaymentFilter {
    ALL,
    PENDING,
    PAID,
}

data class FormState(
    val editingId: Long? = null,
    val editingCreatedAt: Long = 0L,
    val isPaid: Boolean = false,
    val date: String = DateHelper.todayIso(),
    val driverName: String = "",
    val sqFtInput: String = "",
    val loadingPlace: String = "",
    val shopName: String = "",
    val unloadingPlace: String = "",
    val peopleInput: String = "1",
    val sqFtError: Boolean = false,
    val placeError: Boolean = false,
    val peopleError: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null

    val parsedSqFt: Double
        get() = sqFtInput.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val parsedPeople: Int
        get() = peopleInput.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1

    val calculation: WageCalculation
        get() = WageCalculator.calculate(
            sqFt = parsedSqFt,
            loadingPlace = loadingPlace,
            unloadingPlace = unloadingPlace,
            numberOfPeople = parsedPeople,
        )
}

data class SummaryStats(
    val entryCount: Int = 0,
    val totalSqFt: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val pendingAmount: Double = 0.0,
)

data class WageUiState(
    val form: FormState = FormState(),
    val isFormExpanded: Boolean = true,
    val filterMode: FilterMode = FilterMode.All,
    val paymentFilter: PaymentFilter = PaymentFilter.ALL,
    val searchQuery: String = "",
    val allEntries: List<WageEntry> = emptyList(),
    val filteredEntries: List<WageEntry> = emptyList(),
    val totalEntryCountUnfiltered: Int = 0,
    val summary: SummaryStats = SummaryStats(),
    val lastDeletedEntry: WageEntry? = null,
    val eventMessage: UserMessage? = null,
    val isLoading: Boolean = true,
)

sealed interface UserMessage {
    data object EntrySaved : UserMessage
    data object EntryUpdated : UserMessage
    data object EntryCopied : UserMessage
    data class EntryDeleted(val driverLabel: String) : UserMessage
    data object ExportSaved : UserMessage
    data object ExportFailed : UserMessage
    data object ExportEmpty : UserMessage
}

class LoadWageViewModel(private val repository: WageRepository) : ViewModel() {

    private val formFlow = MutableStateFlow(FormState())
    private val filterFlow = MutableStateFlow<FilterMode>(FilterMode.All)
    private val paymentFilterFlow = MutableStateFlow(PaymentFilter.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val isFormExpandedFlow = MutableStateFlow(true)
    private val lastDeletedFlow = MutableStateFlow<WageEntry?>(null)
    private val eventMessageFlow = MutableStateFlow<UserMessage?>(null)

    private data class QueryState(
        val filterMode: FilterMode,
        val paymentFilter: PaymentFilter,
        val searchQuery: String,
    )

    private data class LocalState(
        val form: FormState,
        val query: QueryState,
        val isFormExpanded: Boolean,
        val lastDeleted: WageEntry?,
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

    val uiState: StateFlow<WageUiState> = combine(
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
        val summary = SummaryStats(
            entryCount = filtered.size,
            totalSqFt = filtered.sumOf { it.sqFt },
            totalAmount = totalSum,
            paidAmount = paidSum,
            pendingAmount = (totalSum - paidSum).coerceAtLeast(0.0),
        )
        WageUiState(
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
        initialValue = WageUiState(),
    )

    private fun applyFilters(
        entries: List<WageEntry>,
        mode: FilterMode,
        paymentFilter: PaymentFilter,
        searchQuery: String,
    ): List<WageEntry> {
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

    fun updateDate(isoDate: String) {
        formFlow.update { it.copy(date = isoDate) }
    }

    fun updateDriverName(value: String) {
        formFlow.update { it.copy(driverName = value) }
    }

    fun updateSqFt(value: String) {
        val filtered = buildString {
            var dotSeen = false
            for (ch in value) {
                if (ch.isDigit()) {
                    append(ch)
                } else if (ch == '.' && !dotSeen) {
                    dotSeen = true
                    append(ch)
                }
            }
        }
        formFlow.update { it.copy(sqFtInput = filtered, sqFtError = false) }
    }

    fun updateLoadingPlace(value: String) {
        formFlow.update { it.copy(loadingPlace = value, placeError = false) }
    }

    fun updateShopName(value: String) {
        formFlow.update { it.copy(shopName = value) }
    }

    fun updateUnloadingPlace(value: String) {
        formFlow.update { it.copy(unloadingPlace = value, placeError = false) }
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

    fun startEdit(entry: WageEntry) {
        formFlow.value = FormState(
            editingId = entry.id,
            editingCreatedAt = entry.createdAt,
            isPaid = entry.isPaid,
            date = entry.date,
            driverName = entry.driverName,
            sqFtInput = CurrencyFormatter.formatPlainDecimal(entry.sqFt),
            loadingPlace = entry.loadingPlace,
            shopName = entry.shopName,
            unloadingPlace = entry.unloadingPlace,
            peopleInput = entry.numberOfPeople.toString(),
        )
        isFormExpandedFlow.value = true
    }

    fun duplicateAsNew(entry: WageEntry) {
        formFlow.value = FormState(
            editingId = null,
            date = DateHelper.todayIso(),
            driverName = entry.driverName,
            sqFtInput = CurrencyFormatter.formatPlainDecimal(entry.sqFt),
            loadingPlace = entry.loadingPlace,
            shopName = entry.shopName,
            unloadingPlace = entry.unloadingPlace,
            peopleInput = entry.numberOfPeople.toString(),
        )
        isFormExpandedFlow.value = true
        eventMessageFlow.value = UserMessage.EntryCopied
    }

    fun cancelEdit() {
        formFlow.update { FormState(date = it.date) }
    }

    fun clearForm() {
        formFlow.update { current ->
            FormState(date = current.date)
        }
    }

    fun toggleFormExpanded() {
        isFormExpandedFlow.update { !it }
    }

    fun setFormExpanded(expanded: Boolean) {
        isFormExpandedFlow.value = expanded
    }

    fun togglePaid(entry: WageEntry) {
        viewModelScope.launch {
            repository.setPaidStatus(entry.id, !entry.isPaid)
        }
    }

    fun saveEntry() {
        val current = formFlow.value
        val sqFtValue = current.sqFtInput.trim().toDoubleOrNull() ?: 0.0
        val hasLoading = current.loadingPlace.trim().isNotEmpty()
        val hasUnloading = current.unloadingPlace.trim().isNotEmpty()
        val peopleValue = current.peopleInput.trim().toIntOrNull() ?: 0

        val sqFtInvalid = sqFtValue <= 0.0
        val placeInvalid = !hasLoading && !hasUnloading
        val peopleInvalid = peopleValue < 1

        if (sqFtInvalid || placeInvalid || peopleInvalid) {
            formFlow.update {
                it.copy(
                    sqFtError = sqFtInvalid,
                    placeError = placeInvalid,
                    peopleError = peopleInvalid,
                )
            }
            return
        }

        val calc = WageCalculator.calculate(
            sqFt = sqFtValue,
            loadingPlace = current.loadingPlace,
            unloadingPlace = current.unloadingPlace,
            numberOfPeople = peopleValue,
        )

        val editingId = current.editingId
        val entry = WageEntry(
            id = editingId ?: 0L,
            date = current.date,
            driverName = current.driverName.trim(),
            sqFt = sqFtValue,
            loadingPlace = current.loadingPlace.trim(),
            shopName = current.shopName.trim(),
            unloadingPlace = current.unloadingPlace.trim(),
            ratePerSqFt = calc.ratePerSqFt,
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
            formFlow.value = FormState(date = current.date)
        }
    }

    fun deleteEntry(entry: WageEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry.id)
            if (formFlow.value.editingId == entry.id) {
                formFlow.value = FormState(date = formFlow.value.date)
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

    class Factory(private val repository: WageRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LoadWageViewModel::class.java)) {
                return LoadWageViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
