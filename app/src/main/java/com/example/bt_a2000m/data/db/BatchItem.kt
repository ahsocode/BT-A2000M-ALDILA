package com.example.bt_a2000m.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "batch_items",
    foreignKeys = [
        ForeignKey(
            entity = Batch::class,
            parentColumns = ["id"],
            childColumns = ["batchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["batchId"]),
        Index(value = ["batchId", "code"], unique = true)
    ]
)
data class BatchItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val batchId: Long,
    val code: String,
    val qty: Int = 0,
    val lastTs: Long = System.currentTimeMillis(),

    val productName: String? = null,
    val productInfo: String? = null,
    val productUnit: String? = null,

    val remoteBatchId: String? = null,
    val synced: Boolean = false
)
