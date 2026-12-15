package com.example.hemora.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// # Isi "data" respons GET /api/profil
@Serializable
data class ProfilData(
    val peran: String = "",
    val id: Int = 0,
    @SerialName("nama_lengkap") val namaLengkap: String = "",
    val email: String = "",
    @SerialName("golongan_darah") val golonganDarah: String? = null,  // # Pemohon boleh null
    @SerialName("no_telepon") val noTelepon: String = "",
    @SerialName("status_verifikasi") val statusVerifikasi: String? = null,          // # hanya Pendonor
    @SerialName("tanggal_donor_terakhir") val tanggalDonorTerakhir: String? = null, // # hanya Pendonor, format YYYY-MM-DD
    @SerialName("tanggal_dibuat") val tanggalDibuat: String = ""
)

// # Respons GET /api/profil
@Serializable
data class ProfilResponse(
    val pesan: String = "",
    val data: ProfilData? = null
)

// # Body request PUT /api/profil (REQ-24, REQ-25)
@Serializable
data class UpdateProfilRequest(
    @SerialName("nama_lengkap") val namaLengkap: String,
    @SerialName("no_telepon") val noTelepon: String,
    @SerialName("golongan_darah") val golonganDarah: String? = null // # null = tidak dikirim (Pemohon mengosongkan)
)

// # Respons yang hanya berisi pesan (dipakai PUT/DELETE)
@Serializable
data class PesanResponse(
    val pesan: String = ""
)