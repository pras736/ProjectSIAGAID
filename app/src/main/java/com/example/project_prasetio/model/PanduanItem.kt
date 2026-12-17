package com.example.project_prasetio.model

/**
 * Data class untuk merepresentasikan satu item Panduan Darurat sesuai Grand Design.
 *
 * @param id            ID record dari Supabase (null jika fallback lokal bawaan)
 * @param judul         Judul panduan darurat (misal: "RJP / CPR (Henti Jantung)")
 * @param deskripsi     Deskripsi singkat panduan
 * @param kategori      Badge label ("Kritis", "P3K", "Bencana", "Evakuasi")
 * @param kategoriGroup Kategori filter chip ("P3K Medis", "Bencana Alam", "Evakuasi")
 * @param goldenPeriod  Label batas waktu darurat (misal: "Golden Period: 4 Menit")
 * @param isiLengkap    Konten penjelasan umum
 * @param langkah       Daftar langkah pertolongan cepat berurutan (judul to detail)
 * @param pantangan     Daftar hal yang jangan dilakukan
 * @param langkahRaw    Teks mentah langkah dari Supabase
 * @param pantanganRaw  Teks mentah pantangan dari Supabase
 */
data class PanduanItem(
    val judul: String,
    val deskripsi: String,
    val kategori: String,
    val kategoriGroup: String,
    val goldenPeriod: String = "Golden Period: 4 Menit",
    val isiLengkap: String = "",
    val langkah: List<Pair<String, String>> = emptyList(),
    val pantangan: List<String> = emptyList(),
    val id: Long? = null,
    val langkahRaw: String = "",
    val pantanganRaw: String = ""
)
