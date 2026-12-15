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
import com.example.hemora.modeldata.StokData
import com.example.hemora.util.formatWaktu

// # Satu baris label di kiri dan nilai tebal di kanan
@Composable
private fun BarisDetailStok(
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

// # Kartu rincian stok
@Composable
fun DetailDataStok(
    stok: StokData,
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
            BarisDetailStok(R.string.golongan_darah, stok.golonganDarah)
            BarisDetailStok(R.string.jumlah_kantong, stringResource(R.string.satuan_kantong, stok.jumlahKantong))
            BarisDetailStok(R.string.batas_minimum, stringResource(R.string.satuan_kantong, stok.batasMinimum))
            BarisDetailStok(R.string.terakhir_diperbarui, formatWaktu(stok.terakhirDiperbarui))
            // # Label merah jika stok menipis (REQ-35)
            if (stok.stokMenipis) {
                LabelStokMenipis()
            }
        }
    }
}

// # Dialog konfirmasi sebelum stok dihapus (REQ-33)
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