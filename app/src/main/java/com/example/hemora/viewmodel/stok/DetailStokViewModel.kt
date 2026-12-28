package com.example.hemora.viewmodel.stok

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.RepositoryStok
import com.example.hemora.uicontroller.route.stok.DestinasiDetailStok
import kotlinx.coroutines.launch

// # Status halaman detail stok
sealed interface StatusUiDetailStok {
    data class Success(val stok: StokData) : StatusUiDetailStok
    object Error : StatusUiDetailStok
    object Loading : StatusUiDetailStok
}

// # ViewModel detail dan hapus stok (REQ-33)
class DetailStokViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryStok: RepositoryStok
) : ViewModel() {

    private val idStok: Int = checkNotNull(savedStateHandle[DestinasiDetailStok.itemIdArg])

    var statusUiDetailStok: StatusUiDetailStok by mutableStateOf(StatusUiDetailStok.Loading)
        private set

    var hapusGagal by mutableStateOf(false)
        private set

    init {
        getSatuStok()
    }

    // # Mengambil detail satu stok
    fun getSatuStok() {
        viewModelScope.launch {
            statusUiDetailStok = StatusUiDetailStok.Loading
            statusUiDetailStok = try {
                val data = repositoryStok.getSatuStok(idStok).body()?.data
                if (data != null) StatusUiDetailStok.Success(data) else StatusUiDetailStok.Error
            } catch (e: Exception) {
                StatusUiDetailStok.Error
            }
        }
    }

    // # Menghapus stok; TAMBAHAN (NFR): mencatat hapusGagal untuk pesan
    suspend fun hapusStok(): Boolean {
        val berhasil = try {
            repositoryStok.hapusStok(idStok).isSuccessful
        } catch (e: Exception) {
            false
        }
        hapusGagal = !berhasil
        return berhasil
    }
}