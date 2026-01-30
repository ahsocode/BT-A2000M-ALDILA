package com.example.bt_a2000m.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bt_a2000m.R
import com.example.bt_a2000m.data.db.AppDatabase
import com.example.bt_a2000m.data.db.ScanPair
import com.example.bt_a2000m.data.db.ScanPairDao
import com.example.bt_a2000m.sync.SyncWorker
import com.example.bt_a2000m.util.NetworkMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ScanViewModel(private val app: Application) : AndroidViewModel(app) {

    private val scanPairDao: ScanPairDao = AppDatabase.get(app).scanPairDao()
    private val workManager = WorkManager.getInstance(app)
    private val networkMonitor = NetworkMonitor(app)

    private val _firstCode = MutableLiveData(app.getString(R.string.label_placeholder))
    val firstCode: LiveData<String> = _firstCode

    private val _secondCode = MutableLiveData(app.getString(R.string.label_placeholder))
    val secondCode: LiveData<String> = _secondCode

    private val _resultText = MutableLiveData("")
    val resultText: LiveData<String> = _resultText
    
    private val _internetStatusText = MutableLiveData("")
    val internetStatusText: LiveData<String> = _internetStatusText

    val allPairs: LiveData<List<ScanPair>> = scanPairDao.getAllPairs()

    private var currentFirstCode: String? = null
    
    init {
        networkMonitor.start()
        networkMonitor.isConnected.observeForever { isConnected ->
            val statusResId = if (isConnected) R.string.internet_connected else R.string.internet_disconnected
            _internetStatusText.postValue(app.getString(statusResId))
        }
    }

    fun processScannedCode(code: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (currentFirstCode == null) {
                currentFirstCode = code
                _firstCode.postValue(code)
                _secondCode.postValue(app.getString(R.string.label_placeholder))
                _resultText.postValue("")
            } else {
                val firstCode = currentFirstCode!!
                val isMatch = firstCode == code
                _secondCode.postValue(code)

                val resultStringId = if (isMatch) R.string.status_match else R.string.status_mismatch
                _resultText.postValue(app.getString(resultStringId))

                val newPair = ScanPair(
                    firstScanCode = firstCode,
                    secondScanCode = code,
                    isMatch = isMatch
                )
                scanPairDao.insert(newPair)
                forceSync() // Trigger sync after recording a pair

                delay(2000)
                resetForNextPair()
            }
        }
    }

    fun forceReset() {
        viewModelScope.launch(Dispatchers.IO) {
            resetForNextPair()
        }
    }
    
    /**
     * Triggers a one-time sync request.
     */
    fun forceSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniqueWork(
            "ImmediateSyncJob",
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            syncRequest
        )
    }

    private fun resetForNextPair() {
        currentFirstCode = null
        _firstCode.postValue(app.getString(R.string.label_placeholder))
        _secondCode.postValue(app.getString(R.string.label_placeholder))
        _resultText.postValue("")
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.stop()
    }
}
