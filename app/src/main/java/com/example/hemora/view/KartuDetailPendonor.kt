package com.example.hemora.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.util.formatWaktu

// # Baris label dan nilai pada kartu detail pendonor
@Composable
private fun BarisDetailPendonor(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(text = itemDetail, fontWeight = FontWeight.Bold)
    }
}

// # Kartu rincian data pendonor (REQ-18)
@Composable
fun DetailDataPendonor(
    pendonor: PendonorData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            BarisDetailPendonor(R.string.nama_lengkap, pendonor.namaLengkap)
            BarisDetailPendonor(R.string.email, pendonor.email)
            BarisDetailPendonor(R.string.no_telepon, pendonor.noTelepon)
            BarisDetailPendonor(R.string.golongan_darah, pendonor.golonganDarah)
            BarisDetailPendonor(
                R.string.status_verifikasi,
                stringResource(labelStatusVerifikasi(pendonor.statusVerifikasi))
            )
            BarisDetailPendonor(
                R.string.tanggal_donor_terakhir,
                pendonor.tanggalDonorTerakhir ?: stringResource(R.string.strip)
            )
            BarisDetailPendonor(R.string.tanggal_dibuat, formatWaktu(pendonor.tanggalDibuat))
        }
    }
}

// # Dialog konfirmasi untuk verifikasi atau hapus pendonor
@Composable
fun DialogKonfirmasiPendonor(
    pesan: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(pesan) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.yes))
            }
        }
    )
}