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