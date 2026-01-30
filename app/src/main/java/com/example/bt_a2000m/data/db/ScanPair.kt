package com.example.bt_a2000m.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_pairs")
data class ScanPair(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val firstScanCode: String,
    val secondScanCode: String,
    val isMatch: Boolean,

    val createdAt: Long = System.currentTimeMillis(),
    val synced: Boolean = false,
    val syncError: String? = null
)
