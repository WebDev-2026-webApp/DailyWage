package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SlabWageEntry
import com.example.data.SlabWageRepository
import com.example.util.CurrencyFormatter
import com.example.util.DateHelper
import com.example.util.SlabRateMode
import com.example.util.SlabUnit
import com.example.util.SlabWageCalculation
import com.example.util.SlabWageCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SlabFormState(
    val editingId: Long? = null,
    val editingCreatedAt: Long = 0L,
    val isPaid: Boolean = false,
    val date: String = DateHelper.todayIso(),
    val driverName: String = "",
    val materialName: String = "",
    val unit: SlabUnit = SlabUnit.FEET,
    val widthInput: String = "",
    val heightInput: String = "",
    val slabCountInput: String = "1",
    val rateMode: SlabRateMode = SlabRateMode.PER_SQFT,
    val manualRateInput: String = "",
    val loadingPlace: String = "",
    val shopName: String = "",
    val unloadingPlace: String = "",
    val peopleInput: String = "1",
    val dimensionsError: Boolean = false,
    val slabCountError: Boolean = false,
    val rateError: Boolean = false,
    val peopleError: Boolean = false,
) {
    val isEditing: Boolean get() = editingId != null

    val parsedWidth: Double
        get() = widthInput.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val parsedHeight: Double
        get() = heightInput.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val parsedSlabCount: Int
        get() = slabCountInput.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1

    val parsedRate: Double
        get() = manualRateInput.trim().replace(",", "").toDoubleOrNull()?.takeIf { it > 0.0 } ?: 0.0

    val parsedPeople: Int
        get() = peopleInput.trim().toIntOrNull()?.coerceAtLeast(1) ?: 1

    val calculation: SlabWageCalculation
        get() = SlabWageCalculator.calculate(
            width = parsedWidth,
            height = parsedHeight,
            unit = unit,
            slabCount = parsedSlabCount,
            rateMode = rateMode,
            manualRate = parsedRate,
            numberOfPeople = parsedPeople,
        )
}

data class SlabSummaryStats(
    val entryCount: Int = 0,
    val totalSlabs: Int = 0,
    val totalSqFt: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val pendingAmount: Double = 0.0,
)

data class SlabWageUiState(
    val form: SlabFormState = SlabFormState(),
    val isFormExpanded: Boolean = true,
    val filterMode: FilterMode = FilterMode.All,
    val paymentFilter: PaymentFilter = PaymentFilter.ALL,
    val searchQuery: String = "",
    val allEntries: List<SlabWageEntry> = emptyList(),
    val filteredEntries: List<SlabWageEntry> = emptyList(),
    val summary: SlabSummaryStats = SlabSummaryStats(),
    val lastDeletedEntry: SlabWageEntry? = null,
    val eventMessage: UserMessage? = null,
    val isLoading: Boolean = true,
)

class SlabWageViewModel(private val repository: SlabWageRepository) : ViewModel() {

