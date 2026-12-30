package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.WageEntry
import java.io.File
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

object CsvExporter {
    fun buildCsvContent(entries: List<WageEntry>): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel properly renders the ₹ (INR) symbol
        sb.append('\uFEFF')

        val headers = listOf(
            "Date (YYYY-MM-DD)",
            "Driver Name",
            "Sq.ft",
            "Loading Place",
            "Shop Name",
            "Unloading Place",
            "Rate (₹/sq.ft)",
            "Total (₹)",
            "No. of People",
            "Per Person (₹)",
            "Status",
        )
        sb.append(headers.joinToString(",") { escapeCsvCell(it) }).append("\r\n")

        var totalSqFt = 0.0
        var totalAmount = 0.0

        entries.forEach { entry ->
            totalSqFt += entry.sqFt
            totalAmount += entry.totalAmount
            val row = listOf(
                entry.date,
                entry.driverName,
                CurrencyFormatter.formatPlainDecimal(entry.sqFt),
                entry.loadingPlace,
                entry.shopName,
                entry.unloadingPlace,
                entry.ratePerSqFt.toString(),
                CurrencyFormatter.formatPlainDecimal(entry.totalAmount),
                entry.numberOfPeople.toString(),
                CurrencyFormatter.formatPlainDecimal(entry.perPersonWage),
                if (entry.isPaid) "Paid" else "Pending",
            )
            sb.append(row.joinToString(",") { escapeCsvCell(it) }).append("\r\n")
        }

        // Totals footer row for convenience inside Excel
        val footer = listOf(
            "TOTAL (${entries.size} entries)",
            "",
            CurrencyFormatter.formatPlainDecimal(totalSqFt),
            "",
            "",
            "",
            "",
            CurrencyFormatter.formatPlainDecimal(totalAmount),
            "",
            "",
            "",
        )
        sb.append(footer.joinToString(",") { escapeCsvCell(it) }).append("\r\n")

