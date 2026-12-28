package com.example.hemora.view.riwayat

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.uicontroller.route.riwayat.DestinasiEntryRiwayat
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.viewmodel.riwayat.EntryRiwayatViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

// # Halaman tambah riwayat donor oleh Admin (UC-17)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryRiwayatScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryRiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiEntryRiwayat.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryRiwayatBody(
            uiStateRiwayat = viewModel.uiStateRiwayat,
            daftarPendonor = viewModel.daftarPendonor,
            daftarJadwal = viewModel.daftarJadwal,
            daftarPermintaan = viewModel.daftarPermintaan,
            pendonorBisaDipilih = true,
            onRiwayatValueChange = viewModel::updateUiState,
            onPilihPendonor = viewModel::pilihPendonor,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.simpanRiwayat()) {
                        navigateBack()
                    }
                }
            },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}
