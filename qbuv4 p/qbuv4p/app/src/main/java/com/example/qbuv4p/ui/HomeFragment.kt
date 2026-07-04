package com.example.qbuv4p.ui

import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.preference.PreferenceManager
import com.example.qbuv4p.R
import com.example.qbuv4p.databinding.FragmentHomeBinding
import com.example.qbuv4p.util.TTSManager
import com.example.qbuv4p.viewmodel.TransactionViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TransactionViewModel by viewModels()
    private var ttsManager: TTSManager? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        ttsManager = TTSManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.ivProfile.setOnClickListener {
            findNavController().navigate(R.id.profileFragment)
        }
        binding.btnToggleService.setOnClickListener {
            openNotificationAccessSettings()
        }
        binding.btnTestVoice.setOnClickListener {
            ttsManager?.speak("This is a test announcement from AWAJ SEWA.")
        }
        binding.btnMyQr.setOnClickListener {
            QrCodeFragment().show(parentFragmentManager, "QrCode")
        }
    }

    private fun observeViewModel() {
        viewModel.allTransactions.observe(viewLifecycleOwner) { transactions ->
            // Update stats
            binding.tvTodayCount.text = transactions.size.toString()
            val total = transactions.sumOf { it.amount }
            binding.tvTodayTotal.text = "₹${String.format("%.2f", total)}"
        }
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatus()
    }

    private fun updateServiceStatus() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        val username = prefs.getString("user_name", "")
        if (!username.isNullOrEmpty()) {
            binding.tvGreeting.text = "Hello, $username"
        } else {
            binding.tvGreeting.text = "Hello, Merchant"
        }

        if (isNotificationServiceEnabled()) {
            binding.tvStatus.text = "Active"
            binding.tvStatus.setTextColor(resources.getColor(R.color.payment_success, null))
            binding.btnToggleService.text = "Settings"
        } else {
            binding.tvStatus.text = "Inactive"
            binding.tvStatus.setTextColor(resources.getColor(R.color.payment_failed, null))
            binding.btnToggleService.text = "Enable Access"
        }
    }

    private fun isNotificationServiceEnabled(): Boolean {
        val pkgName = requireContext().packageName
        val flat = Settings.Secure.getString(requireContext().contentResolver, "enabled_notification_listeners")
        if (flat != null && flat.isNotEmpty()) {
            val names = flat.split(":".toRegex()).toTypedArray()
            for (name in names) {
                val cn = ComponentName.unflattenFromString(name)
                if (cn != null && cn.packageName == pkgName) {
                    return true
                }
            }
        }
        return false
    }

    private fun openNotificationAccessSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        ttsManager?.shutdown()
        _binding = null
    }
}
