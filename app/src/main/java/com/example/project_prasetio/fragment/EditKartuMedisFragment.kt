package com.example.project_prasetio.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.R
import com.example.project_prasetio.database.AppDatabase
import com.example.project_prasetio.databinding.FragmentEditKartuMedisBinding
import com.example.project_prasetio.model.MedicalProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * EditKartuMedisFragment — Form pengisian & pembaruan Kartu Identitas Medis.
 * Seluruh field menyesuaikan entitas Room MedicalProfile dan disimpan secara luring.
 */
class EditKartuMedisFragment : Fragment() {

    private var _binding: FragmentEditKartuMedisBinding? = null
    private val binding get() = _binding!!

    private val genderOptions = listOf("Pria", "Wanita")
    private val bloodOptions = listOf("A", "B", "AB", "O")
    private val rhesusOptions = listOf("Positif (+)", "Negatif (-)")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditKartuMedisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavVisibility(false)

        setupDropdowns()
        loadExistingProfile()

        binding.toolbarEditProfile.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSimpanProfilMedis.setOnClickListener {
            saveMedicalProfile()
        }
    }

    private fun setupDropdowns() {
        val context = requireContext()
        binding.actvJenisKelamin.setAdapter(
            ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, genderOptions)
        )
        binding.actvGolonganDarah.setAdapter(
            ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, bloodOptions)
        )
        binding.actvRhesus.setAdapter(
            ArrayAdapter(context, android.R.layout.simple_dropdown_item_1line, rhesusOptions)
        )
    }

    private fun loadExistingProfile() {
        val dao = AppDatabase.getInstance(requireContext()).medicalDao()
        viewLifecycleOwner.lifecycleScope.launch {
            val profile = withContext(Dispatchers.IO) {
                dao.getProfileOnce()
            } ?: return@launch

            if (_binding == null) return@launch

            binding.etNamaLengkap.setText(profile.namaLengkap)
            binding.etNik.setText(profile.nik)
            if (profile.usia > 0) binding.etUsia.setText(profile.usia.toString())
            if (profile.jenisKelamin.isNotBlank()) {
                binding.actvJenisKelamin.setText(profile.jenisKelamin, false)
            }
            if (profile.tinggiCm > 0) binding.etTinggiCm.setText(profile.tinggiCm.toString())
            if (profile.beratKg > 0) binding.etBeratKg.setText(profile.beratKg.toString())
            if (profile.golonganDarah.isNotBlank()) {
                binding.actvGolonganDarah.setText(profile.golonganDarah, false)
            }
            val rhesusLabel = if (profile.rhesus == "-") rhesusOptions[1] else rhesusOptions[0]
            binding.actvRhesus.setText(rhesusLabel, false)

            binding.etAlergi.setText(profile.alergi)
            binding.etKondisiKronis.setText(profile.kondisiKronis)
            binding.etObatRutin.setText(profile.obatRutin)
            binding.etCatatanDarurat.setText(profile.catatanDarurat)
        }
    }

    private fun saveMedicalProfile() {
        clearErrors()

        val namaLengkap = binding.etNamaLengkap.text?.toString()?.trim().orEmpty()
        val nik = binding.etNik.text?.toString()?.trim().orEmpty()
        val usiaStr = binding.etUsia.text?.toString()?.trim().orEmpty()
        val jenisKelamin = binding.actvJenisKelamin.text?.toString()?.trim().orEmpty()
        val tinggiStr = binding.etTinggiCm.text?.toString()?.trim().orEmpty()
        val beratStr = binding.etBeratKg.text?.toString()?.trim().orEmpty()
        val golonganDarah = binding.actvGolonganDarah.text?.toString()?.trim().orEmpty()
        val rhesusText = binding.actvRhesus.text?.toString()?.trim().orEmpty()
        val alergi = binding.etAlergi.text?.toString()?.trim().orEmpty()
        val kondisiKronis = binding.etKondisiKronis.text?.toString()?.trim().orEmpty()
        val obatRutin = binding.etObatRutin.text?.toString()?.trim().orEmpty()
        val catatanDarurat = binding.etCatatanDarurat.text?.toString()?.trim().orEmpty()

        var hasError = false

        if (namaLengkap.isEmpty()) {
            binding.tilNamaLengkap.error = "Nama lengkap wajib diisi"
            hasError = true
        }

        val usia = usiaStr.toIntOrNull() ?: 0
        if (usia <= 0 || usia > 150) {
            binding.tilUsia.error = "Masukkan usia valid"
            hasError = true
        }

        if (jenisKelamin.isEmpty()) {
            binding.tilJenisKelamin.error = "Pilih jenis kelamin"
            hasError = true
        }

        if (golonganDarah.isEmpty()) {
            binding.tilGolonganDarah.error = "Pilih golongan darah"
            hasError = true
        }

        if (rhesusText.isEmpty()) {
            binding.tilRhesus.error = "Pilih rhesus"
            hasError = true
        }

        if (nik.isNotEmpty() && nik.length != 16) {
            binding.tilNik.error = "NIK harus 16 digit (atau kosongkan)"
            hasError = true
        }

        val tinggiCm = if (tinggiStr.isEmpty()) 0 else tinggiStr.toIntOrNull() ?: -1
        if (tinggiStr.isNotEmpty() && (tinggiCm <= 0 || tinggiCm > 300)) {
            binding.tilTinggiCm.error = "Tinggi tidak valid"
            hasError = true
        }

        val beratKg = if (beratStr.isEmpty()) 0 else beratStr.toIntOrNull() ?: -1
        if (beratStr.isNotEmpty() && (beratKg <= 0 || beratKg > 400)) {
            binding.tilBeratKg.error = "Berat tidak valid"
            hasError = true
        }

        if (hasError) {
            Toast.makeText(requireContext(), "Periksa kembali data yang belum sesuai", Toast.LENGTH_SHORT).show()
            return
        }

        val rhesusSymbol = if (rhesusText.contains("-")) "-" else "+"

        val profile = MedicalProfile(
            id = MedicalProfile.DEFAULT_ID,
            namaLengkap = namaLengkap,
            golonganDarah = golonganDarah,
            rhesus = rhesusSymbol,
            usia = usia,
            jenisKelamin = jenisKelamin,
            tinggiCm = tinggiCm.coerceAtLeast(0),
            beratKg = beratKg.coerceAtLeast(0),
            nik = nik,
            alergi = alergi,
            kondisiKronis = kondisiKronis,
            obatRutin = obatRutin,
            catatanDarurat = catatanDarurat
        )

        val dao = AppDatabase.getInstance(requireContext()).medicalDao()
        binding.btnSimpanProfilMedis.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                dao.upsertProfile(profile)
            }
            if (!isAdded) return@launch
            Toast.makeText(requireContext(), "Kartu medis berhasil disimpan", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    private fun clearErrors() {
        binding.tilNamaLengkap.error = null
        binding.tilNik.error = null
        binding.tilUsia.error = null
        binding.tilJenisKelamin.error = null
        binding.tilTinggiCm.error = null
        binding.tilBeratKg.error = null
        binding.tilGolonganDarah.error = null
        binding.tilRhesus.error = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.setBottomNavVisibility(true)
        _binding = null
    }

    companion object {
        fun newInstance(): EditKartuMedisFragment = EditKartuMedisFragment()
    }
}
