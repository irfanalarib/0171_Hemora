package com.example.hemora.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hemora.repositori.AplikasiHemora
import com.example.hemora.uicontroller.route.auth.DestinasiAwal
import com.example.hemora.uicontroller.route.beranda.DestinasiBeranda
import com.example.hemora.uicontroller.route.jadwal.DestinasiDetailJadwal
import com.example.hemora.uicontroller.route.jadwal.DestinasiDetailKelolaJadwal
import com.example.hemora.uicontroller.route.permintaan.DestinasiDetailKelolaPermintaan
import com.example.hemora.uicontroller.route.pendonor.DestinasiDetailPendonor
import com.example.hemora.uicontroller.route.permintaan.DestinasiDetailPermintaan
import com.example.hemora.uicontroller.route.riwayat.DestinasiDetailRiwayat
import com.example.hemora.uicontroller.route.stok.DestinasiDetailStok
import com.example.hemora.uicontroller.route.dokumen.DestinasiDokumen
import com.example.hemora.uicontroller.route.jadwal.DestinasiEditJadwal
import com.example.hemora.uicontroller.route.pendonor.DestinasiEditPendonor
import com.example.hemora.uicontroller.route.permintaan.DestinasiEditPermintaan
import com.example.hemora.uicontroller.route.riwayat.DestinasiEditRiwayat
import com.example.hemora.uicontroller.route.stok.DestinasiEditStok
import com.example.hemora.uicontroller.route.jadwal.DestinasiEntryJadwal
import com.example.hemora.uicontroller.route.jadwal.DestinasiEntryJadwalPribadi
import com.example.hemora.uicontroller.route.pendonor.DestinasiEntryPendonor
import com.example.hemora.uicontroller.route.permintaan.DestinasiEntryPermintaan
import com.example.hemora.uicontroller.route.riwayat.DestinasiEntryRiwayat
import com.example.hemora.uicontroller.route.stok.DestinasiEntryStok
import com.example.hemora.uicontroller.route.jadwal.DestinasiJadwal
import com.example.hemora.uicontroller.route.jadwal.DestinasiKelolaJadwal
import com.example.hemora.uicontroller.route.permintaan.DestinasiKelolaPermintaan
import com.example.hemora.uicontroller.route.riwayat.DestinasiKelolaRiwayat
import com.example.hemora.uicontroller.route.stok.DestinasiKelolaStok
import com.example.hemora.uicontroller.route.auth.DestinasiLogin
import com.example.hemora.uicontroller.route.pendonor.DestinasiPendonor
import com.example.hemora.uicontroller.route.permintaan.DestinasiPermintaanAktif
import com.example.hemora.uicontroller.route.permintaan.DestinasiPermintaanSaya
import com.example.hemora.uicontroller.route.profil.DestinasiProfil
import com.example.hemora.uicontroller.route.auth.DestinasiRegister
import com.example.hemora.uicontroller.route.riwayat.DestinasiRiwayatSaya
import com.example.hemora.uicontroller.route.stok.DestinasiStok
import com.example.hemora.view.auth.AwalScreen
import com.example.hemora.view.beranda.BerandaScreen
import com.example.hemora.view.jadwal.DetailJadwalScreen
import com.example.hemora.view.dokumen.DokumenScreen
import com.example.hemora.view.pendonor.DetailPendonorScreen
import com.example.hemora.view.permintaan.DetailPermintaanScreen
import com.example.hemora.view.riwayat.DetailRiwayatScreen
import com.example.hemora.view.stok.DetailStokScreen
import com.example.hemora.view.jadwal.EditJadwalScreen
import com.example.hemora.view.pendonor.EditPendonorScreen
import com.example.hemora.view.permintaan.EditPermintaanScreen
import com.example.hemora.view.riwayat.EditRiwayatScreen
import com.example.hemora.view.stok.EditStokScreen
import com.example.hemora.view.jadwal.EntryJadwalScreen
import com.example.hemora.view.pendonor.EntryPendonorScreen
import com.example.hemora.view.permintaan.EntryPermintaanScreen
import com.example.hemora.view.riwayat.EntryRiwayatScreen
import com.example.hemora.view.stok.EntryStokScreen
import com.example.hemora.view.jadwal.JadwalScreen
import com.example.hemora.view.auth.LoginScreen
import com.example.hemora.view.pendonor.PendonorScreen
import com.example.hemora.view.permintaan.PermintaanAktifScreen
import com.example.hemora.view.permintaan.PermintaanScreen
import com.example.hemora.view.profil.ProfilScreen
import com.example.hemora.view.auth.RegisterScreen
import com.example.hemora.view.riwayat.RiwayatScreen
import com.example.hemora.view.stok.StokScreen

