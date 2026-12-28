package com.example.hemora.view.pendonor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.example.hemora.uicontroller.route.pendonor.DestinasiDetailPendonor
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.labelStatusVerifikasi
import com.example.hemora.viewmodel.pendonor.DetailPendonorViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.pendonor.StatusUiDetailPendonor
import com.example.hemora.viewmodel.beranda.StatusVerifikasi
import kotlinx.coroutines.launch

// # Halaman detail pendonor dengan tombol ubah, verifikasi, dan hapus (UC-12, UC-13)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPendonorScreen(
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPendonorViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiDetailPendonor.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            val status = viewModel.statusUiDetailPendonor
            FloatingActionButton(
                onClick = {
                    if (status is StatusUiDetailPendonor.Success) navigateToEdit(status.pendonor.id)
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.update)
                )
            }
        }
    ) { innerPadding ->
        BodyDetailPendonor(
            statusUiDetailPendonor = viewModel.statusUiDetailPendonor,
            pesanError = viewModel.pesanError,
            retryAction = viewModel::getSatuPendonor,
            onVerifikasi = viewModel::verifikasi,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusPendonor()) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

// # Isi halaman detail; tombol verifikasi hanya tampil saat status 'menunggu' (REQ-20)
@Composable
private fun BodyDetailPendonor(
    statusUiDetailPendonor: StatusUiDetailPendonor,
    pesanError: Int?,
    retryAction: () -> Unit,
    onVerifikasi: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var statusDipilih by rememberSaveable { mutableStateOf<String?>(null) }
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        when (statusUiDetailPendonor) {
            is StatusUiDetailPendonor.Loading -> CircularProgressIndicator()
            is StatusUiDetailPendonor.Success -> {
                val pendonor = statusUiDetailPendonor.pendonor
                DetailDataPendonor(
                    pendonor = pendonor,
                    modifier = Modifier.fillMaxWidth()
                )
                pesanError?.let { idPesan ->
                    Text(
                        text = stringResource(idPesan),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (pendonor.statusVerifikasi == StatusVerifikasi.MENUNGGU) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                    ) {
                        Button(
                            onClick = { statusDipilih = StatusVerifikasi.TERVERIFIKASI },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.btn_verifikasi))
                        }
                        OutlinedButton(
                            onClick = { statusDipilih = StatusVerifikasi.DITOLAK },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.btn_tolak_verifikasi))
                        }
                    }
                }
                OutlinedButton(
                    onClick = { konfirmasiHapus = true },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.delete))
                }

                statusDipilih?.let { status ->
                    DialogKonfirmasiPendonor(
                        pesan = stringResource(
                            R.string.tanya_verifikasi,
                            stringResource(labelStatusVerifikasi(status))
                        ),
                        onConfirm = {
                            statusDipilih = null
                            onVerifikasi(status)
                        },
                        onCancel = { statusDipilih = null }
                    )
                }
                if (konfirmasiHapus) {
                    DialogKonfirmasiPendonor(
                        pesan = stringResource(R.string.tanya),
                        onConfirm = {
                            konfirmasiHapus = false
                            onDelete()
                        },
                        onCancel = { konfirmasiHapus = false }
                    )
                }
            }
            is StatusUiDetailPendonor.Error -> ErrorScreen(retryAction = retryAction)
        }
    }
}