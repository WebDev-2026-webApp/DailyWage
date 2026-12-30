package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WageEntryDao {
    @Query("SELECT * FROM wage_entries ORDER BY date DESC, createdAt DESC, id DESC")
    fun getAllEntries(): Flow<List<WageEntry>>

    @Query("SELECT * FROM wage_entries ORDER BY date DESC, createdAt DESC, id DESC")
    suspend fun getAllEntriesSnapshot(): List<WageEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: WageEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<WageEntry>)

    @Update
    suspend fun updateEntry(entry: WageEntry)

    @Query("UPDATE wage_entries SET isPaid = :isPaid WHERE id = :id")
    suspend fun setPaidStatus(id: Long, isPaid: Boolean)

    @Query("DELETE FROM wage_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("DELETE FROM wage_entries")
    suspend fun deleteAll()
}
