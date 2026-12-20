package com.example.project_prasetio.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.project_prasetio.MainActivity
import com.example.project_prasetio.R
import com.example.project_prasetio.SharedPrefManager
import com.example.project_prasetio.adapter.TasSiagaAdapter
import com.example.project_prasetio.databinding.FragmentTasSiagaBinding
import com.example.project_prasetio.model.TasSiagaItem
import com.example.project_prasetio.model.ToggleTasSiagaRequest
import com.example.project_prasetio.network.SupabaseClient
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * TasSiagaFragment — Checklist Tas Siaga Bencana berbasis Supabase REST API (`tas_siaga_items`).
 * Mendukung operasi penuh GET, POST, PATCH (edit & toggle status siap), serta DELETE.
 */
class TasSiagaFragment : Fragment() {

    private var _binding: FragmentTasSiagaBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: TasSiagaAdapter
    private lateinit var currentUsername: String
    private var allItems: List<TasSiagaItem> = emptyList()
    private var activeCategory = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTasSiagaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavVisibility(false)

        currentUsername = SharedPrefManager(requireContext()).username.trim().ifEmpty { "tio" }
        binding.toolbarTasSiaga.subtitle = "Sinkronisasi Cloud Supabase • Akun: $currentUsername"

        setupRecyclerView()
        setupTabs()
        setupActions()
        setupResultListener()

        loadItemsFromSupabase()
    }

    private fun setupRecyclerView() {
        adapter = TasSiagaAdapter(
            onToggleReady = { item, newReadyState ->
                toggleItemReady(item, newReadyState)
            },
            onEditClick = { item ->
                TasSiagaBottomSheetDialogFragment.newInstance(item)
                    .show(parentFragmentManager, TasSiagaBottomSheetDialogFragment.TAG)
            },
            onDeleteClick = { item ->
                confirmDeleteItem(item)
            }
        )

        binding.rvTasSiaga.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@TasSiagaFragment.adapter
        }
    }

    private fun setupTabs() {
        binding.tabLayoutTasSiaga.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                activeCategory = when (tab?.position) {
                    1 -> "Medis"
                    2 -> "Logistik"
                    3 -> "Peralatan"
                    4 -> "Dokumen"
                    else -> "Semua"
                }
                applyCategoryFilter()
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupActions() {
        binding.toolbarTasSiaga.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnRefreshTasSiaga.setOnClickListener {
            loadItemsFromSupabase()
        }

        binding.btnRetryTasSiaga.setOnClickListener {
            loadItemsFromSupabase()
        }

        val openAddSheet = {
            TasSiagaBottomSheetDialogFragment.newInstance()
                .show(parentFragmentManager, TasSiagaBottomSheetDialogFragment.TAG)
        }
        binding.fabAddTasItem.setOnClickListener { openAddSheet() }
        binding.btnEmptyAddTasItem.setOnClickListener { openAddSheet() }
    }

    private fun setupResultListener() {
        parentFragmentManager.setFragmentResultListener(
            TasSiagaBottomSheetDialogFragment.REQUEST_KEY_CHANGED,
            viewLifecycleOwner
        ) { _, _ ->
            loadItemsFromSupabase()
        }
    }

    private fun loadItemsFromSupabase() {
        binding.progressTasSiagaLoading.visibility = View.VISIBLE
        binding.cardTasSiagaError.visibility = View.GONE
        binding.btnRefreshTasSiaga.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    SupabaseClient.api.getTasSiagaItems(usernameFilter = "eq.$currentUsername")
                }
            }

            if (_binding == null) return@launch
            binding.progressTasSiagaLoading.visibility = View.GONE
            binding.btnRefreshTasSiaga.isEnabled = true

            result.onSuccess { items ->
                allItems = items
                updateSummaryAndList()
            }.onFailure { err ->
                binding.cardTasSiagaError.visibility = View.VISIBLE
                binding.tvTasSiagaErrorMsg.text =
                    "Gagal memuat data: ${err.localizedMessage ?: "Periksa koneksi internet"}"
                updateSummaryAndList()
            }
        }
    }

    private fun toggleItemReady(item: TasSiagaItem, newReadyState: Boolean) {
        val previousList = allItems
        allItems = allItems.map { if (it.id == item.id) it.copy(isSiap = newReadyState) else it }
        updateSummaryAndList()

        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    SupabaseClient.api.toggleTasSiagaStatus(
                        idFilter = "eq.${item.id}",
                        request = ToggleTasSiagaRequest(isSiap = newReadyState)
                    )
                }
            }

            if (_binding == null) return@launch
            result.onSuccess { updatedList ->
                val updated = updatedList.firstOrNull()
                if (updated != null) {
                    allItems = allItems.map { if (it.id == updated.id) updated else it }
                    updateSummaryAndList()
                }
            }.onFailure { err ->
                allItems = previousList
                updateSummaryAndList()
                Toast.makeText(
                    requireContext(),
                    "Gagal memperbarui status: ${err.localizedMessage ?: "Periksa internet"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun confirmDeleteItem(item: TasSiagaItem) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Barang")
            .setMessage("Hapus \"${item.namaBarang}\" dari checklist tas siaga?")
            .setIcon(R.drawable.ic_warning)
            .setPositiveButton("Hapus") { _, _ ->
                deleteItemFromSupabase(item)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun deleteItemFromSupabase(item: TasSiagaItem) {
        binding.progressTasSiagaLoading.visibility = View.VISIBLE
        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val response = SupabaseClient.api.deleteTasSiagaItem(idFilter = "eq.${item.id}")
                    if (!response.isSuccessful) {
                        error("HTTP ${response.code()}")
                    }
                }
            }

            if (_binding == null) return@launch
            binding.progressTasSiagaLoading.visibility = View.GONE

            result.onSuccess {
                allItems = allItems.filterNot { it.id == item.id }
                updateSummaryAndList()
                Toast.makeText(requireContext(), "Barang dihapus dari Supabase", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(
                    requireContext(),
                    "Gagal menghapus: ${err.localizedMessage ?: "Periksa koneksi internet"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateSummaryAndList() {
        val summary = TasSiagaItem.calculateReadiness(allItems)
        binding.tvTasSiagaReadiness.text = "${summary.readyCount}/${summary.totalCount} siap (${summary.percent}%)"
        binding.progressTasSiaga.progress = summary.percent
        applyCategoryFilter()
    }

    private fun applyCategoryFilter() {
        val filtered = if (activeCategory == "Semua") {
            allItems
        } else {
            allItems.filter { it.kategori.equals(activeCategory, ignoreCase = true) }
        }
        adapter.submitList(filtered)

        val showEmpty = filtered.isEmpty() && binding.cardTasSiagaError.visibility != View.VISIBLE
        binding.cardTasSiagaEmpty.visibility = if (showEmpty) View.VISIBLE else View.GONE
        binding.tvTasSiagaEmptyText.text = if (activeCategory == "Semua") {
            "Belum ada perlengkapan tas siaga untuk akun \"$currentUsername\".\nTambahkan barang darurat pertama Anda."
        } else {
            "Belum ada barang pada kategori $activeCategory."
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.setBottomNavVisibility(true)
        _binding = null
    }

    companion object {
        fun newInstance(): TasSiagaFragment = TasSiagaFragment()
    }
}
