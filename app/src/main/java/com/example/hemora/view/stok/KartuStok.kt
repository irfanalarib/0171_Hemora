package com.example.hemora.view.stok

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.hemora.R
import com.example.hemora.modeldata.StokData
import com.example.hemora.ui.theme.KuningMuda
import com.example.hemora.ui.theme.KuningTua
import com.example.hemora.util.formatWaktuSingkat

// # Bobot lebar kolom Tersedia dan Batas min.
private const val BOBOT_TERSEDIA = 1.5f
private const val BOBOT_BATAS = 1f

// # TAMBAHAN (UI): judul tabel "Stok per golongan" dan nama kolom; bagian atas kartu putih membulat
@Composable
private fun KepalaTabelStok(modifier: Modifier = Modifier) {
    val sudut = dimensionResource(R.dimen.sudut_kartu)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = sudut, topEnd = sudut),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            Text(
                text = stringResource(R.string.stok_per_golongan),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(
                    start = dimensionResource(R.dimen.padding_medium),
                    end = dimensionResource(R.dimen.padding_medium),
                    top = dimensionResource(R.dimen.padding_medium),
                    bottom = dimensionResource(R.dimen.padding_small)
                )
            )
            BarisTabel(
                golongan = { TeksKepala(stringResource(R.string.kolom_golongan)) },
                tersedia = { TeksKepala(stringResource(R.string.kolom_tersedia)) },
                batas = { TeksKepala(stringResource(R.string.kolom_batas_min)) },
                status = { TeksKepala(stringResource(R.string.kolom_status)) }
            )
        }
    }
}

// # Teks kecil abu-abu untuk nama kolom
@Composable
private fun TeksKepala(teks: String) {
    Text(
        text = teks,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// # TAMBAHAN (UI): satu baris tabel dengan empat kolom; lebar kolom golongan dan status tetap
@Composable
private fun BarisTabel(
    modifier: Modifier = Modifier,
    golongan: @Composable () -> Unit,
    tersedia: @Composable () -> Unit,
    batas: @Composable () -> Unit,
    status: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.jarak_beranda)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Kolom(lebar = dimensionResource(R.dimen.lebar_kolom_golongan), isi = golongan)
        Box(modifier = Modifier.weight(BOBOT_TERSEDIA)) { tersedia() }
        // # Kolom batas minimum rata tengah agar tidak menempel pada kolom Tersedia
        Box(modifier = Modifier.weight(BOBOT_BATAS), contentAlignment = Alignment.Center) { batas() }
        Kolom(lebar = dimensionResource(R.dimen.lebar_kolom_status), rataKanan = true, isi = status)
    }
}

// # TAMBAHAN (UI): pil kecil satu baris untuk kolom Status agar tidak pecah dua baris
@Composable
private fun PilTabel(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = KuningTua,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .background(color = KuningMuda, shape = RoundedCornerShape(50))
            .padding(
                horizontal = dimensionResource(R.dimen.padding_small),
                vertical = dimensionResource(R.dimen.padding_extra_small)
            )
    )
}

// # Kolom berlebar tetap di dalam baris tabel
@Composable
private fun Kolom(lebar: Dp, rataKanan: Boolean = false, isi: @Composable () -> Unit) {
    Box(
        modifier = Modifier.width(lebar),
        contentAlignment = if (rataKanan) Alignment.CenterEnd else Alignment.CenterStart
    ) { isi() }
}

// # Baris satu stok: golongan, jumlah kantong + waktu diperbarui, batas minimum (REQ-30), label Stok Menipis (REQ-35);
// # TAMBAHAN (REQ-38): baris hanya bisa diklik oleh Admin
@Composable
fun ItemStok(
    stok: StokData,
    terakhir: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val sudut = dimensionResource(R.dimen.sudut_kartu)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = if (terakhir) RoundedCornerShape(bottomStart = sudut, bottomEnd = sudut) else RoundedCornerShape(0),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            BarisTabel(
                modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
                golongan = {
                    Text(
                        text = stok.golonganDarah,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                tersedia = {
                    Column {
                        Text(
                            text = stringResource(R.string.satuan_kantong, stok.jumlahKantong),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        // # terakhir_diperbarui per golongan (REQ-30, REQ-37)
                        Text(
                            text = formatWaktuSingkat(stok.terakhirDiperbarui),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                batas = {
                    Text(
                        text = stok.batasMinimum.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                },
                status = {
                    if (stok.stokMenipis) {
                        PilTabel(teks = stringResource(R.string.label_stok_menipis))
                    }
                }
            )
        }
    }
}

// # Daftar stok dalam satu kartu tabel; TAMBAHAN (REQ-38): baris hanya bisa diklik oleh Admin
@Composable
fun DaftarStok(
    itemStok: List<StokData>,
    bisaKlik: Boolean,
    onStokClick: (StokData) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium))
    ) {
        item { KepalaTabelStok() }
        itemsIndexed(items = itemStok, key = { _, stok -> stok.id }) { indeks, stok ->
            ItemStok(
                stok = stok,
                terakhir = indeks == itemStok.lastIndex,
                onClick = if (bisaKlik) ({ onStokClick(stok) }) else null
            )
        }
        item {
            // # Keterangan aturan label Stok Menipis (REQ-35)
            Text(
                text = stringResource(
                    if (bisaKlik) R.string.info_tabel_stok_admin else R.string.info_tabel_stok
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_medium))
            )
        }
    }
}