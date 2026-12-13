package com.example.hemora.viewmodel

import androidx.lifecycle.ViewModel
import com.example.hemora.repositori.SessionManager

// # ViewModel Beranda: data pengguna yang sedang login dan proses keluar
class BerandaViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    // # Nama dan peran dibaca dari sesi yang tersimpan saat login
    val namaLengkap: String = sessionManager.getNamaLengkap()
    val peran: String = sessionManager.getPeran()

    // # Menghapus kedua token dari perangkat (REQ-15)
    fun logout() {
        sessionManager.clearSession()
    }
}