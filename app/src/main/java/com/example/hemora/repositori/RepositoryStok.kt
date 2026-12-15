package com.example.hemora.repositori

import com.example.hemora.apiservice.ServiceApiStok
import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.StokListResponse
import com.example.hemora.modeldata.StokRequest
import com.example.hemora.modeldata.StokResponse
import retrofit2.Response

// # Kontrak repository stok darah
interface RepositoryStok {
    suspend fun getStok(cari: String?): Response<StokListResponse>
    suspend fun getSatuStok(id: Int): Response<StokResponse>
    suspend fun postStok(request: StokRequest): Response<PesanResponse>
    suspend fun editStok(id: Int, request: StokRequest): Response<PesanResponse>
    suspend fun hapusStok(id: Int): Response<PesanResponse>
}

// # Implementasi jaringan: meneruskan panggilan ke ServiceApiStok
class JaringanRepositoryStok(
    private val serviceApiStok: ServiceApiStok
) : RepositoryStok {

    override suspend fun getStok(cari: String?): Response<StokListResponse> =
        serviceApiStok.getStok(cari)

    override suspend fun getSatuStok(id: Int): Response<StokResponse> =
        serviceApiStok.getSatuStok(id)

    override suspend fun postStok(request: StokRequest): Response<PesanResponse> =
        serviceApiStok.postStok(request)

    override suspend fun editStok(id: Int, request: StokRequest): Response<PesanResponse> =
        serviceApiStok.editStok(id, request)

    override suspend fun hapusStok(id: Int): Response<PesanResponse> =
        serviceApiStok.hapusStok(id)
}