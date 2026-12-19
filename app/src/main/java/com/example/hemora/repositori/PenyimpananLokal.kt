package com.example.hemora.repositori

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.InputStream

// # Hasil menyalin file pilihan pengguna
sealed interface HasilSalinFile {
    data class Berhasil(val file: File, val mimeType: String) : HasilSalinFile
    object FormatSalah : HasilSalinFile
    object UkuranBesar : HasilSalinFile
    object Gagal : HasilSalinFile
}

// # TAMBAHAN (REQ-87, REQ-88, REQ-93): simpan dan baca file surat di app-specific storage
class PenyimpananLokal(private val context: Context) {

    companion object {
        const val UKURAN_MAKS = 2L * 1024 * 1024
        private val FORMAT_SURAT = mapOf("image/jpeg" to "jpg", "image/png" to "png")
    }

    // # Folder surat di penyimpanan internal milik aplikasi
    private fun folderSurat(): File = File(context.filesDir, "surat").apply { mkdirs() }

    // # Menyalin foto surat pilihan pengguna; menolak selain JPG/PNG atau lebih dari 2 MB
    fun salinSurat(uri: Uri): HasilSalinFile {
        val mime = context.contentResolver.getType(uri) ?: return HasilSalinFile.FormatSalah
        val ekstensi = FORMAT_SURAT[mime] ?: return HasilSalinFile.FormatSalah
        return try {
            val tujuan = File(folderSurat(), "pilihan_${System.currentTimeMillis()}.$ekstensi")
            val masuk = context.contentResolver.openInputStream(uri) ?: return HasilSalinFile.Gagal
            masuk.use { input -> tujuan.outputStream().use { output -> input.copyTo(output) } }
            if (tujuan.length() > UKURAN_MAKS) {
                tujuan.delete()
                HasilSalinFile.UkuranBesar
            } else {
                HasilSalinFile.Berhasil(tujuan, mime)
            }
        } catch (e: Exception) {
            HasilSalinFile.Gagal
        }
    }

    // # Lokasi salinan lokal berdasarkan nama file surat di server
    fun fileSurat(pathServer: String): File =
        File(folderSurat(), pathServer.substringAfterLast('/'))

    // # Memberi nama salinan lokal sesuai nama file di server
    fun tandaiSurat(file: File, pathServer: String) {
        if (pathServer.isBlank()) return
        val tujuan = fileSurat(pathServer)
        if (file.absolutePath != tujuan.absolutePath) file.renameTo(tujuan)
    }

    // # Menyimpan surat hasil unduhan dari server
    fun simpanSurat(pathServer: String, isi: InputStream): File {
        val tujuan = fileSurat(pathServer)
        isi.use { input -> tujuan.outputStream().use { output -> input.copyTo(output) } }
        return tujuan
    }

    // # Menghapus salinan lokal surat berdasarkan path server
    fun hapusSurat(pathServer: String) {
        if (pathServer.isNotBlank()) fileSurat(pathServer).delete()
    }

    // # Menghapus file lokal jika ada
    fun hapusFile(file: File?) {
        file?.delete()
    }
}