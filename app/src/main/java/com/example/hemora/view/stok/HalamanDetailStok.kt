package com.example.hemora.view.stok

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
import androidx.compose.material3.ButtonDefaults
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
import com.example.hemora.uicontroller.route.stok.DestinasiDetailStok
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.viewmodel.stok.DetailStokViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.stok.StatusUiDetailStok
import kotlinx.coroutines.launch

// # Halaman detail stok dengan tombol ubah dan hapus; TAMBAHAN (UI): tombol pil Ubah Data di bawah layar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailStokScreen(
    navigateToEdit: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailStokViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiDetailStok.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        bottomBar = {
            // # TAMBAHAN (UI): tombol pil Ubah Data di bawah layar menggantikan FAB (REQ-32)
            val status = viewModel.statusUiDetailStok
            if (status is StatusUiDetailStok.Success) {
                TombolPilBawah(
                    teks = stringResource(R.string.update),
                    ikon = Icons.Default.Edit,
                    onClick = { navigateToEdit(status.stok.id) }
                )
            }
        }
    ) { innerPadding ->
        BodyDetailStok(
            statusUiDetailStok = viewModel.statusUiDetailStok,
            hapusGagal = viewModel.hapusGagal,
            retryAction = viewModel::getSatuStok,
            onDelete = {
                coroutineScope.launch {
                    if (viewModel.hapusStok()) {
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

// # Isi halaman detail stok; TAMBAHAN (NFR): pesan jika hapus gagal
@Composable
private fun BodyDetailStok(
    statusUiDetailStok: StatusUiDetailStok,
    hapusGagal: Boolean,
    retryAction: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var konfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        when (statusUiDetailStok) {
            is StatusUiDetailStok.Loading -> CircularProgressIndicator()
            is StatusUiDetailStok.Success -> {
                DetailDataStok(
                    stok = statusUiDetailStok.stok,
                    modifier = Modifier.fillMaxWidth()
                )
                if (hapusGagal) {
                    Text(
                        text = stringResource(R.string.gagal_hapus),
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedButton(
                    onClick = { konfirmasiHapus = true },
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.tinggi_tombol_pil))
                ) {
                    Text(stringResource(R.string.delete))
                }
                if (konfirmasiHapus) {
                    DialogHapusStok(
                        golongan = statusUiDetailStok.stok.golonganDarah,
                        onDeleteConfirm = {
                            konfirmasiHapus = false
                            onDelete()
                        },
                        onDeleteCancel = { konfirmasiHapus = false }
                    )
                }
            }
            is StatusUiDetailStok.Error -> ErrorScreen(retryAction = retryAction)
        }
    }
}