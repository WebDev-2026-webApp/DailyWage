package com.example.data

import kotlinx.coroutines.flow.Flow

class TonWageRepository(private val dao: TonWageEntryDao) {
    val allEntries: Flow<List<TonWageEntry>> = dao.getAllEntries()

    suspend fun getSnapshot(): List<TonWageEntry> = dao.getAllEntriesSnapshot()

    suspend fun saveEntry(entry: TonWageEntry): Long = dao.insertEntry(entry)

    suspend fun updateEntry(entry: TonWageEntry) = dao.updateEntry(entry)

    suspend fun setPaidStatus(id: Long, isPaid: Boolean) = dao.setPaidStatus(id, isPaid)

    suspend fun deleteEntry(id: Long) = dao.deleteEntryById(id)

    suspend fun insertAll(entries: List<TonWageEntry>) = dao.insertAll(entries)

    suspend fun clearAll() = dao.deleteAll()
}
