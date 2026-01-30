package com.example.bt_a2000m.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BatchDao {

    @Query("SELECT * FROM batches WHERE status = 'DRAFT' ORDER BY createdAt DESC LIMIT 1")
    suspend fun getCurrentDraft(): Batch?

    @Insert
    suspend fun insert(batch: Batch): Long

    @Query("""
        UPDATE batches
        SET status = 'CLOSED',
            closedAt = :closedAt,
            totalQty = :totalQty,
            uniqueItems = :uniqueItems
        WHERE id = :batchId
    """)
    suspend fun closeBatch(
        batchId: Long,
        totalQty: Int,
        uniqueItems: Int,
        closedAt: Long = System.currentTimeMillis()
    )

    @Query("""
        UPDATE batches
        SET synced = 1,
            status = 'SENT',
            remoteId = :remoteId,
            syncError = NULL
        WHERE id = :batchId
    """)
    suspend fun markSynced(batchId: Long, remoteId: String)

    @Query("""
        UPDATE batches
        SET synced = 0,
            syncError = :error
        WHERE id = :batchId
    """)
    suspend fun markSyncFailed(batchId: Long, error: String)

    @Query("SELECT * FROM batches WHERE id = :batchId LIMIT 1")
    suspend fun getById(batchId: Long): Batch?

    @Query("""
        SELECT * FROM batches
        WHERE status = 'SENT' AND synced = 1
        ORDER BY createdAt DESC
        LIMIT :limit
    """)
    suspend fun listSent(limit: Int = 200): List<Batch>
}
