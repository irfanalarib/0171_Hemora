package com.example.hemora.viewmodel.jadwal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.repositori.RepositoryJadwal
import com.example.hemora.uicontroller.route.jadwal.DestinasiEditJadwal
import com.example.hemora.util.pesanServer
import kotlinx.coroutines.launch

// # ViewModel ubah jadwal; tanggal lewat hanya dicek bila tanggal diubah
class EditJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryJadwal: RepositoryJadwal
) : ViewModel() {

    private val idJadwal: Int = checkNotNull(savedStateHandle[DestinasiEditJadwal.itemIdArg])

    private var tanggalAwal = ""

    var uiStateJadwal by mutableStateOf(UIStateJadwal())
        private set

    // # true jika jadwal yang diubah adalah jadwal pribadi
    val pribadi: Boolean
        get() = uiStateJadwal.detailJadwal.jenis == JenisJadwal.PRIBADI

    init {
        viewModelScope.launch {
            uiStateJadwal = try {
                val data = repositoryJadwal.getSatuJadwal(idJadwal).body()?.data
                if (data != null) {
                    tanggalAwal = data.tanggalJadwal
                    val detail = data.toDetailJadwal()
                    UIStateJadwal(
                        detailJadwal = detail,
                        isEntryValid = validasiJadwal(detail, detail.jenis == JenisJadwal.PRIBADI, cekTanggalLewat = false)
                    )
                } else {
                    UIStateJadwal(pesanError = R.string.gagal)
                }
            } catch (e: Exception) {
                UIStateJadwal(pesanError = R.string.gagal_koneksi)
            }
        }
    }

    // # true jika tanggal berbeda dari tanggal awal jadwal
    fun tanggalDiubah(detail: DetailJadwal): Boolean = detail.tanggalJadwal != tanggalAwal

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailJadwal: DetailJadwal) {
        uiStateJadwal = UIStateJadwal(
            detailJadwal = detailJadwal,
            isEntryValid = validasiJadwal(
                detailJadwal,
                detailJadwal.jenis == JenisJadwal.PRIBADI,
                cekTanggalLewat = tanggalDiubah(detailJadwal)
            )
        )
    }

    // # Menyimpan perubahan; pesan dari server ditampilkan jika ditolak
    suspend fun editJadwal(): Boolean {
        val detail = uiStateJadwal.detailJadwal
        if (!validasiJadwal(detail, pribadi, cekTanggalLewat = tanggalDiubah(detail))) return false
        uiStateJadwal = uiStateJadwal.copy(isLoading = true, pesanError = null, pesanServer = null)
        return try {
            val response = repositoryJadwal.editJadwal(idJadwal, detail.toJadwalRequest(pribadi))
            if (response.isSuccessful) {
                true
            } else {
                uiStateJadwal = uiStateJadwal.copy(
                    isLoading = false,
                    pesanError = R.string.gagal_simpan,
                    pesanServer = response.pesanServer()
                )
                false
            }
        } catch (e: Exception) {
            uiStateJadwal = uiStateJadwal.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            false
        }
    }
}
