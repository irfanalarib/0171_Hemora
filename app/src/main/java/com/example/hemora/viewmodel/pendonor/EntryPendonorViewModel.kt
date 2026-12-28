package com.example.hemora.viewmodel.pendonor

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.hemora.R
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.modeldata.PendonorRequest
import com.example.hemora.repositori.RepositoryPendonor
import com.example.hemora.util.isValidEmail
import com.example.hemora.util.isValidKataSandi
import com.example.hemora.util.isValidNama
import com.example.hemora.util.isValidTelepon
import java.net.HttpURLConnection

// # Isi form pendonor
data class DetailPendonor(
    val id: Int = 0,
    val namaLengkap: String = "",
    val email: String = "",
    val noTelepon: String = "",
    val golonganDarah: String = "",
    val kataSandi: String = ""
)

// # State form pendonor; TAMBAHAN (NFR): pesanError
data class UIStatePendonor(
    val detailPendonor: DetailPendonor = DetailPendonor(),
    val isEntryValid: Boolean = false,
    @StringRes val pesanError: Int? = null
)

// # Mengubah isi form menjadi request; kata sandi hanya dikirim saat tambah
fun DetailPendonor.toPendonorRequest(kirimSandi: Boolean = true): PendonorRequest = PendonorRequest(
    namaLengkap = namaLengkap.trim(),
    email = email.trim().lowercase(),
    noTelepon = noTelepon,
    golonganDarah = golonganDarah,
    kataSandi = if (kirimSandi) kataSandi else null
)

// # Mengubah data API menjadi isi form
fun PendonorData.toDetailPendonor(): DetailPendonor = DetailPendonor(
    id = id,
    namaLengkap = namaLengkap,
    email = email,
    noTelepon = noTelepon,
    golonganDarah = golonganDarah
)

// # Validasi isian pendonor (REQ-3, REQ-16); kata sandi wajib hanya saat tambah
fun validasiPendonor(detail: DetailPendonor, wajibSandi: Boolean): Boolean =
    detail.namaLengkap.isValidNama() &&
            detail.email.isValidEmail() &&
            detail.noTelepon.isValidTelepon() &&
            detail.golonganDarah.isNotBlank() &&
            (!wajibSandi || detail.kataSandi.isValidKataSandi())

// # ViewModel tambah pendonor (REQ-16)
class EntryPendonorViewModel(private val repositoryPendonor: RepositoryPendonor) : ViewModel() {

    var uiStatePendonor by mutableStateOf(UIStatePendonor())
        private set

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailPendonor: DetailPendonor) {
        uiStatePendonor = UIStatePendonor(
            detailPendonor = detailPendonor,
            isEntryValid = validasiPendonor(detailPendonor, wajibSandi = true)
        )
    }

    // # Menyimpan pendonor baru; TAMBAHAN (REQ-4, NFR): pesan email terdaftar dan gagal
    suspend fun simpanPendonor(): Boolean {
        if (!validasiPendonor(uiStatePendonor.detailPendonor, wajibSandi = true)) return false
        return try {
            val response = repositoryPendonor.postPendonor(uiStatePendonor.detailPendonor.toPendonorRequest())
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