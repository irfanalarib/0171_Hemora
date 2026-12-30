package com.example.hemora.view.permintaan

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
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.uicontroller.route.permintaan.DestinasiPermintaanSaya
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.KotakCari
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.permintaan.PermintaanViewModel
import com.example.hemora.viewmodel.permintaan.StatusUiPermintaan

// # Halaman daftar dan pencarian permintaan; TAMBAHAN (REQ-42, REQ-46): untukAdmin membedakan Admin dan Pemohon;
// # TAMBAHAN (UI): kotak pencarian di dalam header merah dan tombol pil Buat Permintaan di bawah layar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermintaanScreen(
    untukAdmin: Boolean,
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    navigateToEntry: () -> Unit = {},
    viewModel: PermintaanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) {
        viewModel.loadPermintaan()
    }

    LaunchedEffect(viewModel.statusUiPermintaan) {
        if (viewModel.statusUiPermintaan is StatusUiPermintaan.Unauthorized) {
            onSesiHabis()
        }
    }

    val judul = if (untukAdmin) R.string.title_kelola_permintaan else DestinasiPermintaanSaya.titleRes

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
                        placeholderRes = R.string.search_permintaan
                    )
                }
            )
        },
        bottomBar = {
            // # Tombol buat permintaan hanya untuk Pemohon (REQ-39)
            if (!untukAdmin) {
                TombolPilBawah(
                    teks = stringResource(R.string.title_entry_permintaan),
                    ikon = Icons.Default.Add,
                    onClick = navigateToEntry
                )
            }
        }
    ) { innerPadding ->
        PermintaanBody(
            statusUiPermintaan = viewModel.statusUiPermintaan,
            tampilkanPemohon = untukAdmin,
            onPermintaanClick = { navigateToDetail(it.id) },
            retryAction = viewModel::loadPermintaan,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// # Isi halaman permintaan sesuai status Loading, Success, Error; bisaKlik false untuk Permintaan Aktif
@Composable
fun PermintaanBody(
    statusUiPermintaan: StatusUiPermintaan,
    tampilkanPemohon: Boolean,
    onPermintaanClick: (PermintaanData) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier,
    bisaKlik: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        when (statusUiPermintaan) {
            is StatusUiPermintaan.Loading -> LoadingScreen()
            is StatusUiPermintaan.Success -> {
                if (statusUiPermintaan.permintaan.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deskripsi_no_item),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                    )
                } else {
                    DaftarPermintaan(
                        itemPermintaan = statusUiPermintaan.permintaan,
                        tampilkanPemohon = tampilkanPemohon,
                        onPermintaanClick = onPermintaanClick,
                        bisaKlik = bisaKlik,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            is StatusUiPermintaan.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
            is StatusUiPermintaan.Unauthorized -> LoadingScreen()
        }
    }
}