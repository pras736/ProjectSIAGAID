package com.example.project_prasetio.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.project_prasetio.R
import com.example.project_prasetio.databinding.ItemTasSiagaBinding
import com.example.project_prasetio.model.TasSiagaItem

/**
 * Adapter RecyclerView untuk menampilkan daftar barang Checklist Tas Siaga dari Supabase.
 */
class TasSiagaAdapter(
    private val onToggleReady: (TasSiagaItem, Boolean) -> Unit,
    private val onEditClick: (TasSiagaItem) -> Unit,
    private val onDeleteClick: (TasSiagaItem) -> Unit
) : ListAdapter<TasSiagaItem, TasSiagaAdapter.ViewHolder>(DIFF_CALLBACK) {

    inner class ViewHolder(
        private val binding: ItemTasSiagaBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TasSiagaItem) {
            val context = binding.root.context

            binding.cbItemSiap.setOnClickListener(null)
            binding.cbItemSiap.isChecked = item.isSiap
            binding.cbItemSiap.setOnClickListener {
                onToggleReady(item, binding.cbItemSiap.isChecked)
            }

            binding.tvItemNama.text = item.namaBarang
            if (item.isSiap) {
                binding.tvItemNama.paintFlags = binding.tvItemNama.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvItemNama.setTextColor(ContextCompat.getColor(context, R.color.text_muted))
            } else {
                binding.tvItemNama.paintFlags = binding.tvItemNama.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvItemNama.setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            }

            binding.tvItemKategori.text = item.kategori
            when (item.kategori) {
                "Medis" -> {
                    binding.tvItemKategori.setBackgroundResource(R.drawable.bg_pill_kritis)
                    binding.tvItemKategori.setTextColor(ContextCompat.getColor(context, R.color.red))
                }
                "Logistik" -> {
                    binding.tvItemKategori.setBackgroundResource(R.drawable.bg_badge_green)
                    binding.tvItemKategori.setTextColor(ContextCompat.getColor(context, R.color.green_dark))
                }
                "Dokumen" -> {
                    binding.tvItemKategori.setBackgroundResource(R.drawable.bg_pill_p3k)
                    binding.tvItemKategori.setTextColor(ContextCompat.getColor(context, R.color.orange_dark))
                }
                else -> {
                    binding.tvItemKategori.setBackgroundResource(R.drawable.bg_pill_bencana)
                    binding.tvItemKategori.setTextColor(ContextCompat.getColor(context, R.color.navy))
                }
            }

            val expiryText = if (item.hasExpiry()) "Exp: ${item.tanggalKadaluarsa}" else "Non-kadaluarsa"
            binding.tvItemMeta.text = "Jumlah: ${item.jumlah} • $expiryText"

            if (item.catatan.isNotBlank()) {
                binding.tvItemCatatan.visibility = View.VISIBLE
                binding.tvItemCatatan.text = item.catatan
            } else {
                binding.tvItemCatatan.visibility = View.GONE
            }

            binding.btnEditTasItem.setOnClickListener { onEditClick(item) }
            binding.btnDeleteTasItem.setOnClickListener { onDeleteClick(item) }
            binding.root.setOnClickListener { onEditClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTasSiagaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<TasSiagaItem>() {
            override fun areItemsTheSame(oldItem: TasSiagaItem, newItem: TasSiagaItem): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: TasSiagaItem, newItem: TasSiagaItem): Boolean =
                oldItem == newItem
        }
    }
}
