package com.example.hemora.viewmodel.jadwal

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.modeldata.JadwalRequest
import com.example.hemora.repositori.RepositoryJadwal
import com.example.hemora.util.hariIni
import com.example.hemora.util.keTanggal
import com.example.hemora.util.pesanServer
import java.time.LocalDate

// # Batas isian jadwal (mengikuti kolom tabel jadwal_donor)
const val LOKASI_JADWAL_MAX = 150
const val ALAMAT_JADWAL_MAX = 255
const val MAKS_DIGIT_KUOTA = 5

// # Pola waktu HH:MM (00:00 sampai 23:59)
private val POLA_WAKTU = Regex("^([01][0-9]|2[0-3]):[0-5][0-9]$")

// # Isi form jadwal donor
data class DetailJadwal(
    val id: Int = 0,
    val namaLokasi: String = "",
    val alamatLokasi: String = "",
    val tanggalJadwal: String = hariIni(),
    val waktuJadwal: String = "",
    val kuota: String = "",
    val statusJadwal: String = StatusJadwal.AKTIF,
    val jenis: String = JenisJadwal.KEGIATAN,
    val namaPendonor: String = ""
)

// # State form jadwal; TAMBAHAN (NFR Safety): pesanServer untuk alasan jeda/verifikasi
data class UIStateJadwal(
    val detailJadwal: DetailJadwal = DetailJadwal(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val pesanError: Int? = null,
    val pesanServer: String? = null
)

// # Mengubah isi form menjadi request; jadwal pribadi tanpa kuota dan status
fun DetailJadwal.toJadwalRequest(pribadi: Boolean): JadwalRequest = JadwalRequest(
    namaLokasi = namaLokasi.trim(),
    alamatLokasi = alamatLokasi.trim(),
    tanggalJadwal = tanggalJadwal.trim(),
    waktuJadwal = waktuJadwal.trim(),
    kuota = if (pribadi) null else kuota.toIntOrNull(),
    statusJadwal = if (pribadi) null else statusJadwal
)

// # Mengubah data API menjadi isi form
fun JadwalData.toDetailJadwal(): DetailJadwal = DetailJadwal(
    id = id,
    namaLokasi = namaLokasi,
    alamatLokasi = alamatLokasi,
    tanggalJadwal = tanggalJadwal,
    waktuJadwal = waktuJadwal,
    kuota = kuota.toString(),
    statusJadwal = statusJadwal,
    jenis = jenis,
    namaPendonor = namaPendonor.orEmpty()
)

// # Pesan kesalahan tanggal jadwal; cekLewat hanya saat membuat atau tanggal diubah
@StringRes
fun errorTanggalJadwal(tanggal: String, cekLewat: Boolean): Int? {
    val tgl = tanggal.keTanggal() ?: return R.string.error_format_tanggal
    return if (cekLewat && tgl.isBefore(LocalDate.now())) R.string.error_tanggal_lewat else null
}

// # Pesan kesalahan waktu jadwal; null jika berformat HH:MM
@StringRes
fun errorWaktuJadwal(waktu: String): Int? =
    if (POLA_WAKTU.matches(waktu.trim())) null else R.string.error_format_waktu

// # Validasi isian jadwal (UC-06, UC-16); kuota hanya untuk jadwal kegiatan
fun validasiJadwal(detail: DetailJadwal, pribadi: Boolean, cekTanggalLewat: Boolean): Boolean =
    detail.namaLokasi.isNotBlank() && detail.namaLokasi.length <= LOKASI_JADWAL_MAX &&
            detail.alamatLokasi.isNotBlank() && detail.alamatLokasi.length <= ALAMAT_JADWAL_MAX &&
            errorTanggalJadwal(detail.tanggalJadwal, cekTanggalLewat) == null &&
            errorWaktuJadwal(detail.waktuJadwal) == null &&
            (pribadi || (detail.kuota.toIntOrNull() ?: 0) >= 1) &&
            StatusJadwal.daftar.any { it.first == detail.statusJadwal }

// # ViewModel tambah jadwal: kegiatan (Admin) atau pribadi (Pendonor)
class EntryJadwalViewModel(private val repositoryJadwal: RepositoryJadwal) : ViewModel() {

    var uiStateJadwal by mutableStateOf(UIStateJadwal())
        private set

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailJadwal: DetailJadwal, pribadi: Boolean) {
        uiStateJadwal = UIStateJadwal(
            detailJadwal = detailJadwal,
            isEntryValid = validasiJadwal(detailJadwal, pribadi, cekTanggalLewat = true)
        )
    }

    // # Menyimpan jadwal baru; pesan dari server ditampilkan jika ditolak (jeda/belum terverifikasi)
    suspend fun simpanJadwal(pribadi: Boolean): Boolean {
        val detail = uiStateJadwal.detailJadwal
        if (!validasiJadwal(detail, pribadi, cekTanggalLewat = true)) return false
        uiStateJadwal = uiStateJadwal.copy(isLoading = true, pesanError = null, pesanServer = null)
        return try {
            val response = repositoryJadwal.postJadwal(detail.toJadwalRequest(pribadi))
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
