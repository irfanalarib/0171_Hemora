package com.example.hemora.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.modeldata.StokData
import com.example.hemora.util.formatWaktu

// # Label "Stok Menipis" berwarna merah, dipakai di daftar dan detail (REQ-35)
@Composable
fun LabelStokMenipis(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error
        )
        Text(
            text = stringResource(R.string.label_stok_menipis),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_small))
        )
    }
}

// # Kartu satu golongan darah: golongan, jumlah, waktu diperbarui, label menipis
@Composable
fun ItemStok(
    stok: StokData,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_large)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // # Ikon tetes darah
            Icon(
                imageVector = Icons.Default.Bloodtype,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                // # Golongan darah
                Text(
                    text = stok.golonganDarah,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                // # Jumlah kantong
                Text(
                    text = stringResource(R.string.satuan_kantong, stok.jumlahKantong),
                    style = MaterialTheme.typography.bodyLarge
                )
                // # REQ-37: waktu terakhir stok berubah
                Text(
                    text = stringResource(R.string.info_diperbarui, formatWaktu(stok.terakhirDiperbarui)),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            // # Label merah jika jumlah ≤ batas minimum
            if (stok.stokMenipis) {
                LabelStokMenipis()
            }
        }
    }
}

// # Daftar kartu stok dengan LazyColumn; kartu bisa diklik hanya jika bisaKlik (Admin)
@Composable
fun DaftarStok(
    itemStok: List<StokData>,
    bisaKlik: Boolean,
    onStokClick: (StokData) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
    ) {
        items(items = itemStok, key = { it.id }) { stok ->
            ItemStok(
                stok = stok,
                modifier = Modifier
                    .padding(dimensionResource(R.dimen.padding_small))
                    .then(if (bisaKlik) Modifier.clickable { onStokClick(stok) } else Modifier)
            )
        }
    }
}