package com.example.project_prasetio.fragment

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.project_prasetio.LoginActivity
import com.example.project_prasetio.R
import com.example.project_prasetio.SharedPrefManager
import com.example.project_prasetio.database.AppDatabase
import com.example.project_prasetio.databinding.FragmentSettingsBottomSheetBinding
import com.example.project_prasetio.tutorial.TutorialActivity
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * SettingsBottomSheetDialogFragment — Mengimplementasikan Screen 4 Grand Design (Pengaturan Bottom Sheet)
 * - Tampilan preferensi (Ukuran teks)
 * - Zona bahaya: "Hapus semua data" yang memicu ALERT DIALOG konfirmasi logout
 * - Informasi versi, sumber referensi Kemenkes/PMI/BNPB, dan disclaimer
 */
class SettingsBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentSettingsBottomSheetBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefManager = SharedPrefManager(requireContext())

        // Tombol Close
        binding.btnCloseSheet.setOnClickListener {
            dismiss()
        }

        // Ukuran teks selector
        updateTextSizeSelection(prefManager.textSize)
        binding.btnTextSmall.setOnClickListener {
            applyTextSize(SharedPrefManager.TEXT_SIZE_SMALL, "Kecil")
        }
        binding.btnTextMedium.setOnClickListener {
            applyTextSize(SharedPrefManager.TEXT_SIZE_MEDIUM, "Sedang (Default)")
        }
        binding.btnTextLarge.setOnClickListener {
            applyTextSize(SharedPrefManager.TEXT_SIZE_LARGE, "Besar")
        }

        // Buka TutorialActivity Onboarding (Pertemuan 9)
        binding.btnOpenTutorial.setOnClickListener {
            dismiss()
            val intent = Intent(requireContext(), TutorialActivity::class.java).apply {
                putExtra(TutorialActivity.EXTRA_FROM_SETTINGS, true)
            }
            startActivity(intent)
        }

        // Tombol Hapus Semua Data -> Tampilkan ALERT DIALOG saat logout
        binding.btnDeleteAllData.setOnClickListener {
            showLogoutAlertDialog()
        }
    }

    private fun applyTextSize(sizeKey: String, label: String) {
        if (prefManager.textSize == sizeKey) return
        prefManager.textSize = sizeKey
        updateTextSizeSelection(sizeKey)
        Toast.makeText(requireContext(), "Ukuran teks: $label", Toast.LENGTH_SHORT).show()
        requireActivity().recreate()
    }

    private fun updateTextSizeSelection(selectedSize: String) {
        val activeColor = ContextCompat.getColor(requireContext(), R.color.white)
        val inactiveColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)

        val options = listOf(
            SharedPrefManager.TEXT_SIZE_SMALL to binding.btnTextSmall,
            SharedPrefManager.TEXT_SIZE_MEDIUM to binding.btnTextMedium,
            SharedPrefManager.TEXT_SIZE_LARGE to binding.btnTextLarge
        )

        options.forEach { (key, button) ->
            if (key == selectedSize) {
                button.setBackgroundResource(R.drawable.bg_segment_active)
                button.setTextColor(activeColor)
                button.setTypeface(null, Typeface.BOLD)
            } else {
                button.background = null
                button.setTextColor(inactiveColor)
                button.setTypeface(null, Typeface.NORMAL)
            }
        }
    }

    /**
     * Menampilkan AlertDialog konfirmasi keluar / hapus data sesi sesuai kriteria tugas
     */
    private fun showLogoutAlertDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.dialog_logout_title))
            .setMessage(getString(R.string.dialog_logout_message))
            .setIcon(R.drawable.ic_warning)
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ ->
                val appContext = requireContext().applicationContext
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        AppDatabase.getInstance(appContext).medicalDao().clearAllMedicalData()
                    }
                    // Bersihkan sesi di SharedPreferences
                    prefManager.clearSession()
                    if (!isAdded) return@launch

                    Toast.makeText(requireContext(), "Sesi & data medis berhasil dihapus. Sampai jumpa!", Toast.LENGTH_SHORT).show()
                    dismiss()

                    // Arahkan kembali ke LoginActivity dan bersihkan backstack
                    val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    activity?.finish()
                }
            }
            .setNegativeButton(getString(R.string.dialog_no)) { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "SettingsBottomSheet"
        fun newInstance() = SettingsBottomSheetDialogFragment()
    }
}
