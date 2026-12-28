package com.example.hemora.view.pendonor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.util.formatTanggal
import com.example.hemora.util.formatWaktu
import com.example.hemora.view.komponen.BarisDetailIkon
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.TetesGolongan
import com.example.hemora.view.komponen.labelStatusVerifikasi
import com.example.hemora.view.komponen.warnaPilVerifikasi

// # Rincian data pendonor (REQ-18); TAMBAHAN (UI): kepala bertetes dengan pil verifikasi dan baris berikon
@Composable
fun DetailDataPendonor(
    pendonor: PendonorData,
    modifier: Modifier = Modifier
) {
    val warna = warnaPilVerifikasi(pendonor.statusVerifikasi)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        // # Kepala: tetes golongan, nama, dan status verifikasi
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                TetesGolongan(golongan = pendonor.golonganDarah)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    Text(
                        text = pendonor.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    PilStatus(
                        teks = stringResource(labelStatusVerifikasi(pendonor.statusVerifikasi)),
                        latar = warna.latar,
                        isi = warna.isi
                    )
                }
            }
        }

        // # Rincian berikon
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                BarisDetailIkon(Icons.Filled.Email, stringResource(R.string.email), pendonor.email)
                BarisDetailIkon(
                    Icons.Filled.Phone,
                    stringResource(R.string.no_telepon),
                    pendonor.noTelepon
                )
                BarisDetailIkon(
                    Icons.Filled.Bloodtype,
                    stringResource(R.string.golongan_darah),
                    pendonor.golonganDarah
                )
                BarisDetailIkon(
                    Icons.Filled.History,
                    stringResource(R.string.tanggal_donor_terakhir),
                    pendonor.tanggalDonorTerakhir?.let { formatTanggal(it) }
                        ?: stringResource(R.string.strip)
                )
                BarisDetailIkon(
                    Icons.Filled.Event,
                    stringResource(R.string.tanggal_dibuat),
                    formatWaktu(pendonor.tanggalDibuat)
                )
            }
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
