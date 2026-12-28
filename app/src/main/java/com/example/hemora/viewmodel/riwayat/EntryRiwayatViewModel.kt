package com.example.hemora.viewmodel.riwayat

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.modeldata.RiwayatRequest
import com.example.hemora.repositori.RepositoryJadwal
import com.example.hemora.repositori.RepositoryPendonor
import com.example.hemora.repositori.RepositoryPermintaan
import com.example.hemora.repositori.RepositoryRiwayat
import com.example.hemora.util.hariIni
import com.example.hemora.util.keTanggal
import com.example.hemora.util.pesanServer
import com.example.hemora.viewmodel.beranda.StatusVerifikasi
import com.example.hemora.viewmodel.jadwal.JenisJadwal
import com.example.hemora.viewmodel.jadwal.StatusJadwal
import com.example.hemora.viewmodel.permintaan.StatusPermintaan
import kotlinx.coroutines.launch
import java.time.LocalDate

// # Batas digit isian id jadwal/permintaan terkait
const val MAKS_DIGIT_ID = 10

// # Isi form riwayat donor; idJadwal dan idPermintaan kosong berarti tidak terkait
data class DetailRiwayat(
    val id: Int = 0,
    val idPendonor: Int? = null,
    val namaPendonor: String = "",
    val golonganDarah: String = "",
    val jumlahKantong: String = "",
    val tanggalDonor: String = hariIni(),
    val statusHasil: String = "",
    val idJadwal: String = "",
    val idPermintaan: String = ""
)

// # State form riwayat; TAMBAHAN (NFR Safety): pesanServer agar alasan penolakan API terlihat
data class UIStateRiwayat(
    val detailRiwayat: DetailRiwayat = DetailRiwayat(),
    val isEntryValid: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val pesanError: Int? = null,
    val pesanServer: String? = null
)

// # Mengubah isi form menjadi request; pendonor hanya dikirim saat tambah, jumlah 0 jika tidak berhasil
fun DetailRiwayat.toRiwayatRequest(kirimPendonor: Boolean): RiwayatRequest = RiwayatRequest(
    idPendonor = if (kirimPendonor) idPendonor else null,
    idJadwal = idJadwal.toIntOrNull(),
    idPermintaan = idPermintaan.toIntOrNull(),
    golonganDarah = golonganDarah,
    jumlahKantong = if (statusHasil == StatusHasil.BERHASIL) jumlahKantong.toIntOrNull() ?: 0 else 0,
    tanggalDonor = tanggalDonor.trim(),
    statusHasil = statusHasil
)

// # Mengubah data API menjadi isi form
fun RiwayatData.toDetailRiwayat(): DetailRiwayat = DetailRiwayat(
    id = id,
    idPendonor = idPendonor,
    namaPendonor = namaPendonor,
    golonganDarah = golonganDarah,
    jumlahKantong = jumlahKantong.toString(),
    tanggalDonor = tanggalDonor,
    statusHasil = statusHasil,
    idJadwal = idJadwal?.toString() ?: "",
    idPermintaan = idPermintaan?.toString() ?: ""
)

// # Pesan kesalahan tanggal donor; null jika valid (format YYYY-MM-DD, tidak melewati hari ini)
@StringRes
fun errorTanggalDonor(tanggal: String): Int? {
    val tgl = tanggal.keTanggal() ?: return R.string.error_format_tanggal
    return if (tgl.isAfter(LocalDate.now())) R.string.error_tanggal_depan else null
}

// # Jumlah kantong minimal 1 hanya untuk hasil berhasil
fun jumlahKantongValid(detail: DetailRiwayat): Boolean =
    detail.statusHasil != StatusHasil.BERHASIL || (detail.jumlahKantong.toIntOrNull() ?: 0) >= 1

// # Id terkait boleh kosong, jika diisi minimal 1
private fun String.idOpsionalValid(): Boolean = isBlank() || (toIntOrNull() ?: 0) >= 1

// # Validasi isian riwayat (UC-17); pendonor wajib hanya saat tambah
fun validasiRiwayat(detail: DetailRiwayat, wajibPendonor: Boolean): Boolean =
    (!wajibPendonor || detail.idPendonor != null) &&
            detail.golonganDarah.isNotBlank() &&
            StatusHasil.daftar.any { it.first == detail.statusHasil } &&
            jumlahKantongValid(detail) &&
            errorTanggalDonor(detail.tanggalDonor) == null &&
            detail.idJadwal.idOpsionalValid() &&
            detail.idPermintaan.idOpsionalValid()

// # Pilihan Jadwal Terkait: kegiatan dan jadwal pribadi pendonor terpilih, tanpa yang dibatalkan; pilihan lama tetap tampil
fun opsiJadwalRiwayat(daftar: List<JadwalData>, idPendonor: Int?, idJadwalTerpilih: String): List<JadwalData> =
    daftar.filter {
        it.id.toString() == idJadwalTerpilih ||
                (it.statusJadwal != StatusJadwal.DIBATALKAN &&
                        (it.jenis == JenisJadwal.KEGIATAN || it.idPendonor == idPendonor))
    }

