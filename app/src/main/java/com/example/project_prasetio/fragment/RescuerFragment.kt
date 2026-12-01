package com.example.project_prasetio.fragment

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
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.database.AppDatabase
import com.example.project_prasetio.databinding.FragmentRescuerBinding
import com.example.project_prasetio.model.EmergencyContact
import com.example.project_prasetio.model.MedicalProfile
import kotlinx.coroutines.launch

/**
 * RescuerFragment — Screen 6 Grand Design (Mode Penolong) berbasis Room Database:
 * - Mengambil identitas korban, golongan darah, alergi fatal, kondisi kronis,
 *   instruksi pertolongan pertama, dan kontak darurat utama langsung dari Room.
 */
class RescuerFragment : Fragment() {

    private var _binding: FragmentRescuerBinding? = null
    private val binding get() = _binding!!

    private var primaryContact: EmergencyContact? = null

    companion object {
        fun newInstance(): RescuerFragment = RescuerFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRescuerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavVisibility(false)

        observeRescuerData()

        binding.btnCloseRescuer.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnBackToHome.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnCallMotherRescuer.setOnClickListener {
            val contact = primaryContact
            val phone = contact?.sanitizedPhone()?.ifBlank { "119" } ?: "119"
            val message = if (contact != null) {
                "Menghubungi ${contact.nama} (${contact.nomorTelepon})..."
            } else {
                "Menghubungi Ambulans Darurat 119..."
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
            }
            startActivity(dialIntent)
        }
    }

    private fun observeRescuerData() {
        val dao = AppDatabase.getInstance(requireContext()).medicalDao()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    dao.observeProfile().collect { profile ->
                        bindRescuerProfile(profile)
                    }
                }
                launch {
                    dao.observeContacts().collect { contacts ->
                        primaryContact = contacts.firstOrNull { it.isUtama } ?: contacts.firstOrNull()
                        val contact = primaryContact
                        binding.btnCallMotherRescuer.text = if (contact != null) {
                            "HUBUNGI ${contact.nama.uppercase()} (${contact.nomorTelepon})"
                        } else {
                            "HUBUNGI AMBULANS 119"
                        }
                    }
                }
            }
        }
    }

    private fun bindRescuerProfile(profile: MedicalProfile?) {
        if (profile == null) {
            binding.tvRescuerPatientName.text = "Data Medis Belum Diisi"
            binding.tvRescuerPatientMeta.text = "Lengkapi kartu medis di tab Kartu Saya"
            binding.tvRescuerBloodType.text = "- "
            binding.tvRescuerRhesus.text = "(Belum diisi)"
            binding.tvRescuerAllergy.text = "Tidak ada data alergi tercatat"
            binding.tvRescuerChronic.text = "-"
            binding.tvRescuerInstructions.text =
                "1. Periksa kondisi kesadaran dan pernapasan korban.\n2. Jika tidak sadar & henti napas, segera lakukan CPR.\n3. Hubungi Ambulans 119 atau kontak darurat terdekat."
            return
        }

        binding.tvRescuerPatientName.text = profile.namaLengkap.ifBlank { "Belum Diisi" }
        val ageText = if (profile.usia > 0) "${profile.usia} Tahun" else "-"
        binding.tvRescuerPatientMeta.text =
            "$ageText • ${profile.genderForRescuer()} • NIK ${profile.maskedNik()}"

        binding.tvRescuerBloodType.text = "${profile.bloodTypeShort()} "
        binding.tvRescuerRhesus.text = profile.rhesusLong()

        binding.tvRescuerAllergy.text =
            profile.alergi.ifBlank { "Tidak ada alergi tercatat" }

        val chronicText = buildString {
            append(profile.kondisiKronis.ifBlank { "Tidak ada kondisi kronis tercatat" })
            if (profile.obatRutin.isNotBlank()) {
                append(" (Obat: ${profile.obatRutin})")
            }
        }
        binding.tvRescuerChronic.text = chronicText

        val step1 = if (profile.alergi.isNotBlank()) {
            "1. HINDARI pemicu alergi: ${profile.alergi}."
        } else {
            "1. Tidak ada riwayat alergi obat/makanan yang tercatat."
        }
        val step2 = when {
            profile.catatanDarurat.isNotBlank() && profile.obatRutin.isNotBlank() ->
                "2. ${profile.catatanDarurat}. Obat rutin: ${profile.obatRutin}."
            profile.catatanDarurat.isNotBlank() ->
                "2. ${profile.catatanDarurat}."
            profile.obatRutin.isNotBlank() ->
                "2. Cek obat rutin pasien: ${profile.obatRutin}."
            else ->
                "2. Pantau kondisi pernapasan dan kesadaran pasien."
        }
        val step3 = "3. Jika tidak sadar & henti napas, segera lakukan CPR. Tim medis darurat: hubungi Ambulans 119."
        binding.tvRescuerInstructions.text = "$step1\n$step2\n$step3"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.setBottomNavVisibility(true)
        _binding = null
    }
}
