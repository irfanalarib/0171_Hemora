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
import com.example.hemora.uicontroller.route.jadwal.DestinasiEntryJadwal
import com.example.hemora.uicontroller.route.jadwal.DestinasiEntryJadwalPribadi
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.viewmodel.jadwal.EntryJadwalViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

// # Halaman tambah jadwal: kegiatan (Admin, UC-16) atau pribadi (Pendonor, UC-06)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryJadwalScreen(
    pribadi: Boolean,
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val judul = if (pribadi) DestinasiEntryJadwalPribadi.titleRes else DestinasiEntryJadwal.titleRes

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(judul),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryJadwalBody(
            uiStateJadwal = viewModel.uiStateJadwal,
            pribadi = pribadi,
            cekTanggalLewat = true,
            onJadwalValueChange = { viewModel.updateUiState(it, pribadi) },
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.simpanJadwal(pribadi)) {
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
