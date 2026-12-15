package com.example.hemora.apiservice

import com.example.hemora.modeldata.PendonorListResponse
import com.example.hemora.modeldata.PendonorRequest
import com.example.hemora.modeldata.PendonorResponse
import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.VerifikasiRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// # Endpoint data pendonor (khusus Admin)
interface ServiceApiPendonor {

    @GET("pendonor")
    suspend fun getPendonor(): Response<PendonorListResponse>

    @GET("pendonor/{id}")
    suspend fun getSatuPendonor(@Path("id") id: Int): Response<PendonorResponse>

    @POST("pendonor")
    suspend fun postPendonor(@Body request: PendonorRequest): Response<PesanResponse>

    @PUT("pendonor/{id}")
    suspend fun editPendonor(@Path("id") id: Int, @Body request: PendonorRequest): Response<PesanResponse>

    @PUT("pendonor/{id}/verifikasi")
    suspend fun verifikasiPendonor(@Path("id") id: Int, @Body request: VerifikasiRequest): Response<PesanResponse>

    @DELETE("pendonor/{id}")
    suspend fun hapusPendonor(@Path("id") id: Int): Response<PesanResponse>
}