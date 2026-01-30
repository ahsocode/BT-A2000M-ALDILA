package com.example.bt_a2000m.data.db

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ScanPairDao {

    @Insert
    suspend fun insert(scanPair: ScanPair)

    @Query("SELECT * FROM scan_pairs WHERE synced = 0 ORDER BY createdAt ASC")
    suspend fun getUnsyncedPairs(): List<ScanPair>

    @Query("UPDATE scan_pairs SET synced = 1, syncError = NULL WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)
    
    @Query("UPDATE scan_pairs SET syncError = :error WHERE id = :id")
    suspend fun markSyncFailed(id: Long, error: String)

    @Query("SELECT * FROM scan_pairs ORDER BY createdAt DESC")
    fun getAllPairs(): LiveData<List<ScanPair>>
}
