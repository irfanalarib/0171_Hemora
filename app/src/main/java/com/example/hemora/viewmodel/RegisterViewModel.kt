package com.example.hemora.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.RegisterRequest
import com.example.hemora.repositori.RepositoryAuth
import com.example.hemora.repositori.SessionManager
import com.example.hemora.util.isValidEmail
import kotlinx.coroutines.launch
import java.net.HttpURLConnection

// # Isi form register
data class DetailRegister(
    val peran: String = "",
    val namaLengkap: String = "",
    val email: String = "",
    val kataSandi: String = "",
    val noTelepon: String = "",
    val golonganDarah: String = ""
)

// # State halaman register
data class UIStateRegister(
    val detailRegister: DetailRegister = DetailRegister(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val pesanError: Int? = null
)

// # ViewModel untuk proses pendaftaran akun Pendonor/Pemohon
class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {

    companion object {
        // # Panjang minimal kata sandi (REQ-3)
        const val PANJANG_MIN_SANDI = 8
    }

    var uiStateRegister by mutableStateOf(UIStateRegister())
        private set

    // # Validasi REQ-1 s.d. REQ-3: wajib diisi, format email, sandi >= 8, golongan wajib untuk Pendonor
    private fun validasiInput(detail: DetailRegister = uiStateRegister.detailRegister): Boolean {
        return with(detail) {
            peran.isNotBlank() &&
                    namaLengkap.isNotBlank() &&
                    email.isValidEmail() &&
                    kataSandi.length >= PANJANG_MIN_SANDI &&
                    noTelepon.isNotBlank() &&
                    (peran != SessionManager.PERAN_PENDONOR || golonganDarah.isNotBlank())
        }
    }

    // # Dipanggil setiap kali isi form berubah
    fun updateUiState(detailRegister: DetailRegister) {
        uiStateRegister = uiStateRegister.copy(
            detailRegister = detailRegister,
            isEntryValid = validasiInput(detailRegister),
            pesanError = null
        )
    }

    // # Mengirim data register ke API; tidak ada token, lalu kembali ke Login (REQ-7)
    fun register(onSuccess: () -> Unit) {
        if (!validasiInput()) return
        viewModelScope.launch {
            uiStateRegister = uiStateRegister.copy(isLoading = true, pesanError = null)
            try {
                val detail = uiStateRegister.detailRegister
                val response = repositoryAuth.register(
                    RegisterRequest(
                        peran = detail.peran,
                        namaLengkap = detail.namaLengkap.trim(),
                        email = detail.email.trim(),
                        kataSandi = detail.kataSandi,
                        noTelepon = detail.noTelepon.trim(),
                        golonganDarah = detail.golonganDarah.ifBlank { null } // # kosong = tidak dikirim
                    )
                )
                when {
                    response.isSuccessful -> {
                        uiStateRegister = uiStateRegister.copy(isLoading = false)
                        onSuccess()
                    }
                    // # 409: email sudah dipakai akun lain (REQ-4)
                    response.code() == HttpURLConnection.HTTP_CONFLICT ->
                        uiStateRegister = uiStateRegister.copy(isLoading = false, pesanError = R.string.email_terdaftar)
                    else ->
                        uiStateRegister = uiStateRegister.copy(isLoading = false, pesanError = R.string.register_gagal)
                }
            } catch (e: Exception) {
                uiStateRegister = uiStateRegister.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            }
        }
    }
}