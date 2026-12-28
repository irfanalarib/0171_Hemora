package com.example.hemora.view.riwayat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.uicontroller.route.riwayat.DestinasiKelolaRiwayat
import com.example.hemora.uicontroller.route.riwayat.DestinasiRiwayatSaya
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.riwayat.RiwayatViewModel
import com.example.hemora.viewmodel.riwayat.StatusUiRiwayat

// # Halaman daftar dan pencarian riwayat; untukAdmin membedakan Kelola Riwayat dan Riwayat Saya (UC-07, UC-17)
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
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            if (untukAdmin) {
                FloatingActionButton(
                    onClick = navigateToEntry,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.title_entry_riwayat)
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
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = { Text(stringResource(R.string.search_riwayat)) },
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
            RiwayatBody(
                statusUiRiwayat = viewModel.statusUiRiwayat,
                untukAdmin = untukAdmin,
                onRiwayatClick = { navigateToDetail(it.id) },
                retryAction = viewModel::loadRiwayat,
                modifier = Modifier.fillMaxSize()
            )
        }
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
