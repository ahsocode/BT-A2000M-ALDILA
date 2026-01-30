package com.example.bt_a2000m.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanRecordDao {

    @Insert
    suspend fun insert(record: ScanRecord): Long

    @Query("SELECT COUNT(*) FROM scan_records")
    suspend fun countAll(): Int

    @Query("""
        SELECT code AS code,
               COUNT(*) AS count,
               MAX(ts) AS lastTs
        FROM scan_records
        GROUP BY code
        ORDER BY lastTs DESC
    """)
    fun observeCounts(): Flow<List<ScanCount>>
}
