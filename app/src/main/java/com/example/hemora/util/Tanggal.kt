package com.example.hemora.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val FORMAT_TAMPIL_TANGGAL = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id", "ID"))
private val FORMAT_TANGGAL_SINGKAT = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID"))

// # Tanggal hari ini berformat YYYY-MM-DD
fun hariIni(): String = LocalDate.now().toString()

// # Membaca teks YYYY-MM-DD menjadi LocalDate; null jika format atau tanggal tidak valid
fun String.keTanggal(): LocalDate? = try {
    LocalDate.parse(this.trim())
} catch (e: DateTimeParseException) {
    null
}

// # Mengubah "2026-12-26" menjadi "26 Desember 2026"; teks asli dikembalikan jika tidak valid
fun formatTanggal(tanggal: String): String =
    tanggal.keTanggal()?.format(FORMAT_TAMPIL_TANGGAL) ?: tanggal

// # TAMBAHAN (UI): mengubah "2026-12-26" (atau "2026-12-26 08:00:00") menjadi "26 Des 2026" untuk kartu kecil
fun formatTanggalSingkat(tanggal: String): String =
    tanggal.take(10).keTanggal()?.format(FORMAT_TANGGAL_SINGKAT) ?: tanggal