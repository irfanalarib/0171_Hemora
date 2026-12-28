package com.example.hemora.view.pendonor

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.TetesGolongan
import com.example.hemora.view.komponen.labelStatusVerifikasi
import com.example.hemora.view.komponen.warnaPilVerifikasi
import com.example.hemora.viewmodel.beranda.StatusVerifikasi

private val DAFTAR_STATUS = listOf(
    StatusVerifikasi.MENUNGGU,
    StatusVerifikasi.TERVERIFIKASI,
    StatusVerifikasi.DITOLAK
)

// # TAMBAHAN (UI): baris info kecil berikon pada kartu pendonor
@Composable
private fun BarisIkonPendonor(ikon: ImageVector, teks: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(dimensionResource(R.dimen.ikon_pil))
        )
        Text(
            text = teks,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// # Kartu satu pendonor: nama, golongan, email, telepon, status; TAMBAHAN (UI): tetes golongan dan pil verifikasi
@Composable
fun ItemPendonor(
    pendonor: PendonorData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = warnaPilVerifikasi(pendonor.statusVerifikasi)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = pendonor.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    PilStatus(
                        teks = stringResource(labelStatusVerifikasi(pendonor.statusVerifikasi)),
                        latar = warna.latar,
                        isi = warna.isi
                    )
                }
                BarisIkonPendonor(ikon = Icons.Filled.Email, teks = pendonor.email)
                BarisIkonPendonor(ikon = Icons.Filled.Phone, teks = pendonor.noTelepon)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemPendonor, key = { it.id }) { pendonor ->
            ItemPendonor(
                pendonor = pendonor,
                onClick = { onPendonorClick(pendonor) }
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
