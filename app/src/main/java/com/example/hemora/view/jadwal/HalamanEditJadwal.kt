package com.example.hemora.view.jadwal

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
import com.example.hemora.uicontroller.route.jadwal.DestinasiEditJadwal
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.viewmodel.jadwal.EditJadwalViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

// # Halaman ubah jadwal; kuota dan status hanya tampil untuk jadwal kegiatan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditJadwalScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val uiState = viewModel.uiStateJadwal

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiEditJadwal.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryJadwalBody(
            uiStateJadwal = uiState,
            pribadi = viewModel.pribadi,
            cekTanggalLewat = viewModel.tanggalDiubah(uiState.detailJadwal),
            onJadwalValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.editJadwal()) {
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
