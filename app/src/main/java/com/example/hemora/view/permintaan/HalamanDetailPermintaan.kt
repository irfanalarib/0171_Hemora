package com.example.hemora.view.permintaan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.uicontroller.route.permintaan.DestinasiDetailPermintaan
import com.example.hemora.ui.theme.KuningTua
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.KotakRingkasan
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.viewmodel.permintaan.DetailPermintaanViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.permintaan.StatusPermintaan
import com.example.hemora.viewmodel.permintaan.StatusUiDetailPermintaan
import kotlinx.coroutines.launch

// # Aksi yang menunggu konfirmasi di halaman detail
private enum class AksiPermintaan { HAPUS, SETUJUI, TOLAK, TERPENUHI }

// # Halaman detail permintaan; untukAdmin menampilkan data Pemohon dan aksi verifikasi (UC-09, UC-15);
// # TAMBAHAN (UI): tombol pil Ubah Data di bawah layar dan lembar konfirmasi Setujui
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPermintaanScreen(
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    untukAdmin: Boolean = false,
    viewModel: DetailPermintaanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val status = viewModel.statusUiDetailPermintaan

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiDetailPermintaan.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            // # TAMBAHAN (UI): tombol pil Ubah Data menggantikan FAB; hanya Pemohon dan status Menunggu (REQ-43)
            if (!untukAdmin &&
                status is StatusUiDetailPermintaan.Success &&
                status.permintaan.statusPermintaan == StatusPermintaan.MENUNGGU
            ) {
                TombolPilBawah(
                    teks = stringResource(R.string.update),
                    ikon = Icons.Default.Edit,
                    onClick = { navigateToEdit(status.permintaan.id) }
                )
            }
        }
    ) { innerPadding ->
        BodyDetailPermintaan(
            statusUiDetailPermintaan = status,
            pesanError = viewModel.pesanError,
            sedangMembukaSurat = viewModel.sedangMembukaSurat,
            untukAdmin = untukAdmin,
            retryAction = viewModel::getSatuPermintaan,
            onBukaSurat = viewModel::bukaSurat,
            onSetujui = viewModel::setujuiPermintaan,
            onTolak = viewModel::tolakPermintaan,
            onTerpenuhi = viewModel::tandaiTerpenuhi,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusPermintaan(untukAdmin)) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )

        viewModel.fileSuratTampil?.let { file ->
            DialogSurat(file = file, onDismiss = viewModel::tutupSurat)
        }
    }
}

// # Isi halaman detail: rincian, buka surat, aksi sesuai peran, dan dialog konfirmasi
@Composable
private fun BodyDetailPermintaan(
    statusUiDetailPermintaan: StatusUiDetailPermintaan,
    pesanError: Int?,
    sedangMembukaSurat: Boolean,
    untukAdmin: Boolean,
    retryAction: () -> Unit,
    onBukaSurat: () -> Unit,
    onSetujui: () -> Unit,
    onTolak: () -> Unit,
    onTerpenuhi: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var aksiDialog by rememberSaveable { mutableStateOf<AksiPermintaan?>(null) }

    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        when (statusUiDetailPermintaan) {
            is StatusUiDetailPermintaan.Loading -> CircularProgressIndicator()
            is StatusUiDetailPermintaan.Success -> {
                val permintaan = statusUiDetailPermintaan.permintaan
                DetailDataPermintaan(
                    permintaan = permintaan,
                    tampilkanDataAdmin = untukAdmin,
                    modifier = Modifier.fillMaxWidth()
                )
                // # Argumen golongan hanya dipakai pesan stok_tidak_tersedia
                pesanError?.let { idPesan ->
                    Text(
                        text = stringResource(idPesan, permintaan.golonganDarah),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (sedangMembukaSurat) {
                    CircularProgressIndicator()
                } else {
                    OutlinedButton(
                        onClick = onBukaSurat,
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.buka_surat))
                    }
                }
                if (untukAdmin) {
                    AksiAdmin(permintaan = permintaan, onPilihAksi = { aksiDialog = it })
                } else if (permintaan.statusPermintaan == StatusPermintaan.MENUNGGU) {
                    OutlinedButton(
                        onClick = { aksiDialog = AksiPermintaan.HAPUS },
                        shape = CircleShape,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.delete))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.info_hanya_menunggu),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                aksiDialog?.let { aksi ->
                    val tutup = { aksiDialog = null }
                    if (aksi == AksiPermintaan.SETUJUI) {
                        // # TAMBAHAN (UI): konfirmasi setujui berupa lembar dari bawah berisi ringkasan stok (REQ-50, REQ-52)
                        LembarSetujui(
                            permintaan = permintaan,
                            onConfirm = {
                                tutup()
                                onSetujui()
                            },
                            onCancel = tutup
                        )
                    } else {
                        DialogKonfirmasiPermintaan(
                            pesan = pesanAksi(aksi),
                            onConfirm = {
                                tutup()
                                when (aksi) {
                                    AksiPermintaan.HAPUS -> onDelete()
                                    AksiPermintaan.TOLAK -> onTolak()
                                    AksiPermintaan.TERPENUHI -> onTerpenuhi()
                                    AksiPermintaan.SETUJUI -> onSetujui()
                                }
                            },
                            onCancel = tutup
                        )
                    }
                }
            }
            is StatusUiDetailPermintaan.Error -> ErrorScreen(retryAction = retryAction)
        }
    }
}

