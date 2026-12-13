package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.DataPeran
import com.example.hemora.uicontroller.route.DestinasiRegister
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.RegisterViewModel

// # Halaman Register akun Pendonor/Pemohon (UC-01)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiStateRegister
    val detail = uiState.detailRegister

    Scaffold(
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // # Pilihan jenis akun: Pendonor atau Pemohon (RadioButton, pola Praktikum 6)
            Text(
                text = stringResource(R.string.pilih_peran),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                DataPeran.daftarPeran.forEach { (nilai, labelRes) ->
                    Row(
                        modifier = Modifier.selectable(
                            selected = detail.peran == nilai,
                            onClick = { viewModel.updateUiState(detail.copy(peran = nilai)) }
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = detail.peran == nilai,
                            onClick = { viewModel.updateUiState(detail.copy(peran = nilai)) }
                        )
                        Text(stringResource(labelRes))
                    }
                }
            }

            // # Input Nama Lengkap
            OutlinedTextField(
                value = detail.namaLengkap,
                onValueChange = { viewModel.updateUiState(detail.copy(namaLengkap = it)) },
                label = { Text(stringResource(R.string.nama_lengkap)) },
                leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}