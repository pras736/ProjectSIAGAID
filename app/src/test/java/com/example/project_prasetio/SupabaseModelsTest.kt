package com.example.project_prasetio

import com.example.project_prasetio.model.CreateTasSiagaRequest
import com.example.project_prasetio.model.PanduanDaruratDto
import com.example.project_prasetio.model.TasSiagaItem
import com.example.project_prasetio.model.ToggleTasSiagaRequest
import com.example.project_prasetio.model.UpdateTasSiagaRequest
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupabaseModelsTest {

    private val gson = Gson()

    @Test
    fun `panduan darurat json deserializes and parses steps and warnings`() {
        val json = """
            [
              {
                "id": 4,
                "judul": "Gempa Bumi: Drop, Cover, Hold",
                "deskripsi": "Perlindungan mandiri di bawah meja saat guncangan",
                "kategori": "Bencana",
                "kategori_group": "Bencana Alam",
                "golden_period": "Evakuasi Segera",
                "langkah_pertolongan": "1. DROP: Segera merunduk ke lantai.\n2. COVER: Lindungi kepala di bawah meja.\n3. Keluar ke titik kumpul.",
                "pantangan": "• JANGAN gunakan lift.\n• JANGAN berdiri dekat kaca.",
                "created_at": "2026-12-01T13:43:24.712213+00:00"
              }
            ]
        """.trimIndent()

        val type = object : TypeToken<List<PanduanDaruratDto>>() {}.type
        val dtos: List<PanduanDaruratDto> = gson.fromJson(json, type)

        assertEquals(1, dtos.size)
        val item = dtos.first().toPanduanItem()
        assertEquals(4L, item.id)
        assertEquals("Bencana Alam", item.kategoriGroup)
        assertEquals("Evakuasi Segera", item.goldenPeriod)
        assertEquals(3, item.langkah.size)
        assertEquals("DROP" to "Segera merunduk ke lantai.", item.langkah[0])
        assertEquals("COVER" to "Lindungi kepala di bawah meja.", item.langkah[1])
        assertEquals("Keluar ke titik kumpul." to "", item.langkah[2])
        assertEquals(listOf("JANGAN gunakan lift.", "JANGAN berdiri dekat kaca."), item.pantangan)
    }

    @Test
    fun `tas siaga items deserialize and calculate readiness accurately`() {
        val json = """
            [
              {
                "id": 1,
                "username": "tio",
                "nama_barang": "Kotak P3K",
                "kategori": "Medis",
                "jumlah": 1,
                "tanggal_kadaluarsa": "2027-08-01",
                "is_siap": true,
                "catatan": "Lengkap"
              },
              {
                "id": 2,
                "username": "tio",
                "nama_barang": "Senter LED",
                "kategori": "Peralatan",
                "jumlah": 2,
                "tanggal_kadaluarsa": "-",
                "is_siap": false,
                "catatan": ""
              }
            ]
        """.trimIndent()

        val type = object : TypeToken<List<TasSiagaItem>>() {}.type
        val items: List<TasSiagaItem> = gson.fromJson(json, type)

        assertEquals(2, items.size)
        assertTrue(items[0].hasExpiry())
        assertFalse(items[1].hasExpiry())

        val readiness = TasSiagaItem.calculateReadiness(items)
        assertEquals(1, readiness.readyCount)
        assertEquals(2, readiness.totalCount)
        assertEquals(50, readiness.percent)

        val emptyReadiness = TasSiagaItem.calculateReadiness(emptyList())
        assertEquals(0, emptyReadiness.percent)
    }

    @Test
    fun `tas siaga request payloads use exact snake_case columns without id`() {
        val createReq = CreateTasSiagaRequest(
            username = "tio",
            namaBarang = "Powerbank",
            kategori = "Peralatan",
            jumlah = 1,
            tanggalKadaluarsa = "-",
            isSiap = true,
            catatan = "Terisi penuh"
        )
        val createJson = JsonParser.parseString(gson.toJson(createReq)).asJsonObject
        assertFalse(createJson.has("id"))
        assertFalse(createJson.has("created_at"))
        assertEquals("tio", createJson.get("username").asString)
        assertEquals("Powerbank", createJson.get("nama_barang").asString)
        assertEquals("-", createJson.get("tanggal_kadaluarsa").asString)
        assertTrue(createJson.get("is_siap").asBoolean)

        val updateReq = UpdateTasSiagaRequest(
            namaBarang = "Powerbank 20000mAh",
            kategori = "Peralatan",
            jumlah = 2,
            tanggalKadaluarsa = "-",
            isSiap = false,
            catatan = "Siapkan kabel"
        )
        val updateJson = JsonParser.parseString(gson.toJson(updateReq)).asJsonObject
        assertFalse(updateJson.has("id"))
        assertFalse(updateJson.has("username"))
        assertEquals(2, updateJson.get("jumlah").asInt)

        val toggleJson = JsonParser.parseString(gson.toJson(ToggleTasSiagaRequest(true))).asJsonObject
        assertEquals(setOf("is_siap"), toggleJson.keySet())
        assertTrue(toggleJson.get("is_siap").asBoolean)
    }
}
