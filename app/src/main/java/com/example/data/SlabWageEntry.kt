package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "slab_wage_entries")
data class SlabWageEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val driverName: String,
    val materialName: String,
    val width: Double,
    val height: Double,
    val unit: String, // "ft" or "in"
    val slabCount: Int,
    val areaPerSlabSqFt: Double,
    val totalSqFt: Double,
    val rateMode: String, // "PER_SQFT" or "PER_SLAB"
    val manualRate: Double,
    val loadingPlace: String,
    val shopName: String,
    val unloadingPlace: String,
    val totalAmount: Double,
    val numberOfPeople: Int,
    val perPersonWage: Double,
    val createdAt: Long = System.currentTimeMillis(),
    val isPaid: Boolean = false,
)
