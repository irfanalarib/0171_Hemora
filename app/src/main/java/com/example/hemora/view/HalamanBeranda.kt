package com.example.hemora.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.repositori.SessionManager
import com.example.hemora.uicontroller.route.DestinasiBeranda
import com.example.hemora.viewmodel.BerandaViewModel
import com.example.hemora.viewmodel.InfoJeda
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.StatusUiBeranda
import com.example.hemora.viewmodel.StatusVerifikasi

// # Halaman Beranda: isi menyesuaikan peran (REQ-13)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    onLogout: () -> Unit,
    navigateToProfil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // # true = dialog konfirmasi Keluar sedang tampil
    var logoutDialogVisible by rememberSaveable { mutableStateOf(false) }
    val statusUi = viewModel.statusUiBeranda

    // # Muat data setiap kali Beranda dibuka atau dikunjungi kembali (misal setelah ubah Profil)
    LaunchedEffect(Unit) {
        viewModel.loadBeranda()
    }
    // # Sesi habis (refresh token tidak berlaku) → otomatis ke Login (REQ-12)
    LaunchedEffect(statusUi) {
        if (statusUi is StatusUiBeranda.Unauthorized) onLogout()
    }

    // # Admin memakai judul "Dashboard Admin"
    val judulRes = if (viewModel.peran == SessionManager.PERAN_ADMIN) {
        R.string.title_dashboard_admin
    } else {
        DestinasiBeranda.titleRes
    }

    Scaffold(
        topBar = {
            HemoraTopAppBar(
                title = stringResource(judulRes),
                canNavigateBack = false,
                actions = {
                    // # Tombol Keluar di kanan atas
                    IconButton(onClick = { logoutDialogVisible = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.logout)
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            // # Sapaan dan peran pengguna
            Column {
                Text(
                    text = stringResource(R.string.sapaan, viewModel.namaLengkap),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(labelPeran(viewModel.peran)),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            when (statusUi) {
                is StatusUiBeranda.Loading, is StatusUiBeranda.Unauthorized ->
                    LoadingScreen(modifier = Modifier.align(Alignment.CenterHorizontally))
                is StatusUiBeranda.Error ->
                    ErrorScreen(retryAction = viewModel::loadBeranda)
                is StatusUiBeranda.Success -> {
                    // # Kartu status verifikasi dan jeda, khusus Pendonor (REQ-27, REQ-86)
                    if (viewModel.peran == SessionManager.PERAN_PENDONOR) {
                        statusUi.profil?.let { profil ->
                            KartuStatusPendonor(
                                statusVerifikasi = profil.statusVerifikasi,
                                jeda = statusUi.jeda
                            )
                        }
                    }
                    // # Kartu menu sesuai peran
                    Text(
                        text = stringResource(R.string.judul_menu),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    GridMenu(daftarMenu = daftarMenuPeran(viewModel.peran, navigateToProfil))
                }
            }
        }

        // # Dialog konfirmasi Keluar: Ya → hapus sesi lalu ke Login (REQ-15)
        if (logoutDialogVisible) {
            AlertDialog(
                onDismissRequest = { logoutDialogVisible = false },
                title = { Text(stringResource(R.string.attention)) },
                text = { Text(stringResource(R.string.tanya_logout)) },
                dismissButton = {
                    TextButton(onClick = { logoutDialogVisible = false }) {
                        Text(stringResource(R.string.no))
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        logoutDialogVisible = false
                        viewModel.logout()
                        onLogout()
                    }) {
                        Text(stringResource(R.string.yes))
                    }
                }
            )
        }
    }
}

// # Kartu Status Donor: status verifikasi dan kapan boleh donor lagi
@Composable
private fun KartuStatusPendonor(
    statusVerifikasi: String?,
    jeda: InfoJeda?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Text(
                text = stringResource(R.string.judul_status_donor),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            // # Status verifikasi (REQ-27)
            Text(
                text = stringResource(
                    R.string.label_status_verifikasi,
                    stringResource(labelStatusVerifikasi(statusVerifikasi))
                )
            )
            when (statusVerifikasi) {
                StatusVerifikasi.MENUNGGU -> Text(
                    text = stringResource(R.string.info_menunggu_verifikasi),
                    style = MaterialTheme.typography.bodySmall
                )
                StatusVerifikasi.DITOLAK -> Text(
                    text = stringResource(R.string.info_ditolak_verifikasi),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            // # Status jeda donor 60 hari (REQ-86)
            Text(
                text = when {
                    jeda == null -> stringResource(R.string.belum_pernah_donor)
                    jeda.sisaHari > 0 -> stringResource(R.string.jeda_sisa, jeda.tanggalBoleh, jeda.sisaHari)
                    else -> stringResource(R.string.jeda_selesai)
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// # Daftar kartu menu per peran; menu tanpa aksi (fitur belum dibuat) tampil nonaktif
private fun daftarMenuPeran(peran: String, navigateToProfil: () -> Unit): List<ItemMenu> =
    when (peran) {
        SessionManager.PERAN_PENDONOR -> listOf(
            ItemMenu(R.string.menu_permintaan_aktif, Icons.Default.Bloodtype),
            ItemMenu(R.string.menu_jadwal, Icons.Default.Event),
            ItemMenu(R.string.menu_riwayat, Icons.Default.History),
            ItemMenu(R.string.menu_dokumen, Icons.Default.Folder),
            ItemMenu(R.string.menu_profil, Icons.Default.Person, navigateToProfil)
        )
        SessionManager.PERAN_PEMOHON -> listOf(
            ItemMenu(R.string.menu_stok, Icons.Default.Inventory2),
            ItemMenu(R.string.menu_permintaan_saya, Icons.Default.Description),
            ItemMenu(R.string.menu_profil, Icons.Default.Person, navigateToProfil)
        )
        else -> listOf(
            ItemMenu(R.string.menu_data_pendonor, Icons.Default.Groups),
            ItemMenu(R.string.menu_kelola_stok, Icons.Default.Inventory2),
            ItemMenu(R.string.menu_kelola_permintaan, Icons.Default.Description),
            ItemMenu(R.string.menu_kelola_jadwal, Icons.Default.Event),
            ItemMenu(R.string.menu_kelola_riwayat, Icons.Default.History)
        )
    }

// # Mengubah nilai peran dari API menjadi teks tampilan
@StringRes
private fun labelPeran(peran: String): Int = when (peran) {
    SessionManager.PERAN_ADMIN -> R.string.peran_admin
    SessionManager.PERAN_PENDONOR -> R.string.peran_pendonor
    else -> R.string.peran_pemohon
}

// # Mengubah nilai status_verifikasi dari API menjadi teks tampilan
@StringRes
private fun labelStatusVerifikasi(status: String?): Int = when (status) {
    StatusVerifikasi.MENUNGGU -> R.string.status_menunggu
    StatusVerifikasi.TERVERIFIKASI -> R.string.status_terverifikasi
    StatusVerifikasi.DITOLAK -> R.string.status_ditolak
    else -> R.string.strip
}