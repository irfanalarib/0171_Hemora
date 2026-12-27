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
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.SessionManager
import com.example.hemora.uicontroller.route.DestinasiBeranda
import com.example.hemora.viewmodel.BerandaViewModel
import com.example.hemora.viewmodel.InfoJeda
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.StatusUiBeranda
import com.example.hemora.viewmodel.StatusVerifikasi

// # Halaman Beranda / Dashboard Admin; isi menyesuaikan peran (REQ-13)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    onLogout: () -> Unit,
    navigateToProfil: () -> Unit,
    modifier: Modifier = Modifier,
    navigateToStok: () -> Unit = {},
    navigateToKelolaStok: () -> Unit = {},
    navigateToDataPendonor: () -> Unit = {},
    navigateToPermintaanSaya: () -> Unit = {},
    navigateToKelolaPermintaan: () -> Unit = {},
    navigateToPermintaanAktif: () -> Unit = {},
    navigateToRiwayatSaya: () -> Unit = {},
    navigateToKelolaRiwayat: () -> Unit = {},
    navigateToJadwal: () -> Unit = {},
    navigateToKelolaJadwal: () -> Unit = {},
    navigateToDokumen: () -> Unit = {},
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var logoutDialogVisible by rememberSaveable { mutableStateOf(false) }
    val statusUi = viewModel.statusUiBeranda

    LaunchedEffect(Unit) {
        viewModel.loadBeranda()
    }
    LaunchedEffect(statusUi) {
        if (statusUi is StatusUiBeranda.Unauthorized) onLogout()
    }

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
                    if (viewModel.peran == SessionManager.PERAN_PENDONOR) {
                        statusUi.profil?.let { profil ->
                            KartuStatusPendonor(
                                statusVerifikasi = profil.statusVerifikasi,
                                jeda = statusUi.jeda
                            )
                        }
                    }
                    if (viewModel.peran == SessionManager.PERAN_ADMIN) {
                        KartuPeringatanStok(stokMenipis = statusUi.stokMenipis)
                    }
                    Text(
                        text = stringResource(R.string.judul_menu),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    GridMenu(
                        daftarMenu = daftarMenuPeran(
                            peran = viewModel.peran,
                            navigateToProfil = navigateToProfil,
                            navigateToStok = navigateToStok,
                            navigateToKelolaStok = navigateToKelolaStok,
                            navigateToDataPendonor = navigateToDataPendonor,
                            navigateToPermintaanSaya = navigateToPermintaanSaya,
                            navigateToKelolaPermintaan = navigateToKelolaPermintaan,
                            navigateToPermintaanAktif = navigateToPermintaanAktif,
                            navigateToRiwayatSaya = navigateToRiwayatSaya,
                            navigateToKelolaRiwayat = navigateToKelolaRiwayat,
                            navigateToJadwal = navigateToJadwal,
                            navigateToKelolaJadwal = navigateToKelolaJadwal,
                            navigateToDokumen = navigateToDokumen
                        )
                    )
                }
            }
        }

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

// # Kartu status verifikasi dan jeda donor Pendonor (REQ-27, REQ-86)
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

// # TAMBAHAN (REQ-36): kartu peringatan stok menipis di Dashboard Admin
@Composable
private fun KartuPeringatanStok(
    stokMenipis: List<StokData>,
    modifier: Modifier = Modifier
) {
    val adaMenipis = stokMenipis.isNotEmpty()
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (adaMenipis) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer,
            contentColor = if (adaMenipis) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            if (adaMenipis) {
                LabelStokMenipis()
                stokMenipis.forEach { stok ->
                    Text(
                        text = stringResource(
                            R.string.peringatan_stok_menipis,
                            stok.golonganDarah,
                            stok.jumlahKantong
                        )
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.stok_aman),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// # Daftar kartu menu per peran
private fun daftarMenuPeran(
    peran: String,
    navigateToProfil: () -> Unit,
    navigateToStok: () -> Unit,
    navigateToKelolaStok: () -> Unit,
    navigateToDataPendonor: () -> Unit,
    navigateToPermintaanSaya: () -> Unit,
    navigateToKelolaPermintaan: () -> Unit,
    navigateToPermintaanAktif: () -> Unit,
    navigateToRiwayatSaya: () -> Unit,
    navigateToKelolaRiwayat: () -> Unit,
    navigateToJadwal: () -> Unit,
    navigateToKelolaJadwal: () -> Unit,
    navigateToDokumen: () -> Unit
): List<ItemMenu> =
    when (peran) {
        SessionManager.PERAN_PENDONOR -> listOf(
            ItemMenu(R.string.menu_permintaan_aktif, Icons.Default.Bloodtype, navigateToPermintaanAktif),
            ItemMenu(R.string.menu_jadwal, Icons.Default.Event, navigateToJadwal),
            ItemMenu(R.string.menu_riwayat, Icons.Default.History, navigateToRiwayatSaya),
            ItemMenu(R.string.menu_dokumen, Icons.Default.Folder, navigateToDokumen),
            ItemMenu(R.string.menu_profil, Icons.Default.Person, navigateToProfil)
        )
        SessionManager.PERAN_PEMOHON -> listOf(
            ItemMenu(R.string.menu_stok, Icons.Default.Inventory2, navigateToStok),
            ItemMenu(R.string.menu_permintaan_saya, Icons.Default.Description, navigateToPermintaanSaya),
            ItemMenu(R.string.menu_profil, Icons.Default.Person, navigateToProfil)
        )
        else -> listOf(
            ItemMenu(R.string.menu_data_pendonor, Icons.Default.Groups, navigateToDataPendonor),
            ItemMenu(R.string.menu_kelola_stok, Icons.Default.Inventory2, navigateToKelolaStok),
            ItemMenu(R.string.menu_kelola_permintaan, Icons.Default.Description, navigateToKelolaPermintaan),
            ItemMenu(R.string.menu_kelola_jadwal, Icons.Default.Event, navigateToKelolaJadwal),
            ItemMenu(R.string.menu_kelola_riwayat, Icons.Default.History, navigateToKelolaRiwayat)
        )
    }

// # Mengubah nilai peran menjadi teks tampilan
@StringRes
private fun labelPeran(peran: String): Int = when (peran) {
    SessionManager.PERAN_ADMIN -> R.string.peran_admin
    SessionManager.PERAN_PENDONOR -> R.string.peran_pendonor
    else -> R.string.peran_pemohon
}
