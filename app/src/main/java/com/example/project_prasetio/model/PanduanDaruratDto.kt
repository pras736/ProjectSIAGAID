package com.example.project_prasetio.model

import com.google.gson.annotations.SerializedName

/**
 * DTO untuk tabel `panduan_darurat` di Supabase REST API.
 */
data class PanduanDaruratDto(
    @SerializedName("id")
    val id: Long? = null,
    @SerializedName("judul")
    val judul: String = "",
    @SerializedName("deskripsi")
    val deskripsi: String = "",
    @SerializedName("kategori")
    val kategori: String = "P3K",
    @SerializedName("kategori_group")
    val kategoriGroup: String = "P3K Medis",
    @SerializedName("golden_period")
    val goldenPeriod: String = "Tindakan Awal Cepat",
    @SerializedName("langkah_pertolongan")
    val langkahPertolongan: String = "",
    @SerializedName("pantangan")
    val pantangan: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null
) {
    fun toPanduanItem(): PanduanItem {
        return PanduanItem(
            id = id,
            judul = judul,
            deskripsi = deskripsi,
            kategori = kategori,
            kategoriGroup = kategoriGroup,
            goldenPeriod = goldenPeriod,
            langkah = parseSteps(langkahPertolongan),
            pantangan = parseWarnings(pantangan),
            langkahRaw = langkahPertolongan,
            pantanganRaw = pantangan
        )
    }

    companion object {
        private val STEP_PREFIX_REGEX = Regex("^\\d+\\.\\s*")
        private val BULLET_PREFIX_REGEX = Regex("^[•\\-*]\\s*")

        /**
         * Memecah teks langkah bernomor per baris menjadi daftar pasangan (judul, detail).
         * Contoh: "1. DROP: Segera merunduk..." -> Pair("DROP", "Segera merunduk...")
         */
        fun parseSteps(raw: String): List<Pair<String, String>> {
            return raw.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { line ->
                    val cleaned = line.replaceFirst(STEP_PREFIX_REGEX, "").trim()
                    val colonIndex = cleaned.indexOf(':')
                    if (colonIndex in 1..36) {
                        val title = cleaned.substring(0, colonIndex).trim()
                        val detail = cleaned.substring(colonIndex + 1).trim()
                        title to detail
                    } else {
                        cleaned to ""
                    }
                }
        }

        /**
         * Memecah teks pantangan per baris menjadi daftar poin yang bersih.
         */
        fun parseWarnings(raw: String): List<String> {
            return raw.lines()
                .map { it.trim().replaceFirst(BULLET_PREFIX_REGEX, "").trim() }
                .filter { it.isNotEmpty() }
        }
    }
}
