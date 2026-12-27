package com.example.hemora.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.hemora.repositori.AplikasiHemora

// # Mengambil AplikasiHemora dari CreationExtras
fun CreationExtras.aplikasiHemora(): AplikasiHemora = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiHemora
        )

// # Pabrik pembuat semua ViewModel aplikasi
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                aplikasiHemora().container.repositoryAuth,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            RegisterViewModel(
                aplikasiHemora().container.repositoryAuth
            )
        }
        initializer {
            BerandaViewModel(
                aplikasiHemora().container.repositoryProfil,
                aplikasiHemora().container.repositoryStok,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            ProfilViewModel(
                aplikasiHemora().container.repositoryProfil,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            StokViewModel(
                aplikasiHemora().container.repositoryStok,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            EntryStokViewModel(
                aplikasiHemora().container.repositoryStok
            )
        }
        initializer {
            DetailStokViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryStok
            )
        }
        initializer {
            EditStokViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryStok
            )
        }
        initializer {
            PendonorViewModel(
                aplikasiHemora().container.repositoryPendonor,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            EntryPendonorViewModel(
                aplikasiHemora().container.repositoryPendonor
            )
        }
        initializer {
            DetailPendonorViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryPendonor
            )
        }
        initializer {
            EditPendonorViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryPendonor
            )
        }
        initializer {
            PermintaanViewModel(
                aplikasiHemora().container.repositoryPermintaan,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            EntryPermintaanViewModel(
                aplikasiHemora().container.repositoryPermintaan,
                aplikasiHemora().container.penyimpananLokal
            )
        }
        initializer {
            DetailPermintaanViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryPermintaan,
                aplikasiHemora().container.penyimpananLokal
            )
        }
        initializer {
            EditPermintaanViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryPermintaan,
                aplikasiHemora().container.penyimpananLokal
            )
        }
        initializer {
            PermintaanAktifViewModel(
                aplikasiHemora().container.repositoryPermintaan,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            RiwayatViewModel(
                aplikasiHemora().container.repositoryRiwayat,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            EntryRiwayatViewModel(
                aplikasiHemora().container.repositoryRiwayat,
                aplikasiHemora().container.repositoryPendonor,
                aplikasiHemora().container.repositoryJadwal,
                aplikasiHemora().container.repositoryPermintaan
            )
        }
        initializer {
            DetailRiwayatViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryRiwayat
            )
        }
        initializer {
            EditRiwayatViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryRiwayat,
                aplikasiHemora().container.repositoryJadwal,
                aplikasiHemora().container.repositoryPermintaan
            )
        }
        initializer {
            JadwalViewModel(
                aplikasiHemora().container.repositoryJadwal,
                aplikasiHemora().container.sessionManager
            )
        }
        initializer {
            EntryJadwalViewModel(
                aplikasiHemora().container.repositoryJadwal
            )
        }
        initializer {
            DetailJadwalViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryJadwal
            )
        }
        initializer {
            EditJadwalViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryJadwal
            )
        }
        initializer {
            DokumenViewModel(
                aplikasiHemora().container.penyimpananDokumen
            )
        }
    }
}
