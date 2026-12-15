package com.example.hemora.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.hemora.R

// # Data satu kartu menu: teks, ikon, dan aksi saat diklik (null = fitur belum tersedia)
data class ItemMenu(
    @StringRes val labelRes: Int,
    val ikon: ImageVector,
    val onClick: (() -> Unit)? = null
)

// # Satu kartu menu di Beranda: Card berisi ikon dan teks
@Composable
fun KartuMenu(item: ItemMenu, modifier: Modifier = Modifier) {
    Card(
        onClick = { item.onClick?.invoke() },
        enabled = item.onClick != null, // # abu-abu jika fitur belum tersedia
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = item.ikon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_menu))
            )
            Text(
                text = stringResource(item.labelRes),
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

// # Menyusun kartu menu menjadi 2 kolom per baris
@Composable
fun GridMenu(daftarMenu: List<ItemMenu>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        daftarMenu.chunked(2).forEach { baris ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                baris.forEach { item ->
                    KartuMenu(item = item, modifier = Modifier.weight(1f))
                }
                // # Baris berisi 1 kartu diberi ruang kosong agar lebar kartu tetap sama
                if (baris.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}