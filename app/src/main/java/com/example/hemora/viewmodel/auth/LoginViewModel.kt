package com.example.hemora.viewmodel.auth

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.LoginRequest
import com.example.hemora.repositori.RepositoryAuth
import com.example.hemora.repositori.SessionManager
import com.example.hemora.util.isValidEmail
import kotlinx.coroutines.launch

// # Isi form login
data class DetailLogin(
    val email: String = "",
    val kataSandi: String = ""
)

// # State halaman login
data class UIStateLogin(
    val detailLogin: DetailLogin = DetailLogin(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val pesanError: Int? = null // # id teks error dari strings.xml, null = tidak ada error
)

// # ViewModel untuk proses login dan penyimpanan token
class LoginViewModel(
    private val repositoryAuth: RepositoryAuth,
    private val sessionManager: SessionManager
) : ViewModel() {

    var uiStateLogin by mutableStateOf(UIStateLogin())
        private set

    // # Email harus berformat benar dan kata sandi wajib diisi
    private fun validasiInput(detail: DetailLogin = uiStateLogin.detailLogin): Boolean {
        return detail.email.isValidEmail() && detail.kataSandi.isNotBlank()
    }

    // # Dipanggil setiap kali isi form berubah
    fun updateUiState(detailLogin: DetailLogin) {
        uiStateLogin = uiStateLogin.copy(
            detailLogin = detailLogin,
            isEntryValid = validasiInput(detailLogin),
            pesanError = null
        )
    }

    // # Mengirim login ke API; jika berhasil token disimpan lalu pindah ke Beranda (REQ-9)
    fun login(onSuccess: () -> Unit) {
        if (!validasiInput()) return
        viewModelScope.launch {
            uiStateLogin = uiStateLogin.copy(isLoading = true, pesanError = null)
            try {
                val response = repositoryAuth.login(
                    LoginRequest(
                        email = uiStateLogin.detailLogin.email.trim(),
                        kataSandi = uiStateLogin.detailLogin.kataSandi
                    )
                )
                val data = response.body()?.data
                if (response.isSuccessful && data != null && data.accessToken.isNotBlank()) {
                    sessionManager.saveAuthSession(
                        accessToken = data.accessToken,
                        refreshToken = data.refreshToken,
                        peran = data.peran,
                        namaLengkap = data.pengguna?.namaLengkap ?: ""
                    )
                    uiStateLogin = uiStateLogin.copy(isLoading = false)
                    onSuccess()
                } else {
                    // # REQ-10: email tidak terdaftar atau kata sandi salah
                    uiStateLogin = uiStateLogin.copy(isLoading = false, pesanError = R.string.login_gagal)
                }
            } catch (e: Exception) {
                // # Server mati / jaringan putus
                uiStateLogin = uiStateLogin.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            }
        }
    }
}