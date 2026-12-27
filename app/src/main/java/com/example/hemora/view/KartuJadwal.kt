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
import androidx.compose.material.icons.filled.Event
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
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.util.formatTanggal
import com.example.hemora.viewmodel.JenisJadwal
import com.example.hemora.viewmodel.StatusJadwal

// # Warna teks status jadwal
@Composable
fun warnaStatusJadwal(status: String): Color = when (status) {
    StatusJadwal.AKTIF -> MaterialTheme.colorScheme.primary
    StatusJadwal.PENUH -> MaterialTheme.colorScheme.tertiary
    StatusJadwal.DIBATALKAN -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

// # Baris label dan nilai pada kartu jadwal
@Composable
private fun BarisInfoJadwal(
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

// # Kartu satu jadwal; kuota tampil untuk kegiatan, nama pendonor untuk pribadi (Admin)
@Composable
fun ItemJadwal(
    jadwal: JadwalData,
    tampilkanPendonor: Boolean,
    modifier: Modifier = Modifier
) {
    val pribadi = jadwal.jenis == JenisJadwal.PRIBADI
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
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = jadwal.namaLokasi,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = dimensionResource(R.dimen.padding_small))
                )
                Text(
                    text = stringResource(labelStatusJadwal(jadwal.statusJadwal)),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = warnaStatusJadwal(jadwal.statusJadwal)
                )
            }
            Text(
                text = stringResource(labelJenisJadwal(jadwal.jenis)),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (pribadi && tampilkanPendonor) {
                Text(text = jadwal.namaPendonor.orEmpty(), style = MaterialTheme.typography.titleSmall)
            }
            Text(text = jadwal.alamatLokasi, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${formatTanggal(jadwal.tanggalJadwal)}, ${jadwal.waktuJadwal}",
                style = MaterialTheme.typography.bodySmall
            )
            if (!pribadi) {
                BarisInfoJadwal(R.string.kuota, jadwal.kuota.toString())
            }
        }
    }
}

// # Daftar kartu jadwal
@Composable
fun DaftarJadwal(
    itemJadwal: List<JadwalData>,
    tampilkanPendonor: Boolean,
    onJadwalClick: (JadwalData) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemJadwal, key = { it.id }) { jadwal ->
            ItemJadwal(
                jadwal = jadwal,
                tampilkanPendonor = tampilkanPendonor,
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_small))
                    .clickable { onJadwalClick(jadwal) }
            )
        }
    }
}
