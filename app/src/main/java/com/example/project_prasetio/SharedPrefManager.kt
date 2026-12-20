package com.example.project_prasetio

import android.content.Context
import android.content.SharedPreferences

/**
 * Class Pengelola SharedPreferences untuk menyimpan sesi Login pengguna, status Tutorial, dan preferensi ukuran teks
 */
class SharedPrefManager(context: Context) {

    private val pref: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "SIAGA_ID_PREF"
        private const val KEY_IS_LOGIN = "isLogin"
        private const val KEY_USERNAME = "username"
        private const val KEY_TUTORIAL_SEEN = "tutorial_seen"
        private const val KEY_TEXT_SIZE = "text_size"

        const val TEXT_SIZE_SMALL = "small"
        const val TEXT_SIZE_MEDIUM = "medium"
        const val TEXT_SIZE_LARGE = "large"

        const val SCALE_SMALL = 0.85f
        const val SCALE_MEDIUM = 1.0f
        const val SCALE_LARGE = 1.2f

        fun scaleForTextSize(size: String): Float = when (size) {
            TEXT_SIZE_SMALL -> SCALE_SMALL
            TEXT_SIZE_LARGE -> SCALE_LARGE
            else -> SCALE_MEDIUM
        }
    }

    // Preferensi ukuran teks aplikasi
    var textSize: String
        get() = pref.getString(KEY_TEXT_SIZE, TEXT_SIZE_MEDIUM) ?: TEXT_SIZE_MEDIUM
        set(value) = pref.edit().putString(KEY_TEXT_SIZE, value).apply()

    fun getTextSizeScale(): Float = scaleForTextSize(textSize)

    // Status apakah tutorial onboarding sudah dilihat
    var isTutorialSeen: Boolean
        get() = pref.getBoolean(KEY_TUTORIAL_SEEN, false)
        set(value) = pref.edit().putBoolean(KEY_TUTORIAL_SEEN, value).apply()

    // Status apakah pengguna sudah login
    var isLogin: Boolean
        get() = pref.getBoolean(KEY_IS_LOGIN, false)
        set(value) = pref.edit().putBoolean(KEY_IS_LOGIN, value).apply()

    // Username pengguna yang tersimpan
    var username: String
        get() = pref.getString(KEY_USERNAME, "Ahmad") ?: "Ahmad"
        set(value) = pref.edit().putString(KEY_USERNAME, value).apply()

    // Menyimpan sesi login
    fun saveLoginSession(user: String) {
        pref.edit().apply {
            putBoolean(KEY_IS_LOGIN, true)
            putString(KEY_USERNAME, user)
            apply()
        }
    }

    // Hapus sesi login (Logout)
    fun clearSession() {
        pref.edit().clear().apply()
    }
}
