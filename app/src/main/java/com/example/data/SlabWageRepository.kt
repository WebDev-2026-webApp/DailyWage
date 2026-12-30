package com.example.data

import kotlinx.coroutines.flow.Flow

class SlabWageRepository(private val dao: SlabWageEntryDao) {
    val allEntries: Flow<List<SlabWageEntry>> = dao.getAllEntries()

    suspend fun getSnapshot(): List<SlabWageEntry> = dao.getAllEntriesSnapshot()

    suspend fun saveEntry(entry: SlabWageEntry): Long = dao.insertEntry(entry)

    suspend fun updateEntry(entry: SlabWageEntry) = dao.updateEntry(entry)

    suspend fun setPaidStatus(id: Long, isPaid: Boolean) = dao.setPaidStatus(id, isPaid)

    suspend fun deleteEntry(id: Long) = dao.deleteEntryById(id)

    suspend fun insertAll(entries: List<SlabWageEntry>) = dao.insertAll(entries)

    suspend fun clearAll() = dao.deleteAll()
}
