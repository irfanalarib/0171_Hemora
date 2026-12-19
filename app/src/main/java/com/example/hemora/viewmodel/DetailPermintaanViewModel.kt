package com.example.hemora.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.repositori.PenyimpananLokal
import com.example.hemora.repositori.RepositoryPermintaan
import com.example.hemora.uicontroller.route.DestinasiDetailPermintaan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection

// # Status halaman detail permintaan
sealed interface StatusUiDetailPermintaan {
    data class Success(val permintaan: PermintaanData) : StatusUiDetailPermintaan
    object Error : StatusUiDetailPermintaan
    object Loading : StatusUiDetailPermintaan
}

// # ViewModel detail, buka surat, dan hapus permintaan (REQ-42, REQ-45, REQ-93)
class DetailPermintaanViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryPermintaan: RepositoryPermintaan,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    private val idPermintaan: Int = checkNotNull(savedStateHandle[DestinasiDetailPermintaan.itemIdArg])

    var statusUiDetailPermintaan: StatusUiDetailPermintaan by mutableStateOf(StatusUiDetailPermintaan.Loading)
        private set

    var pesanError: Int? by mutableStateOf(null)
        private set

    var fileSuratTampil: File? by mutableStateOf(null)
        private set

    var sedangMembukaSurat by mutableStateOf(false)
        private set

    init {
        getSatuPermintaan()
    }

    // # Mengambil detail satu permintaan
    fun getSatuPermintaan() {
        viewModelScope.launch {
            statusUiDetailPermintaan = StatusUiDetailPermintaan.Loading
            statusUiDetailPermintaan = try {
                val data = repositoryPermintaan.getSatuPermintaan(idPermintaan).body()?.data
                if (data != null) StatusUiDetailPermintaan.Success(data) else StatusUiDetailPermintaan.Error
            } catch (e: Exception) {
                StatusUiDetailPermintaan.Error
            }
        }
    }

    // # TAMBAHAN (REQ-93, REQ-96): buka surat lokal, atau unduh dari server jika belum ada
    fun bukaSurat() {
        val permintaan = (statusUiDetailPermintaan as? StatusUiDetailPermintaan.Success)?.permintaan ?: return
        if (permintaan.pathFileSurat.isBlank()) {
            pesanError = R.string.file_tidak_ditemukan
            return
        }
        val lokal = penyimpananLokal.fileSurat(permintaan.pathFileSurat)
        if (lokal.exists()) {
            fileSuratTampil = lokal
            return
        }
        viewModelScope.launch {
            sedangMembukaSurat = true
            try {
                val response = repositoryPermintaan.unduhSurat(permintaan.id)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    fileSuratTampil = withContext(Dispatchers.IO) {
                        penyimpananLokal.simpanSurat(permintaan.pathFileSurat, body.byteStream())
                    }
                    pesanError = null
                } else {
                    pesanError = R.string.file_tidak_ditemukan
                }
            } catch (e: Exception) {
                pesanError = R.string.gagal_koneksi
            }
            sedangMembukaSurat = false
        }
    }

    // # Menutup tampilan surat
    fun tutupSurat() {
        fileSuratTampil = null
    }

    // # Menghapus permintaan beserta salinan lokal suratnya; TAMBAHAN (NFR): pesan jika gagal
    suspend fun hapusPermintaan(): Boolean {
        val permintaan = (statusUiDetailPermintaan as? StatusUiDetailPermintaan.Success)?.permintaan
        return try {
            val response = repositoryPermintaan.hapusPermintaan(idPermintaan)
            when {
                response.isSuccessful -> {
                    permintaan?.let { penyimpananLokal.hapusSurat(it.pathFileSurat) }
                    true
                }
                response.code() == HttpURLConnection.HTTP_CONFLICT -> {
                    pesanError = R.string.info_hanya_menunggu
                    false
                }
                else -> {
                    pesanError = R.string.gagal_hapus
                    false
                }
            }
        } catch (e: Exception) {
            pesanError = R.string.gagal_koneksi
            false
        }
    }
}