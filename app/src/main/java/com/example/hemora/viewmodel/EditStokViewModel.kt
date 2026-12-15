package com.example.hemora.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.repositori.RepositoryStok
import com.example.hemora.uicontroller.route.DestinasiEditStok
import kotlinx.coroutines.launch

// # ViewModel ubah stok (Update, REQ-32): jumlah kantong dan batas minimum
class EditStokViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryStok: RepositoryStok
) : ViewModel() {

    var uiStateStok by mutableStateOf(UIStateStok())
        private set

    private val idStok: Int = checkNotNull(savedStateHandle[DestinasiEditStok.itemIdArg])

    init {
        // # Isi form dengan data stok saat ini
        viewModelScope.launch {
            try {
                val data = repositoryStok.getSatuStok(idStok).body()?.data
                if (data != null) {
                    uiStateStok = UIStateStok(detailStok = data.toDetailStok(), isEntryValid = true)
                }
            } catch (e: Exception) {
                uiStateStok = UIStateStok(pesanError = R.string.gagal_koneksi)
            }
        }
    }

    fun updateUiState(detailStok: DetailStok) {
        uiStateStok = UIStateStok(
            detailStok = detailStok,
            isEntryValid = validasiStok(detailStok)
        )
    }

    // # PUT /api/stok/{id}; golongan tidak dikirim karena tidak boleh diubah
    suspend fun editStok(): Boolean {
        if (!validasiStok(uiStateStok.detailStok)) return false
        return try {
            val response = repositoryStok.editStok(
                idStok,
                uiStateStok.detailStok.toStokRequest(kirimGolongan = false)
            )
            if (!response.isSuccessful) {
                uiStateStok = uiStateStok.copy(pesanError = R.string.gagal_simpan)
            }
            response.isSuccessful
        } catch (e: Exception) {
            uiStateStok = uiStateStok.copy(pesanError = R.string.gagal_koneksi)
            false
        }
    }
}