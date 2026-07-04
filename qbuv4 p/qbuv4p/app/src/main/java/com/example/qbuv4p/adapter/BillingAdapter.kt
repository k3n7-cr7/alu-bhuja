package com.example.qbuv4p.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.qbuv4p.data.Product
import com.example.qbuv4p.databinding.ItemBillingProductBinding

class BillingAdapter(
    private val onQuantityChanged: (Product, Int) -> Unit
) : ListAdapter<Product, BillingAdapter.ViewHolder>(DiffCallback()) {

    private val quantities = mutableMapOf<Long, Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBillingProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getQuantities(): Map<Long, Int> = quantities

    inner class ViewHolder(private val binding: ItemBillingProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvProductName.text = product.name
            binding.tvProductPrice.text = "₹${String.format("%.2f", product.price)} each"
            
            val currentQty = quantities[product.id] ?: 0
            binding.tvQuantity.text = currentQty.toString()

            binding.btnPlus.setOnClickListener {
                val newQty = (quantities[product.id] ?: 0) + 1
                quantities[product.id] = newQty
                binding.tvQuantity.text = newQty.toString()
                onQuantityChanged(product, newQty)
            }

            binding.btnMinus.setOnClickListener {
                val current = quantities[product.id] ?: 0
                if (current > 0) {
                    val newQty = current - 1
                    quantities[product.id] = newQty
                    binding.tvQuantity.text = newQty.toString()
                    onQuantityChanged(product, newQty)
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean = oldItem == newItem
    }
}
