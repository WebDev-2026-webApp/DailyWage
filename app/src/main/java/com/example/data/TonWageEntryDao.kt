package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TonWageEntryDao {
    @Query("SELECT * FROM ton_wage_entries ORDER BY date DESC, createdAt DESC, id DESC")
    fun getAllEntries(): Flow<List<TonWageEntry>>

    @Query("SELECT * FROM ton_wage_entries ORDER BY date DESC, createdAt DESC, id DESC")
    suspend fun getAllEntriesSnapshot(): List<TonWageEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: TonWageEntry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<TonWageEntry>)

    @Update
    suspend fun updateEntry(entry: TonWageEntry)

    @Query("UPDATE ton_wage_entries SET isPaid = :isPaid WHERE id = :id")
    suspend fun setPaidStatus(id: Long, isPaid: Boolean)

    @Query("DELETE FROM ton_wage_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("DELETE FROM ton_wage_entries")
    suspend fun deleteAll()
}
