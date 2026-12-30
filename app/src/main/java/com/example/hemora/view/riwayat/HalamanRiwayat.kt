package com.example.hemora.view.riwayat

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
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.uicontroller.route.riwayat.DestinasiKelolaRiwayat
import com.example.hemora.uicontroller.route.riwayat.DestinasiRiwayatSaya
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.KotakCari
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.riwayat.RiwayatViewModel
import com.example.hemora.viewmodel.riwayat.StatusUiRiwayat

// # Halaman daftar dan pencarian riwayat; untukAdmin membedakan Kelola Riwayat dan Riwayat Saya (UC-07, UC-17);
// # TAMBAHAN (UI): kotak pencarian di dalam header merah dan tombol pil tambah di bawah layar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatScreen(
    untukAdmin: Boolean,
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    navigateToEntry: () -> Unit = {},
    navigateToDetail: (Int) -> Unit = {},
    viewModel: RiwayatViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) {
        viewModel.loadRiwayat()
    }

    LaunchedEffect(viewModel.statusUiRiwayat) {
        if (viewModel.statusUiRiwayat is StatusUiRiwayat.Unauthorized) {
            onSesiHabis()
        }
    }

    val judul = if (untukAdmin) DestinasiKelolaRiwayat.titleRes else DestinasiRiwayatSaya.titleRes

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(judul),
                canNavigateBack = true,
                navigateUp = navigateBack,
                kontenBawah = {
                    KotakCari(
                        nilai = viewModel.searchQuery,
                        onNilaiBerubah = viewModel::updateSearchQuery,
                        placeholderRes = R.string.search_riwayat
                    )
                }
            )
        },
        bottomBar = {
            // # Tombol tambah riwayat hanya untuk Admin (UC-17)
            if (untukAdmin) {
                TombolPilBawah(
                    teks = stringResource(R.string.title_entry_riwayat),
                    ikon = Icons.Default.Add,
                    onClick = navigateToEntry
                )
            }
        }
    ) { innerPadding ->
        RiwayatBody(
            statusUiRiwayat = viewModel.statusUiRiwayat,
            untukAdmin = untukAdmin,
            onRiwayatClick = { navigateToDetail(it.id) },
            retryAction = viewModel::loadRiwayat,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// # Isi halaman riwayat sesuai status Loading, Success, Error
@Composable
fun RiwayatBody(
    statusUiRiwayat: StatusUiRiwayat,
    untukAdmin: Boolean,
    onRiwayatClick: (RiwayatData) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        when (statusUiRiwayat) {
            is StatusUiRiwayat.Loading -> LoadingScreen()
            is StatusUiRiwayat.Success -> {
                if (statusUiRiwayat.riwayat.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deskripsi_no_item),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                    )
                } else {
                    DaftarRiwayat(
                        itemRiwayat = statusUiRiwayat.riwayat,
                        tampilkanPendonor = untukAdmin,
                        bisaKlik = untukAdmin,
                        onRiwayatClick = onRiwayatClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            is StatusUiRiwayat.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
            is StatusUiRiwayat.Unauthorized -> LoadingScreen()
        }
    }
}