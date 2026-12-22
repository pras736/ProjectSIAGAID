package com.example.project_prasetio

import com.example.project_prasetio.util.MedicalCardPdfExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalCardPdfExporterTest {

    @Test
    fun `buildPdfFileName formats normal name cleanly`() {
        val fileName = MedicalCardPdfExporter.buildPdfFileName(
            namaLengkap = "Ahmad Rizky Pratama",
            timestamp = "20261222_221500"
        )
        assertEquals("Kartu_Medis_SIAGA_ID_Ahmad_Rizky_Pratama_20261222_221500.pdf", fileName)
    }

    @Test
    fun `buildPdfFileName sanitizes special characters and repeated spaces`() {
        val fileName = MedicalCardPdfExporter.buildPdfFileName(
            namaLengkap = "  Dr. Budi/Siti @#$  Santoso!!  ",
            timestamp = "20261222_221500"
        )
        assertEquals("Kartu_Medis_SIAGA_ID_Dr_Budi_Siti_Santoso_20261222_221500.pdf", fileName)
    }

    @Test
    fun `buildPdfFileName falls back to Pengguna when blank or only symbols`() {
        assertEquals(
            "Kartu_Medis_SIAGA_ID_Pengguna_20261222_221500.pdf",
            MedicalCardPdfExporter.buildPdfFileName("   ", "20261222_221500")
        )
        assertEquals(
            "Kartu_Medis_SIAGA_ID_Pengguna_20261222_221500.pdf",
            MedicalCardPdfExporter.buildPdfFileName("@@@///", "20261222_221500")
        )
    }

    @Test
    fun `buildPdfFileName truncates very long names cleanly`() {
        val longName = "Nama Sangat Panjang Sekali Melebihi Batas Tiga Puluh Dua Karakter"
        val fileName = MedicalCardPdfExporter.buildPdfFileName(longName, "20261222_221500")
        assertTrue(fileName.startsWith("Kartu_Medis_SIAGA_ID_"))
        assertTrue(fileName.endsWith("_20261222_221500.pdf"))
        val namePart = fileName
            .removePrefix("Kartu_Medis_SIAGA_ID_")
            .removeSuffix("_20261222_221500.pdf")
        assertTrue(namePart.length <= 32)
        assertFalse(namePart.endsWith("_"))
    }

    @Test
    fun `calculatePageMetrics uses minimum A4 height for normal content`() {
        val metrics = MedicalCardPdfExporter.calculatePageMetrics(
            contentWidthPx = 1094,
            contentHeightPx = 1200
        )
        val expectedScale = (595 - 24 * 2).toFloat() / 1094f
        assertEquals(595, metrics.pageWidthPt)
        assertEquals(842, metrics.pageHeightPt)
        assertEquals(24, metrics.marginPt)
        assertEquals(expectedScale, metrics.scale, 0.0001f)
    }

    @Test
    fun `calculatePageMetrics expands height when content exceeds A4`() {
        val metrics = MedicalCardPdfExporter.calculatePageMetrics(
            contentWidthPx = 1000,
            contentHeightPx = 2200
        )
        val expectedScale = (595 - 48).toFloat() / 1000f
        assertEquals(expectedScale, metrics.scale, 0.0001f)
        assertTrue(metrics.pageHeightPt > 842)
        val expectedHeight = kotlin.math.ceil(2200 * expectedScale).toInt() + 48
        assertEquals(expectedHeight, metrics.pageHeightPt)
    }
}
