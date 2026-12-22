package com.example.project_prasetio.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/**
 * Helper terpusat untuk membuka aplikasi Telepon bawaan HP (`Intent.ACTION_DIAL`)
 * dengan nomor sudah terisi sehingga pengguna tinggal menekan tombol panggil.
 */
object PhoneDialHelper {

    fun sanitizePhoneNumber(rawNumber: String): String =
        rawNumber.replace(Regex("[^0-9+*#]"), "")

    fun openDialer(
        context: Context,
        phoneNumber: String,
        toastMessage: String? = null
    ) {
        val sanitized = sanitizePhoneNumber(phoneNumber)
        if (sanitized.isEmpty()) {
            Toast.makeText(context, "Nomor telepon tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        if (!toastMessage.isNullOrBlank()) {
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        }

        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.fromParts("tel", sanitized, null)
        }
        try {
            context.startActivity(dialIntent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "Tidak ada aplikasi telepon di perangkat ini.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