    private val formFlow = MutableStateFlow(SlabFormState())
    private val filterFlow = MutableStateFlow<FilterMode>(FilterMode.All)
    private val paymentFilterFlow = MutableStateFlow(PaymentFilter.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val isFormExpandedFlow = MutableStateFlow(true)
    private val lastDeletedFlow = MutableStateFlow<SlabWageEntry?>(null)
    private val eventMessageFlow = MutableStateFlow<UserMessage?>(null)

    private data class QueryState(
        val filterMode: FilterMode,
        val paymentFilter: PaymentFilter,
        val searchQuery: String,
    )

    private data class LocalState(
        val form: SlabFormState,
        val query: QueryState,
        val isFormExpanded: Boolean,
        val lastDeleted: SlabWageEntry?,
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

    val uiState: StateFlow<SlabWageUiState> = combine(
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
        val summary = SlabSummaryStats(
            entryCount = filtered.size,
            totalSlabs = filtered.sumOf { it.slabCount },
            totalSqFt = filtered.sumOf { it.totalSqFt },
            totalAmount = totalSum,
            paidAmount = paidSum,
            pendingAmount = (totalSum - paidSum).coerceAtLeast(0.0),
        )
        SlabWageUiState(
            form = local.form,
            isFormExpanded = local.isFormExpanded,
            filterMode = local.query.filterMode,
            paymentFilter = local.query.paymentFilter,
            searchQuery = local.query.searchQuery,
            allEntries = entries,
            filteredEntries = filtered,
            summary = summary,
            lastDeletedEntry = local.lastDeleted,
            eventMessage = local.eventMessage,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SlabWageUiState(),
    )

    private fun applyFilters(
        entries: List<SlabWageEntry>,
        mode: FilterMode,
        paymentFilter: PaymentFilter,
        searchQuery: String,
    ): List<SlabWageEntry> {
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
                e.materialName.lowercase().contains(q) ||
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

    fun updateMaterialName(value: String) {
        formFlow.update { it.copy(materialName = value) }
    }

    fun updateUnit(unit: SlabUnit) {
        formFlow.update { it.copy(unit = unit) }
    }

    fun updateWidth(value: String) {
        formFlow.update { it.copy(widthInput = filterDecimal(value), dimensionsError = false) }
    }

    fun updateHeight(value: String) {
        formFlow.update { it.copy(heightInput = filterDecimal(value), dimensionsError = false) }
    }

    fun updateSlabCount(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(4)
        formFlow.update { it.copy(slabCountInput = digitsOnly, slabCountError = false) }
    }

    fun stepSlabCount(delta: Int) {
        formFlow.update { state ->
            val current = state.slabCountInput.toIntOrNull() ?: 1
            val next = (current + delta).coerceIn(1, 9999)
            state.copy(slabCountInput = next.toString(), slabCountError = false)
        }
    }

    fun updateRateMode(mode: SlabRateMode) {
        formFlow.update { it.copy(rateMode = mode) }
    }

    fun updateManualRate(value: String) {
        formFlow.update { it.copy(manualRateInput = filterDecimal(value), rateError = false) }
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

    fun startEdit(entry: SlabWageEntry) {
        formFlow.value = SlabFormState(
            editingId = entry.id,
            editingCreatedAt = entry.createdAt,
            isPaid = entry.isPaid,
            date = entry.date,
            driverName = entry.driverName,
            materialName = entry.materialName,
            unit = SlabUnit.fromCode(entry.unit),
            widthInput = CurrencyFormatter.formatPlainDecimal(entry.width),
            heightInput = CurrencyFormatter.formatPlainDecimal(entry.height),
            slabCountInput = entry.slabCount.toString(),
            rateMode = SlabRateMode.fromCode(entry.rateMode),
            manualRateInput = CurrencyFormatter.formatPlainDecimal(entry.manualRate),
            loadingPlace = entry.loadingPlace,
            shopName = entry.shopName,
            unloadingPlace = entry.unloadingPlace,
            peopleInput = entry.numberOfPeople.toString(),
        )
        isFormExpandedFlow.value = true
    }

    fun duplicateAsNew(entry: SlabWageEntry) {
        formFlow.value = SlabFormState(
            editingId = null,
            date = DateHelper.todayIso(),
            driverName = entry.driverName,
            materialName = entry.materialName,
            unit = SlabUnit.fromCode(entry.unit),
            widthInput = CurrencyFormatter.formatPlainDecimal(entry.width),
            heightInput = CurrencyFormatter.formatPlainDecimal(entry.height),
            slabCountInput = entry.slabCount.toString(),
            rateMode = SlabRateMode.fromCode(entry.rateMode),
            manualRateInput = CurrencyFormatter.formatPlainDecimal(entry.manualRate),
            loadingPlace = entry.loadingPlace,
            shopName = entry.shopName,
            unloadingPlace = entry.unloadingPlace,
            peopleInput = entry.numberOfPeople.toString(),
        )
        isFormExpandedFlow.value = true
        eventMessageFlow.value = UserMessage.EntryCopied
    }

    fun cancelEdit() {
        formFlow.update {
            SlabFormState(date = it.date, unit = it.unit, rateMode = it.rateMode)
        }
    }

    fun clearForm() {
        formFlow.update { current ->
            SlabFormState(date = current.date, unit = current.unit, rateMode = current.rateMode)
        }
    }

    fun toggleFormExpanded() {
        isFormExpandedFlow.update { !it }
    }

    fun togglePaid(entry: SlabWageEntry) {
        viewModelScope.launch {
            repository.setPaidStatus(entry.id, !entry.isPaid)
        }
    }

    fun saveEntry() {
        val current = formFlow.value
        val widthVal = current.widthInput.trim().toDoubleOrNull() ?: 0.0
        val heightVal = current.heightInput.trim().toDoubleOrNull() ?: 0.0
        val slabsVal = current.slabCountInput.trim().toIntOrNull() ?: 0
        val rateVal = current.manualRateInput.trim().toDoubleOrNull() ?: 0.0
        val peopleVal = current.peopleInput.trim().toIntOrNull() ?: 0

        val dimensionsInvalid = widthVal <= 0.0 || heightVal <= 0.0
        val slabsInvalid = slabsVal < 1
        val rateInvalid = rateVal <= 0.0
        val peopleInvalid = peopleVal < 1

        if (dimensionsInvalid || slabsInvalid || rateInvalid || peopleInvalid) {
            formFlow.update {
                it.copy(
                    dimensionsError = dimensionsInvalid,
                    slabCountError = slabsInvalid,
                    rateError = rateInvalid,
                    peopleError = peopleInvalid,
                )
            }
            return
        }

        val calc = SlabWageCalculator.calculate(
            width = widthVal,
            height = heightVal,
            unit = current.unit,
            slabCount = slabsVal,
            rateMode = current.rateMode,
            manualRate = rateVal,
            numberOfPeople = peopleVal,
        )

        val editingId = current.editingId
        val entry = SlabWageEntry(
            id = editingId ?: 0L,
            date = current.date,
            driverName = current.driverName.trim(),
            materialName = current.materialName.trim(),
            width = widthVal,
            height = heightVal,
            unit = current.unit.code,
            slabCount = slabsVal,
            areaPerSlabSqFt = calc.areaPerSlabSqFt,
            totalSqFt = calc.totalSqFt,
            rateMode = current.rateMode.code,
            manualRate = rateVal,
            loadingPlace = current.loadingPlace.trim(),
            shopName = current.shopName.trim(),
            unloadingPlace = current.unloadingPlace.trim(),
            totalAmount = calc.totalAmount,
            numberOfPeople = peopleVal,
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
            formFlow.value = SlabFormState(
                date = current.date,
                unit = current.unit,
                rateMode = current.rateMode,
            )
        }
    }

    fun deleteEntry(entry: SlabWageEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry.id)
            if (formFlow.value.editingId == entry.id) {
                formFlow.value = SlabFormState(
                    date = formFlow.value.date,
                    unit = formFlow.value.unit,
                    rateMode = formFlow.value.rateMode,
                )
            }
            lastDeletedFlow.value = entry
            val label = entry.materialName.ifBlank { entry.driverName.ifBlank { entry.date } }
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

    class Factory(private val repository: SlabWageRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SlabWageViewModel::class.java)) {
                return SlabWageViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
