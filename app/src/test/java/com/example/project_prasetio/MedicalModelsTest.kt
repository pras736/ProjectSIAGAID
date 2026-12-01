package com.example.project_prasetio

import com.example.project_prasetio.model.EmergencyContact
import com.example.project_prasetio.model.MedicalProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicalModelsTest {

    @Test
    fun `medical profile helpers format fields accurately`() {
        val fullProfile = MedicalProfile(
            namaLengkap = "Ahmad Rizky Pratama",
            golonganDarah = "O",
            rhesus = "+",
            usia = 28,
            jenisKelamin = "Pria",
            tinggiCm = 174,
            beratKg = 68,
            nik = "3276011203980002",
            alergi = "Penisilin",
            kondisiKronis = "Asma Bronkial",
            obatRutin = "Ventolin",
            catatanDarurat = "Beri oksigen"
        )

        assertEquals("O+", fullProfile.bloodTypeShort())
        assertEquals("Rh+", fullProfile.rhesusShort())
        assertEquals("(Rhesus Positif)", fullProfile.rhesusLong())
        assertEquals("327601...0002", fullProfile.maskedNik())
        assertEquals("Laki-laki", fullProfile.genderForRescuer())
        assertEquals(100, fullProfile.completionPercent())
    }

    @Test
    fun `medical profile handles empty and negative rhesus states`() {
        val emptyProfile = MedicalProfile()
        assertEquals("-", emptyProfile.bloodTypeShort())
        assertEquals("Belum diisi", emptyProfile.rhesusShort())
        assertEquals("(Belum diisi)", emptyProfile.rhesusLong())
        assertEquals("-", emptyProfile.maskedNik())
        assertEquals(0, emptyProfile.completionPercent())

        val partialProfile = MedicalProfile(
            namaLengkap = "Budi",
            golonganDarah = "AB",
            rhesus = "-",
            usia = 30
        )
        assertEquals("AB-", partialProfile.bloodTypeShort())
        assertEquals("Rh-", partialProfile.rhesusShort())
        assertEquals("(Rhesus Negatif)", partialProfile.rhesusLong())
        assertEquals((3 * 100) / 11, partialProfile.completionPercent())
    }

    @Test
    fun `share text excludes donor organ and includes room fields`() {
        val profile = MedicalProfile(
            namaLengkap = "Prasetio",
            golonganDarah = "A",
            rhesus = "+",
            usia = 22,
            jenisKelamin = "Pria",
            alergi = "Kacang"
        )
        val contact = EmergencyContact(
            id = 1,
            nama = "Siti Rahmawati",
            hubungan = "Ibu Kandung",
            nomorTelepon = "0812-3456-7890",
            isUtama = true
        )

        val shareText = profile.toShareText(contact)
        assertFalse(shareText.contains("Donor Organ", ignoreCase = true))
        assertTrue(shareText.contains("Prasetio"))
        assertTrue(shareText.contains("A+ (Rh+)"))
        assertTrue(shareText.contains("Siti Rahmawati (0812-3456-7890)"))
    }

    @Test
    fun `emergency contact initials and phone sanitization work`() {
        val twoWords = EmergencyContact(nama = "Siti Rahmawati", hubungan = "Ibu", nomorTelepon = "0812-3456-7890")
        val oneWord = EmergencyContact(nama = "Budi", hubungan = "Teman", nomorTelepon = "+62 813 9876 5432")
        val blank = EmergencyContact(nama = "   ", hubungan = "Lainnya", nomorTelepon = "119")

        assertEquals("SR", twoWords.initials())
        assertEquals("081234567890", twoWords.sanitizedPhone())
        assertEquals("BU", oneWord.initials())
        assertEquals("+6281398765432", oneWord.sanitizedPhone())
        assertEquals("?", blank.initials())
    }
}
