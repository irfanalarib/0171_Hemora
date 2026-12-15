package com.example.hemora.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import com.example.hemora.modeldata.DataGolonganDarah
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.viewmodel.StatusVerifikasi

private val DAFTAR_STATUS = listOf(
    StatusVerifikasi.MENUNGGU,
    StatusVerifikasi.TERVERIFIKASI,
    StatusVerifikasi.DITOLAK
)

// # Warna teks status verifikasi
@Composable
private fun warnaStatus(status: String): Color = when (status) {
    StatusVerifikasi.TERVERIFIKASI -> MaterialTheme.colorScheme.primary
    StatusVerifikasi.DITOLAK -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

// # Kartu satu pendonor: nama, golongan, email, telepon, status
@Composable
fun ItemPendonor(
    pendonor: PendonorData,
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
                Text(
                    text = pendonor.namaLengkap,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.Bloodtype,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = pendonor.golonganDarah,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(text = pendonor.email, style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pendonor.noTelepon,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(labelStatusVerifikasi(pendonor.statusVerifikasi)),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = warnaStatus(pendonor.statusVerifikasi)
                )
            }
        }
    }
}

// # Daftar kartu pendonor
@Composable
fun DaftarPendonor(
    itemPendonor: List<PendonorData>,
    onPendonorClick: (PendonorData) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemPendonor, key = { it.id }) { pendonor ->
            ItemPendonor(
                pendonor = pendonor,
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_small))
                    .clickable { onPendonorClick(pendonor) }
            )
        }
    }
}

// # TAMBAHAN (REQ-23): chip filter golongan darah dan status verifikasi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterPendonor(
    filterGolongan: String?,
    filterStatus: String?,
    onGolonganChange: (String?) -> Unit,
    onStatusChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            FilterChip(
                selected = filterGolongan == null,
                onClick = { onGolonganChange(null) },
                label = { Text(stringResource(R.string.filter_semua)) }
            )
            DataGolonganDarah.daftarGolongan.forEach { idTeks ->
                val golongan = stringResource(idTeks)
                FilterChip(
                    selected = filterGolongan == golongan,
                    onClick = { onGolonganChange(golongan) },
                    label = { Text(golongan) }
                )
            }
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            FilterChip(
                selected = filterStatus == null,
                onClick = { onStatusChange(null) },
                label = { Text(stringResource(R.string.filter_semua)) }
            )
            DAFTAR_STATUS.forEach { status ->
                FilterChip(
                    selected = filterStatus == status,
                    onClick = { onStatusChange(status) },
                    label = { Text(stringResource(labelStatusVerifikasi(status))) }
                )
            }
        }
    }
}