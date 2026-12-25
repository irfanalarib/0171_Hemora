package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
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
import com.example.hemora.uicontroller.route.DestinasiDetailPermintaan
import com.example.hemora.viewmodel.DetailPermintaanViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.StatusPermintaan
import com.example.hemora.viewmodel.StatusUiDetailPermintaan
import kotlinx.coroutines.launch

// # Halaman detail permintaan Pemohon; ubah dan hapus hanya saat 'menunggu' (REQ-44, REQ-45)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPermintaanScreen(
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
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
            if (status is StatusUiDetailPermintaan.Success &&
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
            retryAction = viewModel::getSatuPermintaan,
            onBukaSurat = viewModel::bukaSurat,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusPermintaan()) {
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

// # Isi halaman detail: rincian, buka surat, dan hapus dengan konfirmasi
@Composable
private fun BodyDetailPermintaan(
    statusUiDetailPermintaan: StatusUiDetailPermintaan,
    pesanError: Int?,
    sedangMembukaSurat: Boolean,
    retryAction: () -> Unit,
    onBukaSurat: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }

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
                    tampilkanDataAdmin = false,
                    modifier = Modifier.fillMaxWidth()
                )
                pesanError?.let { idPesan ->
                    Text(
                        text = stringResource(idPesan),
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
                if (permintaan.statusPermintaan == StatusPermintaan.MENUNGGU) {
                    OutlinedButton(
                        onClick = { konfirmasiHapus = true },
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
                if (konfirmasiHapus) {
                    DialogKonfirmasiPermintaan(
                        pesan = stringResource(R.string.tanya),
                        onConfirm = {
                            konfirmasiHapus = false
                            onDelete()
                        },
                        onCancel = { konfirmasiHapus = false }
                    )
                }
            }
            is StatusUiDetailPermintaan.Error -> ErrorScreen(retryAction = retryAction)
        }
    }
}
