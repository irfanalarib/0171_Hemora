package com.example.hemora.repositori

import com.example.hemora.apiservice.ServiceApiAuth
import com.example.hemora.modeldata.LoginRequest
import com.example.hemora.modeldata.LoginResponse
import com.example.hemora.modeldata.RegisterRequest
import com.example.hemora.modeldata.RegisterResponse
import retrofit2.Response

// # Kontrak repository autentikasi yang dipakai ViewModel
interface RepositoryAuth {
    suspend fun register(request: RegisterRequest): Response<RegisterResponse>
    suspend fun login(request: LoginRequest): Response<LoginResponse>
}