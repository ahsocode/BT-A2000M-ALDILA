package com.example.bt_a2000m.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bt_a2000m.R
import com.example.bt_a2000m.data.db.ScanPair
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScanPairAdapter : ListAdapter<ScanPair, ScanPairAdapter.ViewHolder>(ScanPairDiffCallback()) {

    private val timeFormat = SimpleDateFormat("HH:mm:ss dd/MM", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_scan_pair, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, timeFormat)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val txtFirstCode: TextView = itemView.findViewById(R.id.txtFirstCode)
        private val txtSecondCode: TextView = itemView.findViewById(R.id.txtSecondCode)
        private val txtResult: TextView = itemView.findViewById(R.id.txtResult)
        private val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        private val txtTimestamp: TextView = itemView.findViewById(R.id.txtTimestamp)
        
        private val context = itemView.context

        fun bind(item: ScanPair, timeFormat: SimpleDateFormat) {
            txtFirstCode.text = item.firstScanCode
            txtSecondCode.text = item.secondScanCode
            txtTimestamp.text = timeFormat.format(Date(item.createdAt))

            if (item.isMatch) {
                txtResult.text = context.getString(R.string.status_match)
                txtResult.setTextColor(ContextCompat.getColor(context, R.color.green))
            } else {
                txtResult.text = context.getString(R.string.status_mismatch)
                txtResult.setTextColor(ContextCompat.getColor(context, R.color.red))
            }

            if (item.synced) {
                txtStatus.text = context.getString(R.string.sync_status_synced)
                txtStatus.setTextColor(Color.GRAY)
            } else {
                txtStatus.text = context.getString(R.string.sync_status_pending)
                txtStatus.setTextColor(ContextCompat.getColor(context, R.color.blue))
            }
        }
    }
}

class ScanPairDiffCallback : DiffUtil.ItemCallback<ScanPair>() {
    override fun areItemsTheSame(oldItem: ScanPair, newItem: ScanPair): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: ScanPair, newItem: ScanPair): Boolean {
        return oldItem == newItem
    }
}
