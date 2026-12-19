package com.example.hemora.repositori

import com.example.hemora.apiservice.ServiceApiPermintaan
import com.example.hemora.modeldata.PermintaanListResponse
import com.example.hemora.modeldata.PermintaanResponse
import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.SetujuiResponse
import com.example.hemora.modeldata.SimpanPermintaanResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response

// # Kontrak repository permintaan darah
interface RepositoryPermintaan {
    suspend fun getPermintaan(): Response<PermintaanListResponse>
    suspend fun getPermintaanAktif(): Response<PermintaanListResponse>
    suspend fun getSatuPermintaan(id: Int): Response<PermintaanResponse>
    suspend fun postPermintaan(
        golonganDarah: RequestBody,
        jumlahKantong: RequestBody,
        lokasi: RequestBody,
        surat: MultipartBody.Part
    ): Response<SimpanPermintaanResponse>
    suspend fun editPermintaan(
        id: Int,
        golonganDarah: RequestBody,
        jumlahKantong: RequestBody,
        lokasi: RequestBody,
        surat: MultipartBody.Part?
    ): Response<PesanResponse>
    suspend fun hapusPermintaan(id: Int): Response<PesanResponse>
    suspend fun setujuiPermintaan(id: Int): Response<SetujuiResponse>
    suspend fun tolakPermintaan(id: Int): Response<PesanResponse>
    suspend fun tandaiTerpenuhi(id: Int): Response<PesanResponse>
    suspend fun unduhSurat(id: Int): Response<ResponseBody>
}

// # Implementasi jaringan repository permintaan
class JaringanRepositoryPermintaan(
    private val serviceApiPermintaan: ServiceApiPermintaan
) : RepositoryPermintaan {

    override suspend fun getPermintaan(): Response<PermintaanListResponse> =
        serviceApiPermintaan.getPermintaan()

    override suspend fun getPermintaanAktif(): Response<PermintaanListResponse> =
        serviceApiPermintaan.getPermintaanAktif()

    override suspend fun getSatuPermintaan(id: Int): Response<PermintaanResponse> =
        serviceApiPermintaan.getSatuPermintaan(id)

    override suspend fun postPermintaan(
        golonganDarah: RequestBody,
        jumlahKantong: RequestBody,
        lokasi: RequestBody,
        surat: MultipartBody.Part
    ): Response<SimpanPermintaanResponse> =
        serviceApiPermintaan.postPermintaan(golonganDarah, jumlahKantong, lokasi, surat)

    override suspend fun editPermintaan(
        id: Int,
        golonganDarah: RequestBody,
        jumlahKantong: RequestBody,
        lokasi: RequestBody,
        surat: MultipartBody.Part?
    ): Response<PesanResponse> =
        serviceApiPermintaan.editPermintaan(id, golonganDarah, jumlahKantong, lokasi, surat)

    override suspend fun hapusPermintaan(id: Int): Response<PesanResponse> =
        serviceApiPermintaan.hapusPermintaan(id)

    override suspend fun setujuiPermintaan(id: Int): Response<SetujuiResponse> =
        serviceApiPermintaan.setujuiPermintaan(id)

    override suspend fun tolakPermintaan(id: Int): Response<PesanResponse> =
        serviceApiPermintaan.tolakPermintaan(id)

    override suspend fun tandaiTerpenuhi(id: Int): Response<PesanResponse> =
        serviceApiPermintaan.tandaiTerpenuhi(id)

    override suspend fun unduhSurat(id: Int): Response<ResponseBody> =
        serviceApiPermintaan.unduhSurat(id)
}