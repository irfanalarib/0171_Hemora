package com.example.hemora.view.jadwal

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
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.uicontroller.route.jadwal.DestinasiJadwal
import com.example.hemora.uicontroller.route.jadwal.DestinasiKelolaJadwal
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.KotakCari
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.view.komponen.TombolPilBawah
import com.example.hemora.viewmodel.jadwal.JadwalViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.jadwal.StatusUiJadwal

// # Halaman daftar dan pencarian jadwal; untukAdmin membedakan Kelola Jadwal dan Jadwal Donor (UC-06, UC-16);
// # TAMBAHAN (UI): kotak pencarian di dalam header merah dan tombol pil tambah di bawah layar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalScreen(
    untukAdmin: Boolean,
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    navigateToEntry: () -> Unit,
    navigateToDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) {
        viewModel.loadJadwal()
    }

    LaunchedEffect(viewModel.statusUiJadwal) {
        if (viewModel.statusUiJadwal is StatusUiJadwal.Unauthorized) {
            onSesiHabis()
        }
    }

    val judul = if (untukAdmin) DestinasiKelolaJadwal.titleRes else DestinasiJadwal.titleRes
    val labelTambah = if (untukAdmin) R.string.title_entry_jadwal else R.string.btn_jadwal_pribadi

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
                        placeholderRes = R.string.search_jadwal
                    )
                }
            )
        },
        bottomBar = {
            // # Admin menambah jadwal kegiatan, Pendonor membuat jadwal pribadi (UC-06, UC-16)
            TombolPilBawah(
                teks = stringResource(labelTambah),
                ikon = Icons.Default.Add,
                onClick = navigateToEntry
            )
        }
    ) { innerPadding ->
        JadwalBody(
            statusUiJadwal = viewModel.statusUiJadwal,
            tampilkanPendonor = untukAdmin,
            onJadwalClick = { navigateToDetail(it.id) },
            retryAction = viewModel::loadJadwal,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}

// # Isi halaman jadwal sesuai status Loading, Success, Error
@Composable
fun JadwalBody(
    statusUiJadwal: StatusUiJadwal,
    tampilkanPendonor: Boolean,
    onJadwalClick: (JadwalData) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        when (statusUiJadwal) {
            is StatusUiJadwal.Loading -> LoadingScreen()
            is StatusUiJadwal.Success -> {
                if (statusUiJadwal.jadwal.isEmpty()) {
                    Text(
                        text = stringResource(R.string.deskripsi_no_item),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                    )
                } else {
                    DaftarJadwal(
                        itemJadwal = statusUiJadwal.jadwal,
                        tampilkanPendonor = tampilkanPendonor,
                        onJadwalClick = onJadwalClick,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            is StatusUiJadwal.Error -> ErrorScreen(
                retryAction = retryAction,
                modifier = Modifier.fillMaxSize()
            )
            is StatusUiJadwal.Unauthorized -> LoadingScreen()
        }
    }
}