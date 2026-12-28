package com.example.hemora.viewmodel.jadwal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.repositori.RepositoryJadwal
import com.example.hemora.uicontroller.route.jadwal.DestinasiDetailJadwal
import com.example.hemora.util.pesanServer
import kotlinx.coroutines.launch

// # Status halaman detail jadwal
sealed interface StatusUiDetailJadwal {
    data class Success(val jadwal: JadwalData) : StatusUiDetailJadwal
    object Error : StatusUiDetailJadwal
    object Loading : StatusUiDetailJadwal
}

// # ViewModel detail dan hapus jadwal (UC-06, UC-16)
class DetailJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryJadwal: RepositoryJadwal
) : ViewModel() {

    private val idJadwal: Int = checkNotNull(savedStateHandle[DestinasiDetailJadwal.itemIdArg])

    var statusUiDetailJadwal: StatusUiDetailJadwal by mutableStateOf(StatusUiDetailJadwal.Loading)
        private set

    var pesanError: Int? by mutableStateOf(null)
        private set

    var pesanServer: String? by mutableStateOf(null)
        private set

    init {
        getSatuJadwal()
    }

    // # Mengambil detail satu jadwal
    fun getSatuJadwal() {
        viewModelScope.launch {
            statusUiDetailJadwal = StatusUiDetailJadwal.Loading
            statusUiDetailJadwal = try {
                val data = repositoryJadwal.getSatuJadwal(idJadwal).body()?.data
                if (data != null) StatusUiDetailJadwal.Success(data) else StatusUiDetailJadwal.Error
            } catch (e: Exception) {
                StatusUiDetailJadwal.Error
            }
        }
    }

    // # Menghapus jadwal; jadwal yang dirujuk riwayat ditolak API dan pesannya ditampilkan
    suspend fun hapusJadwal(): Boolean = try {
        val response = repositoryJadwal.hapusJadwal(idJadwal)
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
