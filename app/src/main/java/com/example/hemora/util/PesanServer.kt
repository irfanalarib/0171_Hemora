package com.example.hemora.util

import com.example.hemora.modeldata.PesanResponse
import kotlinx.serialization.json.Json
import retrofit2.Response

private val jsonPesan = Json { ignoreUnknownKeys = true }

// # TAMBAHAN (NFR Safety): membaca "pesan" dari body error API; null jika tidak ada
fun Response<*>.pesanServer(): String? = try {
    errorBody()?.string()
        ?.let { jsonPesan.decodeFromString(PesanResponse.serializer(), it).pesan }
        ?.ifBlank { null }
} catch (e: Exception) {
    null
}
