package com.example.hemora.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// # Body request POST /api/auth/register (UC-01)
@Serializable
data class RegisterRequest(
    val peran: String, // # "pendonor" atau "pemohon"
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    @SerialName("kata_sandi") val kataSandi: String,
    @SerialName("no_telepon") val noTelepon: String,
    // # Wajib untuk Pendonor, opsional untuk Pemohon (REQ-1, REQ-2)
    @SerialName("golongan_darah") val golonganDarah: String? = null
)

// # Body request POST /api/auth/login (UC-02)
@Serializable
data class LoginRequest(
    val email: String,
    @SerialName("kata_sandi") val kataSandi: String
)

// # Body request POST /api/auth/refresh (REQ-12)
@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)


// # Data pengguna di dalam respons login
@Serializable
data class UserData(
    val id: Int = 0,
    @SerialName("nama_lengkap") val namaLengkap: String = "",
    val email: String = "",
    @SerialName("status_verifikasi") val statusVerifikasi: String? = null // # hanya Pendonor
)

// # Isi "data" respons login: dua token, peran, dan data pengguna (REQ-9)
@Serializable
data class LoginData(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = "",
    val peran: String = "",
    val pengguna: UserData? = null
)

// # Respons POST /api/auth/login → { "pesan": "...", "data": {...} }
@Serializable
data class LoginResponse(
    val pesan: String = "",
    val data: LoginData? = null
)

// # Isi "data" respons register (tanpa token, REQ-7)
@Serializable
data class RegisterData(
    val id: Int = 0,
    val peran: String = ""
)

// # Respons POST /api/auth/register
@Serializable
data class RegisterResponse(
    val pesan: String = "",
    val data: RegisterData? = null
)


// # Isi "data" respons refresh: access token baru
@Serializable
data class RefreshData(
    @SerialName("access_token") val accessToken: String = ""
)

// # Respons POST /api/auth/refresh
@Serializable
data class RefreshResponse(
    val pesan: String = "",
    val data: RefreshData? = null
)