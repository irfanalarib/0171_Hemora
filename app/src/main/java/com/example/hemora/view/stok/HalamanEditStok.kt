package com.example.hemora.view.stok

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.uicontroller.route.stok.DestinasiEditStok
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.viewmodel.stok.EditStokViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import kotlinx.coroutines.launch

// # Halaman ubah stok; TAMBAHAN (REQ-29): golongan dikunci
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditStokScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditStokViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiEditStok.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp
            )
        }
    ) { innerPadding ->
        EntryStokBody(
            uiStateStok = viewModel.uiStateStok,
            onStokValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    if (viewModel.editStok()) {
                        navigateBack()
                    }
                }
            },
            golonganBisaDiubah = false,
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
        )
    }
}