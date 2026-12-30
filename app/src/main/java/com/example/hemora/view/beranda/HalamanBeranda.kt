package com.example.hemora.view.beranda

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.modeldata.ProfilData
import com.example.hemora.modeldata.StokData
import com.example.hemora.repositori.SessionManager
import com.example.hemora.ui.theme.HijauMuda
import com.example.hemora.ui.theme.HijauTua
import com.example.hemora.ui.theme.KuningMuda
import com.example.hemora.ui.theme.KuningTua
import com.example.hemora.util.formatTanggalSingkat
import com.example.hemora.util.formatWaktu
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.GridMenu
import com.example.hemora.view.komponen.ItemMenu
import com.example.hemora.view.komponen.KotakRingkasan
import com.example.hemora.view.komponen.LingkaranIkon
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.TetesGolongan
import com.example.hemora.view.komponen.labelStatusVerifikasi
import com.example.hemora.view.komponen.warnaPilVerifikasi
import com.example.hemora.viewmodel.beranda.BerandaViewModel
import com.example.hemora.viewmodel.beranda.InfoJeda
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.beranda.StatusUiBeranda
import com.example.hemora.viewmodel.beranda.StatusVerifikasi

// # Halaman Beranda / Dashboard Admin; isi menyesuaikan peran (REQ-13);
// # TAMBAHAN (UI): header merah membulat berisi sapaan dan ringkasan, menu pil, dan kartu putih sesuai desain baru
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
        // # Header merah: sapaan, keterangan peran, tombol Keluar (REQ-15), dan ringkasan per peran
        HeaderBeranda(
            nama = viewModel.namaLengkap,
            subjudul = stringResource(subjudulPeran(viewModel.peran)),
            adalahAdmin = adalahAdmin,
            onKeluar = { logoutDialogVisible = true }
        ) {
            if (statusUi is StatusUiBeranda.Success) {
                when (viewModel.peran) {
                    SessionManager.PERAN_PENDONOR -> statusUi.profil?.let { RingkasanPendonor(profil = it) }
                    SessionManager.PERAN_PEMOHON -> if (statusUi.stok.isNotEmpty()) {
                        KartuStokTerkini(daftarStok = statusUi.stok, onClick = navigateToStok)
                    }
                    else -> KartuPeringatanStok(daftarStok = statusUi.stok, stokMenipis = statusUi.stokMenipis)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            when (statusUi) {
                is StatusUiBeranda.Loading, is StatusUiBeranda.Unauthorized ->
                    LoadingScreen(modifier = Modifier.align(Alignment.CenterHorizontally))
                is StatusUiBeranda.Error ->
                    ErrorScreen(retryAction = viewModel::loadBeranda)
                is StatusUiBeranda.Success -> when (viewModel.peran) {
                    SessionManager.PERAN_PENDONOR -> {
                        InfoVerifikasiPendonor(statusVerifikasi = statusUi.profil?.statusVerifikasi)
                        KartuJedaDonor(jeda = statusUi.jeda)
                        JudulBagian(teks = stringResource(R.string.judul_menu))
                        GridMenu(daftarMenu = daftarMenu)
                        if (statusUi.permintaanAktif.isNotEmpty()) {
                            BagianPermintaanAktif(
                                daftar = statusUi.permintaanAktif,
                                onLihatSemua = navigateToPermintaanAktif
                            )
                        }
                        KartuSlogan()
                    }
                    SessionManager.PERAN_PEMOHON -> {
                        KartuGolonganDarah(golongan = statusUi.profil?.golonganDarah, onClick = navigateToStok)
                        JudulBagian(teks = stringResource(R.string.judul_menu))
                        GridMenu(daftarMenu = daftarMenu)
                        KartuSlogan()
                    }
                    else -> {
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

// # TAMBAHAN (UI): header merah bersudut bawah membulat: lingkaran inisial (Admin: logo), sapaan, keterangan,
// # tombol Keluar (REQ-15), dan isi ringkasan di bawahnya
@Composable
private fun HeaderBeranda(
    nama: String,
    subjudul: String,
    adalahAdmin: Boolean,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    isiBawah: @Composable ColumnScope.() -> Unit = {}
) {
    val sudut = dimensionResource(R.dimen.sudut_header_besar)
    val warna = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = warna.primary, shape = RoundedCornerShape(bottomStart = sudut, bottomEnd = sudut))
            .statusBarsPadding()
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            if (adalahAdmin) {
                Image(
                    painter = painterResource(R.drawable.logo_hemora_putih),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(dimensionResource(R.dimen.logo_beranda))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.ikon_lingkaran))
                        .background(color = warna.onPrimary, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nama.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = warna.primary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sapaan, nama),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = warna.onPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(text = subjudul, style = MaterialTheme.typography.bodySmall, color = warna.onPrimary)
            }
            IconButton(
                onClick = onKeluar,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = warna.onPrimary,
                    contentColor = warna.primary
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = stringResource(R.string.logout)
                )
            }
        }
        isiBawah()
    }
}

// # TAMBAHAN (UI): tiga kotak ringkasan Pendonor: golongan darah, status verifikasi (REQ-27), dan donor terakhir
@Composable
private fun RingkasanPendonor(profil: ProfilData, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        KotakRingkasan(
            nilai = profil.golonganDarah.orEmpty(),
            label = stringResource(R.string.label_golongan_singkat),
            warnaNilai = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        KotakRingkasan(
            nilai = stringResource(labelStatusVerifikasi(profil.statusVerifikasi)),
            label = stringResource(R.string.label_status_akun),
            warnaNilai = warnaPilVerifikasi(profil.statusVerifikasi).isi,
            gayaNilai = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        KotakRingkasan(
            nilai = profil.tanggalDonorTerakhir?.let { formatTanggalSingkat(it) }
                ?: stringResource(R.string.belum_ada),
            label = stringResource(R.string.label_donor_terakhir),
            gayaNilai = MaterialTheme.typography.titleSmall,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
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

// # Keterangan status verifikasi Pendonor (REQ-27); hanya tampil saat menunggu atau ditolak
@Composable
private fun InfoVerifikasiPendonor(statusVerifikasi: String?, modifier: Modifier = Modifier) {
    val (teksRes, latar, isi) = when (statusVerifikasi) {
        StatusVerifikasi.MENUNGGU -> Triple(R.string.info_menunggu_verifikasi, KuningMuda, KuningTua)
        StatusVerifikasi.DITOLAK -> Triple(
            R.string.info_ditolak_verifikasi,
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        else -> return
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(containerColor = latar, contentColor = isi)
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Icon(imageVector = Icons.Filled.Info, contentDescription = null)
            Text(text = stringResource(teksRes), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// # Kartu jeda donor 60 hari (REQ-86): tanggal boleh donor, sisa hari, dan garis kemajuan masa jeda
@Composable
private fun KartuJedaDonor(jeda: InfoJeda?, modifier: Modifier = Modifier) {
    // # sisaHari > 0 berarti masih dalam masa jeda; null berarti belum pernah donor atau jeda selesai
    val sisaHari = jeda?.sisaHari?.takeIf { it > 0 }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
            ) {
                LingkaranIkon(ikon = Icons.Filled.Schedule)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.jeda_donor),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            jeda == null -> stringResource(R.string.belum_pernah_donor)
                            jeda.sisaHari > 0 -> stringResource(R.string.jeda_mulai, jeda.tanggalBoleh)
                            else -> stringResource(R.string.jeda_selesai)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (sisaHari != null) {
                    PilStatus(
                        teks = stringResource(R.string.sisa_hari, sisaHari),
                        latar = KuningMuda,
                        isi = KuningTua
                    )
                }
            }
            if (sisaHari != null) {
                LinearProgressIndicator(
                    progress = {
                        ((BerandaViewModel.JEDA_HARI - sisaHari).toFloat() / BerandaViewModel.JEDA_HARI)
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.info_aturan_jeda),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// # TAMBAHAN (UI, UC-05): tiga permintaan aktif teratas di Beranda Pendonor, membuka halaman Permintaan Aktif
@Composable
private fun BagianPermintaanAktif(
    daftar: List<PermintaanData>,
    onLihatSemua: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            JudulBagian(teks = stringResource(R.string.menu_permintaan_aktif), modifier = Modifier.weight(1f))
            TextButton(onClick = onLihatSemua) {
                Text(text = stringResource(R.string.lihat_semua))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            daftar.forEach { permintaan ->
                KartuPermintaanRingkas(
                    permintaan = permintaan,
                    onClick = onLihatSemua,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            // # Ruang kosong agar lebar kartu tetap sama walau permintaan kurang dari tiga
            repeat(BerandaViewModel.BATAS_RINGKASAN - daftar.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

// # Kartu kecil satu permintaan aktif: golongan, jumlah kantong, lokasi, tanggal (tanpa data pribadi Pemohon, REQ-58)
@Composable
private fun KartuPermintaanRingkas(permintaan: PermintaanData, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.jarak_beranda)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
        ) {
            Text(
                text = permintaan.golonganDarah,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            PilStatus(
                teks = stringResource(R.string.satuan_kantong, permintaan.jumlahKantong),
                latar = MaterialTheme.colorScheme.primaryContainer,
                isi = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = permintaan.lokasi,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = formatTanggalSingkat(permintaan.tanggalDibuat),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// # TAMBAHAN (UI, UC-08): kartu stok terkini di header Beranda Pemohon, empat kotak golongan, membuka halaman Stok Darah
@Composable
private fun KartuStokTerkini(daftarStok: List<StokData>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.stok_terkini),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    daftarStok.maxOfOrNull { it.terakhirDiperbarui }?.let { waktu ->
                        Text(
                            text = stringResource(R.string.info_diperbarui, formatWaktu(waktu)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.lihat_detail),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                daftarStok.forEach { stok ->
                    KotakStokMini(
                        stok = stok,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

// # Kotak kecil satu golongan: huruf golongan, jumlah kantong, dan label Stok Menipis (REQ-35) berlatar kuning
@Composable
private fun KotakStokMini(stok: StokData, modifier: Modifier = Modifier) {
    val latar = if (stok.stokMenipis) KuningMuda else MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier = modifier
            .background(color = latar, shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)))
            .padding(vertical = dimensionResource(R.dimen.jarak_beranda)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
    ) {
        Text(
            text = stok.golonganDarah,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = stok.jumlahKantong.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(if (stok.stokMenipis) R.string.label_stok_menipis else R.string.label_kantong),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (stok.stokMenipis) FontWeight.Bold else FontWeight.Normal,
            color = if (stok.stokMenipis) KuningTua else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// # TAMBAHAN (UI, UC-08): kartu golongan darah akun Pemohon, membuka halaman Stok Darah
@Composable
private fun KartuGolonganDarah(golongan: String?, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_small)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            if (golongan.isNullOrBlank()) {
                LingkaranIkon(ikon = Icons.Filled.WaterDrop)
            } else {
                TetesGolongan(golongan = golongan)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.golongan_darah_anda),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (golongan.isNullOrBlank()) stringResource(R.string.golongan_belum_diisi) else golongan,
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
                    .background(color = MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// # TAMBAHAN (UI): kartu slogan donor darah berlatar merah, tanpa tombol
@Composable
private fun KartuSlogan(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Icon(
                imageVector = Icons.Filled.WaterDrop,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.ikon_slogan))
            )
            Column {
                Text(
                    text = stringResource(R.string.slogan_judul),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(text = stringResource(R.string.slogan_isi), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// # TAMBAHAN (REQ-36): kartu peringatan stok di header Dashboard Admin; kuning jika ada yang menipis, hijau jika aman;
// # TAMBAHAN (UI): kuning juga jika belum ada data stok atau ada golongan yang belum tercatat, agar tidak tertulis "aman"
@Composable
private fun KartuPeringatanStok(
    daftarStok: List<StokData>,
    stokMenipis: List<StokData>,
    modifier: Modifier = Modifier
) {
    val semuaGolongan = DataGolonganDarah.daftarGolongan.map { stringResource(it) }
    val tercatat = daftarStok.map { it.golonganDarah }.toSet()
    val belumTercatat = semuaGolongan.filterNot { it in tercatat }
    val stokKosong = daftarStok.isEmpty()
    val adaMasalah = stokKosong || stokMenipis.isNotEmpty() || belumTercatat.isNotEmpty()
    val judulRes = when {
        stokKosong -> R.string.stok_belum_ada
        stokMenipis.isNotEmpty() -> R.string.label_stok_menipis
        belumTercatat.isNotEmpty() -> R.string.stok_belum_lengkap
        else -> R.string.stok_aman
    }
    val isi: Color = if (adaMasalah) KuningTua else HijauTua
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(
            containerColor = if (adaMasalah) KuningMuda else HijauMuda,
            contentColor = isi
        )
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_beranda))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.ikon_lingkaran))
                        .background(color = MaterialTheme.colorScheme.surface, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (adaMasalah) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                        contentDescription = null
                    )
                }
                Text(
                    text = stringResource(judulRes),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            stokMenipis.forEach { stok ->
                Text(
                    text = stringResource(R.string.peringatan_stok_menipis, stok.golonganDarah, stok.jumlahKantong),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (stokKosong) {
                Text(text = stringResource(R.string.info_tambah_stok), style = MaterialTheme.typography.bodyMedium)
            } else if (belumTercatat.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.info_golongan_belum_tercatat, belumTercatat.joinToString(", ")),
                    style = MaterialTheme.typography.bodyMedium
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
            ItemMenu(
                R.string.menu_permintaan_aktif,
                Icons.Default.Bloodtype,
                navigateToPermintaanAktif
            ),
            ItemMenu(R.string.menu_jadwal, Icons.Default.Event, navigateToJadwal),
            ItemMenu(R.string.menu_riwayat, Icons.Default.History, navigateToRiwayatSaya),
            ItemMenu(R.string.menu_dokumen, Icons.Default.Folder, navigateToDokumen),
            ItemMenu(R.string.menu_profil, Icons.Default.Person, navigateToProfil)
        )
        SessionManager.PERAN_PEMOHON -> listOf(
            ItemMenu(R.string.menu_stok, Icons.Default.Inventory2, navigateToStok),
            ItemMenu(
                R.string.menu_permintaan_saya,
                Icons.Default.Description,
                navigateToPermintaanSaya
            ),
            ItemMenu(R.string.menu_profil, Icons.Default.Person, navigateToProfil)
        )
        else -> listOf(
            ItemMenu(R.string.menu_data_pendonor, Icons.Default.Groups, navigateToDataPendonor),
            ItemMenu(R.string.menu_kelola_stok, Icons.Default.Inventory2, navigateToKelolaStok),
            ItemMenu(
                R.string.menu_kelola_permintaan,
                Icons.Default.Description,
                navigateToKelolaPermintaan
            ),
            ItemMenu(R.string.menu_kelola_jadwal, Icons.Default.Event, navigateToKelolaJadwal),
            ItemMenu(R.string.menu_kelola_riwayat, Icons.Default.History, navigateToKelolaRiwayat)
        )
    }

// # Keterangan di bawah sapaan sesuai peran
@StringRes
private fun subjudulPeran(peran: String): Int = when (peran) {
    SessionManager.PERAN_ADMIN -> R.string.title_dashboard_admin
    SessionManager.PERAN_PENDONOR -> R.string.sapaan_pendonor
    else -> R.string.sapaan_pemohon
}