package com.example.hemora.view

import androidx.annotation.StringRes
import com.example.hemora.R
import com.example.hemora.viewmodel.StatusVerifikasi

// # Mengubah nilai status_verifikasi menjadi teks tampilan
@StringRes
fun labelStatusVerifikasi(status: String?): Int = when (status) {
    StatusVerifikasi.MENUNGGU -> R.string.status_menunggu
    StatusVerifikasi.TERVERIFIKASI -> R.string.status_terverifikasi
    StatusVerifikasi.DITOLAK -> R.string.status_ditolak
    else -> R.string.strip
}