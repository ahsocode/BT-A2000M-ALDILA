package com.example.bt_a2000m.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bt_a2000m.R
import com.example.bt_a2000m.data.db.BatchItem

class BatchDetailItemAdapter : RecyclerView.Adapter<BatchDetailItemAdapter.VH>() {

    private val items = mutableListOf<BatchItem>()

    fun submit(list: List<BatchItem>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.row_batch_item, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val txtCode: TextView = itemView.findViewById(R.id.txtCode)
        private val txtQty: TextView = itemView.findViewById(R.id.txtQty)
        private val txtExtra: TextView = itemView.findViewById(R.id.txtExtra)

        fun bind(it: BatchItem) {
            txtCode.text = it.code
            txtQty.text = "x${it.qty}"

            val parts = listOfNotNull(it.productName, it.productInfo, it.productUnit)
            txtExtra.text = if (parts.isEmpty()) "-" else parts.joinToString(" • ")
        }
    }
}
