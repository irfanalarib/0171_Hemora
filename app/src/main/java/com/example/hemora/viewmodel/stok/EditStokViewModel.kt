package com.example.hemora.viewmodel.stok

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.repositori.RepositoryStok
import com.example.hemora.uicontroller.route.stok.DestinasiEditStok
import kotlinx.coroutines.launch

// # ViewModel ubah jumlah dan batas stok (REQ-32)
class EditStokViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryStok: RepositoryStok
) : ViewModel() {

    var uiStateStok by mutableStateOf(UIStateStok())
        private set

    private val idStok: Int = checkNotNull(savedStateHandle[DestinasiEditStok.itemIdArg])

    init {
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

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailStok: DetailStok) {
        uiStateStok = UIStateStok(
            detailStok = detailStok,
            isEntryValid = validasiStok(detailStok)
        )
    }

    // # Menyimpan perubahan stok; TAMBAHAN (REQ-29, NFR): golongan tidak dikirim, pesan gagal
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