package com.example.hemora.view.pendonor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.uicontroller.route.pendonor.DestinasiPendonor
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.KotakCari
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.viewmodel.pendonor.PendonorViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.pendonor.StatusUiPendonor

// # Halaman daftar pendonor dengan pencarian dan filter (UC-12);
// # TAMBAHAN (UI): kotak pencarian di dalam header merah dan tombol pil tambah di bawah layar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendonorScreen(
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    navigateToEntry: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PendonorViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) {
        viewModel.loadPendonor()
    }

    LaunchedEffect(viewModel.statusUiPendonor) {
        if (viewModel.statusUiPendonor is StatusUiPendonor.Unauthorized) {
            onSesiHabis()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiPendonor.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                kontenBawah = {
                    KotakCari(
                        nilai = viewModel.searchQuery,
                        onNilaiBerubah = viewModel::updateSearchQuery,
                        placeholderRes = R.string.search_pendonor
                    )
                }
            )
        },
        bottomBar = {
            // # Admin menambah pendonor (REQ-16)
            TombolPilBawah(
                teks = stringResource(R.string.title_entry_pendonor),
                ikon = Icons.Default.Add,
                onClick = navigateToEntry
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            FilterPendonor(
                filterGolongan = viewModel.filterGolongan,
                filterStatus = viewModel.filterStatus,
                onGolonganChange = viewModel::updateFilterGolongan,
                onStatusChange = viewModel::updateFilterStatus,
                modifier = Modifier
                    .padding(horizontal = dimensionResource(R.dimen.padding_medium))
                    .padding(top = dimensionResource(R.dimen.padding_small))
            )
            PendonorBody(
                statusUiPendonor = viewModel.statusUiPendonor,
                onPendonorClick = { navigateToDetail(it.id) },
                retryAction = viewModel::loadPendonor,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// # Isi halaman pendonor sesuai status Loading, Success, Error
@Composable
fun PendonorBody(
    statusUiPendonor: StatusUiPendonor,
    onPendonorClick: (PendonorData) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        when (statusUiPendonor) {
            is StatusUiPendonor.Loading -> LoadingScreen()
            is StatusUiPendonor.Success -> {
                if (statusUiPendonor.pendonor.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deskripsi_no_item),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                    )
                } else {
                    DaftarPendonor(
                        itemPendonor = statusUiPendonor.pendonor,
                        onPendonorClick = onPendonorClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            is StatusUiPendonor.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
            is StatusUiPendonor.Unauthorized -> LoadingScreen()
        }
    }
}