        return sb.toString()
    }

    private fun escapeCsvCell(raw: String): String {
        val sanitized = if (raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$raw"
        } else {
            raw
        }
        val escaped = sanitized.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun suggestedFileName(filterTag: String): String {
        val cleanTag = filterTag
            .lowercase()
            .replace(Regex("[^a-z0-9_-]+"), "_")
            .trim('_')
            .ifEmpty { "all" }
        return "loadwage_${cleanTag}_${DateHelper.todayIso()}.csv"
    }

    fun writeCsvToUri(context: Context, uri: Uri, entries: List<WageEntry>): Result<Unit> {
        return runCatching {
            val csv = buildCsvContent(entries)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                    writer.write(csv)
                    writer.flush()
                }
            } ?: error("Unable to open output stream for selected file")
        }
    }

    fun createShareIntent(
        context: Context,
        entries: List<WageEntry>,
        filterTag: String,
    ): Result<Intent> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            // Keep cache tidy by removing stale exports older than 1 hour
            val cutoff = System.currentTimeMillis() - 3_600_000L
            exportDir.listFiles()?.forEach { file ->
                if (file.lastModified() < cutoff) file.delete()
            }

            val csvFile = File(exportDir, suggestedFileName(filterTag))
            csvFile.writeText(buildCsvContent(entries), StandardCharsets.UTF_8)

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile,
            )

            Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "LoadWage Sheet ($filterTag)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    fun buildTonCsvContent(entries: List<com.example.data.TonWageEntry>): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel properly renders the ₹ (INR) symbol
        sb.append('\uFEFF')

        val headers = listOf(
            "Date (YYYY-MM-DD)",
            "Driver Name",
            "Tons",
            "Rate/Ton (₹)",
            "Loading Place",
            "Shop Name",
            "Unloading Place",
            "Total (₹)",
            "No. of People",
            "Per Person (₹)",
            "Status",
        )
        sb.append(headers.joinToString(",") { escapeCsvCell(it) }).append("\r\n")

        var totalTons = 0.0
        var totalAmount = 0.0

        entries.forEach { entry ->
            totalTons += entry.tons
            totalAmount += entry.totalAmount
            val row = listOf(
                entry.date,
                entry.driverName,
                CurrencyFormatter.formatPlainDecimal(entry.tons),
                CurrencyFormatter.formatPlainDecimal(entry.ratePerTon),
                entry.loadingPlace,
                entry.shopName,
                entry.unloadingPlace,
                CurrencyFormatter.formatPlainDecimal(entry.totalAmount),
                entry.numberOfPeople.toString(),
                CurrencyFormatter.formatPlainDecimal(entry.perPersonWage),
                if (entry.isPaid) "Paid" else "Pending",
            )
            sb.append(row.joinToString(",") { escapeCsvCell(it) }).append("\r\n")
        }

        val footer = listOf(
            "TOTAL (${entries.size} entries)",
            "",
            CurrencyFormatter.formatPlainDecimal(totalTons),
            "",
            "",
            "",
            "",
            CurrencyFormatter.formatPlainDecimal(totalAmount),
            "",
            "",
            "",
        )
        sb.append(footer.joinToString(",") { escapeCsvCell(it) }).append("\r\n")

        return sb.toString()
    }

    fun suggestedTonFileName(filterTag: String): String {
        val cleanTag = filterTag
            .lowercase()
            .replace(Regex("[^a-z0-9_-]+"), "_")
            .trim('_')
            .ifEmpty { "all" }
        return "loadwage_tonwise_${cleanTag}_${DateHelper.todayIso()}.csv"
    }

    fun writeTonCsvToUri(
        context: Context,
        uri: Uri,
        entries: List<com.example.data.TonWageEntry>,
    ): Result<Unit> {
        return runCatching {
            val csv = buildTonCsvContent(entries)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                    writer.write(csv)
                    writer.flush()
                }
            } ?: error("Unable to open output stream for selected file")
        }
    }

    fun createTonShareIntent(
        context: Context,
        entries: List<com.example.data.TonWageEntry>,
        filterTag: String,
    ): Result<Intent> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val cutoff = System.currentTimeMillis() - 3_600_000L
            exportDir.listFiles()?.forEach { file ->
                if (file.lastModified() < cutoff) file.delete()
            }

            val csvFile = File(exportDir, suggestedTonFileName(filterTag))
            csvFile.writeText(buildTonCsvContent(entries), StandardCharsets.UTF_8)

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile,
            )

            Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "LoadWage Ton-Wise Sheet ($filterTag)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }

    fun buildSlabCsvContent(entries: List<com.example.data.SlabWageEntry>): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel properly renders the ₹ (INR) symbol
        sb.append('\uFEFF')

        val headers = listOf(
            "Date (YYYY-MM-DD)",
            "Driver Name",
            "Material",
            "W × H (Unit)",
            "Slabs",
            "Total Sq.ft",
            "Rate (Mode)",
            "Loading Place",
            "Shop Name",
            "Unloading Place",
            "Total (₹)",
            "No. of People",
            "Per Person (₹)",
            "Status",
        )
        sb.append(headers.joinToString(",") { escapeCsvCell(it) }).append("\r\n")

        var totalSlabs = 0
        var totalSqFt = 0.0
        var totalAmount = 0.0

        entries.forEach { entry ->
            totalSlabs += entry.slabCount
            totalSqFt += entry.totalSqFt
            totalAmount += entry.totalAmount
            val dimLabel = "${CurrencyFormatter.formatPlainDecimal(entry.width)} × ${CurrencyFormatter.formatPlainDecimal(entry.height)} ${entry.unit}"
            val modeLabel = if (entry.rateMode == SlabRateMode.PER_SLAB.code) "/slab" else "/sq.ft"
            val rateLabel = "₹${CurrencyFormatter.formatPlainDecimal(entry.manualRate)} $modeLabel"

            val row = listOf(
                entry.date,
                entry.driverName,
                entry.materialName,
                dimLabel,
                entry.slabCount.toString(),
                CurrencyFormatter.formatPlainDecimal(entry.totalSqFt),
                rateLabel,
                entry.loadingPlace,
                entry.shopName,
                entry.unloadingPlace,
                CurrencyFormatter.formatPlainDecimal(entry.totalAmount),
                entry.numberOfPeople.toString(),
                CurrencyFormatter.formatPlainDecimal(entry.perPersonWage),
                if (entry.isPaid) "Paid" else "Pending",
            )
            sb.append(row.joinToString(",") { escapeCsvCell(it) }).append("\r\n")
        }

        val footer = listOf(
            "TOTAL (${entries.size} entries)",
            "",
            "",
            "",
            totalSlabs.toString(),
            CurrencyFormatter.formatPlainDecimal(totalSqFt),
            "",
            "",
            "",
            "",
            CurrencyFormatter.formatPlainDecimal(totalAmount),
            "",
            "",
            "",
        )
        sb.append(footer.joinToString(",") { escapeCsvCell(it) }).append("\r\n")

        return sb.toString()
    }

    fun suggestedSlabFileName(filterTag: String): String {
        val cleanTag = filterTag
            .lowercase()
            .replace(Regex("[^a-z0-9_-]+"), "_")
            .trim('_')
            .ifEmpty { "all" }
        return "loadwage_slab_italian_${cleanTag}_${DateHelper.todayIso()}.csv"
    }

    fun writeSlabCsvToUri(
        context: Context,
        uri: Uri,
        entries: List<com.example.data.SlabWageEntry>,
    ): Result<Unit> {
        return runCatching {
            val csv = buildSlabCsvContent(entries)
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                    writer.write(csv)
                    writer.flush()
                }
            } ?: error("Unable to open output stream for selected file")
        }
    }

    fun createSlabShareIntent(
        context: Context,
        entries: List<com.example.data.SlabWageEntry>,
        filterTag: String,
    ): Result<Intent> {
        return runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val cutoff = System.currentTimeMillis() - 3_600_000L
            exportDir.listFiles()?.forEach { file ->
                if (file.lastModified() < cutoff) file.delete()
            }

            val csvFile = File(exportDir, suggestedSlabFileName(filterTag))
            csvFile.writeText(buildSlabCsvContent(entries), StandardCharsets.UTF_8)

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile,
            )

            Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "LoadWage Slab / Italian Sheet ($filterTag)")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }
}
