package com.example.hemora.viewmodel.permintaan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.repositori.RepositoryPermintaan
import com.example.hemora.repositori.SessionManager
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.HttpURLConnection

// # ViewModel daftar dan pencarian permintaan aktif untuk Pendonor (UC-05)
class PermintaanAktifViewModel(
    private val repositoryPermintaan: RepositoryPermintaan,
    private val sessionManager: SessionManager
) : ViewModel() {

    var statusUiPermintaan: StatusUiPermintaan by mutableStateOf(StatusUiPermintaan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var semuaPermintaan: List<PermintaanData> = emptyList()

    // # Memuat permintaan aktif, golongan Pendonor diurutkan lebih dulu oleh API
    fun loadPermintaan() {
        viewModelScope.launch {
            statusUiPermintaan = StatusUiPermintaan.Loading
            statusUiPermintaan = try {
                val response = repositoryPermintaan.getPermintaanAktif()
                when {
                    response.isSuccessful -> {
                        semuaPermintaan = response.body()?.data ?: emptyList()
                        StatusUiPermintaan.Success(filterList(semuaPermintaan, searchQuery))
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiPermintaan.Unauthorized
                    }
                    else -> StatusUiPermintaan.Error
                }
            } catch (e: IOException) {
                StatusUiPermintaan.Error
            } catch (e: Exception) {
                StatusUiPermintaan.Error
            }
        }
    }

    // # Memperbarui kata kunci pencarian
    fun updateSearchQuery(query: String) {
        searchQuery = query
        if (statusUiPermintaan is StatusUiPermintaan.Success) {
            statusUiPermintaan = StatusUiPermintaan.Success(filterList(semuaPermintaan, query))
        }
    }

    // # Memfilter berdasarkan golongan darah, lokasi, atau status
    private fun filterList(list: List<PermintaanData>, query: String): List<PermintaanData> {
        if (query.isBlank()) return list
        val keyword = query.trim().lowercase()
        return list.filter {
            it.golonganDarah.lowercase().contains(keyword) ||
                    it.lokasi.lowercase().contains(keyword) ||
                    it.statusPermintaan.contains(keyword)
        }
    }
}
