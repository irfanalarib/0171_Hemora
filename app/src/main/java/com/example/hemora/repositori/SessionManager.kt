package com.example.hemora.repositori

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONObject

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

        // # Nilai peran dari API, dipakai untuk menentukan Beranda (REQ-13)
        const val PERAN_ADMIN = "admin"
        const val PERAN_PENDONOR = "pendonor"
        const val PERAN_PEMOHON = "pemohon"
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

    // # Mengganti access token lama dengan yang baru hasil refresh (REQ-12)
    fun saveAccessToken(accessToken: String) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, accessToken).apply()
    }

    // # Memperbarui nama setelah profil diubah, agar sapaan di Beranda ikut berubah
    fun saveNamaLengkap(namaLengkap: String) {
        prefs.edit().putString(KEY_NAMA, namaLengkap).apply()
    }

    // # Mengambil access token untuk header Authorization
    fun getToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    // # Mengambil refresh token untuk meminta access token baru
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    // # Mengambil peran pengguna yang sedang login
    fun getPeran(): String = prefs.getString(KEY_PERAN, "") ?: ""

    // # Mengambil nama pengguna untuk sapaan di Beranda
    fun getNamaLengkap(): String = prefs.getString(KEY_NAMA, "") ?: ""

    // # TAMBAHAN (UC-11): membaca id pengguna dari payload token JWT; null jika tidak terbaca
    fun getIdPengguna(): String? {
        val token = getRefreshToken() ?: getToken() ?: return null
        return try {
            val payload = token.split(".").getOrNull(1) ?: return null
            val isi = String(Base64.decode(payload, Base64.URL_SAFE), Charsets.UTF_8)
            JSONObject(isi).opt("id")?.toString()
        } catch (e: Exception) {
            null
        }
    }

    // # Mengecek apakah pengguna sudah login (token tersedia)
    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    // # Menghapus semua data sesi saat Keluar (REQ-15)
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
