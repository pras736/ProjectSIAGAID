package com.example.project_prasetio.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.project_prasetio.R
import com.example.project_prasetio.database.AppDatabase
import com.example.project_prasetio.databinding.FragmentKontakDaruratBottomSheetBinding
import com.example.project_prasetio.model.EmergencyContact
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * KontakDaruratBottomSheetDialogFragment — Form Tambah, Edit, dan Hapus Kontak Darurat Keluarga.
 */
class KontakDaruratBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentKontakDaruratBottomSheetBinding? = null
    private val binding get() = _binding!!

    private val relationOptions = listOf(
        "Ibu Kandung",
        "Ayah Kandung",
        "Istri",
        "Suami",
        "Anak",
        "Saudara Kandung",
        "Kerabat / Teman"
    )

    private var contactId: Int = 0
    private var currentContact: EmergencyContact? = null

    override fun getTheme(): Int = R.style.BottomSheetDialogTheme

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKontakDaruratBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottomPadding = maxOf(ime.bottom, systemBars.bottom)
            v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, bottomPadding)
            insets
        }
        ViewCompat.requestApplyInsets(view)

        binding.actvHubunganKontak.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, relationOptions)
        )

        contactId = arguments?.getInt(ARG_ID, 0) ?: 0
        if (contactId > 0) {
            val nama = arguments?.getString(ARG_NAMA).orEmpty()
            val hubungan = arguments?.getString(ARG_HUBUNGAN).orEmpty()
            val telepon = arguments?.getString(ARG_TELEPON).orEmpty()
            val isUtama = arguments?.getBoolean(ARG_IS_UTAMA, false) ?: false

            currentContact = EmergencyContact(
                id = contactId,
                nama = nama,
                hubungan = hubungan,
                nomorTelepon = telepon,
                isUtama = isUtama
            )

            binding.tvContactSheetTitle.text = "Edit Kontak Darurat"
            binding.etNamaKontak.setText(nama)
            binding.actvHubunganKontak.setText(hubungan, false)
            binding.etNomorKontak.setText(telepon)
            binding.switchKontakUtama.isChecked = isUtama
            binding.btnHapusKontak.visibility = View.VISIBLE
        } else {
            binding.tvContactSheetTitle.text = "Tambah Kontak Darurat"
            binding.btnHapusKontak.visibility = View.GONE
            checkDefaultPrimaryToggle()
        }

        binding.btnCloseContactSheet.setOnClickListener { dismiss() }
        binding.btnSimpanKontak.setOnClickListener { saveContact() }
        binding.btnHapusKontak.setOnClickListener { confirmDeleteContact() }
    }

    private fun checkDefaultPrimaryToggle() {
        val dao = AppDatabase.getInstance(requireContext()).medicalDao()
        viewLifecycleOwner.lifecycleScope.launch {
            val existing = withContext(Dispatchers.IO) { dao.getContactsOnce() }
            if (_binding != null && existing.isEmpty()) {
                binding.switchKontakUtama.isChecked = true
            }
        }
    }

    private fun saveContact() {
        binding.tilNamaKontak.error = null
        binding.tilHubunganKontak.error = null
        binding.tilNomorKontak.error = null

        val nama = binding.etNamaKontak.text?.toString()?.trim().orEmpty()
        val hubungan = binding.actvHubunganKontak.text?.toString()?.trim().orEmpty()
        val nomor = binding.etNomorKontak.text?.toString()?.trim().orEmpty()
        val isUtama = binding.switchKontakUtama.isChecked

        var hasError = false
        if (nama.isEmpty()) {
            binding.tilNamaKontak.error = "Nama kontak wajib diisi"
            hasError = true
        }
        if (hubungan.isEmpty()) {
            binding.tilHubunganKontak.error = "Hubungan wajib diisi"
            hasError = true
        }
        if (nomor.isEmpty() || nomor.count { it.isDigit() } < 6) {
            binding.tilNomorKontak.error = "Masukkan nomor telepon yang valid"
            hasError = true
        }
        if (hasError) return

        val contact = EmergencyContact(
            id = contactId,
            nama = nama,
            hubungan = hubungan,
            nomorTelepon = nomor,
            isUtama = isUtama
        )

        val dao = AppDatabase.getInstance(requireContext()).medicalDao()
        binding.btnSimpanKontak.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                dao.saveContact(contact)
            }
            if (!isAdded) return@launch
            Toast.makeText(
                requireContext(),
                if (contactId == 0) "Kontak darurat ditambahkan" else "Kontak darurat diperbarui",
                Toast.LENGTH_SHORT
            ).show()
            dismiss()
        }
    }

    private fun confirmDeleteContact() {
        val target = currentContact ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Kontak Darurat")
            .setMessage("Hapus ${target.nama} dari daftar kontak darurat?")
            .setIcon(R.drawable.ic_warning)
            .setPositiveButton("Hapus") { _, _ ->
                val dao = AppDatabase.getInstance(requireContext()).medicalDao()
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        dao.deleteContact(target)
                    }
                    if (!isAdded) return@launch
                    Toast.makeText(requireContext(), "Kontak darurat dihapus", Toast.LENGTH_SHORT).show()
                    dismiss()
                }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "KontakDaruratBottomSheet"
        private const val ARG_ID = "arg_id"
        private const val ARG_NAMA = "arg_nama"
        private const val ARG_HUBUNGAN = "arg_hubungan"
        private const val ARG_TELEPON = "arg_telepon"
        private const val ARG_IS_UTAMA = "arg_is_utama"

        fun newInstance(contact: EmergencyContact? = null): KontakDaruratBottomSheetDialogFragment {
            return KontakDaruratBottomSheetDialogFragment().apply {
                if (contact != null) {
                    arguments = Bundle().apply {
                        putInt(ARG_ID, contact.id)
                        putString(ARG_NAMA, contact.nama)
                        putString(ARG_HUBUNGAN, contact.hubungan)
                        putString(ARG_TELEPON, contact.nomorTelepon)
                        putBoolean(ARG_IS_UTAMA, contact.isUtama)
                    }
                }
            }
        }
    }
}
