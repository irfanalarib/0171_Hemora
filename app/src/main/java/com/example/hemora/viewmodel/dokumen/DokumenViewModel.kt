package com.example.hemora.viewmodel.dokumen

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.repositori.HasilSimpanDokumen
import com.example.hemora.repositori.PenyimpananDokumen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// # ViewModel simpan, buka, dan hapus dokumen lokal Pendonor (UC-11)
class DokumenViewModel(private val penyimpananDokumen: PenyimpananDokumen) : ViewModel() {

    var daftarDokumen: List<File> by mutableStateOf(emptyList())
        private set

    var pesanError: Int? by mutableStateOf(null)
        private set

    var dokumenTampil: File? by mutableStateOf(null)
        private set

    var sedangMenyimpan by mutableStateOf(false)
        private set

    init {
        muatDokumen()
    }

    // # Membaca daftar dokumen dari penyimpanan aplikasi
    fun muatDokumen() {
        daftarDokumen = penyimpananDokumen.daftar()
    }

    // # Menyalin dokumen pilihan; TAMBAHAN (NFR): pesan jika format, ukuran, atau proses gagal
    fun simpanDokumen(uri: Uri) {
        viewModelScope.launch {
            sedangMenyimpan = true
            val hasil = withContext(Dispatchers.IO) { penyimpananDokumen.simpan(uri) }
            pesanError = when (hasil) {
                is HasilSimpanDokumen.Berhasil -> null
                is HasilSimpanDokumen.FormatSalah -> R.string.error_format_dokumen
                is HasilSimpanDokumen.UkuranBesar -> R.string.error_ukuran_file
                is HasilSimpanDokumen.Gagal -> R.string.gagal_simpan
            }
            sedangMenyimpan = false
            muatDokumen()
        }
    }

    // # Membuka dokumen; file yang hilang menampilkan pesan, bukan crash
    fun bukaDokumen(file: File) {
        if (file.exists()) {
            pesanError = null
            dokumenTampil = file
        } else {
            pesanError = R.string.file_tidak_ditemukan
            muatDokumen()
        }
    }

    // # Menutup tampilan dokumen
    fun tutupDokumen() {
        dokumenTampil = null
    }

    // # Menghapus dokumen dari perangkat
    fun hapusDokumen(file: File) {
        pesanError = if (penyimpananDokumen.hapus(file)) null else R.string.gagal_hapus
        muatDokumen()
    }
}
