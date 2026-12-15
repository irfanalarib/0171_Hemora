package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.hemora.uicontroller.route.DestinasiKelolaStok
import com.example.hemora.uicontroller.route.DestinasiStok
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.StatusUiStok
import com.example.hemora.viewmodel.StokViewModel

// # Halaman daftar stok: Pemohon hanya lihat/cari, Admin (bisaKelola) bisa tambah dan buka detail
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
    // # Muat ulang setiap halaman tampil, termasuk setelah kembali dari tambah/ubah/hapus
    LaunchedEffect(Unit) {
        viewModel.loadStok()
    }

    // # Sesi habis → ke Login dan hapus riwayat halaman
    LaunchedEffect(viewModel.statusUiStok) {
        if (viewModel.statusUiStok is StatusUiStok.Unauthorized) {
            onSesiHabis()
        }
    }

    // # Judul berbeda untuk Admin dan Pemohon
    val judul = if (bisaKelola) DestinasiKelolaStok.titleRes else DestinasiStok.titleRes

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(judul),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            // # Tombol tambah hanya untuk Admin (REQ-38)
            if (bisaKelola) {
                FloatingActionButton(
                    onClick = navigateToEntry,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.title_entry_stok)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // # Kolom pencarian golongan darah (REQ-31)
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = { Text(stringResource(R.string.search_stok)) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = stringResource(R.string.clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_medium))
                    .padding(top = dimensionResource(R.dimen.padding_small))
            )

            StokBody(
                statusUiStok = viewModel.statusUiStok,
                bisaKlik = bisaKelola, // # Pemohon: kartu tidak bisa diklik
                onStokClick = { navigateToDetail(it.id) },
                retryAction = viewModel::loadStok,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// # Isi halaman sesuai status: Loading, Success, Error (pola HomeBody Praktikum 9)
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
                    // # Data kosong atau hasil pencarian tidak ditemukan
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