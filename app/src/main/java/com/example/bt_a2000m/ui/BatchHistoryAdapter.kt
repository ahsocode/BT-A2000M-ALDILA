package com.example.bt_a2000m.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.bt_a2000m.R
import com.example.bt_a2000m.data.db.Batch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BatchHistoryAdapter(
    private val onClick: (Batch) -> Unit
) : RecyclerView.Adapter<BatchHistoryAdapter.VH>() {

    private val items = mutableListOf<Batch>()

    fun submit(list: List<Batch>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.row_batch, parent, false)
        return VH(v, onClick)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    class VH(itemView: View, private val onClick: (Batch) -> Unit) : RecyclerView.ViewHolder(itemView) {
        private val txtTitle: TextView = itemView.findViewById(R.id.txtBatchTitle)
        private val txtSub: TextView = itemView.findViewById(R.id.txtBatchSub)
        private val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        fun bind(b: Batch) {
            // b.id có thể là Long hoặc String — bạn dùng toString() cho chắc
            txtTitle.text = "Batch ${b.id.toString().take(8)} • ${b.status} • synced=${b.synced}"

            val created = df.format(Date(b.createdAt))
            val closed = b.closedAt?.let { df.format(Date(it)) } ?: "-"

            txtSub.text = "Created: $created • Closed: $closed • Unique=${b.uniqueItems} • Total=${b.totalQty}"

            itemView.setOnClickListener { onClick(b) }
        }
    }
}
