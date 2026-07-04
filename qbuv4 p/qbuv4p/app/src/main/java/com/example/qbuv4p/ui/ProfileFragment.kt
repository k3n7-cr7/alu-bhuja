package com.example.qbuv4p.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager
import com.example.qbuv4p.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadProfile()
        setupListeners()
    }

    private fun loadProfile() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        binding.etUsername.setText(prefs.getString("user_name", ""))
        binding.etBusinessName.setText(prefs.getString("business_name", ""))
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val businessName = binding.etBusinessName.text.toString().trim()

            val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
            prefs.edit().apply {
                putString("user_name", username)
                putString("business_name", businessName)
                apply()
            }

            Toast.makeText(requireContext(), "Profile Saved!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
