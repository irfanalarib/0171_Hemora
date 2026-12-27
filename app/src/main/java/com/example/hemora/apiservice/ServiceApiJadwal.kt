package com.example.hemora.apiservice

import com.example.hemora.modeldata.JadwalListResponse
import com.example.hemora.modeldata.JadwalRequest
import com.example.hemora.modeldata.JadwalResponse
import com.example.hemora.modeldata.PesanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// # Endpoint jadwal donor: Admin kelola, Pendonor lihat dan kelola jadwal pribadi (UC-06, UC-16)
interface ServiceApiJadwal {

    @GET("jadwal")
    suspend fun getJadwal(): Response<JadwalListResponse>

    @GET("jadwal/{id}")
    suspend fun getSatuJadwal(@Path("id") id: Int): Response<JadwalResponse>

    @POST("jadwal")
    suspend fun postJadwal(@Body request: JadwalRequest): Response<PesanResponse>

    @PUT("jadwal/{id}")
    suspend fun editJadwal(@Path("id") id: Int, @Body request: JadwalRequest): Response<PesanResponse>

    @DELETE("jadwal/{id}")
    suspend fun hapusJadwal(@Path("id") id: Int): Response<PesanResponse>
}
