package com.example.project_prasetio.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.R
import com.example.project_prasetio.adapter.PanduanAdapter
import com.example.project_prasetio.databinding.FragmentPanduanBinding
import com.example.project_prasetio.model.PanduanItem
import com.example.project_prasetio.network.PanduanCacheManager
import com.example.project_prasetio.network.SupabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * PanduanFragment — Screen 2 Grand Design (Panduan Tindakan):
 * - Mengambil daftar panduan dari REST API Supabase (`panduan_darurat`)
 * - Menyimpan cache luring melalui PanduanCacheManager agar tetap tersedia 100% tanpa internet
 * - Mendukung filter kategori (ChipGroup) & pencarian real-time
 * - Klik item membuka DetailFragment dengan langkah & pantangan dinamis
 */
class PanduanFragment : Fragment() {

    private var _binding: FragmentPanduanBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PanduanAdapter
    private lateinit var cacheManager: PanduanCacheManager
    private var allPanduanList: List<PanduanItem> = emptyList()
    private var activeFilter = "Semua"
    private var searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPanduanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cacheManager = PanduanCacheManager(requireContext())
        allPanduanList = cacheManager.getCachedGuides()

        setupRecyclerView()
        setupChipGroup()
        setupSearchAndSync()

        if (cacheManager.hasSyncedBefore()) {
            binding.toolbarPanduan.subtitle = "Tersimpan luring • Menyegarkan dari Supabase..."
        }

        fetchGuidesFromSupabase(showFeedbackToast = false)
    }

    private fun setupRecyclerView() {
        adapter = PanduanAdapter(allPanduanList) { item ->
            (activity as? MainActivity)?.navigateTo(
                DetailFragment.newInstance(
                    title = item.judul,
                    subtitle = item.deskripsi,
                    category = item.kategori,
                    goldenPeriod = item.goldenPeriod,
                    stepsRaw = item.langkahRaw,
                    warningsRaw = item.pantanganRaw
                ),
                addToBackStack = true
            )
        }

        binding.recyclerViewPanduan.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@PanduanFragment.adapter
            setHasFixedSize(true)
        }
        applyFilters()
    }

    private fun setupChipGroup() {
        binding.chipGroupPanduan.setOnCheckedStateChangeListener { _, checkedIds ->
            activeFilter = when (checkedIds.firstOrNull()) {
                R.id.chipP3kMedis -> "P3K Medis"
                R.id.chipBencanaAlam -> "Bencana Alam"
                R.id.chipEvakuasi -> "Evakuasi"
                else -> "Semua"
            }
            applyFilters()
        }
    }

    private fun setupSearchAndSync() {
        binding.btnSearchPanduan.setOnClickListener {
            val isVisible = binding.tilSearchPanduan.visibility == View.VISIBLE
            if (isVisible) {
                binding.etSearchPanduan.setText("")
                binding.tilSearchPanduan.visibility = View.GONE
            } else {
                binding.tilSearchPanduan.visibility = View.VISIBLE
                binding.etSearchPanduan.requestFocus()
            }
        }

        binding.etSearchPanduan.doAfterTextChanged { editable ->
            searchQuery = editable?.toString()?.trim().orEmpty()
            applyFilters()
        }

        binding.btnSyncPanduan.setOnClickListener {
            fetchGuidesFromSupabase(showFeedbackToast = true)
        }
    }

    private fun fetchGuidesFromSupabase(showFeedbackToast: Boolean) {
        binding.progressPanduanSync.visibility = View.VISIBLE
        binding.btnSyncPanduan.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    SupabaseClient.api.getPanduanDarurat()
                }
            }

            if (_binding == null) return@launch
            binding.progressPanduanSync.visibility = View.GONE
            binding.btnSyncPanduan.isEnabled = true

            result.onSuccess { remoteDtos ->
                if (remoteDtos.isNotEmpty()) {
                    cacheManager.saveGuides(remoteDtos)
                    allPanduanList = remoteDtos.map { it.toPanduanItem() }
                    applyFilters()
                }
                binding.toolbarPanduan.subtitle = "Tersinkron Supabase • Tersedia luring"
                if (showFeedbackToast) {
                    Toast.makeText(
                        requireContext(),
                        "Berhasil memuat ${remoteDtos.size} panduan dari Supabase",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }.onFailure {
                binding.toolbarPanduan.subtitle = "Mode luring • Data tersimpan lokal"
                if (showFeedbackToast) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server, menampilkan panduan luring",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun applyFilters() {
        val byCategory = if (activeFilter == "Semua") {
            allPanduanList
        } else {
            allPanduanList.filter { it.kategoriGroup.equals(activeFilter, ignoreCase = true) }
        }

        val filtered = if (searchQuery.isBlank()) {
            byCategory
        } else {
            byCategory.filter {
                it.judul.contains(searchQuery, ignoreCase = true) ||
                    it.deskripsi.contains(searchQuery, ignoreCase = true) ||
                    it.kategori.contains(searchQuery, ignoreCase = true)
            }
        }

        adapter.updateData(filtered)
        binding.tvEmptyPanduan.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerViewPanduan.visibility = if (filtered.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
