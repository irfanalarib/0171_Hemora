package com.example.hemora.repositori

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

// # Hasil menyimpan dokumen pendonor
sealed interface HasilSimpanDokumen {
    data class Berhasil(val file: File) : HasilSimpanDokumen
    object FormatSalah : HasilSimpanDokumen
    object UkuranBesar : HasilSimpanDokumen
    object Gagal : HasilSimpanDokumen
}

// # Dokumen Pendonor (JPG/PNG/PDF) hanya disimpan di app-specific storage, dipisah per akun (UC-11)
class PenyimpananDokumen(
    private val context: Context,
    private val sessionManager: SessionManager
) {

    companion object {
        // # TAMBAHAN: batas 2 MB disamakan dengan surat pengantar
        const val UKURAN_MAKS = 2L * 1024 * 1024
        val TIPE_DIIZINKAN = arrayOf("image/jpeg", "image/png", "application/pdf")
        private val EKSTENSI = mapOf(
            "image/jpeg" to "jpg",
            "image/png" to "png",
            "application/pdf" to "pdf"
        )

        // # Nama tampilan tanpa penanda waktu, misalnya "kartu_donor.pdf"
        fun namaTampil(file: File): String =
            "${file.nameWithoutExtension.substringBeforeLast('_')}.${file.extension}"

        // # true jika file berformat PDF
        fun isPdf(file: File): Boolean = file.extension.equals("pdf", ignoreCase = true)
    }

    // # TAMBAHAN: folder per akun (peran_id) agar akun lain di perangkat yang sama tidak melihat dokumen ini
    private val folder: File
        get() {
            val akun = "${sessionManager.getPeran()}_${sessionManager.getIdPengguna() ?: "umum"}"
            return File(context.filesDir, "dokumen/$akun").apply { mkdirs() }
        }

    // # Daftar dokumen tersimpan, terbaru di atas
    fun daftar(): List<File> =
        folder.listFiles()?.filter { it.isFile }?.sortedByDescending { it.lastModified() } ?: emptyList()

    // # Membaca nama asli file dari pemilih dokumen
    private fun namaFile(uri: Uri): String? =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }

    // # Menyalin file pilihan ke penyimpanan aplikasi; format dan ukuran diperiksa
    fun simpan(uri: Uri): HasilSimpanDokumen {
        val resolver = context.contentResolver
        val ekstensi = EKSTENSI[resolver.getType(uri)] ?: return HasilSimpanDokumen.FormatSalah
        val namaDasar = namaFile(uri)
            ?.substringBeforeLast('.')
            ?.replace(Regex("[^A-Za-z0-9 _-]"), "_")
            ?.take(50)
            ?.ifBlank { null }
            ?: "dokumen"
        val tujuan = File(folder, "${namaDasar}_${System.currentTimeMillis()}.$ekstensi")
        val input = try {
            resolver.openInputStream(uri)
        } catch (e: Exception) {
            null
        } ?: return HasilSimpanDokumen.Gagal

        return try {
            var total = 0L
            input.use { masuk ->
                tujuan.outputStream().use { keluar ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val dibaca = masuk.read(buffer)
                        if (dibaca < 0) break
                        total += dibaca
                        if (total > UKURAN_MAKS) break
                        keluar.write(buffer, 0, dibaca)
                    }
                }
            }
            if (total > UKURAN_MAKS) {
                tujuan.delete()
                HasilSimpanDokumen.UkuranBesar
            } else {
                HasilSimpanDokumen.Berhasil(tujuan)
            }
        } catch (e: Exception) {
            tujuan.delete()
            HasilSimpanDokumen.Gagal
        }
    }

    // # Menghapus dokumen dari penyimpanan aplikasi
    fun hapus(file: File): Boolean = file.delete()
}
