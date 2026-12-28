package com.example.hemora.viewmodel.pendonor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.repositori.RepositoryPendonor
import com.example.hemora.repositori.SessionManager
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.HttpURLConnection

// # Status halaman daftar pendonor
sealed interface StatusUiPendonor {
    data class Success(val pendonor: List<PendonorData> = listOf()) : StatusUiPendonor
    object Error : StatusUiPendonor
    object Loading : StatusUiPendonor
    object Unauthorized : StatusUiPendonor
}

// # ViewModel daftar, pencarian, dan filter pendonor (REQ-17, REQ-23)
class PendonorViewModel(
    private val repositoryPendonor: RepositoryPendonor,
    private val sessionManager: SessionManager
) : ViewModel() {

    var statusUiPendonor: StatusUiPendonor by mutableStateOf(StatusUiPendonor.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    var filterGolongan by mutableStateOf<String?>(null)
        private set

    var filterStatus by mutableStateOf<String?>(null)
        private set

    private var semuaPendonor: List<PendonorData> = emptyList()

    // # Memuat semua pendonor dari API
    fun loadPendonor() {
        viewModelScope.launch {
            statusUiPendonor = StatusUiPendonor.Loading
            statusUiPendonor = try {
                val response = repositoryPendonor.getPendonor()
                when {
                    response.isSuccessful -> {
                        semuaPendonor = response.body()?.data ?: emptyList()
                        StatusUiPendonor.Success(filterList(semuaPendonor))
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiPendonor.Unauthorized
                    }
                    else -> StatusUiPendonor.Error
                }
            } catch (e: IOException) {
                StatusUiPendonor.Error
            } catch (e: Exception) {
                StatusUiPendonor.Error
            }
        }
    }

    // # Memperbarui kata kunci pencarian nama atau email
    fun updateSearchQuery(query: String) {
        searchQuery = query
        terapkanFilter()
    }

    // # TAMBAHAN (REQ-23): memilih filter golongan darah; null = semua
    fun updateFilterGolongan(golongan: String?) {
        filterGolongan = golongan
        terapkanFilter()
    }

    // # TAMBAHAN (REQ-23): memilih filter status verifikasi; null = semua
    fun updateFilterStatus(status: String?) {
        filterStatus = status
        terapkanFilter()
    }

    // # Menerapkan pencarian dan filter ke daftar yang tampil
    private fun terapkanFilter() {
        if (statusUiPendonor is StatusUiPendonor.Success) {
            statusUiPendonor = StatusUiPendonor.Success(filterList(semuaPendonor))
        }
    }

    // # Menyaring pendonor berdasarkan kata kunci, golongan, dan status
    private fun filterList(list: List<PendonorData>): List<PendonorData> {
        val keyword = searchQuery.trim().lowercase()
        return list.filter {
            (keyword.isBlank() ||
                    it.namaLengkap.lowercase().contains(keyword) ||
                    it.email.lowercase().contains(keyword)) &&
                    (filterGolongan == null || it.golonganDarah == filterGolongan) &&
                    (filterStatus == null || it.statusVerifikasi == filterStatus)
        }
    }
}