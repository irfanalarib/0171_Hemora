package com.example.hemora.viewmodel.riwayat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.repositori.RepositoryJadwal
import com.example.hemora.repositori.RepositoryPermintaan
import com.example.hemora.repositori.RepositoryRiwayat
import com.example.hemora.uicontroller.route.riwayat.DestinasiEditRiwayat
import com.example.hemora.util.pesanServer
import kotlinx.coroutines.launch

// # ViewModel ubah riwayat donor; pendonor tidak dapat diganti (UC-17)
class EditRiwayatViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryRiwayat: RepositoryRiwayat,
    private val repositoryJadwal: RepositoryJadwal,
    private val repositoryPermintaan: RepositoryPermintaan
) : ViewModel() {

    private val idRiwayat: Int = checkNotNull(savedStateHandle[DestinasiEditRiwayat.itemIdArg])

    var uiStateRiwayat by mutableStateOf(UIStateRiwayat())
        private set

    var daftarJadwal: List<JadwalData> by mutableStateOf(emptyList())
        private set

    var daftarPermintaan: List<PermintaanData> by mutableStateOf(emptyList())
        private set

    init {
        viewModelScope.launch {
            uiStateRiwayat = try {
                val data = repositoryRiwayat.getSatuRiwayat(idRiwayat).body()?.data
                if (data != null) {
                    val detail = data.toDetailRiwayat()
                    UIStateRiwayat(detailRiwayat = detail, isEntryValid = validasiRiwayat(detail, wajibPendonor = false))
                } else {
                    UIStateRiwayat(pesanError = R.string.gagal)
                }
            } catch (e: Exception) {
                UIStateRiwayat(pesanError = R.string.gagal_koneksi)
            }
            daftarJadwal = muatJadwalTerkait(repositoryJadwal)
            daftarPermintaan = muatPermintaanTerkait(repositoryPermintaan)
        }
    }

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailRiwayat: DetailRiwayat) {
        uiStateRiwayat = UIStateRiwayat(
            detailRiwayat = detailRiwayat,
            isEntryValid = validasiRiwayat(detailRiwayat, wajibPendonor = false)
        )
    }

    // # Menyimpan perubahan; pesan dari server ditampilkan jika ditolak
    suspend fun editRiwayat(): Boolean {
        val detail = uiStateRiwayat.detailRiwayat
        if (!validasiRiwayat(detail, wajibPendonor = false)) return false
        uiStateRiwayat = uiStateRiwayat.copy(isLoading = true, pesanError = null, pesanServer = null)
        return try {
            val response = repositoryRiwayat.editRiwayat(idRiwayat, detail.toRiwayatRequest(kirimPendonor = false))
            if (response.isSuccessful) {
                true
            } else {
                uiStateRiwayat = uiStateRiwayat.copy(
                    isLoading = false,
                    pesanError = R.string.gagal_simpan,
                    pesanServer = response.pesanServer()
                )
                false
            }
        } catch (e: Exception) {
            uiStateRiwayat = uiStateRiwayat.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            false
        }
    }
}
