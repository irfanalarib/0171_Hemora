package com.example.hemora.apiservice

import com.example.hemora.modeldata.LoginRequest
import com.example.hemora.modeldata.LoginResponse
import com.example.hemora.modeldata.RefreshRequest
import com.example.hemora.modeldata.RefreshResponse
import com.example.hemora.modeldata.RegisterRequest
import com.example.hemora.modeldata.RegisterResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// # Interface Retrofit untuk endpoint autentikasi (alamat = baseUrl + teks @POST)
interface ServiceApiAuth {

    // # Endpoint registrasi akun Pendonor/Pemohon
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    // # Endpoint login untuk mendapatkan access token dan refresh token
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // # TAMBAHAN (REQ-12): endpoint refresh token.
    // # Memakai Call (bukan suspend) karena dipanggil dari Authenticator OkHttp yang tidak memakai coroutine
    @POST("auth/refresh")
    fun refresh(@Body request: RefreshRequest): Call<RefreshResponse>
}