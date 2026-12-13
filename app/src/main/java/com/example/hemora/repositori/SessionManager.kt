package com.example.hemora.repositori

import android.content.Context
import android.content.SharedPreferences

// # Pengelola sesi login di perangkat menggunakan SharedPreferences
class SessionManager(context: Context) {

    // # Membuka/membuat file penyimpanan lokal khusus aplikasi
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        // # Nama file dan kunci penyimpanan (konstanta agar tidak salah ketik)
        private const val PREF_NAME = "hemora_session"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_PERAN = "peran"
        private const val KEY_NAMA = "nama_lengkap"
    }

    // # Menyimpan token, peran, dan nama setelah login berhasil (REQ-9)
    fun saveAuthSession(accessToken: String, refreshToken: String, peran: String, namaLengkap: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putString(KEY_PERAN, peran)
            .putString(KEY_NAMA, namaLengkap)
            .apply()
    }

    // # Mengambil access token untuk header Authorization
    fun getToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    // # Mengambil refresh token untuk meminta access token baru
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)
}