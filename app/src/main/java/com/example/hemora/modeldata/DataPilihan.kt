package com.example.hemora.modeldata

import com.example.hemora.R
import com.example.hemora.repositori.SessionManager

// # Pilihan golongan darah untuk RadioButton
object DataGolonganDarah {
    val daftarGolongan = listOf(
        R.string.gol_a,
        R.string.gol_b,
        R.string.gol_ab,
        R.string.gol_o
    )
}

// # Pilihan jenis akun saat Register: (nilai untuk API, teks tampilan)
object DataPeran {
    val daftarPeran = listOf(
        SessionManager.PERAN_PENDONOR to R.string.peran_pendonor,
        SessionManager.PERAN_PEMOHON to R.string.peran_pemohon
    )
}