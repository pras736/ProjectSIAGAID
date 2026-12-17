package com.example.project_prasetio.model

import com.google.gson.annotations.SerializedName

/**
 * Model item untuk tabel `tas_siaga_items` di Supabase REST API.
 */
data class TasSiagaItem(
    @SerializedName("id")
    val id: Long = 0L,
    @SerializedName("username")
    val username: String = "",
    @SerializedName("nama_barang")
    val namaBarang: String = "",
    @SerializedName("kategori")
    val kategori: String = "Peralatan",
    @SerializedName("jumlah")
    val jumlah: Int = 1,
    @SerializedName("tanggal_kadaluarsa")
    val tanggalKadaluarsa: String = "-",
    @SerializedName("is_siap")
    val isSiap: Boolean = false,
    @SerializedName("catatan")
    val catatan: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null
) {
    fun hasExpiry(): Boolean {
        val trimmed = tanggalKadaluarsa.trim()
        return trimmed.isNotEmpty() && trimmed != "-"
    }

    companion object {
        val CATEGORIES = listOf("Medis", "Logistik", "Peralatan", "Dokumen")

        fun calculateReadiness(items: List<TasSiagaItem>): TasSiagaReadiness {
            val total = items.size
            val ready = items.count { it.isSiap }
            val percent = if (total == 0) 0 else (ready * 100) / total
            return TasSiagaReadiness(readyCount = ready, totalCount = total, percent = percent)
        }
    }
}

data class TasSiagaReadiness(
    val readyCount: Int,
    val totalCount: Int,
    val percent: Int
)

/**
 * Request body untuk POST `/tas_siaga_items` (tanpa id & created_at agar digenerate oleh Supabase).
 */
data class CreateTasSiagaRequest(
    @SerializedName("username")
    val username: String,
    @SerializedName("nama_barang")
    val namaBarang: String,
    @SerializedName("kategori")
    val kategori: String,
    @SerializedName("jumlah")
    val jumlah: Int,
    @SerializedName("tanggal_kadaluarsa")
    val tanggalKadaluarsa: String,
    @SerializedName("is_siap")
    val isSiap: Boolean,
    @SerializedName("catatan")
    val catatan: String
)

/**
 * Request body untuk PATCH `/tas_siaga_items?id=eq.<id>`.
 */
data class UpdateTasSiagaRequest(
    @SerializedName("nama_barang")
    val namaBarang: String,
    @SerializedName("kategori")
    val kategori: String,
    @SerializedName("jumlah")
    val jumlah: Int,
    @SerializedName("tanggal_kadaluarsa")
    val tanggalKadaluarsa: String,
    @SerializedName("is_siap")
    val isSiap: Boolean,
    @SerializedName("catatan")
    val catatan: String
)

/**
 * Request body ringan untuk toggle status checklist siap di Supabase.
 */
data class ToggleTasSiagaRequest(
    @SerializedName("is_siap")
    val isSiap: Boolean
)
