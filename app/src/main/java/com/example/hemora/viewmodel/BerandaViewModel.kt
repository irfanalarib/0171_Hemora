package com.example.hemora.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemora.modeldata.ProfilData
import com.example.hemora.repositori.RepositoryProfil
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

// # Hasil perhitungan jeda donor (REQ-86): tanggal boleh donor lagi dan sisa harinya
data class InfoJeda(
    val tanggalBoleh: String,
    val sisaHari: Int // # 0 atau kurang = sudah boleh donor
)

// # Status data Beranda (pola StatusUi UCP2)
sealed interface StatusUiBeranda {
    data class Success(val profil: ProfilData? = null, val jeda: InfoJeda? = null) : StatusUiBeranda
    object Error : StatusUiBeranda
    object Loading : StatusUiBeranda
    object Unauthorized : StatusUiBeranda
}

// # ViewModel Beranda: data pengguna, status verifikasi, jeda donor, dan proses keluar
class BerandaViewModel(
    private val repositoryProfil: RepositoryProfil,
    private val sessionManager: SessionManager
) : ViewModel() {

    companion object {
        // # Jeda minimal antar donor darah: 60 hari (Permenkes 91/2015)
        const val JEDA_HARI = 60L
        // # Format tanggal tampilan, contoh: 6 Desember 2026
        private val FORMAT_TANGGAL: DateTimeFormatter =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"))
    }

    // # Peran pengguna yang sedang login
    val peran: String = sessionManager.getPeran()

    // # Nama untuk sapaan; awalnya dari sesi, lalu diperbarui dari API
    var namaLengkap by mutableStateOf(sessionManager.getNamaLengkap())
        private set

    var statusUiBeranda: StatusUiBeranda by mutableStateOf(StatusUiBeranda.Loading)
        private set

    // # Memuat data Beranda; Admin tidak punya halaman profil (UC-04) sehingga tidak memanggil API
    fun loadBeranda() {
        if (peran == SessionManager.PERAN_ADMIN) {
            statusUiBeranda = StatusUiBeranda.Success()
            return
        }
        viewModelScope.launch {
            statusUiBeranda = StatusUiBeranda.Loading
            statusUiBeranda = try {
                val response = repositoryProfil.getProfil()
                val profil = response.body()?.data
                when {
                    response.isSuccessful && profil != null -> {
                        namaLengkap = profil.namaLengkap
                        sessionManager.saveNamaLengkap(profil.namaLengkap)
                        StatusUiBeranda.Success(
                            profil = profil,
                            jeda = hitungJeda(profil.tanggalDonorTerakhir)
                        )
                    }
                    // # 401 setelah refresh gagal: sesi habis, pengguna harus login ulang (REQ-12)
                    response.code() == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                        sessionManager.clearSession()
                        StatusUiBeranda.Unauthorized
                    }
                    else -> StatusUiBeranda.Error
                }
            } catch (e: Exception) {
                StatusUiBeranda.Error
            }
        }
    }

    // # Tanggal boleh donor = tanggal donor terakhir + 60 hari; null jika belum pernah donor
    private fun hitungJeda(tanggalDonorTerakhir: String?): InfoJeda? {
        if (tanggalDonorTerakhir.isNullOrBlank()) return null
        val tanggalBoleh = LocalDate.parse(tanggalDonorTerakhir.take(10)).plusDays(JEDA_HARI)
        val sisaHari = ChronoUnit.DAYS.between(LocalDate.now(), tanggalBoleh).toInt()
        return InfoJeda(tanggalBoleh = tanggalBoleh.format(FORMAT_TANGGAL), sisaHari = sisaHari)
    }

    // # Menghapus kedua token dari perangkat (REQ-15)
    fun logout() {
        sessionManager.clearSession()
    }
}