package com.example.hemora.util

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// # Format waktu dari MySQL (dateStrings: true), contoh "2026-12-15 12:30:00"
private val FORMAT_MYSQL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

// # Format tampilan Indonesia, contoh "15 Desember 2026, 12.30"
private val FORMAT_TAMPIL = DateTimeFormatter.ofPattern("d MMMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))

// # Mengubah teks waktu dari API menjadi format yang mudah dibaca (REQ-37)
fun formatWaktu(teks: String): String = try {
    LocalDateTime.parse(teks, FORMAT_MYSQL).format(FORMAT_TAMPIL)
} catch (e: Exception) {
    teks // # Jika formatnya tidak dikenali, tampilkan apa adanya
}