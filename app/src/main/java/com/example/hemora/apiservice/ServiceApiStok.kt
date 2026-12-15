package com.example.hemora.apiservice

import com.example.hemora.modeldata.PesanResponse
import com.example.hemora.modeldata.StokListResponse
import com.example.hemora.modeldata.StokRequest
import com.example.hemora.modeldata.StokResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// # Endpoint stok darah; access token ditambahkan otomatis oleh authInterceptor
interface ServiceApiStok {

    // # Daftar stok; cari = null berarti tampilkan semua (REQ-30, REQ-31)
    @GET("stok")
    suspend fun getStok(@Query("cari") cari: String?): Response<StokListResponse>

    // # Detail satu stok berdasarkan id
    @GET("stok/{id}")
    suspend fun getSatuStok(@Path("id") id: Int): Response<StokResponse>

    // # Tambah stok baru (Admin)
    @POST("stok")
    suspend fun postStok(@Body request: StokRequest): Response<PesanResponse>

    // # Ubah jumlah kantong dan batas minimum (Admin)
    @PUT("stok/{id}")
    suspend fun editStok(@Path("id") id: Int, @Body request: StokRequest): Response<PesanResponse>

    // # Hapus stok (Admin)
    @DELETE("stok/{id}")
    suspend fun hapusStok(@Path("id") id: Int): Response<PesanResponse>
}