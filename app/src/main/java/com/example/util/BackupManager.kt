package com.example.util

import android.content.Context
import android.net.Uri
import com.example.data.SlabWageEntry
import com.example.data.TonWageEntry
import com.example.data.WageEntry
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

data class LoadWageBackup(
    val version: Int,
    val exportedAt: String,
    val sqFtEntries: List<WageEntry>,
    val tonEntries: List<TonWageEntry>,
    val slabEntries: List<SlabWageEntry>,
) {
    val totalCount: Int get() = sqFtEntries.size + tonEntries.size + slabEntries.size
}

object BackupManager {
    private const val BACKUP_FORMAT = "loadwage_backup"
    private const val CURRENT_VERSION = 1

    fun suggestedBackupFileName(): String = "loadwage_backup_${DateHelper.todayIso()}.json"

    fun serialize(
        sqFtEntries: List<WageEntry>,
        tonEntries: List<TonWageEntry>,
        slabEntries: List<SlabWageEntry>,
    ): String {
        val root = JSONObject().apply {
            put("format", BACKUP_FORMAT)
            put("version", CURRENT_VERSION)
            put("exportedAt", DateHelper.todayIso())

            put(
                "sqFtEntries",
                JSONArray().apply {
                    sqFtEntries.forEach { e ->
                        put(
                            JSONObject().apply {
                                put("date", e.date)
                                put("driverName", e.driverName)
                                put("sqFt", e.sqFt)
                                put("loadingPlace", e.loadingPlace)
                                put("shopName", e.shopName)
                                put("unloadingPlace", e.unloadingPlace)
                                put("ratePerSqFt", e.ratePerSqFt)
                                put("totalAmount", e.totalAmount)
                                put("numberOfPeople", e.numberOfPeople)
                                put("perPersonWage", e.perPersonWage)
                                put("createdAt", e.createdAt)
                                put("isPaid", e.isPaid)
                            },
                        )
                    }
                },
            )

            put(
                "tonEntries",
                JSONArray().apply {
                    tonEntries.forEach { e ->
                        put(
                            JSONObject().apply {
                                put("date", e.date)
                                put("driverName", e.driverName)
                                put("tons", e.tons)
                                put("ratePerTon", e.ratePerTon)
                                put("loadingPlace", e.loadingPlace)
                                put("shopName", e.shopName)
                                put("unloadingPlace", e.unloadingPlace)
                                put("totalAmount", e.totalAmount)
                                put("numberOfPeople", e.numberOfPeople)
                                put("perPersonWage", e.perPersonWage)
                                put("createdAt", e.createdAt)
                                put("isPaid", e.isPaid)
                            },
                        )
                    }
                },
            )

            put(
                "slabEntries",
                JSONArray().apply {
                    slabEntries.forEach { e ->
                        put(
                            JSONObject().apply {
                                put("date", e.date)
                                put("driverName", e.driverName)
                                put("materialName", e.materialName)
                                put("width", e.width)
                                put("height", e.height)
                                put("unit", e.unit)
                                put("slabCount", e.slabCount)
                                put("areaPerSlabSqFt", e.areaPerSlabSqFt)
                                put("totalSqFt", e.totalSqFt)
                                put("rateMode", e.rateMode)
                                put("manualRate", e.manualRate)
                                put("loadingPlace", e.loadingPlace)
                                put("shopName", e.shopName)
                                put("unloadingPlace", e.unloadingPlace)
                                put("totalAmount", e.totalAmount)
                                put("numberOfPeople", e.numberOfPeople)
                                put("perPersonWage", e.perPersonWage)
                                put("createdAt", e.createdAt)
                                put("isPaid", e.isPaid)
                            },
                        )
                    }
                },
            )
        }
        return root.toString(2)
    }

