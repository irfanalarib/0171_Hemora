package com.example.hemora.view.stok

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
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
import com.example.hemora.modeldata.StokData
import com.example.hemora.ui.theme.KuningMuda
import com.example.hemora.ui.theme.KuningTua
import com.example.hemora.util.formatWaktu
import com.example.hemora.view.komponen.BarisDetailIkon
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.TetesGolongan

// # Rincian stok; TAMBAHAN (REQ-35, REQ-37): pil menipis dan waktu diperbarui; TAMBAHAN (UI): kepala bertetes, baris berikon, kartu membulat
@Composable
fun DetailDataStok(
    stok: StokData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        // # Kepala: tetes golongan dan label menipis
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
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
                TetesGolongan(golongan = stok.golonganDarah)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.golongan_darah),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stok.golonganDarah,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                if (stok.stokMenipis) {
                    PilStatus(
                        teks = stringResource(R.string.label_stok_menipis),
                        latar = KuningMuda,
                        isi = KuningTua,
                        ikon = Icons.Filled.Warning
                    )
                }
            }
        }

        // # Rincian berikon
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                BarisDetailIkon(
                    ikon = Icons.Filled.Inventory2,
                    label = stringResource(R.string.jumlah_kantong),
                    nilai = stringResource(R.string.satuan_kantong, stok.jumlahKantong)
                )
                BarisDetailIkon(
                    ikon = Icons.Filled.Info,
                    label = stringResource(R.string.batas_minimum),
                    nilai = stringResource(R.string.satuan_kantong, stok.batasMinimum)
                )
                BarisDetailIkon(
                    ikon = Icons.Filled.Schedule,
                    label = stringResource(R.string.terakhir_diperbarui),
                    nilai = formatWaktu(stok.terakhirDiperbarui)
                )
            }
        }
    }
}

// # Dialog konfirmasi hapus stok (REQ-33)
@Composable
fun DialogHapusStok(
    golongan: String,
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDeleteCancel,
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(stringResource(R.string.tanya_hapus_stok, golongan)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(stringResource(R.string.yes))
            }
        }
    )
}