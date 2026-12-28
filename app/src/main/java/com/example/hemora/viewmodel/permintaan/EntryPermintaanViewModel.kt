package com.example.hemora.viewmodel.permintaan

import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.hemora.R
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.repositori.HasilSalinFile
import com.example.hemora.repositori.PenyimpananLokal
import com.example.hemora.repositori.RepositoryPermintaan
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

const val LOKASI_MAX = 150

// # Isi form permintaan; fileSuratBaru = salinan lokal foto yang baru dipilih
data class DetailPermintaan(
    val id: Int = 0,
    val golonganDarah: String = "",
    val jumlahKantong: String = "",
    val lokasi: String = "",
    val pathSuratServer: String = "",
    val fileSuratBaru: File? = null,
    val mimeSurat: String = ""
)

// # State form permintaan
data class UIStatePermintaan(
    val detailPermintaan: DetailPermintaan = DetailPermintaan(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val pesanError: Int? = null
)

// # Mengubah data API menjadi isi form
fun PermintaanData.toDetailPermintaan(): DetailPermintaan = DetailPermintaan(
    id = id,
    golonganDarah = golonganDarah,
    jumlahKantong = jumlahKantong.toString(),
    lokasi = lokasi,
    pathSuratServer = pathFileSurat
)

// # Validasi (REQ-39): golongan wajib, jumlah minimal 1, lokasi wajib; surat wajib saat tambah
fun validasiPermintaan(detail: DetailPermintaan, wajibSurat: Boolean): Boolean =
    detail.golonganDarah.isNotBlank() &&
            (detail.jumlahKantong.toIntOrNull() ?: 0) >= 1 &&
            detail.lokasi.isNotBlank() &&
            (!wajibSurat || detail.fileSuratBaru != null)

// # Mengubah teks menjadi bagian multipart
fun String.keBagianTeks(): RequestBody = toRequestBody("text/plain".toMediaType())

// # Membuat bagian file "surat" untuk multipart (REQ-89); null jika tidak ada file baru
fun DetailPermintaan.bagianSurat(): MultipartBody.Part? = fileSuratBaru?.let { file ->
    MultipartBody.Part.createFormData("surat", file.name, file.asRequestBody(mimeSurat.toMediaType()))
}

// # TAMBAHAN (REQ-87): menerapkan hasil salin foto ke state form
fun terapkanSurat(
    state: UIStatePermintaan,
    hasil: HasilSalinFile,
    wajibSurat: Boolean
): UIStatePermintaan = when (hasil) {
    is HasilSalinFile.Berhasil -> {
        val detail = state.detailPermintaan.copy(fileSuratBaru = hasil.file, mimeSurat = hasil.mimeType)
        UIStatePermintaan(detailPermintaan = detail, isEntryValid = validasiPermintaan(detail, wajibSurat))
    }
    HasilSalinFile.FormatSalah -> state.copy(pesanError = R.string.error_format_gambar)
    HasilSalinFile.UkuranBesar -> state.copy(pesanError = R.string.error_ukuran_file)
    HasilSalinFile.Gagal -> state.copy(pesanError = R.string.gagal_simpan)
}

// # ViewModel buat permintaan beserta foto surat (REQ-39, REQ-88, REQ-89)
class EntryPermintaanViewModel(
    private val repositoryPermintaan: RepositoryPermintaan,
    private val penyimpananLokal: PenyimpananLokal
) : ViewModel() {

    var uiStatePermintaan by mutableStateOf(UIStatePermintaan())
        private set

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailPermintaan: DetailPermintaan) {
        uiStatePermintaan = UIStatePermintaan(
            detailPermintaan = detailPermintaan,
            isEntryValid = validasiPermintaan(detailPermintaan, wajibSurat = true)
        )
    }

    // # Menyalin foto pilihan ke app-specific storage; salinan lama dihapus jika diganti
    fun pilihSurat(uri: Uri) {
        val lama = uiStatePermintaan.detailPermintaan.fileSuratBaru
        val hasil = penyimpananLokal.salinSurat(uri)
        if (hasil is HasilSalinFile.Berhasil) penyimpananLokal.hapusFile(lama)
        uiStatePermintaan = terapkanSurat(uiStatePermintaan, hasil, wajibSurat = true)
    }

    // # Mengirim permintaan dan surat; salinan lokal diberi nama sesuai file di server (REQ-93)
    suspend fun simpanPermintaan(): Boolean {
        val detail = uiStatePermintaan.detailPermintaan
        val surat = detail.bagianSurat()
        if (!validasiPermintaan(detail, wajibSurat = true) || surat == null) return false
        uiStatePermintaan = uiStatePermintaan.copy(isLoading = true, pesanError = null)
        return try {
            val response = repositoryPermintaan.postPermintaan(
                detail.golonganDarah.keBagianTeks(),
                detail.jumlahKantong.keBagianTeks(),
                detail.lokasi.trim().keBagianTeks(),
                surat
            )
            val idBaru = response.body()?.data?.id
            if (response.isSuccessful && idBaru != null) {
                runCatching {
                    val path = repositoryPermintaan.getSatuPermintaan(idBaru).body()?.data?.pathFileSurat
                    if (!path.isNullOrBlank()) detail.fileSuratBaru?.let { penyimpananLokal.tandaiSurat(it, path) }
                }
                true
            } else {
                uiStatePermintaan = uiStatePermintaan.copy(isLoading = false, pesanError = R.string.gagal_simpan)
                false
            }
        } catch (e: Exception) {
            uiStatePermintaan = uiStatePermintaan.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            false
        }
    }
}