// # Pilihan Permintaan Terkait: permintaan disetujui atau terpenuhi; pilihan lama tetap tampil
fun opsiPermintaanRiwayat(daftar: List<PermintaanData>, idPermintaanTerpilih: String): List<PermintaanData> =
    daftar.filter {
        it.id.toString() == idPermintaanTerpilih ||
                it.statusPermintaan == StatusPermintaan.DISETUJUI ||
                it.statusPermintaan == StatusPermintaan.TERPENUHI
    }

// # TAMBAHAN (UI): memuat jadwal untuk dropdown; gagal dimuat berarti daftar kosong
suspend fun muatJadwalTerkait(repositoryJadwal: RepositoryJadwal): List<JadwalData> = try {
    repositoryJadwal.getJadwal().body()?.data ?: emptyList()
} catch (e: Exception) {
    emptyList()
}

// # TAMBAHAN (UI): memuat permintaan untuk dropdown; gagal dimuat berarti daftar kosong
suspend fun muatPermintaanTerkait(repositoryPermintaan: RepositoryPermintaan): List<PermintaanData> = try {
    repositoryPermintaan.getPermintaan().body()?.data ?: emptyList()
} catch (e: Exception) {
    emptyList()
}

// # ViewModel tambah riwayat donor oleh Admin (UC-17)
class EntryRiwayatViewModel(
    private val repositoryRiwayat: RepositoryRiwayat,
    private val repositoryPendonor: RepositoryPendonor,
    private val repositoryJadwal: RepositoryJadwal,
    private val repositoryPermintaan: RepositoryPermintaan
) : ViewModel() {

    var uiStateRiwayat by mutableStateOf(UIStateRiwayat())
        private set

    // # Pilihan pendonor terverifikasi; null berarti masih dimuat
    var daftarPendonor: List<PendonorData>? by mutableStateOf(null)
        private set

    var daftarJadwal: List<JadwalData> by mutableStateOf(emptyList())
        private set

    var daftarPermintaan: List<PermintaanData> by mutableStateOf(emptyList())
        private set

    init {
        muatPendonor()
        viewModelScope.launch {
            daftarJadwal = muatJadwalTerkait(repositoryJadwal)
            daftarPermintaan = muatPermintaanTerkait(repositoryPermintaan)
        }
    }

    // # Memuat pendonor dan menyaring yang terverifikasi
    fun muatPendonor() {
        viewModelScope.launch {
            daftarPendonor = try {
                repositoryPendonor.getPendonor().body()?.data
                    ?.filter { it.statusVerifikasi == StatusVerifikasi.TERVERIFIKASI }
                    ?: emptyList()
            } catch (e: Exception) {
                uiStateRiwayat = uiStateRiwayat.copy(pesanError = R.string.gagal_koneksi)
                emptyList()
            }
        }
    }

    // # Memperbarui isi form dan validasinya
    fun updateUiState(detailRiwayat: DetailRiwayat) {
        uiStateRiwayat = UIStateRiwayat(
            detailRiwayat = detailRiwayat,
            isEntryValid = validasiRiwayat(detailRiwayat, wajibPendonor = true)
        )
    }

    // # Memilih pendonor; golongan diisi dari data pendonor, jadwal pribadi pendonor lain dilepas
    fun pilihPendonor(pendonor: PendonorData) {
        val detail = uiStateRiwayat.detailRiwayat
        val jadwalLama = daftarJadwal.find { it.id.toString() == detail.idJadwal }
        val lepasJadwal = jadwalLama?.jenis == JenisJadwal.PRIBADI && jadwalLama.idPendonor != pendonor.id
        updateUiState(
            detail.copy(
                idPendonor = pendonor.id,
                namaPendonor = pendonor.namaLengkap,
                golonganDarah = pendonor.golonganDarah,
                idJadwal = if (lepasJadwal) "" else detail.idJadwal
            )
        )
    }

    // # Menyimpan riwayat baru; pesan dari server ditampilkan jika ditolak
    suspend fun simpanRiwayat(): Boolean {
        val detail = uiStateRiwayat.detailRiwayat
        if (!validasiRiwayat(detail, wajibPendonor = true)) return false
        uiStateRiwayat = uiStateRiwayat.copy(isLoading = true, pesanError = null, pesanServer = null)
        return try {
            val response = repositoryRiwayat.postRiwayat(detail.toRiwayatRequest(kirimPendonor = true))
            if (response.isSuccessful) {
                true
            } else {
                uiStateRiwayat = uiStateRiwayat.copy(
                    isLoading = false,
                    pesanError = R.string.gagal_simpan,
                    pesanServer = response.pesanServer()
                )
                false
            }
        } catch (e: Exception) {
            uiStateRiwayat = uiStateRiwayat.copy(isLoading = false, pesanError = R.string.gagal_koneksi)
            false
        }
    }
}
