package com.example.hemora.view.riwayat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.util.formatTanggal
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.TetesGolongan
import com.example.hemora.view.komponen.labelStatusHasil
import com.example.hemora.view.komponen.warnaPilHasil
import com.example.hemora.viewmodel.riwayat.StatusHasil

// # Warna teks status hasil donor
@Composable
fun warnaStatusHasil(status: String): Color = when (status) {
    StatusHasil.BERHASIL -> MaterialTheme.colorScheme.primary
    StatusHasil.GAGAL -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

// # TAMBAHAN (UI): baris info kecil berikon pada kartu riwayat
@Composable
private fun BarisIkonRiwayat(ikon: ImageVector, teks: String, modifier: Modifier = Modifier) {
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

// # Kartu satu riwayat donor; nama pendonor tampil untuk Admin; TAMBAHAN (UI): tetes golongan dan pil hasil
@Composable
fun ItemRiwayat(
    riwayat: RiwayatData,
    tampilkanPendonor: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val warna = warnaPilHasil(riwayat.statusHasil)
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null, // # hanya Admin yang dapat membuka detail
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
            disabledContentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation), disabledElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            TetesGolongan(golongan = riwayat.golonganDarah)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.satuan_kantong, riwayat.jumlahKantong),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    PilStatus(
                        teks = stringResource(labelStatusHasil(riwayat.statusHasil)),
                        latar = warna.latar,
                        isi = warna.isi
                    )
                }
                if (tampilkanPendonor) {
                    BarisIkonRiwayat(ikon = Icons.Filled.Person, teks = riwayat.namaPendonor)
                }
                BarisIkonRiwayat(ikon = Icons.Filled.Event, teks = formatTanggal(riwayat.tanggalDonor))
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemRiwayat, key = { it.id }) { riwayat ->
            ItemRiwayat(
                riwayat = riwayat,
                tampilkanPendonor = tampilkanPendonor,
                onClick = if (bisaKlik) ({ onRiwayatClick(riwayat) }) else null
            )
        }
    }
}
