package com.example.hemora.view.permintaan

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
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
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.util.formatWaktu
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.TetesGolongan
import com.example.hemora.view.komponen.labelStatusPermintaan
import com.example.hemora.view.komponen.warnaPilPermintaan
import com.example.hemora.viewmodel.permintaan.StatusPermintaan

// # Warna teks status permintaan
@Composable
fun warnaStatusPermintaan(status: String): Color = when (status) {
    StatusPermintaan.DISETUJUI -> MaterialTheme.colorScheme.primary
    StatusPermintaan.TERPENUHI -> MaterialTheme.colorScheme.tertiary
    StatusPermintaan.DITOLAK -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

// # TAMBAHAN (UI): baris info kecil berikon pada kartu permintaan
@Composable
private fun BarisIkonPermintaan(ikon: ImageVector, teks: String, modifier: Modifier = Modifier) {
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

// # Kartu satu permintaan; jumlah disalurkan tampil setelah disetujui (REQ-52); TAMBAHAN (UI): tetes golongan dan pil status
@Composable
fun ItemPermintaan(
    permintaan: PermintaanData,
    tampilkanPemohon: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val warna = warnaPilPermintaan(permintaan.statusPermintaan)
    Card(
        onClick = { onClick?.invoke() },
        enabled = onClick != null,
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
            TetesGolongan(golongan = permintaan.golonganDarah)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.satuan_kantong, permintaan.jumlahKantong),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    PilStatus(
                        teks = stringResource(labelStatusPermintaan(permintaan.statusPermintaan)),
                        latar = warna.latar,
                        isi = warna.isi
                    )
                }
                if (tampilkanPemohon) {
                    BarisIkonPermintaan(ikon = Icons.Filled.Person, teks = permintaan.namaPemohon)
                }
                BarisIkonPermintaan(ikon = Icons.Filled.LocationOn, teks = permintaan.lokasi)
                BarisIkonPermintaan(ikon = Icons.Filled.Event, teks = formatWaktu(permintaan.tanggalDibuat))
                permintaan.jumlahDisalurkan?.let { disalurkan ->
                    BarisIkonPermintaan(
                        ikon = Icons.Filled.CheckCircle,
                        teks = stringResource(R.string.info_disalurkan, disalurkan)
                    )
                }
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

// # Daftar kartu permintaan; bisaKlik false untuk Permintaan Aktif Pendonor (UC-05, tanpa detail)
@Composable
fun DaftarPermintaan(
    itemPermintaan: List<PermintaanData>,
    tampilkanPemohon: Boolean,
    onPermintaanClick: (PermintaanData) -> Unit,
    modifier: Modifier = Modifier,
    bisaKlik: Boolean = true
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemPermintaan, key = { it.id }) { permintaan ->
            ItemPermintaan(
                permintaan = permintaan,
                tampilkanPemohon = tampilkanPemohon,
                onClick = if (bisaKlik) ({ onPermintaanClick(permintaan) }) else null
            )
        }
    }
}
