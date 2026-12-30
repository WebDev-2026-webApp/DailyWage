package com.example

import com.example.data.WageEntry
import com.example.util.CsvExporter
import com.example.util.CurrencyFormatter
import com.example.util.WageCalculator
import com.example.util.WorkType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WageCalculatorTest {

    @Test
    fun bothPlacesFilled_usesRateTwo() {
        val result = WageCalculator.calculate(
            sqFt = 500.0,
            loadingPlace = "Warehouse A",
            unloadingPlace = "Main Market",
            numberOfPeople = 4,
        )
        assertEquals(WorkType.BOTH, result.workType)
        assertEquals(2, result.ratePerSqFt)
        assertEquals(1000.0, result.totalAmount, 0.001)
        assertEquals(250.0, result.perPersonWage, 0.001)
    }

    @Test
    fun onlyLoadingPlaceFilled_usesRateOne() {
        val result = WageCalculator.calculate(
            sqFt = 350.0,
            loadingPlace = "Godown 2",
            unloadingPlace = "   ",
            numberOfPeople = 2,
        )
        assertEquals(WorkType.LOADING_ONLY, result.workType)
        assertEquals(1, result.ratePerSqFt)
        assertEquals(350.0, result.totalAmount, 0.001)
        assertEquals(175.0, result.perPersonWage, 0.001)
    }

    @Test
    fun onlyUnloadingPlaceFilled_usesRateOne() {
        val result = WageCalculator.calculate(
            sqFt = 200.0,
            loadingPlace = "",
            unloadingPlace = "Station Road",
            numberOfPeople = 3,
        )
        assertEquals(WorkType.UNLOADING_ONLY, result.workType)
        assertEquals(1, result.ratePerSqFt)
        assertEquals(200.0, result.totalAmount, 0.001)
        assertEquals(66.67, result.perPersonWage, 0.001)
    }

    @Test
    fun neitherPlaceFilled_usesZeroRate() {
        val result = WageCalculator.calculate(
            sqFt = 100.0,
            loadingPlace = "",
            unloadingPlace = "",
            numberOfPeople = 2,
        )
        assertEquals(WorkType.NONE, result.workType)
        assertEquals(0, result.ratePerSqFt)
        assertEquals(0.0, result.totalAmount, 0.001)
        assertEquals(0.0, result.perPersonWage, 0.001)
    }

    @Test
    fun zeroPeople_clampsToMinimumOne() {
        val result = WageCalculator.calculate(
            sqFt = 100.0,
            loadingPlace = "A",
            unloadingPlace = "B",
            numberOfPeople = 0,
        )
        assertEquals(200.0, result.totalAmount, 0.001)
        assertEquals(200.0, result.perPersonWage, 0.001)
    }

    @Test
    fun indianCurrencyFormatting_groupsLakhsAndDropsTrailingZeros() {
        assertEquals("₹1,25,000", CurrencyFormatter.formatInr(125000.0))
        assertEquals("₹1,500.5", CurrencyFormatter.formatInr(1500.50))
        assertEquals("₹66.67", CurrencyFormatter.formatInr(66.666))
        assertEquals("₹0", CurrencyFormatter.formatInr(0.0))
    }

    @Test
    fun csvExport_includesUtf8BomColumnsAndEscapesFormulas() {
        val entry = WageEntry(
            id = 1,
            date = "2026-12-30",
            driverName = "=SUM(A1)",
            sqFt = 500.0,
            loadingPlace = "Depot, North",
            shopName = "Sharma \"Tiles\"",
            unloadingPlace = "Market",
            ratePerSqFt = 2,
            totalAmount = 1000.0,
            numberOfPeople = 4,
            perPersonWage = 250.0,
        )
        val csv = CsvExporter.buildCsvContent(listOf(entry))
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("\"Date (YYYY-MM-DD)\""))
        assertTrue(csv.contains("\"'=SUM(A1)\""))
        assertTrue(csv.contains("\"Depot, North\""))
        assertTrue(csv.contains("\"Sharma \"\"Tiles\"\"\""))
        assertTrue(csv.contains("\"TOTAL (1 entries)\""))
    }

    @Test
    fun tonWiseCalculation_handlesDecimalsAndManualRate() {
        val result = com.example.util.TonWageCalculator.calculate(
            tons = 2.75,
            ratePerTon = 400.0,
            numberOfPeople = 3,
        )
        assertEquals(1100.0, result.totalAmount, 0.001)
        assertEquals(366.67, result.perPersonWage, 0.001)
    }

    @Test
    fun tonWiseCsvExport_includesCorrectHeadersTotalsAndBom() {
        val entry = com.example.data.TonWageEntry(
            id = 1,
            date = "2026-12-30",
            driverName = "Suresh",
            tons = 1.5,
            ratePerTon = 350.0,
            loadingPlace = "",
            shopName = "Gupta Steel",
            unloadingPlace = "Yard 4",
            totalAmount = 525.0,
            numberOfPeople = 2,
            perPersonWage = 262.5,
        )
        val csv = CsvExporter.buildTonCsvContent(listOf(entry))
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("\"Tons\""))
        assertTrue(csv.contains("\"Rate/Ton (₹)\""))
        assertTrue(csv.contains("\"525\""))
        assertTrue(csv.contains("\"262.5\""))
        assertTrue(csv.contains("\"TOTAL (1 entries)\""))
    }

    @Test
    fun slabCalculation_feetPerSqFt() {
        val result = com.example.util.SlabWageCalculator.calculate(
            width = 8.0,
            height = 5.5,
            unit = com.example.util.SlabUnit.FEET,
            slabCount = 4,
            rateMode = com.example.util.SlabRateMode.PER_SQFT,
            manualRate = 10.0,
            numberOfPeople = 4,
        )
        assertEquals(44.0, result.areaPerSlabSqFt, 0.001)
        assertEquals(176.0, result.totalSqFt, 0.001)
        assertEquals(1760.0, result.totalAmount, 0.001)
        assertEquals(440.0, result.perPersonWage, 0.001)
    }

    @Test
    fun slabCalculation_inchesAutoConvertsByDividingBy144() {
        val result = com.example.util.SlabWageCalculator.calculate(
            width = 96.0,
            height = 60.0,
            unit = com.example.util.SlabUnit.INCHES,
            slabCount = 2,
            rateMode = com.example.util.SlabRateMode.PER_SQFT,
            manualRate = 15.0,
            numberOfPeople = 3,
        )
        // 96 * 60 / 144 = 40 sq.ft per slab
        assertEquals(40.0, result.areaPerSlabSqFt, 0.001)
        assertEquals(80.0, result.totalSqFt, 0.001)
        assertEquals(1200.0, result.totalAmount, 0.001)
        assertEquals(400.0, result.perPersonWage, 0.001)
    }

    @Test
    fun slabCalculation_perSlabIgnoresSqFtForAmount() {
        val result = com.example.util.SlabWageCalculator.calculate(
            width = 72.0,
            height = 36.0,
            unit = com.example.util.SlabUnit.INCHES,
            slabCount = 5,
            rateMode = com.example.util.SlabRateMode.PER_SLAB,
            manualRate = 250.0,
            numberOfPeople = 4,
        )
        assertEquals(18.0, result.areaPerSlabSqFt, 0.001)
        assertEquals(90.0, result.totalSqFt, 0.001)
        assertEquals(1250.0, result.totalAmount, 0.001)
        assertEquals(312.5, result.perPersonWage, 0.001)
    }

    @Test
    fun slabCsvExport_includesHeadersTotalsAndBom() {
        val entry = com.example.data.SlabWageEntry(
            id = 1,
            date = "2026-12-30",
            driverName = "Vikram",
            materialName = "Italian Marble",
            width = 96.0,
            height = 60.0,
            unit = "in",
            slabCount = 2,
            areaPerSlabSqFt = 40.0,
            totalSqFt = 80.0,
            rateMode = "PER_SQFT",
            manualRate = 15.0,
            loadingPlace = "Port Depot",
            shopName = "Royal Marble",
            unloadingPlace = "Showroom",
            totalAmount = 1200.0,
            numberOfPeople = 3,
            perPersonWage = 400.0,
        )
        val csv = CsvExporter.buildSlabCsvContent(listOf(entry))
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("\"Material\""))
        assertTrue(csv.contains("\"W × H (Unit)\""))
        assertTrue(csv.contains("\"96 × 60 in\""))
        assertTrue(csv.contains("\"₹15 /sq.ft\""))
        assertTrue(csv.contains("\"TOTAL (1 entries)\""))
        assertTrue(csv.contains("\"Status\""))
        assertTrue(csv.contains("\"Pending\""))
    }

    @Test
    fun combinedSummary_aggregatesAllThreeSheetsAndPaidPendingSplit() {
        val sqFt = listOf(
            com.example.data.WageEntry(
                date = "2026-12-30", driverName = "A", sqFt = 500.0,
                loadingPlace = "L", shopName = "S", unloadingPlace = "U",
                ratePerSqFt = 2, totalAmount = 1000.0, numberOfPeople = 2, perPersonWage = 500.0,
                isPaid = true,
            ),
        )
        val ton = listOf(
            com.example.data.TonWageEntry(
                date = "2026-12-30", driverName = "B", tons = 2.0, ratePerTon = 400.0,
                loadingPlace = "", shopName = "", unloadingPlace = "",
                totalAmount = 800.0, numberOfPeople = 2, perPersonWage = 400.0,
                isPaid = false,
            ),
        )
        val slab = listOf(
            com.example.data.SlabWageEntry(
                date = "2026-12-30", driverName = "C", materialName = "Granite",
                width = 8.0, height = 5.0, unit = "ft", slabCount = 2,
                areaPerSlabSqFt = 40.0, totalSqFt = 80.0, rateMode = "PER_SQFT",
                manualRate = 10.0, loadingPlace = "", shopName = "", unloadingPlace = "",
                totalAmount = 800.0, numberOfPeople = 4, perPersonWage = 200.0,
                isPaid = true,
            ),
        )
        val summary = com.example.util.WhatsAppSummaryBuilder.buildCombinedSummary(sqFt, ton, slab)
        assertEquals(3, summary.totalEntries)
        assertEquals(2600.0, summary.grandTotal, 0.001)
        assertEquals(1800.0, summary.paidTotal, 0.001)
        assertEquals(800.0, summary.pendingTotal, 0.001)
        assertEquals(2, summary.paidEntries)
        assertEquals(1, summary.pendingEntries)

        val text = com.example.util.WhatsAppSummaryBuilder.formatShareText(summary, "2026-12-30")
        assertTrue(text.contains("Grand Total: ₹2,600"))
        assertTrue(text.contains("Paid: ₹1,800 (2)"))
        assertTrue(text.contains("Pending: ₹800 (1)"))
    }
}
