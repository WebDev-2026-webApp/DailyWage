package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SlabWageEntryDao {
    @Query("SELECT * FROM slab_wage_entries ORDER BY date DESC, createdAt DESC, id DESC")
    fun getAllEntries(): Flow<List<SlabWageEntry>>

    @Query("SELECT * FROM slab_wage_entries ORDER BY date DESC, createdAt DESC, id DESC")
    suspend fun getAllEntriesSnapshot(): List<SlabWageEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: SlabWageEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<SlabWageEntry>)

    @Update
    suspend fun updateEntry(entry: SlabWageEntry)

    @Query("UPDATE slab_wage_entries SET isPaid = :isPaid WHERE id = :id")
    suspend fun setPaidStatus(id: Long, isPaid: Boolean)

    @Query("DELETE FROM slab_wage_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("DELETE FROM slab_wage_entries")
    suspend fun deleteAll()
}