// # Composable utama: halaman awal ditentukan dari status login
@Composable
fun HemoraApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = (context.applicationContext as AplikasiHemora).container.sessionManager
    // # TAMBAHAN (UI): pengguna yang belum login diarahkan ke layar awal
    val startDestination = if (sessionManager.isLoggedIn()) {
        DestinasiBeranda.route
    } else {
        DestinasiAwal.route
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
    // # Keluar atau sesi habis: riwayat dihapus, lalu ke Login dengan layar awal di belakangnya
    val keLoginDanHapusRiwayat: () -> Unit = {
        navController.navigate(DestinasiAwal.route) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
        navController.navigate(DestinasiLogin.route)
    }

    // # Ke Login dari Register: halaman di atas layar awal dilepas agar tidak menumpuk
    val keLogin: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(DestinasiAwal.route)
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // # TAMBAHAN (UI): layar awal
        composable(DestinasiAwal.route) {
            AwalScreen(
                navigateToLogin = { navController.navigate(DestinasiLogin.route) },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        // # Login: setelah berhasil, seluruh riwayat navigasi dihapus agar tidak kembali ke layar awal
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiBeranda.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) },
                navigateBack = { navController.navigateUp() }
            )
        }

        // # Register: setelah berhasil diarahkan ke Login
        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = keLogin,
                navigateBack = { navController.navigateUp() },
                navigateToLogin = keLogin
            )
        }

        // # Beranda / Dashboard Admin
        composable(DestinasiBeranda.route) {
            BerandaScreen(
                onLogout = keLoginDanHapusRiwayat,
                navigateToProfil = { navController.navigate(DestinasiProfil.route) },
                navigateToStok = { navController.navigate(DestinasiStok.route) },
                navigateToKelolaStok = { navController.navigate(DestinasiKelolaStok.route) },
                navigateToDataPendonor = { navController.navigate(DestinasiPendonor.route) },
                navigateToPermintaanSaya = { navController.navigate(DestinasiPermintaanSaya.route) },
                navigateToKelolaPermintaan = { navController.navigate(DestinasiKelolaPermintaan.route) },
                navigateToPermintaanAktif = { navController.navigate(DestinasiPermintaanAktif.route) },
                navigateToRiwayatSaya = { navController.navigate(DestinasiRiwayatSaya.route) },
                navigateToKelolaRiwayat = { navController.navigate(DestinasiKelolaRiwayat.route) },
                navigateToJadwal = { navController.navigate(DestinasiJadwal.route) },
                navigateToKelolaJadwal = { navController.navigate(DestinasiKelolaJadwal.route) },
                navigateToDokumen = { navController.navigate(DestinasiDokumen.route) }
            )
        }

        // # Profil
        composable(DestinasiProfil.route) {
            ProfilScreen(
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat
            )
        }

        // # Stok Darah (Pemohon)
        composable(DestinasiStok.route) {
            StokScreen(
                bisaKelola = false,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat
            )
        }

        // # Kelola Stok (Admin)
        composable(DestinasiKelolaStok.route) {
            StokScreen(
                bisaKelola = true,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat,
                navigateToEntry = { navController.navigate(DestinasiEntryStok.route) },
                navigateToDetail = { navController.navigate("${DestinasiDetailStok.route}/$it") }
            )
        }

        // # Tambah Stok
        composable(DestinasiEntryStok.route) {
            EntryStokScreen(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Detail Stok
        composable(
            route = DestinasiDetailStok.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailStok.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailStokScreen(
                navigateToEdit = { navController.navigate("${DestinasiEditStok.route}/$it") },
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Ubah Stok
        composable(
            route = DestinasiEditStok.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditStok.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditStokScreen(
                navigateBack = { navController.popBackStack(DestinasiKelolaStok.route, inclusive = false) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Data Pendonor (Admin)
        composable(DestinasiPendonor.route) {
            PendonorScreen(
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat,
                navigateToEntry = { navController.navigate(DestinasiEntryPendonor.route) },
                navigateToDetail = { navController.navigate("${DestinasiDetailPendonor.route}/$it") }
            )
        }

        // # Tambah Pendonor
        composable(DestinasiEntryPendonor.route) {
            EntryPendonorScreen(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Detail Pendonor
        composable(
            route = DestinasiDetailPendonor.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailPendonor.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailPendonorScreen(
                navigateToEdit = { navController.navigate("${DestinasiEditPendonor.route}/$it") },
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Ubah Pendonor
        composable(
            route = DestinasiEditPendonor.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditPendonor.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditPendonorScreen(
                navigateBack = { navController.popBackStack(DestinasiPendonor.route, inclusive = false) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Permintaan Saya (Pemohon)
        composable(DestinasiPermintaanSaya.route) {
            PermintaanScreen(
                untukAdmin = false,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat,
                navigateToDetail = { navController.navigate("${DestinasiDetailPermintaan.route}/$it") },
                navigateToEntry = { navController.navigate(DestinasiEntryPermintaan.route) }
            )
        }

        // # Buat Permintaan
        composable(DestinasiEntryPermintaan.route) {
            EntryPermintaanScreen(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Detail Permintaan (Pemohon)
        composable(
            route = DestinasiDetailPermintaan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailPermintaan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailPermintaanScreen(
                navigateToEdit = { navController.navigate("${DestinasiEditPermintaan.route}/$it") },
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Ubah Permintaan
        composable(
            route = DestinasiEditPermintaan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditPermintaan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditPermintaanScreen(
                navigateBack = { navController.popBackStack(DestinasiPermintaanSaya.route, inclusive = false) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Kelola Permintaan (Admin)
        composable(DestinasiKelolaPermintaan.route) {
            PermintaanScreen(
                untukAdmin = true,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat,
                navigateToDetail = { navController.navigate("${DestinasiDetailKelolaPermintaan.route}/$it") }
            )
        }

        // # Detail Permintaan (Admin)
        composable(
            route = DestinasiDetailKelolaPermintaan.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailKelolaPermintaan.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailPermintaanScreen(
                untukAdmin = true,
                navigateToEdit = {},
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Permintaan Aktif (Pendonor)
        composable(DestinasiPermintaanAktif.route) {
            PermintaanAktifScreen(
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat
            )
        }

        // # Riwayat Saya (Pendonor)
        composable(DestinasiRiwayatSaya.route) {
            RiwayatScreen(
                untukAdmin = false,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat
            )
        }

        // # Kelola Riwayat (Admin)
        composable(DestinasiKelolaRiwayat.route) {
            RiwayatScreen(
                untukAdmin = true,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat,
                navigateToEntry = { navController.navigate(DestinasiEntryRiwayat.route) },
                navigateToDetail = { navController.navigate("${DestinasiDetailRiwayat.route}/$it") }
            )
        }

        // # Tambah Riwayat
        composable(DestinasiEntryRiwayat.route) {
            EntryRiwayatScreen(
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Detail Riwayat
        composable(
            route = DestinasiDetailRiwayat.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailRiwayat.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailRiwayatScreen(
                navigateToEdit = { navController.navigate("${DestinasiEditRiwayat.route}/$it") },
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Ubah Riwayat
        composable(
            route = DestinasiEditRiwayat.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditRiwayat.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditRiwayatScreen(
                navigateBack = { navController.popBackStack(DestinasiKelolaRiwayat.route, inclusive = false) },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Jadwal Donor (Pendonor)
        composable(DestinasiJadwal.route) {
            JadwalScreen(
                untukAdmin = false,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat,
                navigateToEntry = { navController.navigate(DestinasiEntryJadwalPribadi.route) },
                navigateToDetail = { navController.navigate("${DestinasiDetailJadwal.route}/$it") }
            )
        }

        // # Kelola Jadwal (Admin)
        composable(DestinasiKelolaJadwal.route) {
            JadwalScreen(
                untukAdmin = true,
                navigateBack = { navController.popBackStack() },
                onSesiHabis = keLoginDanHapusRiwayat,
                navigateToEntry = { navController.navigate(DestinasiEntryJadwal.route) },
                navigateToDetail = { navController.navigate("${DestinasiDetailKelolaJadwal.route}/$it") }
            )
        }

        // # Tambah Jadwal Kegiatan (Admin)
        composable(DestinasiEntryJadwal.route) {
            EntryJadwalScreen(
                pribadi = false,
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Buat Jadwal Pribadi (Pendonor)
        composable(DestinasiEntryJadwalPribadi.route) {
            EntryJadwalScreen(
                pribadi = true,
                navigateBack = { navController.popBackStack() },
                onNavigateUp = { navController.navigateUp() }
            )
        }

        // # Detail Jadwal (Pendonor)
        composable(
            route = DestinasiDetailJadwal.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailJadwal.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailJadwalScreen(
                untukAdmin = false,
                navigateToEdit = { navController.navigate("${DestinasiEditJadwal.route}/$it") },
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Detail Jadwal (Admin)
        composable(
            route = DestinasiDetailKelolaJadwal.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailKelolaJadwal.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailJadwalScreen(
                untukAdmin = true,
                navigateToEdit = { navController.navigate("${DestinasiEditJadwal.route}/$it") },
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Dokumen Saya (Pendonor)
        composable(DestinasiDokumen.route) {
            DokumenScreen(
                navigateBack = { navController.popBackStack() }
            )
        }

        // # Ubah Jadwal: kembali ke daftar asal (Kelola Jadwal atau Jadwal Donor)
        composable(
            route = DestinasiEditJadwal.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEditJadwal.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditJadwalScreen(
                navigateBack = {
                    if (!navController.popBackStack(DestinasiKelolaJadwal.route, inclusive = false)) {
                        navController.popBackStack(DestinasiJadwal.route, inclusive = false)
                    }
                },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
