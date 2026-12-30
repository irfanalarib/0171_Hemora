package com.example.hemora.view.jadwal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.hemora.uicontroller.route.jadwal.DestinasiDetailJadwal
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.view.permintaan.DialogKonfirmasiPermintaan
import com.example.hemora.viewmodel.jadwal.DetailJadwalViewModel
import com.example.hemora.viewmodel.jadwal.JenisJadwal
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.jadwal.StatusUiDetailJadwal
import kotlinx.coroutines.launch

// # Halaman detail jadwal; Admin kelola semua, Pendonor hanya jadwal pribadinya (UC-06, UC-16);
// # TAMBAHAN (UI): tombol pil Ubah Data di bawah layar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailJadwalScreen(
    untukAdmin: Boolean,
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val status = viewModel.statusUiDetailJadwal
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }
    val bisaKelola = status is StatusUiDetailJadwal.Success &&
            (untukAdmin || status.jadwal.jenis == JenisJadwal.PRIBADI)

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiDetailJadwal.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            // # TAMBAHAN (UI): tombol pil Ubah Data menggantikan FAB; hanya bila boleh dikelola
            if (bisaKelola && status is StatusUiDetailJadwal.Success) {
                TombolPilBawah(
                    teks = stringResource(R.string.update),
                    ikon = Icons.Default.Edit,
                    onClick = { navigateToEdit(status.jadwal.id) }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            when (status) {
                is StatusUiDetailJadwal.Loading -> CircularProgressIndicator()
                is StatusUiDetailJadwal.Success -> {
                    DetailDataJadwal(
                        jadwal = status.jadwal,
                        tampilkanPendonor = untukAdmin,
                        modifier = Modifier.fillMaxWidth()
                    )
                    val pesan = viewModel.pesanServer ?: viewModel.pesanError?.let { stringResource(it) }
                    pesan?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                    if (bisaKelola) {
                        OutlinedButton(
                            onClick = { konfirmasiHapus = true },
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.tinggi_tombol_pil))
                        ) {
                            Text(stringResource(R.string.delete))
                        }
                    }
                }
                is StatusUiDetailJadwal.Error -> ErrorScreen(retryAction = viewModel::getSatuJadwal)
            }
        }

        if (konfirmasiHapus) {
            DialogKonfirmasiPermintaan(
                pesan = stringResource(R.string.tanya),
                onConfirm = {
                    konfirmasiHapus = false
                    coroutineScope.launch {
                        if (viewModel.hapusJadwal()) {
                            navigateBack()
                        }
                    }
                },
                onCancel = { konfirmasiHapus = false }
            )
        }
    }
}