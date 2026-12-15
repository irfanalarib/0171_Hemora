package com.example.hemora.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hemora.repositori.AplikasiHemora
import com.example.hemora.uicontroller.route.DestinasiBeranda
import com.example.hemora.uicontroller.route.DestinasiLogin
import com.example.hemora.uicontroller.route.DestinasiProfil
import com.example.hemora.uicontroller.route.DestinasiRegister
import com.example.hemora.view.BerandaScreen
import com.example.hemora.view.LoginScreen
import com.example.hemora.view.ProfilScreen
import com.example.hemora.view.RegisterScreen

// # Composable utama: menentukan halaman awal berdasarkan status login
@Composable
fun HemoraApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = (context.applicationContext as AplikasiHemora).container.sessionManager
    // # Sudah login (token tersimpan) → langsung Beranda, belum → Login
    val startDestination = if (sessionManager.isLoggedIn()) {
        DestinasiBeranda.route
    } else {
        DestinasiLogin.route
    }

    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

// # Peta perpindahan antarhalaman aplikasi
@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    // # Ke Login dan menghapus seluruh riwayat halaman (dipakai saat Keluar / sesi habis)
    val keLoginDanHapusRiwayat: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // # Halaman Login: berhasil → Beranda, Login dihapus dari riwayat agar tombol Back tidak kembali
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiBeranda.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        // # Halaman Register: berhasil → kembali ke Login (REQ-7)
        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                navigateBack = { navController.navigateUp() }
            )
        }

        // # Halaman Beranda: Keluar → Login (REQ-15), kartu Profil → halaman Profil
        composable(DestinasiBeranda.route) {
            BerandaScreen(
                onLogout = keLoginDanHapusRiwayat,
                navigateToProfil = { navController.navigate(DestinasiProfil.route) }
            )
        }

        // # Halaman Profil: simpan/kembali → Beranda, sesi habis → Login
        composable(DestinasiProfil.route) {
            ProfilScreen(
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat
            )
        }
    }
}