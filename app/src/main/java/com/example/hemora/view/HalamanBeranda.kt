package com.example.hemora.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.repositori.SessionManager
import com.example.hemora.uicontroller.route.DestinasiBeranda
import com.example.hemora.viewmodel.BerandaViewModel
import com.example.hemora.viewmodel.PenyediaViewModel

// # Halaman Beranda sementara: sapaan dan peran (isi lengkap di Tahap 5)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiBeranda.titleRes),
                canNavigateBack = false
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            // # Sapaan dengan nama pengguna
            Text(
                text = stringResource(R.string.sapaan, viewModel.namaLengkap),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            // # Peran pengguna (Admin/Pendonor/Pemohon)
            Text(
                text = stringResource(labelPeran(viewModel.peran)),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// # Mengubah nilai peran dari API menjadi teks tampilan
@StringRes
private fun labelPeran(peran: String): Int = when (peran) {
    SessionManager.PERAN_ADMIN -> R.string.peran_admin
    SessionManager.PERAN_PENDONOR -> R.string.peran_pendonor
    else -> R.string.peran_pemohon
}