package com.example.qbuv4p.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.qbuv4p.adapter.BillingAdapter
import com.example.qbuv4p.data.Product
import com.example.qbuv4p.databinding.FragmentBillingBinding
import com.example.qbuv4p.util.PdfGenerator
import com.example.qbuv4p.viewmodel.ProductViewModel

class BillingFragment : Fragment() {

    private var _binding: FragmentBillingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProductViewModel by viewModels()
    private lateinit var adapter: BillingAdapter
    private var totalAmount: Double = 0.0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBillingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = BillingAdapter { product, qty ->
            calculateTotal()
        }
        binding.rvBillingItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBillingItems.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnManageInventory.setOnClickListener {
            // Since we are using ViewPager2, we can just switch to the Profile tab or a new Inventory screen
            // But let's just use the QrCode approach and show Inventory as a BottomSheet or similar
            InventoryFragment().show(parentFragmentManager, "Inventory")
        }

        binding.btnGeneratePdf.setOnClickListener {
            if (totalAmount > 0) {
                generatePdf()
            } else {
                Toast.makeText(requireContext(), "Add some items first!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.allProducts.observe(viewLifecycleOwner) { products ->
            adapter.submitList(products)
        }
    }

    private fun calculateTotal() {
        val quantities = adapter.getQuantities()
        totalAmount = 0.0
        adapter.currentList.forEach { product ->
            val qty = quantities[product.id] ?: 0
            totalAmount += product.price * qty
        }
        binding.tvTotalAmount.text = "₹${String.format("%.2f", totalAmount)}"
    }

    private fun generatePdf() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        val businessName = prefs.getString("business_name", "AWAJ SEWA STORE") ?: "AWAJ SEWA STORE"
        
        val quantities = adapter.getQuantities()
        val billedItems = adapter.currentList.filter { (quantities[it.id] ?: 0) > 0 }
            .map { it to (quantities[it.id] ?: 0) }

        PdfGenerator.generateBillPdf(requireContext(), businessName, billedItems, totalAmount)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
