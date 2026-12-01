package com.example.project_prasetio.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas Room untuk menyimpan daftar Kontak Darurat Keluarga (In Case of Emergency).
 */
@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val hubungan: String,
    val nomorTelepon: String,
    val isUtama: Boolean = false
) {
    fun initials(): String {
        val parts = nama.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts.first().first()}${parts.last().first()}".uppercase()
        }
    }

    fun sanitizedPhone(): String = nomorTelepon.replace(Regex("[^0-9+]"), "")
}
