package com.example.hemora.view.stok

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
import com.example.hemora.modeldata.StokData
import com.example.hemora.uicontroller.route.stok.DestinasiKelolaStok
import com.example.hemora.uicontroller.route.stok.DestinasiStok
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.KotakCari
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.stok.StatusUiStok
import com.example.hemora.viewmodel.stok.StokViewModel

// # Halaman daftar dan pencarian stok (REQ-30, REQ-31); TAMBAHAN (REQ-38): bisaKelola membedakan Admin dan Pemohon;
// # TAMBAHAN (UI): kotak pencarian di dalam header merah dan tombol pil Tambah Stok di bawah layar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StokScreen(
    bisaKelola: Boolean,
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    navigateToEntry: () -> Unit = {},
    navigateToDetail: (Int) -> Unit = {},
    viewModel: StokViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) {
        viewModel.loadStok()
    }

    LaunchedEffect(viewModel.statusUiStok) {
        if (viewModel.statusUiStok is StatusUiStok.Unauthorized) {
            onSesiHabis()
        }
    }

    val judul = if (bisaKelola) DestinasiKelolaStok.titleRes else DestinasiStok.titleRes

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
                        placeholderRes = R.string.search_stok
                    )
                }
            )
        },
        bottomBar = {
            // # Tombol tambah hanya untuk Admin (REQ-28, REQ-38)
            if (bisaKelola) {
                TombolPilBawah(
                    teks = stringResource(R.string.title_entry_stok),
                    ikon = Icons.Default.Add,
                    onClick = navigateToEntry
                )
            }
        }
    ) { innerPadding ->
        StokBody(
            statusUiStok = viewModel.statusUiStok,
            bisaKlik = bisaKelola,
            onStokClick = { navigateToDetail(it.id) },
            retryAction = viewModel::loadStok,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// # Isi halaman stok sesuai status Loading, Success, Error
@Composable
fun StokBody(
    statusUiStok: StatusUiStok,
    bisaKlik: Boolean,
    onStokClick: (StokData) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        when (statusUiStok) {
            is StatusUiStok.Loading -> LoadingScreen()
            is StatusUiStok.Success -> {
                if (statusUiStok.stok.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deskripsi_no_item),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                    )
                } else {
                    DaftarStok(
                        itemStok = statusUiStok.stok,
                        bisaKlik = bisaKlik,
                        onStokClick = onStokClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            is StatusUiStok.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
            is StatusUiStok.Unauthorized -> LoadingScreen()
        }
    }
}