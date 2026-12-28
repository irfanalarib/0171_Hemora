package com.example.hemora.viewmodel.riwayat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.repositori.RepositoryRiwayat
import com.example.hemora.repositori.SessionManager
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.HttpURLConnection

// # Nilai status_hasil dari database dan pasangan teksnya untuk RadioButton
object StatusHasil {
    const val BERHASIL = "berhasil"
    const val GAGAL = "gagal"
    const val TIDAK_LAYAK = "tidak_layak"

    val daftar = listOf(
        BERHASIL to R.string.hasil_berhasil,
        GAGAL to R.string.hasil_gagal,
        TIDAK_LAYAK to R.string.hasil_tidak_layak
    )
}

// # Status halaman daftar riwayat
sealed interface StatusUiRiwayat {
    data class Success(val riwayat: List<RiwayatData> = listOf()) : StatusUiRiwayat
    object Error : StatusUiRiwayat
    object Loading : StatusUiRiwayat
    object Unauthorized : StatusUiRiwayat
}

// # ViewModel daftar dan pencarian riwayat: Admin semua, Pendonor miliknya (UC-07, UC-17)
class RiwayatViewModel(
    private val repositoryRiwayat: RepositoryRiwayat,
    private val sessionManager: SessionManager
) : ViewModel() {

    var statusUiRiwayat: StatusUiRiwayat by mutableStateOf(StatusUiRiwayat.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var semuaRiwayat: List<RiwayatData> = emptyList()

    // # Memuat riwayat sesuai peran (disaring oleh API)
    fun loadRiwayat() {
        viewModelScope.launch {
            statusUiRiwayat = StatusUiRiwayat.Loading
            statusUiRiwayat = try {
                val response = repositoryRiwayat.getRiwayat()
                when {
                    response.isSuccessful -> {
                        semuaRiwayat = response.body()?.data ?: emptyList()
                        StatusUiRiwayat.Success(filterList(semuaRiwayat, searchQuery))
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiRiwayat.Unauthorized
                    }
                    else -> StatusUiRiwayat.Error
                }
            } catch (e: IOException) {
                StatusUiRiwayat.Error
            } catch (e: Exception) {
                StatusUiRiwayat.Error
            }
        }
    }

    // # Memperbarui kata kunci pencarian
    fun updateSearchQuery(query: String) {
        searchQuery = query
        if (statusUiRiwayat is StatusUiRiwayat.Success) {
            statusUiRiwayat = StatusUiRiwayat.Success(filterList(semuaRiwayat, query))
        }
    }

    // # Memfilter berdasarkan nama pendonor, golongan, tanggal, atau status hasil
    private fun filterList(list: List<RiwayatData>, query: String): List<RiwayatData> {
        if (query.isBlank()) return list
        val keyword = query.trim().lowercase()
        return list.filter {
            it.namaPendonor.lowercase().contains(keyword) ||
                    it.golonganDarah.lowercase().contains(keyword) ||
                    it.tanggalDonor.contains(keyword) ||
                    it.statusHasil.contains(keyword)
        }
    }
}
