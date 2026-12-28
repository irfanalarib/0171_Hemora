package com.example.hemora.view.riwayat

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
import com.example.hemora.uicontroller.route.riwayat.DestinasiDetailRiwayat
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.permintaan.DialogKonfirmasiPermintaan
import com.example.hemora.viewmodel.riwayat.DetailRiwayatViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.riwayat.StatusUiDetailRiwayat
import kotlinx.coroutines.launch

// # Halaman detail riwayat Admin: ubah lewat FAB, hapus dengan konfirmasi (UC-17)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailRiwayatScreen(
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailRiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val status = viewModel.statusUiDetailRiwayat
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiDetailRiwayat.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (status is StatusUiDetailRiwayat.Success) {
                FloatingActionButton(
                    onClick = { navigateToEdit(status.riwayat.id) },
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            when (status) {
                is StatusUiDetailRiwayat.Loading -> CircularProgressIndicator()
                is StatusUiDetailRiwayat.Success -> {
                    DetailDataRiwayat(riwayat = status.riwayat, modifier = Modifier.fillMaxWidth())
                    val pesan = viewModel.pesanServer ?: viewModel.pesanError?.let { stringResource(it) }
                    pesan?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedButton(
                        onClick = { konfirmasiHapus = true },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.delete))
                    }
                }
                is StatusUiDetailRiwayat.Error -> ErrorScreen(retryAction = viewModel::getSatuRiwayat)
            }
        }

        if (konfirmasiHapus) {
            DialogKonfirmasiPermintaan(
                pesan = stringResource(R.string.tanya),
                onConfirm = {
                    konfirmasiHapus = false
                    coroutineScope.launch {
                        if (viewModel.hapusRiwayat()) {
                            navigateBack()
                        }
                    }
                },
                onCancel = { konfirmasiHapus = false }
            )
        }
    }
}
