package com.example.project_prasetio.util

import android.content.ContentValues
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.view.ContextThemeWrapper
import com.example.project_prasetio.R
import com.example.project_prasetio.databinding.ItemPdfKontakDaruratBinding
import com.example.project_prasetio.databinding.LayoutPdfKartuMedisBinding
import com.example.project_prasetio.model.EmergencyContact
import com.example.project_prasetio.model.MedicalProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToInt

data class SavedPdfResult(
    val uri: Uri,
    val displayName: String
)

data class PdfPageMetrics(
    val pageWidthPt: Int,
    val pageHeightPt: Int,
    val marginPt: Int,
    val scale: Float
)

/**
 * Utility untuk mengekspor Kartu Identitas Medis & Kontak Darurat menjadi file PDF
 * dengan tampilan identik seperti KartuFragment, disimpan langsung ke folder Downloads
 * menggunakan PdfDocument dan MediaStore.Downloads (tanpa permission storage, minSdk 29+).
 */
object MedicalCardPdfExporter {

    const val A4_WIDTH_PT = 595
    const val A4_MIN_HEIGHT_PT = 842
    const val PAGE_MARGIN_PT = 24
    private const val LAYOUT_WIDTH_DP = 420f
    private const val MAX_NAME_LENGTH = 32

