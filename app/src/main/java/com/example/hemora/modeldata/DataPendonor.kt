package com.example.hemora.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// # Satu data pendonor dari API
@Serializable
data class PendonorData(
    val id: Int = 0,
    @SerialName("nama_lengkap") val namaLengkap: String = "",
    val email: String = "",
    @SerialName("golongan_darah") val golonganDarah: String = "",
    @SerialName("no_telepon") val noTelepon: String = "",
    @SerialName("status_verifikasi") val statusVerifikasi: String = "",
    @SerialName("tanggal_donor_terakhir") val tanggalDonorTerakhir: String? = null,
    @SerialName("tanggal_dibuat") val tanggalDibuat: String = ""
)

// # Respons daftar pendonor
@Serializable
data class PendonorListResponse(
    val pesan: String = "",
    val data: List<PendonorData> = emptyList()
)

// # Respons detail pendonor
@Serializable
data class PendonorResponse(
    val pesan: String = "",
    val data: PendonorData? = null
)

// # Body tambah/ubah pendonor; kataSandi hanya dikirim saat tambah
@Serializable
data class PendonorRequest(
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    @SerialName("no_telepon") val noTelepon: String,
    @SerialName("golongan_darah") val golonganDarah: String,
    @SerialName("kata_sandi") val kataSandi: String? = null
)

// # Body verifikasi pendonor (REQ-20)
@Serializable
data class VerifikasiRequest(
    @SerialName("status_verifikasi") val statusVerifikasi: String
)