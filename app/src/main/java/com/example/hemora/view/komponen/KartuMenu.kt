package com.example.hemora.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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

// # TAMBAHAN (UI): lingkaran merah muda berisi ikon merah
@Composable
fun LingkaranIkon(ikon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(dimensionResource(R.dimen.ikon_lingkaran))
            .background(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
    }
}

// # Satu kartu menu di Beranda; TAMBAHAN (UI): kartu putih tegak, ikon lingkaran di atas dan teks di bawah
@Composable
fun KartuMenu(item: ItemMenu, modifier: Modifier = Modifier) {
    Card(
        onClick = { item.onClick?.invoke() },
        enabled = item.onClick != null, // # abu-abu jika fitur belum tersedia
        modifier = modifier,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_small),
                    vertical = dimensionResource(R.dimen.padding_medium)
                ),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small), Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LingkaranIkon(ikon = item.ikon)
            Text(
                text = stringResource(item.labelRes),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

// # Menyusun kartu menu per baris (default 3 kolom); TAMBAHAN (UI): lebar kartu sama, baris yang belum penuh di tengah
@Composable
fun GridMenu(daftarMenu: List<ItemMenu>, modifier: Modifier = Modifier, kolom: Int = 3) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val jarak = dimensionResource(R.dimen.padding_small)
        // # Lebar satu kartu = (lebar tersedia - jarak antarkartu) dibagi jumlah kolom
        val lebarKartu = (maxWidth - jarak * (kolom - 1)) / kolom
        Column(verticalArrangement = Arrangement.spacedBy(jarak)) {
            daftarMenu.chunked(kolom).forEach { baris ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(jarak, Alignment.CenterHorizontally)
                ) {
                    baris.forEach { item ->
                        KartuMenu(
                            item = item,
                            modifier = Modifier
                                .width(lebarKartu)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}
