package com.example.project_prasetio.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import com.example.project_prasetio.databinding.ItemLayananDaruratBinding
import com.example.project_prasetio.model.LayananDarurat

/**
 * LayananDaruratAdapter — Custom Adapter untuk ListView (BaseAdapter):
 * - Mendaur ulang `convertView` agar tidak meng-inflate layout berulang kali
 * - Memakai pola ViewHolder (ViewBinding) agar findViewById tidak dipanggil tiap baris
 */
class LayananDaruratAdapter(
    private val items: List<LayananDarurat>
) : BaseAdapter() {

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): LayananDarurat = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val holder: ViewHolder
        val rowView: View

        if (convertView == null) {
            val binding = ItemLayananDaruratBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            holder = ViewHolder(binding)
            rowView = binding.root
            rowView.tag = holder
        } else {
            rowView = convertView
            holder = convertView.tag as ViewHolder
        }

        holder.bind(getItem(position))
        return rowView
    }

    private class ViewHolder(private val binding: ItemLayananDaruratBinding) {
        fun bind(item: LayananDarurat) {
            binding.imgLayananIcon.setImageResource(item.iconRes)
            binding.tvJenisKejadian.text = item.jenisKejadian
            binding.tvNamaLayanan.text = item.namaLayanan
            binding.tvKeteranganLayanan.text = item.keterangan
            binding.tvNomorLayanan.text = item.nomor
        }
    }
}
