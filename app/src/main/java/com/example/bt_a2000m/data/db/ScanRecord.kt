package com.example.bt_a2000m.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "scan_records",
    indices = [
        Index(value = ["ts"]),
        Index(value = ["synced"])
    ]
)
data class ScanRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String,
    val symbology: String? = null,
    val ts: Long = System.currentTimeMillis(),
    val synced: Boolean = false,
    val syncError: String? = null
)
