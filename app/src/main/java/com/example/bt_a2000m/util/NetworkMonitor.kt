package com.example.bt_a2000m.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class NetworkMonitor(context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isConnected = MutableLiveData<Boolean>()
    val isConnected: LiveData<Boolean> = _isConnected

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            super.onAvailable(network)
            _isConnected.postValue(true)
        }

        override fun onLost(network: Network) {
            super.onLost(network)
            _isConnected.postValue(false)
        }
    }

    fun start() {
        // Get initial state
        val activeNetwork = connectivityManager.activeNetwork
        if (activeNetwork == null) {
            _isConnected.postValue(false)
        } else {
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            val connected = capabilities != null && 
                          (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || 
                           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || 
                           capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
            _isConnected.postValue(connected)
        }
        
        // Register for changes
        val networkRequest = NetworkRequest.Builder().build()
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
    }

    fun stop() {
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}
