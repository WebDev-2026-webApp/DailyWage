package com.example.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class WorkType {
    BOTH,
    LOADING_ONLY,
    UNLOADING_ONLY,
    NONE,
}

data class WageCalculation(
    val workType: WorkType,
    val ratePerSqFt: Int,
    val totalAmount: Double,
    val perPersonWage: Double,
)

object WageCalculator {
    fun calculate(
        sqFt: Double,
        loadingPlace: String,
        unloadingPlace: String,
        numberOfPeople: Int,
    ): WageCalculation {
        val hasLoading = loadingPlace.trim().isNotEmpty()
        val hasUnloading = unloadingPlace.trim().isNotEmpty()

        val workType = when {
            hasLoading && hasUnloading -> WorkType.BOTH
            hasLoading -> WorkType.LOADING_ONLY
            hasUnloading -> WorkType.UNLOADING_ONLY
            else -> WorkType.NONE
        }

        val rate = when (workType) {
            WorkType.BOTH -> 2
            WorkType.LOADING_ONLY, WorkType.UNLOADING_ONLY -> 1
            WorkType.NONE -> 0
        }

        val safeSqFt = if (sqFt.isFinite() && sqFt > 0.0) sqFt else 0.0
        val safePeople = numberOfPeople.coerceAtLeast(1)

        val total = BigDecimal.valueOf(safeSqFt)
            .multiply(BigDecimal.valueOf(rate.toLong()))
            .setScale(2, RoundingMode.HALF_UP)

        val perPerson = total
            .divide(BigDecimal.valueOf(safePeople.toLong()), 2, RoundingMode.HALF_UP)

        return WageCalculation(
            workType = workType,
            ratePerSqFt = rate,
            totalAmount = total.toDouble(),
            perPersonWage = perPerson.toDouble(),
        )
    }
}

data class TonWageCalculation(
    val totalAmount: Double,
    val perPersonWage: Double,
)

object TonWageCalculator {
    fun calculate(
        tons: Double,
        ratePerTon: Double,
        numberOfPeople: Int,
    ): TonWageCalculation {
        val safeTons = if (tons.isFinite() && tons > 0.0) tons else 0.0
        val safeRate = if (ratePerTon.isFinite() && ratePerTon > 0.0) ratePerTon else 0.0
        val safePeople = numberOfPeople.coerceAtLeast(1)

        val total = BigDecimal.valueOf(safeTons)
            .multiply(BigDecimal.valueOf(safeRate))
            .setScale(2, RoundingMode.HALF_UP)

        val perPerson = total
            .divide(BigDecimal.valueOf(safePeople.toLong()), 2, RoundingMode.HALF_UP)

        return TonWageCalculation(
            totalAmount = total.toDouble(),
            perPersonWage = perPerson.toDouble(),
        )
    }
}

enum class SlabUnit(val code: String) {
    FEET("ft"),
    INCHES("in");

    companion object {
        fun fromCode(code: String): SlabUnit = if (code == "in") INCHES else FEET
    }
}

enum class SlabRateMode(val code: String) {
    PER_SQFT("PER_SQFT"),
    PER_SLAB("PER_SLAB");

    companion object {
        fun fromCode(code: String): SlabRateMode = if (code == "PER_SLAB") PER_SLAB else PER_SQFT
    }
}

data class SlabWageCalculation(
    val areaPerSlabSqFt: Double,
    val totalSqFt: Double,
    val totalAmount: Double,
    val perPersonWage: Double,
)

object SlabWageCalculator {
    private val SQ_IN_PER_SQ_FT = BigDecimal.valueOf(144L)

    fun calculate(
        width: Double,
        height: Double,
        unit: SlabUnit,
        slabCount: Int,
        rateMode: SlabRateMode,
        manualRate: Double,
        numberOfPeople: Int,
    ): SlabWageCalculation {
        val safeWidth = if (width.isFinite() && width > 0.0) BigDecimal.valueOf(width) else BigDecimal.ZERO
        val safeHeight = if (height.isFinite() && height > 0.0) BigDecimal.valueOf(height) else BigDecimal.ZERO
        val safeSlabs = slabCount.coerceAtLeast(1)
        val safeRate = if (manualRate.isFinite() && manualRate > 0.0) BigDecimal.valueOf(manualRate) else BigDecimal.ZERO
        val safePeople = numberOfPeople.coerceAtLeast(1)

        val rawProduct = safeWidth.multiply(safeHeight)
        val areaPerSlabExact = when (unit) {
            SlabUnit.FEET -> rawProduct
            SlabUnit.INCHES -> rawProduct.divide(SQ_IN_PER_SQ_FT, 6, RoundingMode.HALF_UP)
        }

        val totalSqFtExact = areaPerSlabExact.multiply(BigDecimal.valueOf(safeSlabs.toLong()))

        val totalAmountExact = when (rateMode) {
            SlabRateMode.PER_SQFT -> totalSqFtExact.multiply(safeRate)
            SlabRateMode.PER_SLAB -> BigDecimal.valueOf(safeSlabs.toLong()).multiply(safeRate)
        }.setScale(2, RoundingMode.HALF_UP)

        val perPersonExact = totalAmountExact
            .divide(BigDecimal.valueOf(safePeople.toLong()), 2, RoundingMode.HALF_UP)

        return SlabWageCalculation(
            areaPerSlabSqFt = areaPerSlabExact.setScale(2, RoundingMode.HALF_UP).toDouble(),
            totalSqFt = totalSqFtExact.setScale(2, RoundingMode.HALF_UP).toDouble(),
            totalAmount = totalAmountExact.toDouble(),
            perPersonWage = perPersonExact.toDouble(),
        )
    }
}

