package com.example.hemora.viewmodel.profil

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.ProfilData
import com.example.hemora.modeldata.UpdateProfilRequest
import com.example.hemora.repositori.RepositoryProfil
import com.example.hemora.repositori.SessionManager
import com.example.hemora.util.isValidNama
import com.example.hemora.util.isValidTelepon
import kotlinx.coroutines.launch
import java.net.HttpURLConnection

// # Isi form profil (email hanya ditampilkan, tidak bisa diubah)
data class DetailProfil(
    val namaLengkap: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val golonganDarah: String = ""
)

// # State form profil
data class UIStateProfil(
    val detailProfil: DetailProfil = DetailProfil(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val pesanError: Int? = null
)

// # Status pemuatan data profil dari API
sealed interface StatusUiProfil {
    object Success : StatusUiProfil
    object Error : StatusUiProfil
    object Loading : StatusUiProfil
    object Unauthorized : StatusUiProfil
}

// # Mengubah data API menjadi isi form (golongan null → teks kosong)
fun ProfilData.toDetailProfil(): DetailProfil = DetailProfil(
    namaLengkap = namaLengkap,
    email = email,
    noTelepon = noTelepon,
    golonganDarah = golonganDarah ?: ""
)

// # ViewModel halaman Profil: memuat data lalu menyimpan perubahan (REQ-24, REQ-25)
class ProfilViewModel(
    private val repositoryProfil: RepositoryProfil,
    private val sessionManager: SessionManager
) : ViewModel() {

    // # Peran menentukan aturan golongan darah (wajib Pendonor, opsional Pemohon)
    val peran: String = sessionManager.getPeran()

    var statusUiProfil: StatusUiProfil by mutableStateOf(StatusUiProfil.Loading)
        private set

    var uiStateProfil by mutableStateOf(UIStateProfil())
        private set

    init {
        loadProfil()
    }

    // # Mengambil data profil untuk mengisi form
    fun loadProfil() {
        viewModelScope.launch {
            statusUiProfil = StatusUiProfil.Loading
            statusUiProfil = try {
                val response = repositoryProfil.getProfil()
                val profil = response.body()?.data
                when {
                    response.isSuccessful && profil != null -> {
                        val detail = profil.toDetailProfil()
                        uiStateProfil = UIStateProfil(
                            detailProfil = detail,
                            isEntryValid = validasiInput(detail)
                        )
                        StatusUiProfil.Success
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiProfil.Unauthorized
                    }
                    else -> StatusUiProfil.Error
                }
            } catch (e: Exception) {
                StatusUiProfil.Error
            }
        }
    }

    // # Aturan sama dengan Register: nama, telepon, dan golongan wajib untuk Pendonor
    private fun validasiInput(detail: DetailProfil = uiStateProfil.detailProfil): Boolean {
        return detail.namaLengkap.isValidNama() &&
                detail.noTelepon.isValidTelepon() &&
                (peran != SessionManager.PERAN_PENDONOR || detail.golonganDarah.isNotBlank())
    }

    // # Dipanggil setiap kali isi form berubah
    fun updateUiState(detailProfil: DetailProfil) {
        uiStateProfil = uiStateProfil.copy(
            detailProfil = detailProfil,
            isEntryValid = validasiInput(detailProfil),
            pesanError = null
        )
    }

    // # Mengirim perubahan ke API; berhasil → kembali ke Beranda
    fun simpanProfil(onSuccess: () -> Unit) {
        if (!validasiInput()) return
        viewModelScope.launch {
            uiStateProfil = uiStateProfil.copy(isLoading = true, pesanError = null)
            try {
                val detail = uiStateProfil.detailProfil
                val response = repositoryProfil.updateProfil(
                    UpdateProfilRequest(
                        namaLengkap = detail.namaLengkap.trim(),
                        noTelepon = detail.noTelepon,
                        golonganDarah = detail.golonganDarah.ifBlank { null } // # kosong = golongan dihapus (Pemohon)
                    )
                )
                when {
                    response.isSuccessful -> {
                        sessionManager.saveNamaLengkap(detail.namaLengkap.trim())
                        uiStateProfil = uiStateProfil.copy(isLoading = false)
                        onSuccess()
                    }
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        uiStateProfil = uiStateProfil.copy(isLoading = false)
                        statusUiProfil = StatusUiProfil.Unauthorized
                    }
                    else ->
                        uiStateProfil = uiStateProfil.copy(isLoading = false, pesanError = R.string.gagal_simpan)
                }
            } catch (e: Exception) {
                uiStateProfil = uiStateProfil.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            }
        }
    }
}