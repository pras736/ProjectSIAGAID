package com.example.project_prasetio.network

import android.content.Context
import com.example.project_prasetio.model.PanduanDaruratDto
import com.example.project_prasetio.model.PanduanItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Pengelola cache lokal untuk Panduan Darurat agar tetap bisa diakses 100% secara luring
 * setelah disinkronkan dari Supabase REST API.
 */
class PanduanCacheManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveGuides(guides: List<PanduanDaruratDto>) {
        if (guides.isEmpty()) return
        val json = gson.toJson(guides)
        prefs.edit()
            .putString(KEY_CACHED_GUIDES, json)
            .putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis())
            .apply()
    }

    fun getCachedGuides(): List<PanduanItem> {
        val json = prefs.getString(KEY_CACHED_GUIDES, null)
        if (json.isNullOrBlank()) {
            return defaultGuides().map { it.toPanduanItem() }
        }
        return try {
            val type = object : TypeToken<List<PanduanDaruratDto>>() {}.type
            val dtos = gson.fromJson<List<PanduanDaruratDto>?>(json, type).orEmpty()
            if (dtos.isEmpty()) {
                defaultGuides().map { it.toPanduanItem() }
            } else {
                dtos.map { it.toPanduanItem() }
            }
        } catch (_: Exception) {
            defaultGuides().map { it.toPanduanItem() }
        }
    }

    fun hasSyncedBefore(): Boolean = prefs.getLong(KEY_LAST_SYNC_MS, 0L) > 0L

    companion object {
        private const val PREF_NAME = "SIAGA_ID_PANDUAN_CACHE"
        private const val KEY_CACHED_GUIDES = "cached_guides_json"
        private const val KEY_LAST_SYNC_MS = "last_sync_ms"

        fun defaultGuides(): List<PanduanDaruratDto> = listOf(
            PanduanDaruratDto(
                id = 1,
                judul = "RJP / CPR (Henti Jantung)",
                deskripsi = "Kompresi dada 100-120x/mnt • Golden period 4 mnt",
                kategori = "Kritis",
                kategoriGroup = "P3K Medis",
                goldenPeriod = "Golden Period: 4 Menit",
                langkahPertolongan = "1. Pastikan Keamanan Lingkungan: Aman Diri, Aman Pasien, dan Aman Lingkungan.\n" +
                    "2. Cek Respon & Napas Korban: Tepuk bahu kuat & panggil lantang bantuan sekitar.\n" +
                    "3. Posisikan Tangan di Tengah Dada: Tumit telapak di tulang dada bawah, tautkan jemari.\n" +
                    "4. Kompresi Cepat 100-120x/menit: Tekan sedalam 5-6 cm, biarkan dada mengembang.\n" +
                    "5. Lakukan Berkelanjutan: Jangan berhenti hingga bantuan medis ambulans tiba.",
                pantangan = "• JANGAN menekan ulu hati atau rusuk korban.\n" +
                    "• JANGAN menghentikan kompresi lebih dari 10 detik.\n" +
                    "• JANGAN beri napas buatan bila belum terlatih resmi."
            ),
            PanduanDaruratDto(
                id = 2,
                judul = "Manuver Heimlich (Tersedak)",
                deskripsi = "Hentakan perut melepaskan sumbatan saluran napas",
                kategori = "Kritis",
                kategoriGroup = "P3K Medis",
                goldenPeriod = "Golden Period: 3 Menit",
                langkahPertolongan = "1. Pastikan korban masih sadar dan tanyakan apakah tersedak.\n" +
                    "2. Berdiri di belakang korban, lingkarkan lengan di pinggang.\n" +
                    "3. Kepalkan satu tangan sedikit di atas pusar.\n" +
                    "4. Lakukan hentakan ke dalam dan ke atas secara cepat hingga benda keluar.",
                pantangan = "• JANGAN memukul punggung saat posisi korban berdiri tegak jika tidak diperlukan.\n" +
                    "• JANGAN memberi minum saat saluran napas masih tersumbat."
            ),
            PanduanDaruratDto(
                id = 3,
                judul = "Pertolongan Luka Bakar",
                deskripsi = "Aliri air mengalir suhu ruang selama 15-20 menit",
                kategori = "P3K",
                kategoriGroup = "P3K Medis",
                goldenPeriod = "Tindakan Awal Cepat",
                langkahPertolongan = "1. Jauhkan korban dari sumber panas.\n" +
                    "2. Aliri luka dengan air mengalir suhu ruang selama 15-20 menit.\n" +
                    "3. Lepaskan perhiasan/pakaian di sekitar luka bila tidak menempel.\n" +
                    "4. Tutup luka dengan kain bersih/kasa steril.",
                pantangan = "• JANGAN mengoleskan pasta gigi, mentega, kecap, atau kopi.\n" +
                    "• JANGAN menggunakan air es atau memecahkan lepuhan kulit."
            ),
            PanduanDaruratDto(
                id = 4,
                judul = "Gempa Bumi: Drop, Cover, Hold",
                deskripsi = "Perlindungan mandiri di bawah meja saat guncangan",
                kategori = "Bencana",
                kategoriGroup = "Bencana Alam",
                goldenPeriod = "Evakuasi Segera",
                langkahPertolongan = "1. DROP: Segera merunduk ke lantai sebelum guncangan menjatuhkan Anda.\n" +
                    "2. COVER: Lindungi kepala dan leher di bawah meja kokoh.\n" +
                    "3. HOLD ON: Pegang kaki meja hingga guncangan berhenti total.\n" +
                    "4. Setelah aman, keluar menuju titik kumpul terbuka.",
                pantangan = "• JANGAN menggunakan lift saat atau segera setelah gempa.\n" +
                    "• JANGAN berdiri di dekat jendela kaca, lemari tinggi, atau tiang listrik."
            ),
            PanduanDaruratDto(
                id = 5,
                judul = "Kebakaran Gedung & Asap",
                deskripsi = "Merangkak rendah dan tutup hidung dengan kain basah",
                kategori = "Evakuasi",
                kategoriGroup = "Evakuasi",
                goldenPeriod = "Evakuasi Darurat",
                langkahPertolongan = "1. Tetap tenang dan aktifkan alarm kebakaran terdekat.\n" +
                    "2. Tutup hidung dan mulut dengan kain basah.\n" +
                    "3. Merangkak rendah di bawah kepulan asap.\n" +
                    "4. Gunakan tangga darurat menuju titik kumpul.",
                pantangan = "• JANGAN menggunakan lift.\n" +
                    "• JANGAN membuka pintu yang terasa panas saat disentuh gagangnya.\n" +
                    "• JANGAN kembali ke dalam gedung untuk mengambil barang."
            )
        )
    }
}
