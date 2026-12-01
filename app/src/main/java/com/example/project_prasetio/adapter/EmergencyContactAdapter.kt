package com.example.project_prasetio.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.project_prasetio.databinding.ItemKontakDaruratBinding
import com.example.project_prasetio.model.EmergencyContact

/**
 * Adapter RecyclerView untuk menampilkan daftar Kontak Darurat Keluarga dari Room Database.
 */
class EmergencyContactAdapter(
    private val onCallClick: (EmergencyContact) -> Unit,
    private val onEditClick: (EmergencyContact) -> Unit
) : ListAdapter<EmergencyContact, EmergencyContactAdapter.ViewHolder>(DIFF_CALLBACK) {

    inner class ViewHolder(
        private val binding: ItemKontakDaruratBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(contact: EmergencyContact) {
            binding.tvContactInitials.text = contact.initials()
            binding.tvContactName.text = contact.nama
            binding.tvContactPrimaryBadge.visibility =
                if (contact.isUtama) View.VISIBLE else View.GONE
            binding.tvContactRelationPhone.text = "${contact.hubungan} • ${contact.nomorTelepon}"

            binding.btnCallContact.setOnClickListener { onCallClick(contact) }
            binding.btnEditContact.setOnClickListener { onEditClick(contact) }
            binding.root.setOnClickListener { onEditClick(contact) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemKontakDaruratBinding.inflate(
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
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<EmergencyContact>() {
            override fun areItemsTheSame(
                oldItem: EmergencyContact,
                newItem: EmergencyContact
            ): Boolean = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: EmergencyContact,
                newItem: EmergencyContact
            ): Boolean = oldItem == newItem
        }
    }
}
