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

// # Nilai status_permintaan dari database
object StatusPermintaan {
    const val MENUNGGU = "menunggu"
    const val DISETUJUI = "disetujui"
    const val DITOLAK = "ditolak"
    const val TERPENUHI = "terpenuhi"
}

// # Status halaman daftar permintaan
sealed interface StatusUiPermintaan {
    data class Success(val permintaan: List<PermintaanData> = listOf()) : StatusUiPermintaan
    object Error : StatusUiPermintaan
    object Loading : StatusUiPermintaan
    object Unauthorized : StatusUiPermintaan
}

// # ViewModel daftar dan pencarian permintaan (REQ-42, REQ-43, REQ-46)
class PermintaanViewModel(
    private val repositoryPermintaan: RepositoryPermintaan,
    private val sessionManager: SessionManager
) : ViewModel() {

    var statusUiPermintaan: StatusUiPermintaan by mutableStateOf(StatusUiPermintaan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var semuaPermintaan: List<PermintaanData> = emptyList()

    // # Memuat permintaan: Pemohon miliknya, Admin semua
    fun loadPermintaan() {
        viewModelScope.launch {
            statusUiPermintaan = StatusUiPermintaan.Loading
            statusUiPermintaan = try {
                val response = repositoryPermintaan.getPermintaan()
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

    // # Memfilter berdasarkan golongan darah, lokasi, status, atau nama Pemohon
    private fun filterList(list: List<PermintaanData>, query: String): List<PermintaanData> {
        if (query.isBlank()) return list
        val keyword = query.trim().lowercase()
        return list.filter {
            it.golonganDarah.lowercase().contains(keyword) ||
                    it.lokasi.lowercase().contains(keyword) ||
                    it.statusPermintaan.contains(keyword) ||
                    it.namaPemohon.lowercase().contains(keyword)
        }
    }
}