package com.example.bt_a2000m.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bt_a2000m.R
import com.example.bt_a2000m.data.db.ScanCount

class ScanCountAdapter : ListAdapter<ScanCount, ScanCountAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<ScanCount>() {
        override fun areItemsTheSame(oldItem: ScanCount, newItem: ScanCount) =
            oldItem.code == newItem.code

        override fun areContentsTheSame(oldItem: ScanCount, newItem: ScanCount) =
            oldItem == newItem
    }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtCode: TextView = itemView.findViewById(R.id.txtCode)
        val txtCount: TextView = itemView.findViewById(R.id.txtCount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_scan_count, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.txtCode.text = item.code
        holder.txtCount.text = "x${item.count}"
    }
}
