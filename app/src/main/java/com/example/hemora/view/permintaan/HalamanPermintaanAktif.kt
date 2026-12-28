package com.example.hemora.view.permintaan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.uicontroller.route.permintaan.DestinasiPermintaanAktif
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.permintaan.PermintaanAktifViewModel
import com.example.hemora.viewmodel.permintaan.StatusUiPermintaan

// # Halaman permintaan aktif untuk Pendonor, tanpa surat dan nomor telepon Pemohon, kartu tidak dapat diklik (UC-05)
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
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = { Text(stringResource(R.string.search_permintaan)) },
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
                shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_medium))
                    .padding(top = dimensionResource(R.dimen.padding_small))
            )
            PermintaanBody(
                statusUiPermintaan = viewModel.statusUiPermintaan,
                tampilkanPemohon = false,
                onPermintaanClick = {},
                retryAction = viewModel::loadPermintaan,
                bisaKlik = false,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
