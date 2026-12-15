package com.example.hemora.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.hemora.repositori.AplikasiHemora

// # Mengambil AplikasiHemora agar isi container (repository, sessionManager) bisa dipakai
fun CreationExtras.aplikasiHemora(): AplikasiHemora = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiHemora
        )

// # Pabrik pembuat semua ViewModel aplikasi
object PenyediaViewModel {
    val Factory = viewModelFactory {
        // # Login
        initializer {
            LoginViewModel(
                aplikasiHemora().container.repositoryAuth,
                aplikasiHemora().container.sessionManager
            )
        }
        // # Register
        initializer {
            RegisterViewModel(
                aplikasiHemora().container.repositoryAuth
            )
        }
        // # Beranda / Dashboard
        initializer {
            BerandaViewModel(
                aplikasiHemora().container.repositoryProfil,
                aplikasiHemora().container.sessionManager
            )
        }
        // # Profil
        initializer {
            ProfilViewModel(
                aplikasiHemora().container.repositoryProfil,
                aplikasiHemora().container.sessionManager
            )
        }
        // # Daftar dan pencarian stok
        initializer {
            StokViewModel(
                aplikasiHemora().container.repositoryStok,
                aplikasiHemora().container.sessionManager
            )
        }
        // # Tambah stok
        initializer {
            EntryStokViewModel(
                aplikasiHemora().container.repositoryStok
            )
        }
        // # Detail dan hapus stok; SavedStateHandle membawa idStok dari route
        initializer {
            DetailStokViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryStok
            )
        }
        // # Ubah stok
        initializer {
            EditStokViewModel(
                this.createSavedStateHandle(),
                aplikasiHemora().container.repositoryStok
            )
        }
    }
}