package com.example.bt_a2000m

import android.app.Application

/**
 * Custom Application class.
 * We keep it for the manifest declaration, but the periodic sync setup is removed.
 * The sync will now be triggered from the ViewModel.
 */
class MainApplication : Application() {
    // The onCreate method is kept for potential future initializations,
    // but it is currently empty.
    override fun onCreate() {
        super.onCreate()
    }
}
