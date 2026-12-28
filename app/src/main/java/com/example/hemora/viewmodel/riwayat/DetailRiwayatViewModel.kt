package com.example.hemora.viewmodel.riwayat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.repositori.RepositoryRiwayat
import com.example.hemora.uicontroller.route.riwayat.DestinasiDetailRiwayat
import com.example.hemora.util.pesanServer
import kotlinx.coroutines.launch

// # Status halaman detail riwayat
sealed interface StatusUiDetailRiwayat {
    data class Success(val riwayat: RiwayatData) : StatusUiDetailRiwayat
    object Error : StatusUiDetailRiwayat
    object Loading : StatusUiDetailRiwayat
}

// # ViewModel detail dan hapus riwayat donor (UC-17)
class DetailRiwayatViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryRiwayat: RepositoryRiwayat
) : ViewModel() {

    private val idRiwayat: Int = checkNotNull(savedStateHandle[DestinasiDetailRiwayat.itemIdArg])

    var statusUiDetailRiwayat: StatusUiDetailRiwayat by mutableStateOf(StatusUiDetailRiwayat.Loading)
        private set

    var pesanError: Int? by mutableStateOf(null)
        private set

    var pesanServer: String? by mutableStateOf(null)
        private set

    init {
        getSatuRiwayat()
    }

    // # Mengambil detail satu riwayat
    fun getSatuRiwayat() {
        viewModelScope.launch {
            statusUiDetailRiwayat = StatusUiDetailRiwayat.Loading
            statusUiDetailRiwayat = try {
                val data = repositoryRiwayat.getSatuRiwayat(idRiwayat).body()?.data
                if (data != null) StatusUiDetailRiwayat.Success(data) else StatusUiDetailRiwayat.Error
            } catch (e: Exception) {
                StatusUiDetailRiwayat.Error
            }
        }
    }

    // # Menghapus riwayat; stok minus ditolak API dan pesannya ditampilkan
    suspend fun hapusRiwayat(): Boolean = try {
        val response = repositoryRiwayat.hapusRiwayat(idRiwayat)
        if (response.isSuccessful) {
            true
        } else {
            pesanServer = response.pesanServer()
            pesanError = R.string.gagal_hapus
            false
        }
    } catch (e: Exception) {
        pesanServer = null
        pesanError = R.string.gagal_koneksi
        false
    }
}
