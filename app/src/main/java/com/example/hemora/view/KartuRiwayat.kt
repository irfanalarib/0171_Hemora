package com.example.hemora.view

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.util.formatTanggal
import com.example.hemora.viewmodel.StatusHasil

// # Warna teks status hasil donor
@Composable
fun warnaStatusHasil(status: String): Color = when (status) {
    StatusHasil.BERHASIL -> MaterialTheme.colorScheme.primary
    StatusHasil.GAGAL -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

// # Baris label dan nilai pada kartu riwayat
@Composable
private fun BarisInfoRiwayat(
    @StringRes labelResID: Int,
    nilai: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(text = stringResource(labelResID), style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.weight(1f))
        Text(text = nilai, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}

// # Kartu satu riwayat donor; nama pendonor tampil untuk Admin
@Composable
fun ItemRiwayat(
    riwayat: RiwayatData,
    tampilkanPendonor: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Bloodtype,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = riwayat.golonganDarah,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_small))
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(labelStatusHasil(riwayat.statusHasil)),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = warnaStatusHasil(riwayat.statusHasil)
                )
            }
            if (tampilkanPendonor) {
                Text(text = riwayat.namaPendonor, style = MaterialTheme.typography.titleMedium)
            }
            BarisInfoRiwayat(
                R.string.jumlah_kantong,
                stringResource(R.string.satuan_kantong, riwayat.jumlahKantong)
            )
            Text(
                text = formatTanggal(riwayat.tanggalDonor),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// # Daftar kartu riwayat; bisaKlik hanya untuk Admin
@Composable
fun DaftarRiwayat(
    itemRiwayat: List<RiwayatData>,
    tampilkanPendonor: Boolean,
    bisaKlik: Boolean,
    onRiwayatClick: (RiwayatData) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemRiwayat, key = { it.id }) { riwayat ->
            ItemRiwayat(
                riwayat = riwayat,
                tampilkanPendonor = tampilkanPendonor,
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_small))
                    .then(if (bisaKlik) Modifier.clickable { onRiwayatClick(riwayat) } else Modifier)
            )
        }
    }
}
