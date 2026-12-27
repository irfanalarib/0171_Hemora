package com.example.hemora.repositori

import com.example.hemora.apiservice.ServiceApiJadwal
import com.example.hemora.modeldata.JadwalListResponse
import com.example.hemora.modeldata.JadwalRequest
import com.example.hemora.modeldata.JadwalResponse
import com.example.hemora.modeldata.PesanResponse
import retrofit2.Response

// # Kontrak repository jadwal donor
interface RepositoryJadwal {
    suspend fun getJadwal(): Response<JadwalListResponse>
    suspend fun getSatuJadwal(id: Int): Response<JadwalResponse>
    suspend fun postJadwal(request: JadwalRequest): Response<PesanResponse>
    suspend fun editJadwal(id: Int, request: JadwalRequest): Response<PesanResponse>
    suspend fun hapusJadwal(id: Int): Response<PesanResponse>
}

// # Implementasi jaringan repository jadwal donor
class JaringanRepositoryJadwal(
    private val serviceApiJadwal: ServiceApiJadwal
) : RepositoryJadwal {

    override suspend fun getJadwal(): Response<JadwalListResponse> =
        serviceApiJadwal.getJadwal()

    override suspend fun getSatuJadwal(id: Int): Response<JadwalResponse> =
        serviceApiJadwal.getSatuJadwal(id)

    override suspend fun postJadwal(request: JadwalRequest): Response<PesanResponse> =
        serviceApiJadwal.postJadwal(request)

    override suspend fun editJadwal(id: Int, request: JadwalRequest): Response<PesanResponse> =
        serviceApiJadwal.editJadwal(id, request)

    override suspend fun hapusJadwal(id: Int): Response<PesanResponse> =
        serviceApiJadwal.hapusJadwal(id)
}
