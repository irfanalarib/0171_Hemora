package com.example.hemora.repositori

import com.example.hemora.apiservice.ServiceApiPendonor
import com.example.hemora.modeldata.PendonorListResponse
import com.example.hemora.modeldata.PendonorRequest
import com.example.hemora.modeldata.PendonorResponse
import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.VerifikasiRequest
import retrofit2.Response

// # Kontrak repository data pendonor
interface RepositoryPendonor {
    suspend fun getPendonor(): Response<PendonorListResponse>
    suspend fun getSatuPendonor(id: Int): Response<PendonorResponse>
    suspend fun postPendonor(request: PendonorRequest): Response<PesanResponse>
    suspend fun editPendonor(id: Int, request: PendonorRequest): Response<PesanResponse>
    suspend fun verifikasiPendonor(id: Int, request: VerifikasiRequest): Response<PesanResponse>
    suspend fun hapusPendonor(id: Int): Response<PesanResponse>
}

// # Implementasi jaringan repository pendonor
class JaringanRepositoryPendonor(
    private val serviceApiPendonor: ServiceApiPendonor
) : RepositoryPendonor {

    override suspend fun getPendonor(): Response<PendonorListResponse> =
        serviceApiPendonor.getPendonor()

    override suspend fun getSatuPendonor(id: Int): Response<PendonorResponse> =
        serviceApiPendonor.getSatuPendonor(id)

    override suspend fun postPendonor(request: PendonorRequest): Response<PesanResponse> =
        serviceApiPendonor.postPendonor(request)

    override suspend fun editPendonor(id: Int, request: PendonorRequest): Response<PesanResponse> =
        serviceApiPendonor.editPendonor(id, request)

    override suspend fun verifikasiPendonor(id: Int, request: VerifikasiRequest): Response<PesanResponse> =
        serviceApiPendonor.verifikasiPendonor(id, request)

    override suspend fun hapusPendonor(id: Int): Response<PesanResponse> =
        serviceApiPendonor.hapusPendonor(id)
}