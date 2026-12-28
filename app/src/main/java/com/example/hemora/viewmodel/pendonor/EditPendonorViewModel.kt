package com.example.hemora.viewmodel.pendonor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.repositori.RepositoryPendonor
import com.example.hemora.uicontroller.route.pendonor.DestinasiEditPendonor
import kotlinx.coroutines.launch
import java.net.HttpURLConnection

// # ViewModel ubah data pendonor termasuk koreksi golongan darah (REQ-19)
class EditPendonorViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPendonor: RepositoryPendonor
) : ViewModel() {

    var uiStatePendonor by mutableStateOf(UIStatePendonor())
        private set

    private val idPendonor: Int = checkNotNull(savedStateHandle[DestinasiEditPendonor.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                val data = repositoryPendonor.getSatuPendonor(idPendonor).body()?.data
                if (data != null) {
                    uiStatePendonor = UIStatePendonor(detailPendonor = data.toDetailPendonor(), isEntryValid = true)
                }
            } catch (e: Exception) {
                uiStatePendonor = UIStatePendonor(pesanError = R.string.gagal_koneksi)
            }
        }
    }

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailPendonor: DetailPendonor) {
        uiStatePendonor = UIStatePendonor(
            detailPendonor = detailPendonor,
            isEntryValid = validasiPendonor(detailPendonor, wajibSandi = false)
        )
    }

    // # Menyimpan perubahan; TAMBAHAN (REQ-4, NFR): pesan email terdaftar dan gagal
    suspend fun editPendonor(): Boolean {
        if (!validasiPendonor(uiStatePendonor.detailPendonor, wajibSandi = false)) return false
        return try {
            val response = repositoryPendonor.editPendonor(
                idPendonor,
                uiStatePendonor.detailPendonor.toPendonorRequest(kirimSandi = false)
            )
            when {
                response.isSuccessful -> true
                response.code() == HttpURLConnection.HTTP_CONFLICT -> {
                    uiStatePendonor = uiStatePendonor.copy(pesanError = R.string.email_terdaftar)
                    false
                }
                else -> {
                    uiStatePendonor = uiStatePendonor.copy(pesanError = R.string.gagal_simpan)
                    false
                }
            }
        } catch (e: Exception) {
            uiStatePendonor = uiStatePendonor.copy(pesanError = R.string.gagal_koneksi)
            false
        }
    }
}