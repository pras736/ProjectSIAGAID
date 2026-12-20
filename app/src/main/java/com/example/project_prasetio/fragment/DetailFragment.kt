package com.example.project_prasetio.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.R
import com.example.project_prasetio.databinding.FragmentDetailBinding
import com.example.project_prasetio.databinding.ItemDetailStepBinding
import com.example.project_prasetio.model.PanduanDaruratDto
import com.example.project_prasetio.network.PanduanCacheManager

/**
 * DetailFragment — Screen 1 Grand Design (Detail Panduan Tindakan) berbasis Fragment.
 * Menampilkan langkah pertolongan dan pantangan secara dinamis dari tabel `panduan_darurat`
 * Supabase (atau fallback cache luring).
 */
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavVisibility(false)

        val defaultCpr = PanduanCacheManager.defaultGuides().first()
        val title = arguments?.getString(ARG_TITLE)?.takeIf { it.isNotBlank() } ?: defaultCpr.judul
        val subtitle = arguments?.getString(ARG_SUBTITLE)?.takeIf { it.isNotBlank() } ?: defaultCpr.deskripsi
        val category = arguments?.getString(ARG_CATEGORY)?.takeIf { it.isNotBlank() } ?: defaultCpr.kategori
        val goldenPeriod = arguments?.getString(ARG_GOLDEN_PERIOD)?.takeIf { it.isNotBlank() } ?: defaultCpr.goldenPeriod
        val stepsRaw = arguments?.getString(ARG_STEPS)?.takeIf { it.isNotBlank() } ?: defaultCpr.langkahPertolongan
        val warningsRaw = arguments?.getString(ARG_WARNINGS)?.takeIf { it.isNotBlank() } ?: defaultCpr.pantangan

        val isCprGuide = title.contains("CPR", ignoreCase = true) || title.contains("RJP", ignoreCase = true)

        binding.tvDetailTitle.text = title
        binding.tvDetailSubtitle.text = subtitle
        binding.tvGoldenPeriodBadge.text = goldenPeriod
        bindCategoryBadge(category)

        binding.btnSoundMetronome.visibility = if (isCprGuide) View.VISIBLE else View.GONE
        binding.layoutStayinAliveTip.visibility = if (isCprGuide) View.VISIBLE else View.GONE

        renderSteps(PanduanDaruratDto.parseSteps(stepsRaw), highlightActiveStep = isCprGuide)
        renderWarnings(PanduanDaruratDto.parseWarnings(warningsRaw))

        val (ctaLabel, emergencyNumber) = resolveEmergencyAction(category, title)
        binding.btnCallAmbulanceNow.text = ctaLabel

        binding.toolbarDetail.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnSoundMetronome.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Metronom CPR aktif: 110 ketukan per menit (Stayin' Alive)",
                Toast.LENGTH_LONG
            ).show()
        }

        binding.btnCallAmbulanceNow.setOnClickListener {
            Toast.makeText(requireContext(), "Menghubungi layanan darurat $emergencyNumber...", Toast.LENGTH_SHORT).show()
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$emergencyNumber")
            }
            startActivity(dialIntent)
        }
    }

    private fun bindCategoryBadge(category: String) {
        val context = requireContext()
        when (category) {
            "Kritis" -> {
                binding.tvUrgencyBadge.text = "MENDESAK / KRITIS"
                binding.tvUrgencyBadge.setBackgroundResource(R.drawable.bg_badge_red)
                binding.tvUrgencyBadge.setTextColor(ContextCompat.getColor(context, R.color.white))
            }
            "P3K" -> {
                binding.tvUrgencyBadge.text = "PERTOLONGAN P3K"
                binding.tvUrgencyBadge.setBackgroundResource(R.drawable.bg_pill_p3k)
                binding.tvUrgencyBadge.setTextColor(ContextCompat.getColor(context, R.color.orange_dark))
            }
            "Bencana" -> {
                binding.tvUrgencyBadge.text = "SIAGA BENCANA"
                binding.tvUrgencyBadge.setBackgroundResource(R.drawable.bg_pill_bencana)
                binding.tvUrgencyBadge.setTextColor(ContextCompat.getColor(context, R.color.navy))
            }
            "Evakuasi" -> {
                binding.tvUrgencyBadge.text = "EVAKUASI DARURAT"
                binding.tvUrgencyBadge.setBackgroundResource(R.drawable.bg_pill_bencana)
                binding.tvUrgencyBadge.setTextColor(ContextCompat.getColor(context, R.color.navy))
            }
            else -> {
                binding.tvUrgencyBadge.text = category.uppercase()
                binding.tvUrgencyBadge.setBackgroundResource(R.drawable.bg_badge_red)
                binding.tvUrgencyBadge.setTextColor(ContextCompat.getColor(context, R.color.white))
            }
        }
    }

    private fun renderSteps(steps: List<Pair<String, String>>, highlightActiveStep: Boolean) {
        val container = binding.layoutStepsContainer
        container.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        val context = requireContext()

        steps.forEachIndexed { index, (stepTitle, stepDesc) ->
            val stepBinding = ItemDetailStepBinding.inflate(inflater, container, false)
            val stepNumber = index + 1
            stepBinding.tvStepNumber.text = stepNumber.toString()
            stepBinding.tvStepTitle.text = stepTitle

            if (stepDesc.isNotBlank()) {
                stepBinding.tvStepDesc.visibility = View.VISIBLE
                stepBinding.tvStepDesc.text = stepDesc
            } else {
                stepBinding.tvStepDesc.visibility = View.GONE
            }

            if (highlightActiveStep && stepNumber == 4) {
                stepBinding.tvStepNumber.setBackgroundResource(R.drawable.bg_circle_step_active)
                stepBinding.tvStepNumber.setTextColor(ContextCompat.getColor(context, R.color.white))
                stepBinding.tvStepTitle.setTextColor(ContextCompat.getColor(context, R.color.orange_dark))
            }

            container.addView(stepBinding.root)
        }
    }

    private fun renderWarnings(warnings: List<String>) {
        if (warnings.isEmpty()) {
            binding.tvDetailWarnings.text = "• Ikuti instruksi keselamatan petugas berwenang."
            return
        }
        binding.tvDetailWarnings.text = warnings.joinToString("\n") { "• $it" }
    }

    private fun resolveEmergencyAction(category: String, title: String): Pair<String, String> {
        return when {
            title.contains("Kebakaran", ignoreCase = true) || category.equals("Evakuasi", ignoreCase = true) ->
                "PANGGIL PEMADAM 113 SEKARANG" to "113"
            category.equals("Bencana", ignoreCase = true) ->
                "PANGGIL DARURAT 112 SEKARANG" to "112"
            else ->
                "PANGGIL AMBULANS 119 SEKARANG" to "119"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.setBottomNavVisibility(true)
        _binding = null
    }

    companion object {
        private const val ARG_TITLE = "arg_title"
        private const val ARG_SUBTITLE = "arg_subtitle"
        private const val ARG_CATEGORY = "arg_category"
        private const val ARG_GOLDEN_PERIOD = "arg_golden_period"
        private const val ARG_STEPS = "arg_steps"
        private const val ARG_WARNINGS = "arg_warnings"

        fun newInstance(
            title: String = "Resusitasi Jantung Paru (CPR / RJP)",
            subtitle: String = "Kompresi dada darurat henti napas & henti jantung mendadak.",
            category: String = "Kritis",
            goldenPeriod: String = "Golden Period: 4 Menit",
            stepsRaw: String = "",
            warningsRaw: String = ""
        ): DetailFragment {
            return DetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TITLE, title)
                    putString(ARG_SUBTITLE, subtitle)
                    putString(ARG_CATEGORY, category)
                    putString(ARG_GOLDEN_PERIOD, goldenPeriod)
                    putString(ARG_STEPS, stepsRaw)
                    putString(ARG_WARNINGS, warningsRaw)
                }
            }
        }
    }
}
