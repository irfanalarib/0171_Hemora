package com.example.hemora.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.hemora.uicontroller.route.DestinasiBeranda
import com.example.hemora.uicontroller.route.DestinasiLogin
import com.example.hemora.uicontroller.route.DestinasiRegister
import com.example.hemora.view.BerandaScreen
import com.example.hemora.view.LoginScreen
import com.example.hemora.view.RegisterScreen

// # Composable utama aplikasi
@Composable
fun HemoraApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(
        navController = navController,
        modifier = modifier
    )
}

// # Peta perpindahan antarhalaman, halaman awal: Login
@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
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

        // # Halaman Beranda: Keluar → Login, Beranda dihapus dari riwayat (REQ-15)
        composable(DestinasiBeranda.route) {
            BerandaScreen(
                onLogout = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiBeranda.route) { inclusive = true }
                    }
                }
            )
        }
    }
}