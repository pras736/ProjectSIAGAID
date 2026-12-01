package com.example.project_prasetio.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.project_prasetio.SharedPrefManager
import com.example.project_prasetio.model.EmergencyContact
import com.example.project_prasetio.model.MedicalProfile

/**
 * Database Room utama untuk SIAGA ID.
 * Menyimpan profil Kartu Identitas Medis dan daftar Kontak Darurat secara lokal.
 */
@Database(
    entities = [MedicalProfile::class, EmergencyContact::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicalDao(): MedicalDao

    companion object {
        private const val DATABASE_NAME = "siaga_id_db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val appContext = context.applicationContext
                INSTANCE ?: Room.databaseBuilder(
                    appContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addCallback(SeedDatabaseCallback(appContext))
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }

    private class SeedDatabaseCallback(
        private val appContext: Context
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)

            val savedUsername = SharedPrefManager(appContext).username.trim()
            val defaultName = if (savedUsername.isNotEmpty() && savedUsername != "Ahmad") {
                savedUsername
            } else {
                "Ahmad Rizky Pratama"
            }

            val profileValues = ContentValues().apply {
                put("id", MedicalProfile.DEFAULT_ID)
                put("namaLengkap", defaultName)
                put("golonganDarah", "O")
                put("rhesus", "+")
                put("usia", 28)
                put("jenisKelamin", "Pria")
                put("tinggiCm", 174)
                put("beratKg", 68)
                put("nik", "3276011203980002")
                put("alergi", "Penisilin (Resiko Fatal Syok Anafilaktik), Kacang Tanah")
                put("kondisiKronis", "Asma Bronkial (Bawa Inhaler)")
                put("obatRutin", "Ventolin Salbutamol Inhaler")
                put("catatanDarurat", "Beri oksigen bila sesak berat")
            }
            db.insert("medical_profile", SQLiteDatabase.CONFLICT_REPLACE, profileValues)

            val contact1 = ContentValues().apply {
                put("nama", "Siti Rahmawati")
                put("hubungan", "Ibu Kandung")
                put("nomorTelepon", "0812-3456-7890")
                put("isUtama", 1)
            }
            db.insert("emergency_contacts", SQLiteDatabase.CONFLICT_REPLACE, contact1)

            val contact2 = ContentValues().apply {
                put("nama", "Dewi Lestari")
                put("hubungan", "Istri")
                put("nomorTelepon", "0813-9876-5432")
                put("isUtama", 0)
            }
            db.insert("emergency_contacts", SQLiteDatabase.CONFLICT_REPLACE, contact2)
        }
    }
}
