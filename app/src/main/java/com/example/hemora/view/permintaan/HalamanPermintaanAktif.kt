package com.example.hemora.view.permintaan

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.uicontroller.route.permintaan.DestinasiPermintaanAktif
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.KotakCari
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.permintaan.PermintaanAktifViewModel
import com.example.hemora.viewmodel.permintaan.StatusUiPermintaan

// # Halaman permintaan aktif untuk Pendonor, tanpa surat dan nomor telepon Pemohon, kartu tidak dapat diklik (UC-05);
// # TAMBAHAN (UI): kotak pencarian di dalam header merah
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermintaanAktifScreen(
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PermintaanAktifViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) {
        viewModel.loadPermintaan()
    }

    LaunchedEffect(viewModel.statusUiPermintaan) {
        if (viewModel.statusUiPermintaan is StatusUiPermintaan.Unauthorized) {
            onSesiHabis()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiPermintaanAktif.titleRes),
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
        }
    ) { innerPadding ->
        PermintaanBody(
            statusUiPermintaan = viewModel.statusUiPermintaan,
            tampilkanPemohon = false,
            onPermintaanClick = {},
            retryAction = viewModel::loadPermintaan,
            bisaKlik = false,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )
    }
}