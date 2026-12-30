package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wage_entries")
data class WageEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val driverName: String,
    val sqFt: Double,
    val loadingPlace: String,
    val shopName: String,
    val unloadingPlace: String,
    val ratePerSqFt: Int, // 1 or 2
    val totalAmount: Double,
    val numberOfPeople: Int,
    val perPersonWage: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val isPaid: Boolean = false,
)
