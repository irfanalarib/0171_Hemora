package com.example.hemora.viewmodel

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.hemora.R
import com.example.hemora.modeldata.StokData
import com.example.hemora.modeldata.StokRequest
import com.example.hemora.repositori.RepositoryStok
import java.net.HttpURLConnection

// # Batas digit input jumlah/batas supaya angka tidak melebihi Int
const val MAKS_DIGIT_STOK = 5

// # Isi form stok; angka disimpan sebagai String karena berasal dari TextField
data class DetailStok(
    val id: Int = 0,
    val golonganDarah: String = "",
    val jumlahKantong: String = "",
    val batasMinimum: String = ""
)

// # State form tambah/ubah stok (pola UIStateHewan UCP2)
data class UIStateStok(
    val detailStok: DetailStok = DetailStok(),
    val isEntryValid: Boolean = false,
    @StringRes val pesanError: Int? = null
)

// # Form → body request; golongan hanya dikirim saat tambah
fun DetailStok.toStokRequest(kirimGolongan: Boolean = true): StokRequest = StokRequest(
    golonganDarah = if (kirimGolongan) golonganDarah else null,
    jumlahKantong = jumlahKantong.toIntOrNull() ?: 0,
    batasMinimum = batasMinimum.toIntOrNull() ?: 0
)

// # Data API → isi form (dipakai halaman ubah)
fun StokData.toDetailStok(): DetailStok = DetailStok(
    id = id,
    golonganDarah = golonganDarah,
    jumlahKantong = jumlahKantong.toString(),
    batasMinimum = batasMinimum.toString()
)

// # Validasi REQ-34: golongan wajib, jumlah dan batas bilangan bulat ≥ 0
fun validasiStok(detail: DetailStok): Boolean {
    val jumlah = detail.jumlahKantong.toIntOrNull()
    val batas = detail.batasMinimum.toIntOrNull()
    return detail.golonganDarah.isNotBlank() &&
            jumlah != null && jumlah >= 0 &&
            batas != null && batas >= 0
}


// # ViewModel tambah stok (Create, REQ-28)
class EntryStokViewModel(private val repositoryStok: RepositoryStok) : ViewModel() {

    var uiStateStok by mutableStateOf(UIStateStok())
        private set

    // # Setiap input berubah: validasi ulang dan hapus pesan error lama
    fun updateUiState(detailStok: DetailStok) {
        uiStateStok = UIStateStok(
            detailStok = detailStok,
            isEntryValid = validasiStok(detailStok)
        )
    }

    // # POST /api/stok; 409 = golongan sudah punya stok (REQ-29)
    suspend fun simpanStok(): Boolean {
        if (!validasiStok(uiStateStok.detailStok)) return false
        return try {
            val response = repositoryStok.postStok(uiStateStok.detailStok.toStokRequest())
            when {
                response.isSuccessful -> true
                response.code() == HttpURLConnection.HTTP_CONFLICT -> {
                    uiStateStok = uiStateStok.copy(pesanError = R.string.stok_sudah_ada)
                    false
                }
                else -> {
                    uiStateStok = uiStateStok.copy(pesanError = R.string.gagal_simpan)
                    false
                }
            }
        } catch (e: Exception) {
            uiStateStok = uiStateStok.copy(pesanError = R.string.gagal_koneksi)
            false
        }
    }
}