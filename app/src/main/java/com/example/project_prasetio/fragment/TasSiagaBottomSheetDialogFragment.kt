package com.example.project_prasetio.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.project_prasetio.R
import com.example.project_prasetio.SharedPrefManager
import com.example.project_prasetio.databinding.FragmentTasSiagaBottomSheetBinding
import com.example.project_prasetio.model.CreateTasSiagaRequest
import com.example.project_prasetio.model.TasSiagaItem
import com.example.project_prasetio.model.UpdateTasSiagaRequest
import com.example.project_prasetio.network.SupabaseClient
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * TasSiagaBottomSheetDialogFragment — Form Tambah, Edit, dan Hapus item Tas Siaga
 * yang terhubung langsung ke tabel `tas_siaga_items` di Supabase REST API.
 */
class TasSiagaBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentTasSiagaBottomSheetBinding? = null
    private val binding get() = _binding!!

    private var itemId: Long = 0L
    private var itemName: String = ""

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
        _binding = FragmentTasSiagaBottomSheetBinding.inflate(inflater, container, false)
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

        binding.actvKategoriBarang.setAdapter(
            ArrayAdapter(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                TasSiagaItem.CATEGORIES
            )
        )

        itemId = arguments?.getLong(ARG_ID, 0L) ?: 0L
        if (itemId > 0L) {
            itemName = arguments?.getString(ARG_NAMA).orEmpty()
            val kategori = arguments?.getString(ARG_KATEGORI).orEmpty().ifBlank { TasSiagaItem.CATEGORIES.first() }
            val jumlah = arguments?.getInt(ARG_JUMLAH, 1) ?: 1
            val kadaluarsa = arguments?.getString(ARG_KADALUARSA).orEmpty()
            val catatan = arguments?.getString(ARG_CATATAN).orEmpty()
            val isSiap = arguments?.getBoolean(ARG_SIAP, false) ?: false

            binding.tvTasSheetTitle.text = "Edit Barang Tas Siaga"
            binding.etNamaBarang.setText(itemName)
            binding.actvKategoriBarang.setText(kategori, false)
            binding.etJumlahBarang.setText(jumlah.toString())
            binding.etTanggalKadaluarsa.setText(if (kadaluarsa == "-") "" else kadaluarsa)
            binding.etCatatanBarang.setText(catatan)
            binding.switchBarangSiap.isChecked = isSiap
            binding.btnHapusTasItem.visibility = View.VISIBLE
        } else {
            binding.tvTasSheetTitle.text = "Tambah Barang Tas Siaga"
            binding.actvKategoriBarang.setText(TasSiagaItem.CATEGORIES.first(), false)
            binding.btnHapusTasItem.visibility = View.GONE
        }

        binding.btnCloseTasSheet.setOnClickListener { dismiss() }
        binding.btnSimpanTasItem.setOnClickListener { saveItemToSupabase() }
        binding.btnHapusTasItem.setOnClickListener { confirmDeleteItem() }
    }

    private fun saveItemToSupabase() {
        binding.tilNamaBarang.error = null
        binding.tilKategoriBarang.error = null
        binding.tilJumlahBarang.error = null

        val nama = binding.etNamaBarang.text?.toString()?.trim().orEmpty()
        val kategori = binding.actvKategoriBarang.text?.toString()?.trim().orEmpty()
        val jumlahStr = binding.etJumlahBarang.text?.toString()?.trim().orEmpty()
        val kadaluarsaRaw = binding.etTanggalKadaluarsa.text?.toString()?.trim().orEmpty()
        val catatan = binding.etCatatanBarang.text?.toString()?.trim().orEmpty()
        val isSiap = binding.switchBarangSiap.isChecked

        var hasError = false
        if (nama.isEmpty()) {
            binding.tilNamaBarang.error = "Nama barang wajib diisi"
            hasError = true
        }
        if (kategori.isEmpty()) {
            binding.tilKategoriBarang.error = "Pilih kategori barang"
            hasError = true
        }
        val jumlah = jumlahStr.toIntOrNull() ?: 0
        if (jumlah <= 0) {
            binding.tilJumlahBarang.error = "Jumlah minimal 1"
            hasError = true
        }
        if (hasError) return

        val kadaluarsa = if (kadaluarsaRaw.isEmpty()) "-" else kadaluarsaRaw
        val username = SharedPrefManager(requireContext()).username.trim().ifEmpty { "tio" }

        setFormEnabled(false)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    if (itemId == 0L) {
                        SupabaseClient.api.createTasSiagaItem(
                            CreateTasSiagaRequest(
                                username = username,
                                namaBarang = nama,
                                kategori = kategori,
                                jumlah = jumlah,
                                tanggalKadaluarsa = kadaluarsa,
                                isSiap = isSiap,
                                catatan = catatan
                            )
                        )
                    } else {
                        SupabaseClient.api.updateTasSiagaItem(
                            idFilter = "eq.$itemId",
                            request = UpdateTasSiagaRequest(
                                namaBarang = nama,
                                kategori = kategori,
                                jumlah = jumlah,
                                tanggalKadaluarsa = kadaluarsa,
                                isSiap = isSiap,
                                catatan = catatan
                            )
                        )
                    }
                }
            }

            if (!isAdded) return@launch
            setFormEnabled(true)

            result.onSuccess {
                Toast.makeText(
                    requireContext(),
                    if (itemId == 0L) "Barang ditambahkan ke Supabase" else "Barang diperbarui di Supabase",
                    Toast.LENGTH_SHORT
                ).show()
                parentFragmentManager.setFragmentResult(REQUEST_KEY_CHANGED, bundleOf(BUNDLE_CHANGED to true))
                dismiss()
            }.onFailure { err ->
                Toast.makeText(
                    requireContext(),
                    "Gagal menyimpan: ${err.localizedMessage ?: "Periksa koneksi internet"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun confirmDeleteItem() {
        if (itemId <= 0L) return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Barang")
            .setMessage("Hapus \"$itemName\" dari checklist tas siaga?")
            .setIcon(R.drawable.ic_warning)
            .setPositiveButton("Hapus") { _, _ ->
                setFormEnabled(false)
                viewLifecycleOwner.lifecycleScope.launch {
                    val result = runCatching {
                        withContext(Dispatchers.IO) {
                            val response = SupabaseClient.api.deleteTasSiagaItem(idFilter = "eq.$itemId")
                            if (!response.isSuccessful) {
                                error("HTTP ${response.code()}")
                            }
                        }
                    }

                    if (!isAdded) return@launch
                    setFormEnabled(true)

                    result.onSuccess {
                        Toast.makeText(requireContext(), "Barang dihapus dari Supabase", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.setFragmentResult(REQUEST_KEY_CHANGED, bundleOf(BUNDLE_CHANGED to true))
                        dismiss()
                    }.onFailure { err ->
                        Toast.makeText(
                            requireContext(),
                            "Gagal menghapus: ${err.localizedMessage ?: "Periksa koneksi internet"}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun setFormEnabled(enabled: Boolean) {
        if (_binding == null) return
        binding.btnSimpanTasItem.isEnabled = enabled
        binding.btnHapusTasItem.isEnabled = enabled
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "TasSiagaBottomSheet"
        const val REQUEST_KEY_CHANGED = "tas_siaga_changed"
        private const val BUNDLE_CHANGED = "changed"

        private const val ARG_ID = "arg_id"
        private const val ARG_NAMA = "arg_nama"
        private const val ARG_KATEGORI = "arg_kategori"
        private const val ARG_JUMLAH = "arg_jumlah"
        private const val ARG_KADALUARSA = "arg_kadaluarsa"
        private const val ARG_CATATAN = "arg_catatan"
        private const val ARG_SIAP = "arg_siap"

        fun newInstance(item: TasSiagaItem? = null): TasSiagaBottomSheetDialogFragment {
            return TasSiagaBottomSheetDialogFragment().apply {
                if (item != null) {
                    arguments = Bundle().apply {
                        putLong(ARG_ID, item.id)
                        putString(ARG_NAMA, item.namaBarang)
                        putString(ARG_KATEGORI, item.kategori)
                        putInt(ARG_JUMLAH, item.jumlah)
                        putString(ARG_KADALUARSA, item.tanggalKadaluarsa)
                        putString(ARG_CATATAN, item.catatan)
                        putBoolean(ARG_SIAP, item.isSiap)
                    }
                }
            }
        }
    }
}
