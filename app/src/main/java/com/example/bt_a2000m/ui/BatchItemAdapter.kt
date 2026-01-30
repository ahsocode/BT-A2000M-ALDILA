package com.example.bt_a2000m.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.bt_a2000m.R
import com.example.bt_a2000m.data.db.BatchItem

class BatchItemAdapter : ListAdapter<BatchItem, BatchItemAdapter.VH>(Diff) {

    object Diff : DiffUtil.ItemCallback<BatchItem>() {
        override fun areItemsTheSame(oldItem: BatchItem, newItem: BatchItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: BatchItem, newItem: BatchItem) = oldItem == newItem
    }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtCode: TextView = itemView.findViewById(R.id.txtCode)
        val txtQty: TextView = itemView.findViewById(R.id.txtQty)
        val txtName: TextView = itemView.findViewById(R.id.txtName)
        val txtInfo: TextView = itemView.findViewById(R.id.txtInfo)
        val txtUnit: TextView = itemView.findViewById(R.id.txtUnit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_batch_item, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)

        holder.txtCode.text = item.code
        holder.txtQty.text = "x${item.qty}"

        holder.txtName.text = item.productName?.takeIf { it.isNotBlank() } ?: "Tên SP: (chưa set)"
        holder.txtInfo.text = item.productInfo?.takeIf { it.isNotBlank() } ?: "Info: (chưa set)"
        holder.txtUnit.text = item.productUnit?.takeIf { it.isNotBlank() } ?: "Định lượng: (chưa set)"
    }
}
