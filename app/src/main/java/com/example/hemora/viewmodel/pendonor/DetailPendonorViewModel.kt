package com.example.hemora.viewmodel.pendonor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.modeldata.VerifikasiRequest
import com.example.hemora.repositori.RepositoryPendonor
import com.example.hemora.uicontroller.route.pendonor.DestinasiDetailPendonor
import kotlinx.coroutines.launch
import java.net.HttpURLConnection

// # Status halaman detail pendonor
sealed interface StatusUiDetailPendonor {
    data class Success(val pendonor: PendonorData) : StatusUiDetailPendonor
    object Error : StatusUiDetailPendonor
    object Loading : StatusUiDetailPendonor
}

// # ViewModel detail, verifikasi, dan hapus pendonor (REQ-18, REQ-20, REQ-21)
class DetailPendonorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPendonor: RepositoryPendonor
) : ViewModel() {

    private val idPendonor: Int = checkNotNull(savedStateHandle[DestinasiDetailPendonor.itemIdArg])

    var statusUiDetailPendonor: StatusUiDetailPendonor by mutableStateOf(StatusUiDetailPendonor.Loading)
        private set

    var pesanError: Int? by mutableStateOf(null)
        private set

    init {
        getSatuPendonor()
    }

    // # Mengambil detail satu pendonor
    fun getSatuPendonor() {
        viewModelScope.launch {
            statusUiDetailPendonor = StatusUiDetailPendonor.Loading
            statusUiDetailPendonor = try {
                val data = repositoryPendonor.getSatuPendonor(idPendonor).body()?.data
                if (data != null) StatusUiDetailPendonor.Success(data) else StatusUiDetailPendonor.Error
            } catch (e: Exception) {
                StatusUiDetailPendonor.Error
            }
        }
    }

    // # Mengubah status verifikasi lalu memuat ulang detail (REQ-20)
    fun verifikasi(status: String) {
        viewModelScope.launch {
            try {
                val response = repositoryPendonor.verifikasiPendonor(idPendonor, VerifikasiRequest(status))
                if (response.isSuccessful) {
                    pesanError = null
                    getSatuPendonor()
                } else {
                    pesanError = R.string.gagal_simpan
                }
            } catch (e: Exception) {
                pesanError = R.string.gagal_koneksi
            }
        }
    }

    // # Menghapus pendonor; TAMBAHAN (REQ-22, NFR): pesan jika masih dirujuk atau gagal
    suspend fun hapusPendonor(): Boolean {
        return try {
            val response = repositoryPendonor.hapusPendonor(idPendonor)
            when {
                response.isSuccessful -> true
                response.code() == HttpURLConnection.HTTP_CONFLICT -> {
                    pesanError = R.string.gagal_hapus_dipakai
                    false
                }
                else -> {
                    pesanError = R.string.gagal_hapus
                    false
                }
            }
        } catch (e: Exception) {
            pesanError = R.string.gagal_koneksi
            false
        }
    }
}