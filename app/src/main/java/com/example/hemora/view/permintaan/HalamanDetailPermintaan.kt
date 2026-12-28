package com.example.hemora.view.permintaan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.uicontroller.route.permintaan.DestinasiDetailPermintaan
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.viewmodel.permintaan.DetailPermintaanViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.permintaan.StatusPermintaan
import com.example.hemora.viewmodel.permintaan.StatusUiDetailPermintaan
import kotlinx.coroutines.launch

// # Aksi yang menunggu konfirmasi di halaman detail
private enum class AksiPermintaan { HAPUS, SETUJUI, TOLAK, TERPENUHI }

// # Halaman detail permintaan; untukAdmin menampilkan data Pemohon dan aksi verifikasi (UC-09, UC-15)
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
        floatingActionButton = {
            if (!untukAdmin &&
                status is StatusUiDetailPermintaan.Success &&
                status.permintaan.statusPermintaan == StatusPermintaan.MENUNGGU
            ) {
                FloatingActionButton(
                    onClick = { navigateToEdit(status.permintaan.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.update)
                    )
                }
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
                        shape = MaterialTheme.shapes.small,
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
                        shape = MaterialTheme.shapes.small,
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
                    DialogKonfirmasiPermintaan(
                        pesan = pesanAksi(aksi, permintaan),
                        onConfirm = {
                            aksiDialog = null
                            when (aksi) {
                                AksiPermintaan.HAPUS -> onDelete()
                                AksiPermintaan.SETUJUI -> onSetujui()
                                AksiPermintaan.TOLAK -> onTolak()
                                AksiPermintaan.TERPENUHI -> onTerpenuhi()
                            }
                        },
                        onCancel = { aksiDialog = null }
                    )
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
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_setujui))
            }
            OutlinedButton(
                onClick = { onPilihAksi(AksiPermintaan.TOLAK) },
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_tolak))
            }
        }
        StatusPermintaan.DISETUJUI -> Button(
            onClick = { onPilihAksi(AksiPermintaan.TERPENUHI) },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_terpenuhi))
        }
        StatusPermintaan.DITOLAK -> OutlinedButton(
            onClick = { onPilihAksi(AksiPermintaan.HAPUS) },
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.delete))
        }
    }
}

// # Teks dialog konfirmasi; setujui menampilkan jumlah diminta dan disalurkan = min(diminta, stok)
@Composable
private fun pesanAksi(aksi: AksiPermintaan, permintaan: PermintaanData): String = when (aksi) {
    AksiPermintaan.HAPUS -> stringResource(R.string.tanya)
    AksiPermintaan.TOLAK -> stringResource(R.string.tanya_tolak)
    AksiPermintaan.TERPENUHI -> stringResource(R.string.tanya_terpenuhi)
    AksiPermintaan.SETUJUI -> {
        val disalurkan = minOf(permintaan.jumlahKantong, permintaan.stokTersedia)
        val isi = stringResource(R.string.dialog_setujui_isi, permintaan.jumlahKantong, disalurkan)
        if (disalurkan < permintaan.jumlahKantong) {
            "$isi\n${stringResource(R.string.keterangan_sesuai_stok)}"
        } else {
            isi
        }
    }
}
