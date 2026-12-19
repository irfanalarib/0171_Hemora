package com.example.hemora.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// # Satu data permintaan darah dari API
@Serializable
data class PermintaanData(
    val id: Int = 0,
    @SerialName("id_pemohon") val idPemohon: Int = 0,
    @SerialName("golongan_darah") val golonganDarah: String = "",
    @SerialName("jumlah_kantong") val jumlahKantong: Int = 0,
    @SerialName("jumlah_disalurkan") val jumlahDisalurkan: Int? = null,
    @SerialName("nama_rumah_sakit_atau_lokasi") val lokasi: String = "",
    @SerialName("path_file_surat") val pathFileSurat: String = "",
    @SerialName("status_permintaan") val statusPermintaan: String = "",
    @SerialName("tanggal_dibuat") val tanggalDibuat: String = "",
    @SerialName("nama_pemohon") val namaPemohon: String = "",
    @SerialName("telepon_pemohon") val teleponPemohon: String = "",
    @SerialName("stok_tersedia") val stokTersedia: Int = 0
)

// # Respons daftar permintaan
@Serializable
data class PermintaanListResponse(
    val pesan: String = "",
    val data: List<PermintaanData> = emptyList()
)

// # Respons detail permintaan
@Serializable
data class PermintaanResponse(
    val pesan: String = "",
    val data: PermintaanData? = null
)

// # Id permintaan yang baru dibuat
@Serializable
data class IdPermintaan(
    val id: Int = 0
)

// # Respons buat permintaan
@Serializable
data class SimpanPermintaanResponse(
    val pesan: String = "",
    val data: IdPermintaan? = null
)

// # Hasil persetujuan: jumlah diminta dan disalurkan (REQ-51)
@Serializable
data class SetujuiData(
    @SerialName("jumlah_diminta") val jumlahDiminta: Int = 0,
    @SerialName("jumlah_disalurkan") val jumlahDisalurkan: Int = 0,
    @SerialName("sesuai_stok") val sesuaiStok: Boolean = false
)

// # Respons setujui permintaan
@Serializable
data class SetujuiResponse(
    val pesan: String = "",
    val data: SetujuiData? = null
)