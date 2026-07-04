package com.example.qbuv4p.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qbuv4p.data.Transaction
import com.example.qbuv4p.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter : ListAdapter<Transaction, TransactionAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {
        private val dateFormat = SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault())

        fun bind(transaction: Transaction) {
            binding.tvPayerName.text = transaction.payerName ?: "Unknown Payer"
            binding.tvAmount.text = "₹${String.format("%.2f", transaction.amount)}"
            binding.tvSourceApp.text = getFriendlyAppName(transaction.sourceApp)
            binding.tvTimestamp.text = dateFormat.format(Date(transaction.timestamp))
        }

        private fun getFriendlyAppName(packageName: String?): String {
            return when (packageName) {
                "com.google.android.apps.nbu.paisa.user" -> "Google Pay"
                "com.phonepe.app" -> "PhonePe"
                "net.one97.paytm" -> "Paytm"
                else -> packageName ?: "Unknown App"
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
}
