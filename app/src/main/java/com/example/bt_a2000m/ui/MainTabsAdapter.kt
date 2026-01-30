package com.example.bt_a2000m.ui

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.bt_a2000m.R

class MainTabsAdapter(private val activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ScanFragment()
            else -> HistoryFragment()
        }
    }

    fun getTabTitle(position: Int): String {
        return when (position) {
            0 -> activity.getString(R.string.tab_scan)
            else -> activity.getString(R.string.tab_history)
        }
    }
}
