package com.example.hemora.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.RepositoryStok
import com.example.hemora.uicontroller.route.DestinasiDetailStok
import kotlinx.coroutines.launch

// # Status halaman detail stok (pola StatusUIDetail UCP2)
sealed interface StatusUiDetailStok {
    data class Success(val stok: StokData) : StatusUiDetailStok
    object Error : StatusUiDetailStok
    object Loading : StatusUiDetailStok
}

// # ViewModel detail dan hapus stok (Read One & Delete, REQ-33)
class DetailStokViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryStok: RepositoryStok
) : ViewModel() {

    // # id diambil dari argumen route detail_stok/{idStok}
    private val idStok: Int = checkNotNull(savedStateHandle[DestinasiDetailStok.itemIdArg])

    var statusUiDetailStok: StatusUiDetailStok by mutableStateOf(StatusUiDetailStok.Loading)
        private set

    // # true jika hapus gagal, untuk menampilkan pesan
    var hapusGagal by mutableStateOf(false)
        private set

    init {
        getSatuStok()
    }

    // # GET /api/stok/{id}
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

    // # DELETE /api/stok/{id}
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