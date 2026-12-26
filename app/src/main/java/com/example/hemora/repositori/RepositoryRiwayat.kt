package com.example.hemora.repositori

import com.example.hemora.apiservice.ServiceApiRiwayat
import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.RiwayatListResponse
import com.example.hemora.modeldata.RiwayatRequest
import com.example.hemora.modeldata.RiwayatResponse
import retrofit2.Response

// # Kontrak repository riwayat donor
interface RepositoryRiwayat {
    suspend fun getRiwayat(): Response<RiwayatListResponse>
    suspend fun getSatuRiwayat(id: Int): Response<RiwayatResponse>
    suspend fun postRiwayat(request: RiwayatRequest): Response<PesanResponse>
    suspend fun editRiwayat(id: Int, request: RiwayatRequest): Response<PesanResponse>
    suspend fun hapusRiwayat(id: Int): Response<PesanResponse>
}

// # Implementasi jaringan repository riwayat donor
class JaringanRepositoryRiwayat(
    private val serviceApiRiwayat: ServiceApiRiwayat
) : RepositoryRiwayat {

    override suspend fun getRiwayat(): Response<RiwayatListResponse> =
        serviceApiRiwayat.getRiwayat()

    override suspend fun getSatuRiwayat(id: Int): Response<RiwayatResponse> =
        serviceApiRiwayat.getSatuRiwayat(id)

    override suspend fun postRiwayat(request: RiwayatRequest): Response<PesanResponse> =
        serviceApiRiwayat.postRiwayat(request)

    override suspend fun editRiwayat(id: Int, request: RiwayatRequest): Response<PesanResponse> =
        serviceApiRiwayat.editRiwayat(id, request)

    override suspend fun hapusRiwayat(id: Int): Response<PesanResponse> =
        serviceApiRiwayat.hapusRiwayat(id)
}
