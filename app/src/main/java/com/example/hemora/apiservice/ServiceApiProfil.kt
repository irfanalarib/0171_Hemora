package com.example.hemora.apiservice

import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.ProfilResponse
import com.example.hemora.modeldata.UpdateProfilRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

// # Endpoint profil; access token ditambahkan otomatis oleh authInterceptor
interface ServiceApiProfil {

    // # Mengambil data profil pengguna yang sedang login
    @GET("profil")
    suspend fun getProfil(): Response<ProfilResponse>

    // # Menyimpan perubahan nama, telepon, dan golongan darah
    @PUT("profil")
    suspend fun updateProfil(@Body request: UpdateProfilRequest): Response<PesanResponse>
}