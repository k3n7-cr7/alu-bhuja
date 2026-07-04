package com.example.qbuv4p.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qbuv4p.adapter.InventoryAdapter
import com.example.qbuv4p.data.Product
import com.example.qbuv4p.databinding.FragmentInventoryBinding
import com.example.qbuv4p.viewmodel.ProductViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class InventoryFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductViewModel by viewModels()
    private lateinit var adapter: InventoryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = InventoryAdapter { product ->
            viewModel.delete(product)
            Toast.makeText(requireContext(), "${product.name} deleted", Toast.LENGTH_SHORT).show()
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProducts.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnAddProduct.setOnClickListener {
            val name = binding.etProductName.text.toString().trim()
            val priceStr = binding.etProductPrice.text.toString().trim()

            if (name.isNotEmpty() && priceStr.isNotEmpty()) {
                val price = priceStr.toDoubleOrNull() ?: 0.0
                viewModel.insert(Product(name = name, price = price))
                binding.etProductName.text?.clear()
                binding.etProductPrice.text?.clear()
                Toast.makeText(requireContext(), "Item added!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Please enter name and price", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
