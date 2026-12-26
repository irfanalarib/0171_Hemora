package com.example.hemora.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// # Satu data riwayat donor dari API
@Serializable
data class RiwayatData(
    val id: Int = 0,
    @SerialName("id_pendonor") val idPendonor: Int = 0,
    @SerialName("id_admin") val idAdmin: Int? = null,
    @SerialName("id_jadwal") val idJadwal: Int? = null,
    @SerialName("id_permintaan") val idPermintaan: Int? = null,
    @SerialName("golongan_darah") val golonganDarah: String = "",
    @SerialName("jumlah_kantong") val jumlahKantong: Int = 0,
    @SerialName("tanggal_donor") val tanggalDonor: String = "",
    @SerialName("status_hasil") val statusHasil: String = "",
    @SerialName("nama_pendonor") val namaPendonor: String = ""
)

// # Respons daftar riwayat donor
@Serializable
data class RiwayatListResponse(
    val pesan: String = "",
    val data: List<RiwayatData> = emptyList()
)

// # Respons detail riwayat donor
@Serializable
data class RiwayatResponse(
    val pesan: String = "",
    val data: RiwayatData? = null
)

// # Body tambah/ubah riwayat; idPendonor hanya dikirim saat tambah, nilai null tidak dikirim
@Serializable
data class RiwayatRequest(
    @SerialName("id_pendonor") val idPendonor: Int? = null,
    @SerialName("id_jadwal") val idJadwal: Int? = null,
    @SerialName("id_permintaan") val idPermintaan: Int? = null,
    @SerialName("golongan_darah") val golonganDarah: String,
    @SerialName("jumlah_kantong") val jumlahKantong: Int,
    @SerialName("tanggal_donor") val tanggalDonor: String,
    @SerialName("status_hasil") val statusHasil: String
)
