package com.example.hemora.viewmodel.jadwal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.repositori.RepositoryJadwal
import com.example.hemora.repositori.SessionManager
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.HttpURLConnection

// # Nilai status_jadwal dan pasangan teksnya untuk RadioButton
object StatusJadwal {
    const val AKTIF = "aktif"
    const val PENUH = "penuh"
    const val SELESAI = "selesai"
    const val DIBATALKAN = "dibatalkan"

    val daftar = listOf(
        AKTIF to R.string.status_aktif,
        PENUH to R.string.status_penuh,
        SELESAI to R.string.status_selesai,
        DIBATALKAN to R.string.status_dibatalkan
    )
}

// # Nilai jenis jadwal dari API
object JenisJadwal {
    const val KEGIATAN = "kegiatan"
    const val PRIBADI = "pribadi"
}

// # Status halaman daftar jadwal
sealed interface StatusUiJadwal {
    data class Success(val jadwal: List<JadwalData> = listOf()) : StatusUiJadwal
    object Error : StatusUiJadwal
    object Loading : StatusUiJadwal
    object Unauthorized : StatusUiJadwal
}

// # ViewModel daftar dan pencarian jadwal: Admin semua, Pendonor kegiatan dan miliknya (UC-06, UC-16)
class JadwalViewModel(
    private val repositoryJadwal: RepositoryJadwal,
    private val sessionManager: SessionManager
) : ViewModel() {

    var statusUiJadwal: StatusUiJadwal by mutableStateOf(StatusUiJadwal.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var semuaJadwal: List<JadwalData> = emptyList()

    // # Memuat jadwal sesuai peran (disaring oleh API)
    fun loadJadwal() {
        viewModelScope.launch {
            statusUiJadwal = StatusUiJadwal.Loading
            statusUiJadwal = try {
                val response = repositoryJadwal.getJadwal()
                when {
                    response.isSuccessful -> {
                        semuaJadwal = response.body()?.data ?: emptyList()
                        StatusUiJadwal.Success(filterList(semuaJadwal, searchQuery))
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiJadwal.Unauthorized
                    }
                    else -> StatusUiJadwal.Error
                }
            } catch (e: IOException) {
                StatusUiJadwal.Error
            } catch (e: Exception) {
                StatusUiJadwal.Error
            }
        }
    }

    // # Memperbarui kata kunci pencarian
    fun updateSearchQuery(query: String) {
        searchQuery = query
        if (statusUiJadwal is StatusUiJadwal.Success) {
            statusUiJadwal = StatusUiJadwal.Success(filterList(semuaJadwal, query))
        }
    }

    // # Memfilter berdasarkan lokasi, alamat, tanggal, status, atau nama pendonor
    private fun filterList(list: List<JadwalData>, query: String): List<JadwalData> {
        if (query.isBlank()) return list
        val keyword = query.trim().lowercase()
        return list.filter {
            it.namaLokasi.lowercase().contains(keyword) ||
                    it.alamatLokasi.lowercase().contains(keyword) ||
                    it.tanggalJadwal.contains(keyword) ||
                    it.statusJadwal.contains(keyword) ||
                    it.namaPendonor.orEmpty().lowercase().contains(keyword)
        }
    }
}
