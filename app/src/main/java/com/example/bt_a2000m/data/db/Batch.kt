package com.example.bt_a2000m.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "batches",
    indices = [
        Index(value = ["status"]),
        Index(value = ["createdAt"]),
        Index(value = ["remoteId"])
    ]
)
data class Batch(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val localUuid: String,

    val status: String = "DRAFT", // DRAFT -> CLOSED -> SENT
    val createdAt: Long = System.currentTimeMillis(),
    val closedAt: Long? = null,

    val totalQty: Int = 0,
    val uniqueItems: Int = 0,

    val synced: Boolean = false,
    val remoteId: String? = null,
    val syncError: String? = null
)
