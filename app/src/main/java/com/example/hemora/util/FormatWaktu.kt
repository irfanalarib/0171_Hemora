package com.example.hemora.util

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMAT_MYSQL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

private val FORMAT_TAMPIL = DateTimeFormatter.ofPattern("d MMMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))

private val FORMAT_TAMPIL_SINGKAT = DateTimeFormatter.ofPattern("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))

// # TAMBAHAN (REQ-37): mengubah waktu MySQL menjadi format Indonesia
fun formatWaktu(teks: String): String = try {
    LocalDateTime.parse(teks, FORMAT_MYSQL).format(FORMAT_TAMPIL)
} catch (e: Exception) {
    teks
}

// # TAMBAHAN (UI): versi singkat "30 Des 2026, 20.51" untuk kolom tabel yang sempit
fun formatWaktuSingkat(teks: String): String = try {
    LocalDateTime.parse(teks, FORMAT_MYSQL).format(FORMAT_TAMPIL_SINGKAT)
} catch (e: Exception) {
    teks
}