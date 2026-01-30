package com.example.bt_a2000m.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.bt_a2000m.R

class HistoryFragment : Fragment(R.layout.fragment_history) {

    private val viewModel: ScanViewModel by activityViewModels()

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var recyclerView: RecyclerView
    private val scanPairAdapter = ScanPairAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayoutHistory)
        recyclerView = view.findViewById(R.id.rvHistory)
        
        setupRecyclerView()
        setupSwipeToRefresh()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = scanPairAdapter
    }

    private fun setupSwipeToRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            viewModel.forceSync()
            // In a real app, you might observe a LiveData from the ViewModel 
            // to know when the sync is finished, then hide the indicator.
            // For now, we'll just show a toast and hide it immediately.
            Toast.makeText(requireContext(), "Sync triggered!", Toast.LENGTH_SHORT).show()
            swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun observeViewModel() {
        viewModel.allPairs.observe(viewLifecycleOwner) { pairs ->
            pairs?.let { scanPairAdapter.submitList(it) }
        }
    }
}
