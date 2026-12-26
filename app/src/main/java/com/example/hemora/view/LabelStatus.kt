package com.example.hemora.view

import androidx.annotation.StringRes
import com.example.hemora.R
import com.example.hemora.viewmodel.StatusHasil
import com.example.hemora.viewmodel.StatusPermintaan
import com.example.hemora.viewmodel.StatusVerifikasi

// # Mengubah nilai status_verifikasi menjadi teks tampilan
@StringRes
fun labelStatusVerifikasi(status: String?): Int = when (status) {
    StatusVerifikasi.MENUNGGU -> R.string.status_menunggu
    StatusVerifikasi.TERVERIFIKASI -> R.string.status_terverifikasi
    StatusVerifikasi.DITOLAK -> R.string.status_ditolak
    else -> R.string.strip
}

// # Mengubah nilai status_permintaan menjadi teks tampilan
@StringRes
fun labelStatusPermintaan(status: String?): Int = when (status) {
    StatusPermintaan.MENUNGGU -> R.string.status_menunggu
    StatusPermintaan.DISETUJUI -> R.string.status_disetujui
    StatusPermintaan.DITOLAK -> R.string.status_ditolak
    StatusPermintaan.TERPENUHI -> R.string.status_terpenuhi
    else -> R.string.strip
}

// # Mengubah nilai status_hasil menjadi teks tampilan
@StringRes
fun labelStatusHasil(status: String?): Int = when (status) {
    StatusHasil.BERHASIL -> R.string.hasil_berhasil
    StatusHasil.GAGAL -> R.string.hasil_gagal
    StatusHasil.TIDAK_LAYAK -> R.string.hasil_tidak_layak
    else -> R.string.strip
}
