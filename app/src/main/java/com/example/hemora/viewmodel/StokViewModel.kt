package com.example.hemora.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.RepositoryStok
import com.example.hemora.repositori.SessionManager
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.HttpURLConnection

// # Status halaman daftar stok (pola StatusUiHewan UCP2)
sealed interface StatusUiStok {
    data class Success(val stok: List<StokData> = listOf()) : StatusUiStok
    object Error : StatusUiStok
    object Loading : StatusUiStok
    object Unauthorized : StatusUiStok // # Sesi habis → kembali ke Login
}

// # ViewModel daftar stok: memuat data dan mencari golongan darah (UC-08, UC-14)
class StokViewModel(
    private val repositoryStok: RepositoryStok,
    private val sessionManager: SessionManager
) : ViewModel() {

    var statusUiStok: StatusUiStok by mutableStateOf(StatusUiStok.Loading)
        private set

    // # Kata kunci pencarian (REQ-31)
    var searchQuery by mutableStateOf("")
        private set

    // # Salinan semua data dari API, dipakai sebagai sumber filter
    private var semuaStok: List<StokData> = emptyList()

    // # Memuat semua stok dari GET /api/stok (REQ-30)
    fun loadStok() {
        viewModelScope.launch {
            statusUiStok = StatusUiStok.Loading
            statusUiStok = try {
                val response = repositoryStok.getStok(null)
                when {
                    response.isSuccessful -> {
                        semuaStok = response.body()?.data ?: emptyList()
                        StatusUiStok.Success(filterList(semuaStok, searchQuery))
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiStok.Unauthorized
                    }
                    else -> StatusUiStok.Error
                }
            } catch (e: IOException) {
                StatusUiStok.Error
            } catch (e: Exception) {
                StatusUiStok.Error
            }
        }
    }

    // # Memperbarui kata kunci dan langsung memfilter daftar
    fun updateSearchQuery(query: String) {
        searchQuery = query
        if (statusUiStok is StatusUiStok.Success) {
            statusUiStok = StatusUiStok.Success(filterList(semuaStok, query))
        }
    }

    // # Filter berdasarkan golongan darah, huruf besar/kecil tidak berpengaruh
    private fun filterList(list: List<StokData>, query: String): List<StokData> {
        if (query.isBlank()) return list
        val keyword = query.trim().uppercase()
        return list.filter { it.golonganDarah.contains(keyword) }
    }
}