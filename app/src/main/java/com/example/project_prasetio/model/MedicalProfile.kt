package com.example.project_prasetio.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entitas Room untuk menyimpan profil Kartu Identitas Medis pengguna secara luring.
 * Struktur field menyesuaikan seluruh data yang ditampilkan di KartuFragment & RescuerFragment.
 */
@Entity(tableName = "medical_profile")
data class MedicalProfile(
    @PrimaryKey
    val id: Int = DEFAULT_ID,
    val namaLengkap: String = "",
    val golonganDarah: String = "",
    val rhesus: String = "+",
    val usia: Int = 0,
    val jenisKelamin: String = "",
    val tinggiCm: Int = 0,
    val beratKg: Int = 0,
    val nik: String = "",
    val alergi: String = "",
    val kondisiKronis: String = "",
    val obatRutin: String = "",
    val catatanDarurat: String = ""
) {
    fun bloodTypeShort(): String =
        if (golonganDarah.isBlank()) "-" else "$golonganDarah$rhesus"

    fun rhesusShort(): String =
        if (golonganDarah.isBlank()) "Belum diisi" else "Rh$rhesus"

    fun rhesusLong(): String = when {
        golonganDarah.isBlank() -> "(Belum diisi)"
        rhesus == "-" -> "(Rhesus Negatif)"
        else -> "(Rhesus Positif)"
    }

    fun maskedNik(): String = when {
        nik.isBlank() -> "-"
        nik.length >= 10 -> "${nik.take(6)}...${nik.takeLast(4)}"
        else -> nik
    }

    fun genderForRescuer(): String = when (jenisKelamin) {
        "Pria" -> "Laki-laki"
        "Wanita" -> "Perempuan"
        "" -> "-"
        else -> jenisKelamin
    }

    fun completionPercent(): Int {
        val checks = listOf(
            namaLengkap.isNotBlank(),
            golonganDarah.isNotBlank(),
            usia > 0,
            jenisKelamin.isNotBlank(),
            tinggiCm > 0,
            beratKg > 0,
            nik.isNotBlank(),
            alergi.isNotBlank(),
            kondisiKronis.isNotBlank(),
            obatRutin.isNotBlank(),
            catatanDarurat.isNotBlank()
        )
        val filled = checks.count { it }
        return (filled * 100) / checks.size
    }

    fun toShareText(primaryContact: EmergencyContact?): String {
        val nameText = namaLengkap.ifBlank { "-" }
        val bloodText = if (golonganDarah.isBlank()) "-" else "$golonganDarah$rhesus (Rh$rhesus)"
        val ageText = if (usia > 0) "$usia Th" else "-"
        val genderText = jenisKelamin.ifBlank { "-" }
        val heightText = if (tinggiCm > 0) "$tinggiCm cm" else "-"
        val weightText = if (beratKg > 0) "$beratKg kg" else "-"
        val allergyText = alergi.ifBlank { "Tidak ada alergi tercatat" }
        val conditionText = kondisiKronis.ifBlank { "Tidak ada kondisi kronis tercatat" }
        val medicineText = obatRutin.ifBlank { "-" }
        val noteText = catatanDarurat.ifBlank { "-" }
        val contactText = primaryContact?.let { "${it.nama} (${it.nomorTelepon})" } ?: "Belum diatur"

        return """
            *KARTU IDENTITAS MEDIS DARURAT (SIAGA ID)*
            Nama: $nameText
            Golongan Darah: $bloodText
            Usia & JK: $ageText • $genderText
            Tinggi / Berat: $heightText • $weightText
            NIK: ${maskedNik()}
            Alergi Fatal: $allergyText
            Kondisi Kronis: $conditionText
            Obat Rutin: $medicineText
            Catatan Darurat: $noteText
            Kontak Darurat Utama: $contactText

            _Disimpan lokal di SIAGA ID - Keselamatan & Tanggap Darurat_
        """.trimIndent()
    }

    companion object {
        const val DEFAULT_ID = 1
    }
}