    fun buildPdfFileName(
        namaLengkap: String,
        timestamp: String = currentTimestamp()
    ): String {
        val cleaned = namaLengkap
            .replace(Regex("[^A-Za-z0-9]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .take(MAX_NAME_LENGTH)
            .trimEnd('_')
        val safeName = cleaned.ifEmpty { "Pengguna" }
        return "Kartu_Medis_SIAGA_ID_${safeName}_${timestamp}.pdf"
    }

    fun calculatePageMetrics(
        contentWidthPx: Int,
        contentHeightPx: Int,
        pageWidthPt: Int = A4_WIDTH_PT,
        minPageHeightPt: Int = A4_MIN_HEIGHT_PT,
        marginPt: Int = PAGE_MARGIN_PT
    ): PdfPageMetrics {
        val usableWidthPt = (pageWidthPt - marginPt * 2).toFloat()
        val scale = if (contentWidthPx > 0) usableWidthPt / contentWidthPx.toFloat() else 1f
        val scaledHeightPt = ceil(contentHeightPx * scale).toInt()
        val finalHeightPt = maxOf(minPageHeightPt, scaledHeightPt + marginPt * 2)
        return PdfPageMetrics(
            pageWidthPt = pageWidthPt,
            pageHeightPt = finalHeightPt,
            marginPt = marginPt,
            scale = scale
        )
    }

    suspend fun exportToDownloads(
        context: Context,
        profile: MedicalProfile,
        contacts: List<EmergencyContact>
    ): Result<SavedPdfResult> = runCatching {
        val appContext = context.applicationContext
        val pdfDocument = PdfDocument()
        try {
            withContext(Dispatchers.Main) {
                renderCardToPdf(context, pdfDocument, profile, contacts)
            }

            withContext(Dispatchers.IO) {
                val fileName = buildPdfFileName(profile.namaLengkap)
                val uri = writePdfToDownloads(appContext, pdfDocument, fileName)
                SavedPdfResult(uri = uri, displayName = fileName)
            }
        } finally {
            pdfDocument.close()
        }
    }

    private fun renderCardToPdf(
        context: Context,
        pdfDocument: PdfDocument,
        profile: MedicalProfile,
        contacts: List<EmergencyContact>
    ) {
        val normalizedConfig = Configuration(context.resources.configuration).apply {
            fontScale = 1.0f
        }
        val baseContext = context.createConfigurationContext(normalizedConfig)
        val pdfContext = ContextThemeWrapper(baseContext, R.style.Theme_Project_Prasetio)
        val inflater = LayoutInflater.from(pdfContext)
        val binding = LayoutPdfKartuMedisBinding.inflate(inflater)

        bindProfile(binding, profile)
        bindContacts(inflater, binding, contacts)

        val printedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
            .format(Date())
        binding.tvPdfPrintedAt.text = "Dicetak pada: $printedAt"

        val root = binding.root
        val contentWidthPx = (LAYOUT_WIDTH_DP * pdfContext.resources.displayMetrics.density).roundToInt()
        root.measure(
            View.MeasureSpec.makeMeasureSpec(contentWidthPx, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        root.layout(0, 0, root.measuredWidth, root.measuredHeight)

        val metrics = calculatePageMetrics(
            contentWidthPx = root.measuredWidth,
            contentHeightPx = root.measuredHeight
        )
        val pageInfo = PdfDocument.PageInfo.Builder(
            metrics.pageWidthPt,
            metrics.pageHeightPt,
            1
        ).create()
        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas
        canvas.drawColor(Color.WHITE)
        canvas.save()
        canvas.translate(metrics.marginPt.toFloat(), metrics.marginPt.toFloat())
        canvas.scale(metrics.scale, metrics.scale)
        root.draw(canvas)
        canvas.restore()

        pdfDocument.finishPage(page)
    }

    private fun bindProfile(binding: LayoutPdfKartuMedisBinding, profile: MedicalProfile) {
        binding.tvPdfPatientName.text = profile.namaLengkap.ifBlank { "Belum Diisi" }
        binding.tvPdfBloodType.text = profile.bloodTypeShort()
        binding.tvPdfRhesus.text = profile.rhesusShort()

        val ageText = if (profile.usia > 0) "${profile.usia} Th" else "-"
        val genderText = profile.jenisKelamin.ifBlank { "-" }
        binding.tvPdfAgeGender.text = "$ageText • $genderText"

        val heightText = if (profile.tinggiCm > 0) "${profile.tinggiCm} cm" else "-"
        val weightText = if (profile.beratKg > 0) "${profile.beratKg} kg" else "-"
        binding.tvPdfHeightWeight.text = "$heightText • $weightText"

        binding.tvPdfNik.text = profile.nik.ifBlank { "-" }
        binding.tvPdfAllergies.text = profile.alergi.ifBlank { "Tidak ada alergi tercatat" }
        binding.tvPdfChronicCondition.text = profile.kondisiKronis.ifBlank { "-" }
        binding.tvPdfRoutineMedicine.text = profile.obatRutin.ifBlank { "-" }
        binding.tvPdfEmergencyNote.text = profile.catatanDarurat.ifBlank { "-" }
    }

    private fun bindContacts(
        inflater: LayoutInflater,
        binding: LayoutPdfKartuMedisBinding,
        contacts: List<EmergencyContact>
    ) {
        binding.containerPdfContacts.removeAllViews()
        if (contacts.isEmpty()) {
            binding.tvPdfEmptyContacts.visibility = View.VISIBLE
            return
        }

        binding.tvPdfEmptyContacts.visibility = View.GONE
        for (contact in contacts) {
            val itemBinding = ItemPdfKontakDaruratBinding.inflate(
                inflater,
                binding.containerPdfContacts,
                false
            )
            itemBinding.tvPdfContactInitials.text = contact.initials()
            itemBinding.tvPdfContactName.text = contact.nama
            itemBinding.tvPdfContactPrimaryBadge.visibility =
                if (contact.isUtama) View.VISIBLE else View.GONE
            itemBinding.tvPdfContactRelationPhone.text =
                "${contact.hubungan} • ${contact.nomorTelepon}"
            binding.containerPdfContacts.addView(itemBinding.root)
        }
    }

    private fun writePdfToDownloads(
        context: Context,
        pdfDocument: PdfDocument,
        fileName: String
    ): Uri {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Gagal membuat file di folder Downloads")

        try {
            resolver.openOutputStream(uri)?.use { outputStream ->
                pdfDocument.writeTo(outputStream)
            } ?: error("Gagal membuka stream file PDF")

            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return uri
        } catch (err: Exception) {
            resolver.delete(uri, null, null)
            throw err
        }
    }

    private fun currentTimestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
}
