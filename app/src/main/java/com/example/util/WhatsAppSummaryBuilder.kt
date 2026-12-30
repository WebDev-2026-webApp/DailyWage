package com.example.util

import android.content.Intent
import com.example.data.SlabWageEntry
import com.example.data.TonWageEntry
import com.example.data.WageEntry

data class CombinedSummary(
    val totalEntries: Int,
    val sqFtCount: Int,
    val sqFtTotal: Double,
    val tonCount: Int,
    val tonTotal: Double,
    val slabCount: Int,
    val slabTotal: Double,
    val grandTotal: Double,
    val paidTotal: Double,
    val pendingTotal: Double,
    val paidEntries: Int,
    val pendingEntries: Int,
)

object WhatsAppSummaryBuilder {
    fun buildCombinedSummary(
        sqFtEntries: List<WageEntry>,
        tonEntries: List<TonWageEntry>,
        slabEntries: List<SlabWageEntry>,
    ): CombinedSummary {
        val sqFtTotal = sqFtEntries.sumOf { it.totalAmount }
        val tonTotal = tonEntries.sumOf { it.totalAmount }
        val slabTotal = slabEntries.sumOf { it.totalAmount }

        val paidTotal = sqFtEntries.filter { it.isPaid }.sumOf { it.totalAmount } +
            tonEntries.filter { it.isPaid }.sumOf { it.totalAmount } +
            slabEntries.filter { it.isPaid }.sumOf { it.totalAmount }

        val paidEntries = sqFtEntries.count { it.isPaid } +
            tonEntries.count { it.isPaid } +
            slabEntries.count { it.isPaid }

        val totalEntries = sqFtEntries.size + tonEntries.size + slabEntries.size
        val grandTotal = sqFtTotal + tonTotal + slabTotal

        return CombinedSummary(
            totalEntries = totalEntries,
            sqFtCount = sqFtEntries.size,
            sqFtTotal = sqFtTotal,
            tonCount = tonEntries.size,
            tonTotal = tonTotal,
            slabCount = slabEntries.size,
            slabTotal = slabTotal,
            grandTotal = grandTotal,
            paidTotal = paidTotal,
            pendingTotal = (grandTotal - paidTotal).coerceAtLeast(0.0),
            paidEntries = paidEntries,
            pendingEntries = totalEntries - paidEntries,
        )
    }

    fun formatShareText(summary: CombinedSummary, dateLabel: String = DateHelper.todayIso()): String {
        val sb = StringBuilder()
        sb.appendLine("LoadWage Summary ($dateLabel)")
        sb.appendLine("------------------------")
        sb.appendLine(
            "Sq.ft Wise: ${summary.sqFtCount} ${entryWord(summary.sqFtCount)} | ${CurrencyFormatter.formatInr(summary.sqFtTotal)}",
        )
        sb.appendLine(
            "Ton Wise: ${summary.tonCount} ${entryWord(summary.tonCount)} | ${CurrencyFormatter.formatInr(summary.tonTotal)}",
        )
        sb.appendLine(
            "Slab / Italian: ${summary.slabCount} ${entryWord(summary.slabCount)} | ${CurrencyFormatter.formatInr(summary.slabTotal)}",
        )
        sb.appendLine("------------------------")
        sb.appendLine("Grand Total: ${CurrencyFormatter.formatInr(summary.grandTotal)} (${summary.totalEntries} ${entryWord(summary.totalEntries)})")
        sb.appendLine("Paid: ${CurrencyFormatter.formatInr(summary.paidTotal)} (${summary.paidEntries})")
        sb.appendLine("Pending: ${CurrencyFormatter.formatInr(summary.pendingTotal)} (${summary.pendingEntries})")
        return sb.toString().trimEnd()
    }

    fun createShareIntent(summary: CombinedSummary): Intent {
        val text = formatShareText(summary)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "LoadWage Summary (${DateHelper.todayIso()})")
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    private fun entryWord(count: Int): String = if (count == 1) "entry" else "entries"
}