object CurrencyFormatter {
    private fun formatIndianNumber(value: Double, maxDecimals: Int = 2): String {
        val safeValue = if (value.isFinite()) value else 0.0
        val rounded = BigDecimal.valueOf(safeValue)
            .setScale(maxDecimals, RoundingMode.HALF_UP)
        val isWhole = rounded.stripTrailingZeros().scale() <= 0
        val negative = rounded.signum() < 0
        val absRounded = rounded.abs()

        val plain = absRounded.toPlainString()
        val dotIndex = plain.indexOf('.')
        val intPart = if (dotIndex >= 0) plain.substring(0, dotIndex) else plain
        val fracPart = if (dotIndex >= 0 && !isWhole) {
            "." + plain.substring(dotIndex + 1).trimEnd('0')
        } else {
            ""
        }

        val groupedInt = if (intPart.length <= 3) {
            intPart
        } else {
            val lastThree = intPart.substring(intPart.length - 3)
            val remaining = intPart.substring(0, intPart.length - 3)
            val sb = StringBuilder()
            var count = 0
            for (i in remaining.length - 1 downTo 0) {
                sb.append(remaining[i])
                count++
                if (count % 2 == 0 && i != 0) {
                    sb.append(',')
                }
            }
            sb.reverse().append(',').append(lastThree).toString()
        }

        return (if (negative) "-" else "") + groupedInt + fracPart
    }

    fun formatInr(value: Double): String = "₹${formatIndianNumber(value, maxDecimals = 2)}"

    fun formatNumber(value: Double): String = formatIndianNumber(value, maxDecimals = 2)

    fun formatPlainDecimal(value: Double): String {
        val rounded = BigDecimal.valueOf(if (value.isFinite()) value else 0.0)
            .setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return if (rounded.compareTo(BigDecimal.ZERO) == 0) "0" else rounded.toPlainString()
    }

    fun formatRate(rate: Int): String = "₹$rate"

    fun compactDecimals(value: Double): String {
        val df = DecimalFormat("0.##", DecimalFormatSymbols(Locale.US))
        return df.format(value)
    }
}

object DateHelper {
    private val dateFormat = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    private val monthFormat = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM", Locale.US)
    }

    private val monthDisplayFormat = ThreadLocal.withInitial {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    }

    fun todayIso(): String = dateFormat.get()!!.format(Date())

    fun currentMonthIso(): String = monthFormat.get()!!.format(Date())

    fun epochMillisToLocalIso(utcMillis: Long): String {
        // Material 3 DatePicker returns midnight UTC for the chosen calendar day
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utcCal.timeInMillis = utcMillis
        val year = utcCal.get(Calendar.YEAR)
        val month = utcCal.get(Calendar.MONTH) + 1
        val day = utcCal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun isoToUtcMillis(isoDate: String): Long {
        val parts = isoDate.split("-")
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        utcCal.clear()
        if (parts.size == 3) {
            val year = parts[0].toIntOrNull() ?: utcCal.get(Calendar.YEAR)
            val month = (parts[1].toIntOrNull() ?: 1) - 1
            val day = parts[2].toIntOrNull() ?: 1
            utcCal.set(year, month, day, 0, 0, 0)
            return utcCal.timeInMillis
        }
        val local = Calendar.getInstance()
        utcCal.set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH),
            0,
            0,
            0,
        )
        return utcCal.timeInMillis
    }

    fun formatMonthLabel(yearMonth: String): String {
        return try {
            val parsed = monthFormat.get()!!.parse(yearMonth)
            if (parsed != null) monthDisplayFormat.get()!!.format(parsed) else yearMonth
        } catch (_: Exception) {
            yearMonth
        }
    }

    fun buildYearMonth(year: Int, monthOneBased: Int): String =
        String.format(Locale.US, "%04d-%02d", year, monthOneBased)

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun currentMonthOneBased(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    fun monthNames(): List<String> = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )
}
