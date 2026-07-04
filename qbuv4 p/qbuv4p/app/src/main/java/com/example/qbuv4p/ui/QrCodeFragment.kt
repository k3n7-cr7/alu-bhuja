package com.example.qbuv4p.ui

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.preference.PreferenceManager
import com.example.qbuv4p.databinding.FragmentQrCodeBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.io.File
import java.io.FileOutputStream

class QrCodeFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentQrCodeBinding? = null
    private val binding get() = _binding!!

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { saveAndShowImage(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQrCodeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            loadQrCode()
            setupListeners()
        } catch (e: Exception) {
            Log.e("QrCodeFragment", "Error in onViewCreated", e)
            Toast.makeText(requireContext(), "Error loading QR section", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupListeners() {
        binding.btnUpload.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnDelete.setOnClickListener {
            deleteQrCode()
        }
    }

    private fun loadQrCode() {
        val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
        val imagePath = prefs.getString("qr_code_path", null)

        if (imagePath != null) {
            val file = File(imagePath)
            if (file.exists()) {
                binding.ivQrCode.setImageURI(Uri.fromFile(file))
                binding.ivQrCode.visibility = View.VISIBLE
                binding.layoutEmpty.visibility = View.GONE
                binding.btnUpload.text = "Change QR Code"
                binding.btnDelete.visibility = View.VISIBLE
            } else {
                showEmptyState()
            }
        } else {
            showEmptyState()
        }
    }

    private fun showEmptyState() {
        binding.ivQrCode.visibility = View.GONE
        binding.layoutEmpty.visibility = View.VISIBLE
        binding.btnUpload.text = "Upload QR Code"
        binding.btnDelete.visibility = View.GONE
    }

    private fun saveAndShowImage(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val file = File(requireContext().filesDir, "merchant_qr.png")
            val outputStream = FileOutputStream(file)
            
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }

            PreferenceManager.getDefaultSharedPreferences(requireContext())
                .edit()
                .putString("qr_code_path", file.absolutePath)
                .apply()

            loadQrCode()
            Toast.makeText(requireContext(), "QR Code Updated!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("QrCodeFragment", "Failed to save image", e)
            Toast.makeText(requireContext(), "Failed to save image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteQrCode() {
        try {
            val prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())
            val imagePath = prefs.getString("qr_code_path", null)
            
            imagePath?.let { File(it).delete() }
            
            prefs.edit().remove("qr_code_path").apply()
            showEmptyState()
            Toast.makeText(requireContext(), "QR Code Deleted", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e("QrCodeFragment", "Failed to delete QR code", e)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
