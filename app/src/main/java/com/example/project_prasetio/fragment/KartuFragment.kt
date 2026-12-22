package com.example.project_prasetio.fragment

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.adapter.EmergencyContactAdapter
import com.example.project_prasetio.database.AppDatabase
import com.example.project_prasetio.databinding.FragmentKartuBinding
import com.example.project_prasetio.model.EmergencyContact
import com.example.project_prasetio.model.MedicalProfile
import com.example.project_prasetio.util.MedicalCardPdfExporter
import com.example.project_prasetio.util.PhoneDialHelper
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * KartuFragment — Screen 5 Grand Design (Kartu Saya) berbasis Room Database:
 * - Menampilkan & mengelola Kartu Identitas Medis (Edit via EditKartuMedisFragment)
 * - Menampilkan & mengelola daftar Kontak Darurat Keluarga (CRUD via KontakDaruratBottomSheetDialogFragment)
 * - Tombol Merah: + Buka Mode Penolong Darurat (RescuerFragment / Screen 6)
 * - Tombol Outlined: Bagikan Kartu Medis sesuai data terbaru di Room
 */
class KartuFragment : Fragment() {

    private var _binding: FragmentKartuBinding? = null
    private val binding get() = _binding!!

    private lateinit var contactAdapter: EmergencyContactAdapter
    private var latestProfile: MedicalProfile? = null
    private var latestContacts: List<EmergencyContact> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKartuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupContactsRecyclerView()
        observeMedicalData()

        val openEditForm = {
            (activity as? MainActivity)?.navigateTo(
                EditKartuMedisFragment.newInstance(),
                addToBackStack = true
            )
            Unit
        }

        binding.btnEditMedicalCard.setOnClickListener { openEditForm() }
        binding.cardMedicalId.setOnClickListener { openEditForm() }

        binding.btnAddEmergencyContact.setOnClickListener {
            KontakDaruratBottomSheetDialogFragment.newInstance()
                .show(parentFragmentManager, KontakDaruratBottomSheetDialogFragment.TAG)
        }

        binding.btnOpenRescuerMode.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(
                RescuerFragment.newInstance(),
                addToBackStack = true
            )
        }

        binding.btnDownloadPdf.setOnClickListener {
            downloadMedicalCardPdf()
        }

        binding.btnShareMedicalCard.setOnClickListener {
            val profileToShare = latestProfile ?: MedicalProfile()
            val primaryContact = latestContacts.firstOrNull { it.isUtama } ?: latestContacts.firstOrNull()
            val shareText = profileToShare.toShareText(primaryContact)

            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Bagikan Kartu Medis"))
        }
    }

    private fun setupContactsRecyclerView() {
        contactAdapter = EmergencyContactAdapter(
            onCallClick = { contact ->
                callContact(contact.nomorTelepon, contact.nama)
            },
            onEditClick = { contact ->
                KontakDaruratBottomSheetDialogFragment.newInstance(contact)
                    .show(parentFragmentManager, KontakDaruratBottomSheetDialogFragment.TAG)
            }
        )

        binding.rvEmergencyContacts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = contactAdapter
        }
    }

    private fun observeMedicalData() {
        val dao = AppDatabase.getInstance(requireContext()).medicalDao()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    dao.observeProfile().collect { profile ->
                        latestProfile = profile
                        bindProfile(profile)
                    }
                }
                launch {
                    dao.observeContacts().collect { contacts ->
                        latestContacts = contacts
                        contactAdapter.submitList(contacts)
                        binding.cardEmptyContacts.visibility =
                            if (contacts.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    private fun bindProfile(profile: MedicalProfile?) {
        if (profile == null) {
            binding.tvCardPatientName.text = "Belum Diisi (Ketuk untuk isi)"
            binding.tvCardBloodType.text = "-"
            binding.tvCardRhesus.text = "Rh?"
            binding.tvCardAgeGender.text = "- • -"
            binding.tvCardHeightWeight.text = "- • -"
            binding.tvCardNik.text = "-"
            binding.tvCardAllergies.text = "Belum ada data alergi tercatat"
            binding.tvCardChronicCondition.text = "-"
            binding.tvCardRoutineMedicine.text = "-"
            binding.tvCardEmergencyNote.text = "-"
            return
        }

        binding.tvCardPatientName.text = profile.namaLengkap.ifBlank { "Belum Diisi" }
        binding.tvCardBloodType.text = profile.bloodTypeShort()
        binding.tvCardRhesus.text = profile.rhesusShort()

        val ageText = if (profile.usia > 0) "${profile.usia} Th" else "-"
        val genderText = profile.jenisKelamin.ifBlank { "-" }
        binding.tvCardAgeGender.text = "$ageText • $genderText"

        val heightText = if (profile.tinggiCm > 0) "${profile.tinggiCm} cm" else "-"
        val weightText = if (profile.beratKg > 0) "${profile.beratKg} kg" else "-"
        binding.tvCardHeightWeight.text = "$heightText • $weightText"

        binding.tvCardNik.text = profile.nik.ifBlank { "-" }
        binding.tvCardAllergies.text = profile.alergi.ifBlank { "Tidak ada alergi tercatat" }
        binding.tvCardChronicCondition.text = profile.kondisiKronis.ifBlank { "-" }
        binding.tvCardRoutineMedicine.text = profile.obatRutin.ifBlank { "-" }
        binding.tvCardEmergencyNote.text = profile.catatanDarurat.ifBlank { "-" }
    }

    private fun downloadMedicalCardPdf() {
        binding.btnDownloadPdf.isEnabled = false
        binding.btnDownloadPdf.text = "Menyimpan..."

        viewLifecycleOwner.lifecycleScope.launch {
            val result = MedicalCardPdfExporter.exportToDownloads(
                context = requireContext(),
                profile = latestProfile ?: MedicalProfile(),
                contacts = latestContacts
            )

            if (_binding == null) return@launch
            binding.btnDownloadPdf.isEnabled = true
            binding.btnDownloadPdf.text = "Unduh PDF"

            result.onSuccess { saved ->
                Snackbar.make(
                    binding.root,
                    "PDF tersimpan di Downloads: ${saved.displayName}",
                    Snackbar.LENGTH_LONG
                ).setAction("Buka") {
                    openPdf(saved.uri)
                }.show()
            }.onFailure { err ->
                Toast.makeText(
                    requireContext(),
                    "Gagal menyimpan PDF: ${err.localizedMessage ?: "Terjadi kesalahan"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun openPdf(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                "PDF tersimpan di folder Downloads. Tidak ada aplikasi pembuka PDF.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun callContact(phoneNumber: String, name: String) {
        PhoneDialHelper.openDialer(
            context = requireContext(),
            phoneNumber = phoneNumber,
            toastMessage = "Membuka telepon untuk $name ($phoneNumber)"
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