    fun deserialize(jsonText: String): Result<LoadWageBackup> = runCatching {
        val root = JSONObject(jsonText)
        val format = root.optString("format", "")
        require(format == BACKUP_FORMAT) { "Not a valid LoadWage backup file" }

        val sqFtList = mutableListOf<WageEntry>()
        root.optJSONArray("sqFtEntries")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                sqFtList.add(
                    WageEntry(
                        id = 0,
                        date = obj.getString("date"),
                        driverName = obj.optString("driverName", ""),
                        sqFt = obj.getDouble("sqFt"),
                        loadingPlace = obj.optString("loadingPlace", ""),
                        shopName = obj.optString("shopName", ""),
                        unloadingPlace = obj.optString("unloadingPlace", ""),
                        ratePerSqFt = obj.getInt("ratePerSqFt"),
                        totalAmount = obj.getDouble("totalAmount"),
                        numberOfPeople = obj.getInt("numberOfPeople").coerceAtLeast(1),
                        perPersonWage = obj.getDouble("perPersonWage"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        isPaid = obj.optBoolean("isPaid", false),
                    ),
                )
            }
        }

        val tonList = mutableListOf<TonWageEntry>()
        root.optJSONArray("tonEntries")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                tonList.add(
                    TonWageEntry(
                        id = 0,
                        date = obj.getString("date"),
                        driverName = obj.optString("driverName", ""),
                        tons = obj.getDouble("tons"),
                        ratePerTon = obj.getDouble("ratePerTon"),
                        loadingPlace = obj.optString("loadingPlace", ""),
                        shopName = obj.optString("shopName", ""),
                        unloadingPlace = obj.optString("unloadingPlace", ""),
                        totalAmount = obj.getDouble("totalAmount"),
                        numberOfPeople = obj.getInt("numberOfPeople").coerceAtLeast(1),
                        perPersonWage = obj.getDouble("perPersonWage"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        isPaid = obj.optBoolean("isPaid", false),
                    ),
                )
            }
        }

        val slabList = mutableListOf<SlabWageEntry>()
        root.optJSONArray("slabEntries")?.let { arr ->
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                slabList.add(
                    SlabWageEntry(
                        id = 0,
                        date = obj.getString("date"),
                        driverName = obj.optString("driverName", ""),
                        materialName = obj.optString("materialName", ""),
                        width = obj.getDouble("width"),
                        height = obj.getDouble("height"),
                        unit = obj.optString("unit", "ft"),
                        slabCount = obj.getInt("slabCount").coerceAtLeast(1),
                        areaPerSlabSqFt = obj.getDouble("areaPerSlabSqFt"),
                        totalSqFt = obj.getDouble("totalSqFt"),
                        rateMode = obj.optString("rateMode", "PER_SQFT"),
                        manualRate = obj.getDouble("manualRate"),
                        loadingPlace = obj.optString("loadingPlace", ""),
                        shopName = obj.optString("shopName", ""),
                        unloadingPlace = obj.optString("unloadingPlace", ""),
                        totalAmount = obj.getDouble("totalAmount"),
                        numberOfPeople = obj.getInt("numberOfPeople").coerceAtLeast(1),
                        perPersonWage = obj.getDouble("perPersonWage"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        isPaid = obj.optBoolean("isPaid", false),
                    ),
                )
            }
        }

        LoadWageBackup(
            version = root.optInt("version", 1),
            exportedAt = root.optString("exportedAt", ""),
            sqFtEntries = sqFtList,
            tonEntries = tonList,
            slabEntries = slabList,
        )
    }

    fun writeToUri(
        context: Context,
        uri: Uri,
        sqFtEntries: List<WageEntry>,
        tonEntries: List<TonWageEntry>,
        slabEntries: List<SlabWageEntry>,
    ): Result<Unit> = runCatching {
        val json = serialize(sqFtEntries, tonEntries, slabEntries)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                writer.write(json)
                writer.flush()
            }
        } ?: error("Unable to open output stream")
    }

    fun readFromUri(context: Context, uri: Uri): Result<LoadWageBackup> = runCatching {
        val content = context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
                reader.readText()
            }
        } ?: error("Unable to open selected backup file")
        deserialize(content).getOrThrow()
    }
}
