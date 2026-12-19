package com.example.hemora.apiservice

import com.example.hemora.modeldata.PermintaanListResponse
import com.example.hemora.modeldata.PermintaanResponse
import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.SetujuiResponse
import com.example.hemora.modeldata.SimpanPermintaanResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming

// # Endpoint permintaan darah; buat dan ubah memakai multipart (REQ-89)
interface ServiceApiPermintaan {

    @GET("permintaan")
    suspend fun getPermintaan(): Response<PermintaanListResponse>

    @GET("permintaan/aktif")
    suspend fun getPermintaanAktif(): Response<PermintaanListResponse>

    @GET("permintaan/{id}")
    suspend fun getSatuPermintaan(@Path("id") id: Int): Response<PermintaanResponse>

    @Multipart
    @POST("permintaan")
    suspend fun postPermintaan(
        @Part("golongan_darah") golonganDarah: RequestBody,
        @Part("jumlah_kantong") jumlahKantong: RequestBody,
        @Part("nama_rumah_sakit_atau_lokasi") lokasi: RequestBody,
        @Part surat: MultipartBody.Part
    ): Response<SimpanPermintaanResponse>

    @Multipart
    @PUT("permintaan/{id}")
    suspend fun editPermintaan(
        @Path("id") id: Int,
        @Part("golongan_darah") golonganDarah: RequestBody,
        @Part("jumlah_kantong") jumlahKantong: RequestBody,
        @Part("nama_rumah_sakit_atau_lokasi") lokasi: RequestBody,
        @Part surat: MultipartBody.Part?
    ): Response<PesanResponse>

    @DELETE("permintaan/{id}")
    suspend fun hapusPermintaan(@Path("id") id: Int): Response<PesanResponse>

    @PUT("permintaan/{id}/setujui")
    suspend fun setujuiPermintaan(@Path("id") id: Int): Response<SetujuiResponse>

    @PUT("permintaan/{id}/tolak")
    suspend fun tolakPermintaan(@Path("id") id: Int): Response<PesanResponse>

    @PUT("permintaan/{id}/terpenuhi")
    suspend fun tandaiTerpenuhi(@Path("id") id: Int): Response<PesanResponse>

    @Streaming
    @GET("permintaan/{id}/surat")
    suspend fun unduhSurat(@Path("id") id: Int): Response<ResponseBody>
}