// # Tombol aksi Admin sesuai alur status: menunggu -> disetujui/ditolak, disetujui -> terpenuhi
@Composable
private fun AksiAdmin(
    permintaan: PermintaanData,
    onPilihAksi: (AksiPermintaan) -> Unit
) {
    when (permintaan.statusPermintaan) {
        StatusPermintaan.MENUNGGU -> {
            val stokKosong = permintaan.stokTersedia <= 0
            if (stokKosong) {
                Text(
                    text = stringResource(R.string.stok_tidak_tersedia, permintaan.golonganDarah),
                    color = MaterialTheme.colorScheme.error
                )
            }
            Button(
                onClick = { onPilihAksi(AksiPermintaan.SETUJUI) },
                enabled = !stokKosong,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_setujui))
            }
            OutlinedButton(
                onClick = { onPilihAksi(AksiPermintaan.TOLAK) },
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_tolak))
            }
        }
        StatusPermintaan.DISETUJUI -> Button(
            onClick = { onPilihAksi(AksiPermintaan.TERPENUHI) },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_terpenuhi))
        }
        StatusPermintaan.DITOLAK -> OutlinedButton(
            onClick = { onPilihAksi(AksiPermintaan.HAPUS) },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.delete))
        }
    }
}

// # Teks dialog konfirmasi hapus, tolak, dan terpenuhi
@Composable
private fun pesanAksi(aksi: AksiPermintaan): String = when (aksi) {
    AksiPermintaan.TOLAK -> stringResource(R.string.tanya_tolak)
    AksiPermintaan.TERPENUHI -> stringResource(R.string.tanya_terpenuhi)
    else -> stringResource(R.string.tanya)
}

// # TAMBAHAN (UI): lembar konfirmasi setujui; disalurkan = min(diminta, stok) dan sisa stok setelah disetujui
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarSetujui(
    permintaan: PermintaanData,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val disalurkan = minOf(permintaan.jumlahKantong, permintaan.stokTersedia)
    val sisaStok = permintaan.stokTersedia - disalurkan
    ModalBottomSheet(
        onDismissRequest = onCancel,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(
                    start = dimensionResource(R.dimen.padding_medium),
                    end = dimensionResource(R.dimen.padding_medium),
                    bottom = dimensionResource(R.dimen.padding_medium)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Text(
                text = stringResource(R.string.judul_setujui),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                KotakRingkasan(
                    nilai = permintaan.jumlahKantong.toString(),
                    label = stringResource(R.string.label_diminta),
                    warnaLatar = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                KotakRingkasan(
                    nilai = permintaan.stokTersedia.toString(),
                    label = stringResource(R.string.label_stok_tersedia_singkat),
                    warnaLatar = MaterialTheme.colorScheme.background,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                KotakRingkasan(
                    nilai = disalurkan.toString(),
                    label = stringResource(R.string.label_disalurkan),
                    warnaNilai = MaterialTheme.colorScheme.primary,
                    warnaLatar = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            if (disalurkan < permintaan.jumlahKantong) {
                Text(
                    text = stringResource(R.string.keterangan_sesuai_stok),
                    style = MaterialTheme.typography.bodyMedium,
                    color = KuningTua
                )
            }
            Text(
                text = stringResource(R.string.info_stok_akan_menjadi, permintaan.golonganDarah, sisaStok),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensionResource(R.dimen.tinggi_tombol_pil))
                ) {
                    Text(stringResource(R.string.batal))
                }
                Button(
                    onClick = onConfirm,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(dimensionResource(R.dimen.tinggi_tombol_pil))
                ) {
                    Text(text = stringResource(R.string.btn_setujui), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}