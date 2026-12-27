package com.example.hemora.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// # Satu data jadwal donor dari API; jenis = kegiatan atau pribadi
@Serializable
data class JadwalData(
    val id: Int = 0,
    @SerialName("id_admin") val idAdmin: Int? = null,
    @SerialName("id_pendonor") val idPendonor: Int? = null,
    @SerialName("nama_lokasi") val namaLokasi: String = "",
    @SerialName("alamat_lokasi") val alamatLokasi: String = "",
    @SerialName("tanggal_jadwal") val tanggalJadwal: String = "",
    @SerialName("waktu_jadwal") val waktuJadwal: String = "",
    val kuota: Int = 0,
    @SerialName("status_jadwal") val statusJadwal: String = "",
    val jenis: String = "",
    @SerialName("nama_pendonor") val namaPendonor: String? = null
)

// # Respons daftar jadwal
@Serializable
data class JadwalListResponse(
    val pesan: String = "",
    val data: List<JadwalData> = emptyList()
)

// # Respons detail jadwal
@Serializable
data class JadwalResponse(
    val pesan: String = "",
    val data: JadwalData? = null
)

// # Body tambah/ubah jadwal; kuota dan status tidak dikirim untuk jadwal pribadi
@Serializable
data class JadwalRequest(
    @SerialName("nama_lokasi") val namaLokasi: String,
    @SerialName("alamat_lokasi") val alamatLokasi: String,
    @SerialName("tanggal_jadwal") val tanggalJadwal: String,
    @SerialName("waktu_jadwal") val waktuJadwal: String,
    val kuota: Int? = null,
    @SerialName("status_jadwal") val statusJadwal: String? = null
)
