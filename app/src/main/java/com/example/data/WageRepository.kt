package com.example.data

import kotlinx.coroutines.flow.Flow

class WageRepository(private val dao: WageEntryDao) {
    val allEntries: Flow<List<WageEntry>> = dao.getAllEntries()

    suspend fun getSnapshot(): List<WageEntry> = dao.getAllEntriesSnapshot()

    suspend fun saveEntry(entry: WageEntry): Long = dao.insertEntry(entry)

    suspend fun updateEntry(entry: WageEntry) = dao.updateEntry(entry)

    suspend fun setPaidStatus(id: Long, isPaid: Boolean) = dao.setPaidStatus(id, isPaid)

    suspend fun deleteEntry(id: Long) = dao.deleteEntryById(id)

    suspend fun insertAll(entries: List<WageEntry>) = dao.insertAll(entries)

    suspend fun clearAll() = dao.deleteAll()
}
