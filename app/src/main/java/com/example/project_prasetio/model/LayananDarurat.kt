package com.example.project_prasetio.model

import androidx.annotation.DrawableRes

/**
 * Memetakan satu jenis kejadian darurat ke layanan darurat yang paling tepat dihubungi.
 */
data class LayananDarurat(
    val jenisKejadian: String,
    val namaLayanan: String,
    val keterangan: String,
    val nomor: String,
    @DrawableRes val iconRes: Int
)
