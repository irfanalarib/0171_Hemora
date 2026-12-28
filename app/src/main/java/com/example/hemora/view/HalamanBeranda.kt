package com.example.hemora.view

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.SessionManager
import com.example.hemora.ui.theme.HijauMuda
import com.example.hemora.ui.theme.HijauTua
import com.example.hemora.ui.theme.KuningMuda
import com.example.hemora.ui.theme.KuningTua
import com.example.hemora.viewmodel.BerandaViewModel
import com.example.hemora.viewmodel.InfoJeda
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.StatusUiBeranda
import com.example.hemora.viewmodel.StatusVerifikasi

// # Halaman Beranda / Dashboard Admin; isi menyesuaikan peran (REQ-13); TAMBAHAN (UI): tampilan mengikuti referensi desain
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
    val adalahAdmin = viewModel.peran == SessionManager.PERAN_ADMIN

    LaunchedEffect(Unit) {
        viewModel.loadBeranda()
    }
    LaunchedEffect(statusUi) {
        if (statusUi is StatusUiBeranda.Unauthorized) onLogout()
    }

    val daftarMenu = daftarMenuPeran(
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // # Header merah melengkung: logo, HEMORA, slogan (Admin: Dashboard Admin), tombol Keluar
        HeaderBeranda(
            subjudul = stringResource(if (adalahAdmin) R.string.title_dashboard_admin else R.string.tagline),
            onKeluar = { logoutDialogVisible = true }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
                .padding(bottom = dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            // # Sapaan dan keterangan per peran
            Column {
                Text(
                    text = stringResource(R.string.sapaan, viewModel.namaLengkap),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(subjudulPeran(viewModel.peran)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            when (statusUi) {
                is StatusUiBeranda.Loading, is StatusUiBeranda.Unauthorized ->
                    LoadingScreen(modifier = Modifier.align(Alignment.CenterHorizontally))
                is StatusUiBeranda.Error ->
                    ErrorScreen(retryAction = viewModel::loadBeranda)
                is StatusUiBeranda.Success -> when (viewModel.peran) {
                    SessionManager.PERAN_PENDONOR -> {
                        statusUi.profil?.let { profil ->
                            StatusVerifikasiPendonor(statusVerifikasi = profil.statusVerifikasi)
                        }
                        KartuJedaDonor(jeda = statusUi.jeda)
                        JudulBagian(teks = stringResource(R.string.judul_menu))
                        GridMenu(daftarMenu = daftarMenu)
                        KartuSlogan()
                    }
                    SessionManager.PERAN_PEMOHON -> {
                        if (statusUi.stok.isNotEmpty()) {
                            KartuGolonganDarah(onClick = navigateToStok)
                            GridStok(daftarStok = statusUi.stok, onClick = navigateToStok)
                        }
                        JudulBagian(teks = stringResource(R.string.judul_menu))
                        GridMenu(daftarMenu = daftarMenu)
                        KartuSlogan()
                    }
                    else -> {
                        KartuPeringatanStok(stokMenipis = statusUi.stokMenipis)
                        JudulBagian(teks = stringResource(R.string.judul_menu))
                        GridMenu(daftarMenu = daftarMenu)
                    }
                }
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

// # TAMBAHAN (UI): header merah melengkung berisi logo, nama aplikasi, subjudul, dan tombol Keluar (REQ-15)
@Composable
private fun HeaderBeranda(subjudul: String, onKeluar: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.tinggi_header_beranda))
            .background(color = MaterialTheme.colorScheme.primary, shape = BentukLengkungBawah())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = dimensionResource(R.dimen.padding_small)
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Image(
                painter = painterResource(R.drawable.logo_hemora_putih),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(dimensionResource(R.dimen.logo_beranda))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.nama_header),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = subjudul,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
            IconButton(onClick = onKeluar) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = stringResource(R.string.logout),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

// # TAMBAHAN (UI): judul bagian dengan garis merah di kiri
@Composable
private fun JudulBagian(teks: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Box(
            modifier = Modifier
                .width(dimensionResource(R.dimen.garis_judul_lebar))
                .height(dimensionResource(R.dimen.garis_judul_tinggi))
                .background(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(50))
        )
        Text(text = teks, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

// # Pil status verifikasi Pendonor beserta keterangannya (REQ-27)
@Composable
private fun StatusVerifikasiPendonor(statusVerifikasi: String?, modifier: Modifier = Modifier) {
    val (latar, isi, ikon) = when (statusVerifikasi) {
        StatusVerifikasi.TERVERIFIKASI -> Triple(HijauMuda, HijauTua, Icons.Filled.Verified)
        StatusVerifikasi.DITOLAK -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Filled.Cancel
        )
        else -> Triple(KuningMuda, KuningTua, Icons.Filled.Schedule)
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        PilStatus(
            teks = stringResource(
                R.string.label_status_verifikasi,
                stringResource(labelStatusVerifikasi(statusVerifikasi))
            ),
            latar = latar,
            isi = isi,
            ikon = ikon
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
    }
}

// # Kartu jeda donor 60 hari (REQ-86); jadwal dibuka lewat menu Jadwal Donor
@Composable
private fun KartuJedaDonor(jeda: InfoJeda?, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.jarak_beranda)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(
                    text = when {
                        jeda == null -> stringResource(R.string.belum_pernah_donor)
                        jeda.sisaHari > 0 -> stringResource(R.string.jeda_sisa, jeda.tanggalBoleh, jeda.sisaHari)
                        else -> stringResource(R.string.jeda_selesai)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.info_aturan_jeda),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// # TAMBAHAN (UI, UC-08): kartu ajakan melihat stok darah, membuka halaman Stok Darah
@Composable
private fun KartuGolonganDarah(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = dimensionResource(R.dimen.padding_small)
                )
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            LingkaranIkon(ikon = Icons.Filled.WaterDrop)
            VerticalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.golongan_darah),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.info_lihat_stok),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ikon_lingkaran_kecil))
                    .background(color = MaterialTheme.colorScheme.primary, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

// # TAMBAHAN (UI, UC-08): ringkasan stok per golongan untuk Pemohon, 2 kolom
@Composable
private fun GridStok(daftarStok: List<StokData>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        daftarStok.chunked(2).forEach { baris ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                baris.forEach { stok ->
                    KartuStokRingkas(stok = stok, onClick = onClick, modifier = Modifier.weight(1f))
                }
                if (baris.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// # Kartu stok satu golongan: tetes berhuruf, garis pemisah, jumlah kantong; stok menipis diberi garis merah (REQ-35)
@Composable
private fun KartuStokRingkas(stok: StokData, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation)),
        border = if (stok.stokMenipis) {
            BorderStroke(dimensionResource(R.dimen.garis_pilih), MaterialTheme.colorScheme.primary)
        } else null
    ) {
        Row(
            modifier = Modifier
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = dimensionResource(R.dimen.padding_small)
                )
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            TetesGolongan(golongan = stok.golonganDarah)
            VerticalDivider(color = MaterialTheme.colorScheme.primaryContainer)
            Column {
                Text(
                    text = stok.jumlahKantong.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = stringResource(R.string.label_kantong),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (stok.stokMenipis) {
                    Text(
                        text = stringResource(R.string.label_stok_menipis),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// # TAMBAHAN (UI): tetes darah merah berisi huruf golongan
@Composable
private fun TetesGolongan(golongan: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(
                width = dimensionResource(R.dimen.tetes_lebar),
                height = dimensionResource(R.dimen.tetes_tinggi)
            )
            .background(color = MaterialTheme.colorScheme.primary, shape = BentukTetes()),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = golongan,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_medium))
        )
    }
}

// # TAMBAHAN (UI): bentuk tetes darah (ujung lancip di atas, bulat di bawah)
private class BentukTetes : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w / 2f, 0f)
            cubicTo(w * 0.6f, h * 0.2f, w, h * 0.42f, w, h * 0.66f)
            cubicTo(w, h * 0.88f, w * 0.78f, h, w / 2f, h)
            cubicTo(w * 0.22f, h, 0f, h * 0.88f, 0f, h * 0.66f)
            cubicTo(0f, h * 0.42f, w * 0.4f, h * 0.2f, w / 2f, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}

// # TAMBAHAN (UI): kartu slogan donor darah, tanpa tombol
@Composable
private fun KartuSlogan(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = dimensionResource(R.dimen.jarak_beranda)
                )
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Icon(
                imageVector = Icons.Filled.VolunteerActivism,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimensionResource(R.dimen.ikon_slogan))
            )
            VerticalDivider(color = MaterialTheme.colorScheme.primary)
            Column {
                Text(
                    text = stringResource(R.string.slogan_judul),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.slogan_isi),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// # TAMBAHAN (REQ-36): kartu peringatan stok di Dashboard Admin; kuning jika ada yang menipis, hijau jika aman
@Composable
private fun KartuPeringatanStok(stokMenipis: List<StokData>, modifier: Modifier = Modifier) {
    val adaMenipis = stokMenipis.isNotEmpty()
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(
            containerColor = if (adaMenipis) KuningMuda else HijauMuda,
            contentColor = if (adaMenipis) KuningTua else HijauTua
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.jarak_beranda)
            ),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Icon(
                imageVector = if (adaMenipis) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                contentDescription = null
            )
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                if (adaMenipis) {
                    Text(text = stringResource(R.string.label_stok_menipis), fontWeight = FontWeight.Bold)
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
                    Text(text = stringResource(R.string.stok_aman), fontWeight = FontWeight.Bold)
                }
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

// # Keterangan di bawah sapaan sesuai peran
@StringRes
private fun subjudulPeran(peran: String): Int = when (peran) {
    SessionManager.PERAN_ADMIN -> R.string.peran_admin
    SessionManager.PERAN_PENDONOR -> R.string.sapaan_pendonor
    else -> R.string.sapaan_pemohon
}
