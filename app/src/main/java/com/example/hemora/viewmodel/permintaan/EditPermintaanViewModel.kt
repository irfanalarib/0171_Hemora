package com.example.hemora.viewmodel.permintaan

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.repositori.HasilSalinFile
import com.example.hemora.repositori.PenyimpananLokal
import com.example.hemora.repositori.RepositoryPermintaan
import com.example.hemora.uicontroller.route.permintaan.DestinasiEditPermintaan
import kotlinx.coroutines.launch
import java.net.HttpURLConnection

// # ViewModel ubah permintaan dan ganti surat selama status 'menunggu' (REQ-44, REQ-92)
class EditPermintaanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPermintaan: RepositoryPermintaan,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    var uiStatePermintaan by mutableStateOf(UIStatePermintaan())
        private set

    private val idPermintaan: Int = checkNotNull(savedStateHandle[DestinasiEditPermintaan.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                val data = repositoryPermintaan.getSatuPermintaan(idPermintaan).body()?.data
                if (data != null) {
                    uiStatePermintaan = UIStatePermintaan(
                        detailPermintaan = data.toDetailPermintaan(),
                        isEntryValid = true
                    )
                }
            } catch (e: Exception) {
                uiStatePermintaan = UIStatePermintaan(pesanError = R.string.gagal_koneksi)
            }
        }
    }

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailPermintaan: DetailPermintaan) {
        uiStatePermintaan = UIStatePermintaan(
            detailPermintaan = detailPermintaan,
            isEntryValid = validasiPermintaan(detailPermintaan, wajibSurat = false)
        )
    }

    // # Memilih foto surat pengganti; salinan pilihan sebelumnya dihapus
    fun pilihSurat(uri: Uri) {
        val lama = uiStatePermintaan.detailPermintaan.fileSuratBaru
        val hasil = penyimpananLokal.salinSurat(uri)
        if (hasil is HasilSalinFile.Berhasil) penyimpananLokal.hapusFile(lama)
        uiStatePermintaan = terapkanSurat(uiStatePermintaan, hasil, wajibSurat = false)
    }

    // # Menyimpan perubahan; jika surat diganti, salinan lokal lama dihapus
    suspend fun editPermintaan(): Boolean {
        val detail = uiStatePermintaan.detailPermintaan
        if (!validasiPermintaan(detail, wajibSurat = false)) return false
        uiStatePermintaan = uiStatePermintaan.copy(isLoading = true, pesanError = null)
        return try {
            val response = repositoryPermintaan.editPermintaan(
                idPermintaan,
                detail.golonganDarah.keBagianTeks(),
                detail.jumlahKantong.keBagianTeks(),
                detail.lokasi.trim().keBagianTeks(),
                detail.bagianSurat()
            )
            when {
                response.isSuccessful -> {
                    detail.fileSuratBaru?.let { fileBaru ->
                        penyimpananLokal.hapusSurat(detail.pathSuratServer)
                        runCatching {
                            val path = repositoryPermintaan.getSatuPermintaan(idPermintaan).body()?.data?.pathFileSurat
                            if (!path.isNullOrBlank()) penyimpananLokal.tandaiSurat(fileBaru, path)
                        }
                    }
                    true
                }
                response.code() == HttpURLConnection.HTTP_CONFLICT -> {
                    uiStatePermintaan = uiStatePermintaan.copy(isLoading = false, pesanError = R.string.info_hanya_menunggu)
                    false
                }
                else -> {
                    uiStatePermintaan = uiStatePermintaan.copy(isLoading = false, pesanError = R.string.gagal_simpan)
                    false
                }
            }
        } catch (e: Exception) {
            uiStatePermintaan = uiStatePermintaan.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            false
        }
    }
}