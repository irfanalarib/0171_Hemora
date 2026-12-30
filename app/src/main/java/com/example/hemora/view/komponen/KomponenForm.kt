package com.example.hemora.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah

// # TAMBAHAN (UI): bentuk sudut membulat untuk kotak isian form
@Composable
fun bentukField(): Shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field))

// # TAMBAHAN (UI): pilihan golongan darah berupa chip A/B/AB/O, menggantikan RadioButton (pola DataJK Prak6)
@Composable
fun PilihanGolongan(
    terpilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        DataGolonganDarah.daftarGolongan.forEach { idTeks ->
            val golongan = stringResource(idTeks)
            ChipPilihan(
                teks = golongan,
                terpilih = terpilih == golongan,
                onClick = { onPilih(golongan) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// # TAMBAHAN (UI): kotak pencarian putih berbentuk pil, diletakkan di dalam header merah (kontenBawah HemoraTopAppBar)
@Composable
fun KotakCari(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    @StringRes placeholderRes: Int,
    modifier: Modifier = Modifier
) {
    val warna = MaterialTheme.colorScheme
    TextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        placeholder = {
            Text(text = stringResource(placeholderRes), maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            // # Tombol hapus hanya muncul jika ada kata pencarian
            if (nilai.isNotEmpty()) {
                IconButton(onClick = { onNilaiBerubah("") }) {
                    Icon(imageVector = Icons.Default.Clear, contentDescription = stringResource(R.string.clear_search))
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = warna.surface,
            unfocusedContainerColor = warna.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = warna.onSurface,
            unfocusedTextColor = warna.onSurface,
            focusedLeadingIconColor = warna.onSurfaceVariant,
            unfocusedLeadingIconColor = warna.onSurfaceVariant,
            focusedPlaceholderColor = warna.onSurfaceVariant,
            unfocusedPlaceholderColor = warna.onSurfaceVariant
        ),
        modifier = modifier.fillMaxWidth()
    )
}

// # TAMBAHAN (UI): pengatur jumlah kantong dengan tombol − dan +; nilai tetap berupa teks agar validasi ViewModel tidak berubah
@Composable
fun PengaturJumlah(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keterangan: String? = null,
    enabled: Boolean = true,
    minimal: Int = 0
) {
    val angka = nilai.toIntOrNull() ?: 0
    val warna = MaterialTheme.colorScheme
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            keterangan?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = warna.onSurfaceVariant)
            }
        }
        Surface(shape = CircleShape, color = warna.surfaceVariant) {
            Row(
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_extra_small)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                FilledIconButton(
                    onClick = { onNilaiBerubah((angka - 1).coerceAtLeast(minimal).toString()) },
                    enabled = enabled && angka > minimal,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = warna.surface,
                        contentColor = warna.onSurface
                    ),
                    modifier = Modifier.size(dimensionResource(R.dimen.tombol_jumlah))
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = stringResource(R.string.kurangi_jumlah))
                }
                Text(
                    text = angka.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = dimensionResource(R.dimen.padding_large))
                )
                FilledIconButton(
                    onClick = { onNilaiBerubah((angka + 1).toString()) },
                    enabled = enabled,
                    modifier = Modifier.size(dimensionResource(R.dimen.tombol_jumlah))
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = stringResource(R.string.tambah_jumlah))
                }
            }
        }
    }
}