package com.example.hemora.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// # Satu baris stok darah dari API
@Serializable
data class StokData(
    val id: Int = 0,
    @SerialName("golongan_darah") val golonganDarah: String = "",
    @SerialName("jumlah_kantong") val jumlahKantong: Int = 0,
    @SerialName("batas_minimum") val batasMinimum: Int = 0,
    @SerialName("terakhir_diperbarui") val terakhirDiperbarui: String = "",
    @SerialName("stok_menipis") val stokMenipis: Boolean = false // # true jika jumlah ≤ batas minimum (REQ-35)
)

// # Respons GET /api/stok (daftar)
@Serializable
data class StokListResponse(
    val pesan: String = "",
    val data: List<StokData> = emptyList()
)

// # Respons GET /api/stok/{id} (detail)
@Serializable
data class StokResponse(
    val pesan: String = "",
    val data: StokData? = null
)

// # Body request tambah/ubah stok; golonganDarah hanya dikirim saat tambah (REQ-28, REQ-32)
@Serializable
data class StokRequest(
    @SerialName("golongan_darah") val golonganDarah: String? = null,
    @SerialName("jumlah_kantong") val jumlahKantong: Int,
    @SerialName("batas_minimum") val batasMinimum: Int
)