package com.example.hemora.util

import android.util.Patterns

// # Batas panjang isian (mengikuti Kamus Data dan REQ-3)
object BatasInput {
    const val NAMA_MIN = 3
    const val NAMA_MAX = 120
    const val EMAIL_MAX = 120
    const val SANDI_MIN = 8
    const val SANDI_MAX = 72
    const val TELEPON_MIN = 10
    const val TELEPON_MAX = 13
    const val AWALAN_TELEPON = "08"
}

// # Pola nama: huruf (termasuk huruf beraksen), spasi, titik, apostrof.
private val POLA_NAMA = Regex("""^[\p{L} .']+$""")

// # Mengecek format email memakai pola bawaan Android (REQ-3)
fun String.isValidEmail(): Boolean {
    val email = this.trim()
    return email.length <= BatasInput.EMAIL_MAX && Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

// # Nama: 3-120 karakter, tanpa angka/simbol, minimal ada satu huruf
fun String.isValidNama(): Boolean {
    val nama = this.trim()
    return nama.length in BatasInput.NAMA_MIN..BatasInput.NAMA_MAX &&
            POLA_NAMA.matches(nama) &&
            nama.any { it.isLetter() }
}

// # Nomor telepon: hanya angka 0-9, diawali 08, panjang 10-13
fun String.isValidTelepon(): Boolean =
    this.length in BatasInput.TELEPON_MIN..BatasInput.TELEPON_MAX &&
            this.all { it in '0'..'9' } &&
            this.startsWith(BatasInput.AWALAN_TELEPON)

// # Kata sandi: 8-72 karakter dan tidak mengandung spasi
fun String.isValidKataSandi(): Boolean =
    this.length in BatasInput.SANDI_MIN..BatasInput.SANDI_MAX &&
            this.none { it.isWhitespace() }

// # Menyaring ketikan: hanya angka 0-9 yang diterima, dipotong sesuai panjang maksimal
fun String.hanyaAngka(maks: Int): String = this.filter { it in '0'..'9' }.take(maks)

// # Menyaring ketikan: spasi dibuang, dipotong sesuai panjang maksimal
fun String.tanpaSpasi(maks: Int): String = this.filterNot { it.isWhitespace() }.take(maks)