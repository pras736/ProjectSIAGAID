package com.example.project_prasetio.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.project_prasetio.model.EmergencyContact
import com.example.project_prasetio.model.MedicalProfile
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) Room untuk operasi CRUD Kartu Medis & Kontak Darurat.
 */
@Dao
interface MedicalDao {

    // --- Profil Kartu Medis ---

    @Query("SELECT * FROM medical_profile WHERE id = :profileId LIMIT 1")
    fun observeProfile(profileId: Int = MedicalProfile.DEFAULT_ID): Flow<MedicalProfile?>

    @Query("SELECT * FROM medical_profile WHERE id = :profileId LIMIT 1")
    suspend fun getProfileOnce(profileId: Int = MedicalProfile.DEFAULT_ID): MedicalProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: MedicalProfile)

    @Query("DELETE FROM medical_profile")
    suspend fun deleteAllProfiles()

    // --- Kontak Darurat Keluarga ---

    @Query("SELECT * FROM emergency_contacts ORDER BY isUtama DESC, id ASC")
    fun observeContacts(): Flow<List<EmergencyContact>>

    @Query("SELECT * FROM emergency_contacts ORDER BY isUtama DESC, id ASC")
    suspend fun getContactsOnce(): List<EmergencyContact>

    @Query("SELECT * FROM emergency_contacts ORDER BY isUtama DESC, id ASC LIMIT 1")
    suspend fun getPrimaryOrFirstContactOnce(): EmergencyContact?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContact): Long

    @Update
    suspend fun updateContact(contact: EmergencyContact)

    @Delete
    suspend fun deleteContact(contact: EmergencyContact)

    @Query("UPDATE emergency_contacts SET isUtama = 0")
    suspend fun clearPrimaryContacts()

    @Query("DELETE FROM emergency_contacts")
    suspend fun deleteAllContacts()

    /**
     * Menyimpan kontak darurat baru/edit. Jika ditandai sebagai Kontak Utama,
     * status utama pada kontak lainnya otomatis dinonaktifkan.
     */
    @Transaction
    suspend fun saveContact(contact: EmergencyContact) {
        if (contact.isUtama) {
            clearPrimaryContacts()
        }
        if (contact.id == 0) {
            insertContact(contact)
        } else {
            updateContact(contact)
        }
    }

    /**
     * Menghapus seluruh data kartu medis dan kontak darurat dari database lokal.
     */
    @Transaction
    suspend fun clearAllMedicalData() {
        deleteAllProfiles()
        deleteAllContacts()
    }
}
