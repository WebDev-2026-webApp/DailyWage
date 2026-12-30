package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ton_wage_entries")
data class TonWageEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val driverName: String,
    val tons: Double,
    val ratePerTon: Double,
    val loadingPlace: String,
    val shopName: String,
    val unloadingPlace: String,
    val totalAmount: Double,
    val numberOfPeople: Int,
    val perPersonWage: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val isPaid: Boolean = false,
)
