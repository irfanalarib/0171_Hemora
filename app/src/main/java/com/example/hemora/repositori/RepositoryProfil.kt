package com.example.hemora.repositori

import com.example.hemora.apiservice.ServiceApiProfil
import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.ProfilResponse
import com.example.hemora.modeldata.UpdateProfilRequest
import retrofit2.Response

// # Kontrak repository profil yang dipakai BerandaViewModel dan ProfilViewModel
interface RepositoryProfil {
    suspend fun getProfil(): Response<ProfilResponse>
    suspend fun updateProfil(request: UpdateProfilRequest): Response<PesanResponse>
}

// # Implementasi jaringan: meneruskan panggilan ke ServiceApiProfil
class JaringanRepositoryProfil(
    private val serviceApiProfil: ServiceApiProfil
) : RepositoryProfil {

    override suspend fun getProfil(): Response<ProfilResponse> =
        serviceApiProfil.getProfil()

    override suspend fun updateProfil(request: UpdateProfilRequest): Response<PesanResponse> =
        serviceApiProfil.updateProfil(request)
}