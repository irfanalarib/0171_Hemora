package com.example.hemora.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.hemora.repositori.AplikasiHemora
import com.example.hemora.viewmodel.auth.LoginViewModel
import com.example.hemora.viewmodel.auth.RegisterViewModel
import com.example.hemora.viewmodel.beranda.BerandaViewModel
import com.example.hemora.viewmodel.dokumen.DokumenViewModel
import com.example.hemora.viewmodel.jadwal.DetailJadwalViewModel
import com.example.hemora.viewmodel.jadwal.EditJadwalViewModel
import com.example.hemora.viewmodel.jadwal.EntryJadwalViewModel
import com.example.hemora.viewmodel.jadwal.JadwalViewModel
import com.example.hemora.viewmodel.pendonor.DetailPendonorViewModel
import com.example.hemora.viewmodel.pendonor.EditPendonorViewModel
import com.example.hemora.viewmodel.pendonor.EntryPendonorViewModel
import com.example.hemora.viewmodel.pendonor.PendonorViewModel
import com.example.hemora.viewmodel.permintaan.DetailPermintaanViewModel
import com.example.hemora.viewmodel.permintaan.EditPermintaanViewModel
import com.example.hemora.viewmodel.permintaan.EntryPermintaanViewModel
import com.example.hemora.viewmodel.permintaan.PermintaanAktifViewModel
import com.example.hemora.viewmodel.permintaan.PermintaanViewModel
import com.example.hemora.viewmodel.profil.ProfilViewModel
import com.example.hemora.viewmodel.riwayat.DetailRiwayatViewModel
import com.example.hemora.viewmodel.riwayat.EditRiwayatViewModel
import com.example.hemora.viewmodel.riwayat.EntryRiwayatViewModel
import com.example.hemora.viewmodel.riwayat.RiwayatViewModel
import com.example.hemora.viewmodel.stok.DetailStokViewModel
import com.example.hemora.viewmodel.stok.EditStokViewModel
import com.example.hemora.viewmodel.stok.EntryStokViewModel
import com.example.hemora.viewmodel.stok.StokViewModel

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
                aplikasiHemora().container.repositoryPermintaan,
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