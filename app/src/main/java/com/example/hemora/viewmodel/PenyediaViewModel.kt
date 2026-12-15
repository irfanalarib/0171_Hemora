package com.example.hemora.viewmodel

import androidx.lifecycle.ViewModelProvider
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
                aplikasiHemora().container.sessionManager
            )
        }

        initializer {
            ProfilViewModel(
                aplikasiHemora().container.repositoryProfil,
                aplikasiHemora().container.sessionManager
            )
        }
    }
}