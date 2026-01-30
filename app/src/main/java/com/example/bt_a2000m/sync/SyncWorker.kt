package com.example.bt_a2000m.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bt_a2000m.data.db.AppDatabase

class SyncWorker(appContext: Context, workerParams: WorkerParameters) :
    CoroutineWorker(appContext, workerParams) {

    private val scanPairDao = AppDatabase.get(appContext).scanPairDao()

    override suspend fun doWork(): Result {
        Log.d("SyncWorker", "Worker starting...")

        val unsyncedPairs = scanPairDao.getUnsyncedPairs()
        if (unsyncedPairs.isEmpty()) {
            Log.d("SyncWorker", "No new data to sync. Work finished.")
            return Result.success()
        }

        Log.d("SyncWorker", "Found ${unsyncedPairs.size} pairs to sync.")

        return try {
            SupabaseApi.sendScanPairs(unsyncedPairs)
            
            // If the API call succeeds, mark them as synced in the local DB
            val idsToUpdate = unsyncedPairs.map { it.id }
            scanPairDao.markAsSynced(idsToUpdate)
            
            Log.d("SyncWorker", "Successfully synced ${unsyncedPairs.size} pairs.")
            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed", e)
            // We can optionally mark specific items as failed if the API supports it
            // For now, we just retry the whole batch later.
            Result.retry()
        }
    }
}
