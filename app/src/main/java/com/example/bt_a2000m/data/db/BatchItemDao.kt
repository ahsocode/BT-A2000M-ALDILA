package com.example.bt_a2000m.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface BatchItemDao {

    @Query("SELECT * FROM batch_items WHERE batchId = :batchId AND code = :code LIMIT 1")
    suspend fun findByCode(batchId: Long, code: String): BatchItem?

    @Insert
    suspend fun insert(item: BatchItem): Long

    @Update
    suspend fun update(item: BatchItem)

    @Transaction
    suspend fun upsertIncrement(
        batchId: Long,
        code: String,
        now: Long = System.currentTimeMillis()
    ) {
        val existingItem = findByCode(batchId, code)
        if (existingItem != null) {
            // Update existing item
            update(existingItem.copy(qty = existingItem.qty + 1, lastTs = now))
        } else {
            // Insert new item
            insert(
                BatchItem(
                    batchId = batchId,
                    code = code,
                    qty = 1,
                    lastTs = now
                )
            )
        }
    }

    @Query("SELECT * FROM batch_items WHERE batchId = :batchId ORDER BY lastTs DESC")
    suspend fun listByBatch(batchId: Long): List<BatchItem>

    @Query("SELECT COALESCE(SUM(qty), 0) FROM batch_items WHERE batchId = :batchId")
    suspend fun sumQty(batchId: Long): Int

    @Query("SELECT COUNT(*) FROM batch_items WHERE batchId = :batchId")
    suspend fun countUnique(batchId: Long): Int

    @Query("""
        UPDATE batch_items
        SET productName = :name,
            productInfo = :info,
            productUnit = :unit
        WHERE id = :itemId
    """)
    suspend fun updateProductFields(
        itemId: Long,
        name: String?,
        info: String?,
        unit: String?
    )

    @Query("""
        UPDATE batch_items
        SET synced = 1,
            remoteBatchId = :remoteBatchId
        WHERE batchId = :batchId
    """)
    suspend fun markSyncedByBatch(batchId: Long, remoteBatchId: String)

    @Query("SELECT * FROM batch_items WHERE batchId = :batchId AND synced = 0 ORDER BY lastTs DESC")
    suspend fun listUnsyncedByBatch(batchId: Long): List<BatchItem>
}
