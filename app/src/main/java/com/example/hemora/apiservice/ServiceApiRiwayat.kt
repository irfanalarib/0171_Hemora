package com.example.hemora.apiservice

import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.RiwayatListResponse
import com.example.hemora.modeldata.RiwayatRequest
import com.example.hemora.modeldata.RiwayatResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// # Endpoint riwayat donor: Admin kelola, Pendonor lihat miliknya (UC-07, UC-17)
interface ServiceApiRiwayat {

    @GET("riwayat")
    suspend fun getRiwayat(): Response<RiwayatListResponse>

    @GET("riwayat/{id}")
    suspend fun getSatuRiwayat(@Path("id") id: Int): Response<RiwayatResponse>

    @POST("riwayat")
    suspend fun postRiwayat(@Body request: RiwayatRequest): Response<PesanResponse>

    @PUT("riwayat/{id}")
    suspend fun editRiwayat(@Path("id") id: Int, @Body request: RiwayatRequest): Response<PesanResponse>

    @DELETE("riwayat/{id}")
    suspend fun hapusRiwayat(@Path("id") id: Int): Response<PesanResponse>
}
