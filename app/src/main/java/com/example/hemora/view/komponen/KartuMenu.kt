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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

// # Satu kartu menu di Beranda; TAMBAHAN (UI): kartu putih berbentuk pil, ikon lingkaran di kiri dan teks di kanan
@Composable
fun KartuMenu(item: ItemMenu, modifier: Modifier = Modifier) {
    Card(
        onClick = { item.onClick?.invoke() },
        enabled = item.onClick != null, // # abu-abu jika fitur belum tersedia
        modifier = modifier.heightIn(min = dimensionResource(R.dimen.tinggi_menu_pil)),
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.padding_small)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            LingkaranIkon(ikon = item.ikon)
            Text(
                text = stringResource(item.labelRes),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// # Menyusun kartu menu per baris (default 2 kolom); TAMBAHAN (UI): lebar kartu sama, baris yang belum penuh di tengah
@Composable
fun GridMenu(daftarMenu: List<ItemMenu>, modifier: Modifier = Modifier, kolom: Int = 2) {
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

// # TAMBAHAN (UI): kotak ringkasan putih berisi satu angka/teks besar dan keterangan di bawahnya
@Composable
fun KotakRingkasan(
    nilai: String,
    label: String,
    modifier: Modifier = Modifier,
    warnaNilai: Color = MaterialTheme.colorScheme.onSurface,
    warnaLatar: Color = MaterialTheme.colorScheme.surface,
    gayaNilai: TextStyle = MaterialTheme.typography.titleLarge
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
        colors = CardDefaults.cardColors(containerColor = warnaLatar)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    vertical = dimensionResource(R.dimen.padding_medium),
                    horizontal = dimensionResource(R.dimen.padding_small)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.padding_extra_small),
                Alignment.CenterVertically
            )
        ) {
            Text(
                text = nilai,
                style = gayaNilai,
                fontWeight = FontWeight.Black,
                color = warnaNilai,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}