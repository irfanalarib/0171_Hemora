package com.example.hemora.viewmodel.beranda

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.modeldata.ProfilData
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.RepositoryPermintaan
import com.example.hemora.repositori.RepositoryProfil
import com.example.hemora.repositori.RepositoryStok
import com.example.hemora.repositori.SessionManager
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

// # Nilai status_verifikasi dari database
object StatusVerifikasi {
    const val MENUNGGU = "menunggu"
    const val TERVERIFIKASI = "terverifikasi"
    const val DITOLAK = "ditolak"
}

// # Hasil perhitungan jeda donor (REQ-86)
data class InfoJeda(
    val tanggalBoleh: String,
    val sisaHari: Int
)

// # Status data Beranda; TAMBAHAN (REQ-36): stokMenipis; TAMBAHAN (UI, UC-08): stok untuk Beranda Pemohon;
// # TAMBAHAN (UI, UC-05): ringkasan permintaan aktif untuk Beranda Pendonor
sealed interface StatusUiBeranda {
    data class Success(
        val profil: ProfilData? = null,
        val jeda: InfoJeda? = null,
        val stok: List<StokData> = emptyList(),
        val stokMenipis: List<StokData> = emptyList(),
        val permintaanAktif: List<PermintaanData> = emptyList()
    ) : StatusUiBeranda
    object Error : StatusUiBeranda
    object Loading : StatusUiBeranda
    object Unauthorized : StatusUiBeranda
}

// # ViewModel Beranda: profil, status verifikasi, jeda donor, stok, dan keluar
class BerandaViewModel(
    private val repositoryProfil: RepositoryProfil,
    private val repositoryStok: RepositoryStok,
    private val repositoryPermintaan: RepositoryPermintaan,
    private val sessionManager: SessionManager
) : ViewModel() {

    companion object {
        const val JEDA_HARI = 60L
        const val BATAS_RINGKASAN = 3 // # jumlah kartu permintaan aktif di Beranda Pendonor
        private val FORMAT_TANGGAL: DateTimeFormatter =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"))
    }

    val peran: String = sessionManager.getPeran()

    var namaLengkap by mutableStateOf(sessionManager.getNamaLengkap())
        private set

    var statusUiBeranda: StatusUiBeranda by mutableStateOf(StatusUiBeranda.Loading)
        private set

    // # Memuat data Beranda sesuai peran
    fun loadBeranda() {
        viewModelScope.launch {
            statusUiBeranda = StatusUiBeranda.Loading
            statusUiBeranda = try {
                if (peran == SessionManager.PERAN_ADMIN) muatDashboardAdmin() else muatProfil()
            } catch (e: Exception) {
                StatusUiBeranda.Error
            }
        }
    }

    // # TAMBAHAN (REQ-36): mengambil stok lalu menyaring yang menipis
    private suspend fun muatDashboardAdmin(): StatusUiBeranda {
        val response = repositoryStok.getStok(null)
        return when {
            response.isSuccessful -> {
                // # TAMBAHAN (UI): daftar stok ikut dikirim agar Dashboard dapat membedakan "belum ada stok" dan "aman"
                val stok = response.body()?.data.orEmpty()
                StatusUiBeranda.Success(stok = stok, stokMenipis = stok.filter { it.stokMenipis })
            }
            response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                sessionManager.clearSession()
                StatusUiBeranda.Unauthorized
            }
            else -> StatusUiBeranda.Error
        }
    }

    // # Mengambil profil Pendonor/Pemohon beserta jeda donor; Pemohon juga memuat ringkasan stok
    private suspend fun muatProfil(): StatusUiBeranda {
        val response = repositoryProfil.getProfil()
        val profil = response.body()?.data
        return when {
            response.isSuccessful && profil != null -> {
                namaLengkap = profil.namaLengkap
                sessionManager.saveNamaLengkap(profil.namaLengkap)
                val stok = if (peran == SessionManager.PERAN_PEMOHON) muatStokPemohon() else emptyList()
                val permintaan = if (peran == SessionManager.PERAN_PENDONOR) muatPermintaanAktif() else emptyList()
                StatusUiBeranda.Success(
                    profil = profil,
                    jeda = hitungJeda(profil.tanggalDonorTerakhir),
                    stok = stok,
                    stokMenipis = stok.filter { it.stokMenipis },
                    permintaanAktif = permintaan
                )
            }
            response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                sessionManager.clearSession()
                StatusUiBeranda.Unauthorized
            }
            else -> StatusUiBeranda.Error
        }
    }

    // # TAMBAHAN (UI, UC-08): ringkasan stok di Beranda Pemohon; gagal dimuat berarti daftar kosong
    private suspend fun muatStokPemohon(): List<StokData> = try {
        repositoryStok.getStok(null).body()?.data.orEmpty()
    } catch (e: Exception) {
        emptyList()
    }

    // # TAMBAHAN (UI, UC-05): tiga permintaan aktif teratas (golongan Pendonor sudah diurutkan lebih dulu oleh API);
    // # gagal dimuat berarti daftar kosong sehingga bagian ini disembunyikan
    private suspend fun muatPermintaanAktif(): List<PermintaanData> = try {
        repositoryPermintaan.getPermintaanAktif().body()?.data.orEmpty().take(BATAS_RINGKASAN)
    } catch (e: Exception) {
        emptyList()
    }

    // # Tanggal boleh donor = tanggal donor terakhir + 60 hari
    private fun hitungJeda(tanggalDonorTerakhir: String?): InfoJeda? {
        if (tanggalDonorTerakhir.isNullOrBlank()) return null
        val tanggalBoleh = LocalDate.parse(tanggalDonorTerakhir.take(10)).plusDays(JEDA_HARI)
        val sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), tanggalBoleh).toInt()
        return InfoJeda(tanggalBoleh = tanggalBoleh.format(FORMAT_TANGGAL), sisaHari = sisaHari)
    }

    // # Menghapus sesi saat keluar (REQ-15)
    fun logout() {
        sessionManager.clearSession()
    }
}