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
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.util.formatWaktu
import com.example.hemora.viewmodel.StatusPermintaan

// # Warna teks status permintaan
@Composable
fun warnaStatusPermintaan(status: String): Color = when (status) {
    StatusPermintaan.DISETUJUI -> MaterialTheme.colorScheme.primary
    StatusPermintaan.TERPENUHI -> MaterialTheme.colorScheme.tertiary
    StatusPermintaan.DITOLAK -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

// # Baris label dan nilai pada kartu permintaan
@Composable
private fun BarisInfoPermintaan(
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

// # Kartu satu permintaan; jumlah disalurkan tampil setelah disetujui (REQ-52)
@Composable
fun ItemPermintaan(
    permintaan: PermintaanData,
    tampilkanPemohon: Boolean,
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
                    text = permintaan.golonganDarah,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_small))
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(labelStatusPermintaan(permintaan.statusPermintaan)),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = warnaStatusPermintaan(permintaan.statusPermintaan)
                )
            }
            if (tampilkanPemohon) {
                Text(text = permintaan.namaPemohon, style = MaterialTheme.typography.titleMedium)
            }
            Text(text = permintaan.lokasi, style = MaterialTheme.typography.bodyMedium)
            BarisInfoPermintaan(
                R.string.jumlah_diminta,
                stringResource(R.string.satuan_kantong, permintaan.jumlahKantong)
            )
            permintaan.jumlahDisalurkan?.let { disalurkan ->
                BarisInfoPermintaan(
                    R.string.jumlah_disalurkan,
                    stringResource(R.string.satuan_kantong, disalurkan)
                )
            }
            Text(
                text = formatWaktu(permintaan.tanggalDibuat),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// # Daftar kartu permintaan
@Composable
fun DaftarPermintaan(
    itemPermintaan: List<PermintaanData>,
    tampilkanPemohon: Boolean,
    onPermintaanClick: (PermintaanData) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemPermintaan, key = { it.id }) { permintaan ->
            ItemPermintaan(
                permintaan = permintaan,
                tampilkanPemohon = tampilkanPemohon,
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_small))
                    .clickable { onPermintaanClick(permintaan) }
            )
        }
    }
}
