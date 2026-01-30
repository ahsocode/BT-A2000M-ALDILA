package com.example.bt_a2000m

import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.bt_a2000m.ui.MainTabsAdapter
import com.example.bt_a2000m.ui.ScanViewModel
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.keyence.autoid.sdk.scan.DecodeResult
import com.keyence.autoid.sdk.scan.ScanManager

class MainActivity : AppCompatActivity() {

    private val viewModel: ScanViewModel by viewModels()
    private lateinit var scanManager: ScanManager

    // --- State for handling physical scan button --- //
    private var isScanning = false
    private var boundScanKeyCode: Int? = null
    // --------------------------------------------- //

    // Simple debounce logic
    private var lastSavedText: String? = null
    private var lastSavedAt: Long = 0L
    private val debounceWindowMs = 800L

    private val dataListener = ScanManager.DataListener { result: DecodeResult ->
        // This listener is called when the scanner successfully decodes a barcode
        val code = (result.data ?: "").trim()
        if (code.isEmpty()) {
            Log.w("SCAN", "Empty data, ignored.")
            return@DataListener
        }

        val now = System.currentTimeMillis()
        if ((lastSavedText == code) && (now - lastSavedAt <= debounceWindowMs)) {
            Log.d("SCAN", "Debounced duplicate scan: $code")
            return@DataListener
        }
        lastSavedText = code
        lastSavedAt = now

        Log.d("SCAN", "Received code: $code")
        viewModel.processScannedCode(code)

        // Stop scanning after a successful read
        stopScanning()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tabLayout: TabLayout = findViewById(R.id.tabLayout)
        val viewPager: ViewPager2 = findViewById(R.id.viewPager)
        val adapter = MainTabsAdapter(this)

        viewPager.adapter = adapter
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = adapter.getTabTitle(position)
        }.attach()

        scanManager = ScanManager.createScanManager(this)
        scanManager.addDataListener(dataListener)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        // Auto-bind the first pressed key (that is not a system key) as the scan trigger
        if (boundScanKeyCode == null && event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            if (!isLikelyNonScanKey(event.keyCode)) {
                boundScanKeyCode = event.keyCode
                Log.d("KEY", "Scan trigger key bound to keyCode: $boundScanKeyCode")
            }
        }

        // If the event is from the bound scan key, handle it
        if (event.keyCode == boundScanKeyCode) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> {
                    if (event.repeatCount == 0) startScanning()
                    return true // Consume the event
                }
                KeyEvent.ACTION_UP -> {
                    stopScanning()
                    return true // Consume the event
                }
            }
        }

        return super.dispatchKeyEvent(event)
    }

    private fun startScanning() {
        if (isScanning) return
        isScanning = true
        try {
            scanManager.startRead()
        } catch (e: Exception) {
            Log.e("SCAN", "Failed to start reader", e)
            isScanning = false
        }
    }

    private fun stopScanning() {
        if (!isScanning) return
        isScanning = false
        try {
            scanManager.stopRead()
        } catch (e: Exception) {
            Log.e("SCAN", "Failed to stop reader", e)
        }
    }
    
    private fun isLikelyNonScanKey(keyCode: Int): Boolean {
        return keyCode in listOf(
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_POWER,
            KeyEvent.KEYCODE_BACK,
            KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_APP_SWITCH
        )
    }

    override fun onPause() {
        super.onPause()
        // Safety net: ensure scanning is stopped if the app is paused
        stopScanning()
    }

    override fun onDestroy() {
        super.onDestroy()
        scanManager.removeDataListener(dataListener)
        scanManager.releaseScanManager()
    }
}
