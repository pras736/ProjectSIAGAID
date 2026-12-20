package com.example.project_prasetio.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.project_prasetio.LoginActivity
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.R
import com.example.project_prasetio.SharedPrefManager
import com.example.project_prasetio.database.AppDatabase
import com.example.project_prasetio.databinding.FragmentHomeBinding
import com.example.project_prasetio.network.PanduanCacheManager
import com.example.project_prasetio.tutorial.TutorialActivity
import kotlinx.coroutines.launch

/**
 * HomeFragment — Screen 3 Grand Design (Beranda SIAGA ID):
 * - Header branding SIAGA ID + Greeting user dari SharedPreferences
 * - Tombol pengaturan (membuka Bottom Sheet Screen 4)
 * - Kartu Darurat Merah "Tampilkan Kartu Medis" (membuka RescuerFragment / Screen 6)
 * - Kartu Progres "Profil Medis 70% lengkap" (membuka KartuFragment / Screen 5)
 * - Quick Card CPR (membuka DetailFragment CPR / Screen 1)
 * - Grid 6 Nomor Penting Darurat dengan tombol dial cepat
 * - Akses ke ListView Simple List Item via badge "Bebas Pulsa" (BantuanFragment)
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var prefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefManager = SharedPrefManager(requireContext())
        val username = if (prefManager.username.isNotEmpty()) prefManager.username else "Ahmad"
        binding.toolbarHome.title = buildBrandTitle()
        binding.toolbarHome.subtitle = "Halo, $username"

        // 1. Settings Button -> Tampilkan Pengaturan Bottom Sheet (Screen 4)
        binding.btnOpenSettings.setOnClickListener {
            val sheet = SettingsBottomSheetDialogFragment.newInstance()
            sheet.show(parentFragmentManager, SettingsBottomSheetDialogFragment.TAG)
        }

        // 2. Tombol Merah Darurat: "Tampilkan Kartu Medis" -> Buka RescuerFragment (Screen 6)
        binding.btnEmergencyCard.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(RescuerFragment.newInstance(), addToBackStack = true)
        }

        // 3. Progres Medis -> Berpindah ke Tab Kartu Saya (Screen 5)
        val openKartuTab = {
            (activity as? MainActivity)?.selectTab(R.id.nav_kartu)
        }
        binding.cardMedicalProgress.setOnClickListener { openKartuTab() }
        binding.btnCompleteProfile.setOnClickListener { openKartuTab() }

        // 4. Panduan Darurat CPR Cepat -> Buka DetailFragment (Screen 1)
        binding.cardGuideCpr.setOnClickListener {
            val cachedCpr = PanduanCacheManager(requireContext())
                .getCachedGuides()
                .firstOrNull { it.judul.contains("CPR", ignoreCase = true) || it.judul.contains("RJP", ignoreCase = true) }

            (activity as? MainActivity)?.navigateTo(
                DetailFragment.newInstance(
                    title = cachedCpr?.judul ?: "Resusitasi Jantung Paru (CPR / RJP)",
                    subtitle = cachedCpr?.deskripsi ?: "Kompresi dada darurat henti napas & henti jantung mendadak.",
                    category = cachedCpr?.kategori ?: "Kritis",
                    goldenPeriod = cachedCpr?.goldenPeriod ?: "Golden Period: 4 Menit",
                    stepsRaw = cachedCpr?.langkahRaw.orEmpty(),
                    warningsRaw = cachedCpr?.pantanganRaw.orEmpty()
                ),
                addToBackStack = true
            )
        }

        // 4b. Checklist Tas Siaga Bencana (Supabase CRUD)
        binding.cardTasSiaga.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(TasSiagaFragment.newInstance(), addToBackStack = true)
        }

        // 5. Section Header "Bebas Pulsa" -> Buka BantuanFragment (ListView Simple List Item)
        binding.btnOpenSimpleList.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(BantuanFragment.newInstance(), addToBackStack = true)
        }

        // 5b. Kartu "Bingung harus menelepon siapa?" -> HubungiSiapaFragment (ListView Custom Adapter)
        binding.cardHubungiSiapa.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(HubungiSiapaFragment.newInstance(), addToBackStack = true)
        }

        // 6. Action Panggilan Cepat (Grid 2 Kolom x 3 Baris)
        binding.btnCall112.setOnClickListener { makePhoneCall("112") }
        binding.cardCall112.setOnClickListener { makePhoneCall("112") }

        binding.btnCallAmbulance.setOnClickListener { makePhoneCall("119") }
        binding.cardCallAmbulance.setOnClickListener { makePhoneCall("119") }

        binding.btnCallFire.setOnClickListener { makePhoneCall("113") }
        binding.cardCallFire.setOnClickListener { makePhoneCall("113") }

        binding.btnCallPolice.setOnClickListener { makePhoneCall("110") }
        binding.cardCallPolice.setOnClickListener { makePhoneCall("110") }

        binding.btnCallBpbd.setOnClickListener { makePhoneCall("117") }
        binding.cardCallBpbd.setOnClickListener { makePhoneCall("117") }

        binding.btnCallBasarnas.setOnClickListener { makePhoneCall("115") }
        binding.cardCallBasarnas.setOnClickListener { makePhoneCall("115") }

        // 7. Tombol Info di Header Wave -> Buka TutorialActivity (Pertemuan 9)
        binding.btnHeaderTutorial.setOnClickListener {
            val intent = Intent(requireContext(), TutorialActivity::class.java).apply {
                putExtra(TutorialActivity.EXTRA_FROM_SETTINGS, true)
            }
            startActivity(intent)
        }

        observeProfileCompletion()
    }

    private fun observeProfileCompletion() {
        val dao = AppDatabase.getInstance(requireContext()).medicalDao()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.observeProfile().collect { profile ->
                    val percent = profile?.completionPercent() ?: 0
                    binding.tvProfileProgressTitle.text = "Profil Medis $percent% lengkap"
                    binding.progressProfile.progress = percent
                    binding.btnCompleteProfile.text =
                        if (percent == 100) "Lihat kartu →" else "Lengkapi sekarang →"
                }
            }
        }
    }

    private fun makePhoneCall(phoneNumber: String) {
        Toast.makeText(requireContext(), "Memanggil layanan darurat: $phoneNumber", Toast.LENGTH_SHORT).show()
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        startActivity(dialIntent)
    }

    /**
     * Menampilkan AlertDialog konfirmasi logout
     */
    fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.dialog_logout_title))
            .setMessage(getString(R.string.dialog_logout_message))
            .setIcon(R.drawable.ic_warning)
            .setPositiveButton(getString(R.string.dialog_yes)) { _, _ ->
                prefManager.clearSession()
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton(getString(R.string.dialog_no)) { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    /** Judul toolbar "SIAGA ID" dengan kata "ID" berwarna merah (identitas brand). */
    private fun buildBrandTitle(): CharSequence {
        val title = SpannableString("SIAGA ID")
        title.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.red)),
            6, 8, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return title
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
