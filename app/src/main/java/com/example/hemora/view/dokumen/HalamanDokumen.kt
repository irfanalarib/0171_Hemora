package com.example.hemora.view.dokumen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.repositori.PenyimpananDokumen
import com.example.hemora.uicontroller.route.dokumen.DestinasiDokumen
import com.example.hemora.view.permintaan.DialogKonfirmasiPermintaan
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.viewmodel.dokumen.DokumenViewModel
import com.example.hemora.viewmodel.PenyediaViewModel
import java.io.File

// # Halaman dokumen lokal Pendonor: tambah, buka, dan hapus (UC-11); TAMBAHAN (UI): kotak info dan kartu putih
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokumenScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DokumenViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var fileHapus by remember { mutableStateOf<File?>(null) }
    val pilihDokumen = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let { viewModel.simpanDokumen(it) }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiDokumen.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { pilihDokumen.launch(PenyimpananDokumen.TIPE_DIIZINKAN) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.btn_tambah_dokumen)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            // # Kotak info: dokumen hanya disimpan di perangkat
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Row(
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.info_dokumen_lokal),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            viewModel.pesanError?.let { idPesan ->
                Text(text = stringResource(idPesan), color = MaterialTheme.colorScheme.error)
            }
            if (viewModel.sedangMenyimpan) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            if (viewModel.daftarDokumen.isEmpty()) {
                Text(
                    text = stringResource(R.string.deskripsi_no_item),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(items = viewModel.daftarDokumen, key = { it.absolutePath }) { file ->
                        ItemDokumen(
                            file = file,
                            onBuka = { viewModel.bukaDokumen(file) },
                            onHapus = { fileHapus = file }
                        )
                    }
                }
            }
        }

        viewModel.dokumenTampil?.let { file ->
            DialogDokumen(file = file, onDismiss = viewModel::tutupDokumen)
        }

        fileHapus?.let { file ->
            DialogKonfirmasiPermintaan(
                pesan = stringResource(R.string.tanya),
                onConfirm = {
                    fileHapus = null
                    viewModel.hapusDokumen(file)
                },
                onCancel = { fileHapus = null }
            )
        }
    }
}
