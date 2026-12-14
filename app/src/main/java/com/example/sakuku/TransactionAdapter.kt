package com.example.sakuku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TransactionItem(
    val id: String,
    val title: String,
    val amount: Long,
    val type: String,
    val date: Long
)

class TransactionAdapter(
    private var items: List<TransactionItem>,
    private val onClick: (TransactionItem) -> Unit,
    private val onLongClick: (TransactionItem) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val title: TextView =
            view.findViewById(R.id.tvTransactionTitle)

        val type: TextView =
            view.findViewById(R.id.tvTransactionType)

        val amount: TextView =
            view.findViewById(R.id.tvTransactionAmount)

        val date: TextView =
            view.findViewById(R.id.tvTransactionDate)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TransactionViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)

        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TransactionViewHolder,
        position: Int
    ) {
        val item = items[position]

        val formatter = NumberFormat.getCurrencyInstance(
            Locale("id", "ID")
        )

        val dateFormat = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale("id", "ID")
        )

        holder.title.text = item.title
        holder.type.text = item.type
        holder.amount.text = formatter.format(item.amount)

        holder.date.text = dateFormat.format(Date(item.date))

        if (item.type == "Pemasukan") {
            holder.amount.setTextColor(
                android.graphics.Color.parseColor("#16845B")
            )
            holder.type.setTextColor(
                android.graphics.Color.parseColor("#16845B")
            )
        } else {
            holder.amount.setTextColor(
                android.graphics.Color.parseColor("#C04C43")
            )
            holder.type.setTextColor(
                android.graphics.Color.parseColor("#C04C43")
            )
        }

        holder.itemView.setOnClickListener {
            onClick(item)
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(item)
            true
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<TransactionItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
