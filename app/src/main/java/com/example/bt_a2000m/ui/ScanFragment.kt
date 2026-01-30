package com.example.bt_a2000m.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.bt_a2000m.R

class ScanFragment : Fragment(R.layout.fragment_scan) {

    private val viewModel: ScanViewModel by activityViewModels()

    private lateinit var rootLayout: FrameLayout
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var txtFirstCode: TextView
    private lateinit var txtSecondCode: TextView
    private lateinit var txtResult: TextView
    private lateinit var txtInternetStatus: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rootLayout = view.findViewById(R.id.rootLayout)
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout)
        txtFirstCode = view.findViewById(R.id.txtFirstCode)
        txtSecondCode = view.findViewById(R.id.txtSecondCode)
        txtResult = view.findViewById(R.id.txtResult)
        txtInternetStatus = view.findViewById(R.id.txtInternetStatus)

        setupSwipeToRefresh()
        observeViewModel()
    }

    private fun setupSwipeToRefresh() {
        swipeRefreshLayout.setOnRefreshListener {
            viewModel.forceReset()
            swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun observeViewModel() {
        viewModel.firstCode.observe(viewLifecycleOwner) {
            txtFirstCode.text = it
        }

        viewModel.secondCode.observe(viewLifecycleOwner) {
            txtSecondCode.text = it
        }

        viewModel.resultText.observe(viewLifecycleOwner) { result ->
            txtResult.text = result
            when (result) {
                getString(R.string.status_match) -> {
                    txtResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                }
                getString(R.string.status_mismatch) -> {
                    txtResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))
                }
                else -> {
                    txtResult.setTextColor(Color.BLACK)
                }
            }
        }

        viewModel.internetStatusText.observe(viewLifecycleOwner) { status ->
            txtInternetStatus.text = status
            if (status == getString(R.string.internet_connected)) {
                txtInternetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                rootLayout.setBackgroundResource(R.drawable.bg_border_green)
            } else {
                txtInternetStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))
                rootLayout.setBackgroundResource(R.drawable.bg_border_red)
            }
        }
    }
}
