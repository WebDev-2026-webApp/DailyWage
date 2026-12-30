package com.example

import com.example.data.SlabWageEntry
import com.example.data.TonWageEntry
import com.example.data.WageEntry
import com.example.util.BackupManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupManagerRobolectricTest {

    @Test
    fun backupRoundTrip_preservesAllThreeSheetsAndPaidStatus() {
        val sqFt = listOf(
            WageEntry(
                id = 5, date = "2026-12-30", driverName = "Ramesh", sqFt = 400.0,
                loadingPlace = "Depot", shopName = "Sharma", unloadingPlace = "Market",
                ratePerSqFt = 2, totalAmount = 800.0, numberOfPeople = 2, perPersonWage = 400.0,
                isPaid = true,
            ),
        )
        val ton = listOf(
            TonWageEntry(
                id = 2, date = "2026-12-29", driverName = "Suresh", tons = 2.5, ratePerTon = 350.0,
                loadingPlace = "", shopName = "Gupta", unloadingPlace = "Yard",
                totalAmount = 875.0, numberOfPeople = 5, perPersonWage = 175.0,
                isPaid = false,
            ),
        )
        val slab = listOf(
            SlabWageEntry(
                id = 3, date = "2026-12-28", driverName = "Vikram", materialName = "Italian Marble",
                width = 96.0, height = 60.0, unit = "in", slabCount = 2,
                areaPerSlabSqFt = 40.0, totalSqFt = 80.0, rateMode = "PER_SQFT",
                manualRate = 15.0, loadingPlace = "Port", shopName = "Royal", unloadingPlace = "Showroom",
                totalAmount = 1200.0, numberOfPeople = 3, perPersonWage = 400.0,
                isPaid = true,
            ),
        )

        val json = BackupManager.serialize(sqFt, ton, slab)
        val parsed = BackupManager.deserialize(json)
        assertTrue(parsed.isSuccess)
        val backup = parsed.getOrThrow()
        assertEquals(1, backup.sqFtEntries.size)
        assertEquals(1, backup.tonEntries.size)
        assertEquals(1, backup.slabEntries.size)
        assertEquals(true, backup.sqFtEntries[0].isPaid)
        assertEquals(false, backup.tonEntries[0].isPaid)
        assertEquals(true, backup.slabEntries[0].isPaid)
        assertEquals("Italian Marble", backup.slabEntries[0].materialName)
    }

    @Test
    fun deserialize_rejectsInvalidJsonFormat() {
        val result = BackupManager.deserialize("""{"format":"wrong","data":[]}""")
        assertTrue(result.isFailure)
    }
}
