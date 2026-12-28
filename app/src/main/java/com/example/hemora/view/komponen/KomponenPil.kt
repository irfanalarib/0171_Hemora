package com.example.hemora.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.hemora.R
import com.example.hemora.ui.theme.BiruMuda
import com.example.hemora.ui.theme.BiruTua
import com.example.hemora.ui.theme.HijauMuda
import com.example.hemora.ui.theme.HijauTua
import com.example.hemora.ui.theme.KuningMuda
import com.example.hemora.ui.theme.KuningTua
import com.example.hemora.viewmodel.riwayat.StatusHasil
import com.example.hemora.viewmodel.jadwal.StatusJadwal
import com.example.hemora.viewmodel.permintaan.StatusPermintaan
import com.example.hemora.viewmodel.beranda.StatusVerifikasi

// # Pasangan warna latar dan teks untuk pil status
data class WarnaPil(val latar: Color, val isi: Color)

private val PIL_KUNING = WarnaPil(KuningMuda, KuningTua)
private val PIL_HIJAU = WarnaPil(HijauMuda, HijauTua)
private val PIL_BIRU = WarnaPil(BiruMuda, BiruTua)

@Composable
private fun pilMerah() = WarnaPil(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)

@Composable
private fun pilAbu() = WarnaPil(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)

// # TAMBAHAN (UI): warna pil status verifikasi pendonor
@Composable
fun warnaPilVerifikasi(status: String?): WarnaPil = when (status) {
    StatusVerifikasi.TERVERIFIKASI -> PIL_HIJAU
    StatusVerifikasi.DITOLAK -> pilMerah()
    else -> PIL_KUNING
}

// # TAMBAHAN (UI): warna pil status permintaan
@Composable
fun warnaPilPermintaan(status: String?): WarnaPil = when (status) {
    StatusPermintaan.MENUNGGU -> PIL_KUNING
    StatusPermintaan.DISETUJUI -> PIL_BIRU
    StatusPermintaan.TERPENUHI -> PIL_HIJAU
    StatusPermintaan.DITOLAK -> pilMerah()
    else -> pilAbu()
}

// # TAMBAHAN (UI): warna pil status hasil donor
@Composable
fun warnaPilHasil(status: String?): WarnaPil = when (status) {
    StatusHasil.BERHASIL -> PIL_HIJAU
    StatusHasil.GAGAL -> pilMerah()
    StatusHasil.TIDAK_LAYAK -> PIL_KUNING
    else -> pilAbu()
}

// # TAMBAHAN (UI): warna pil status jadwal
@Composable
fun warnaPilJadwal(status: String?): WarnaPil = when (status) {
    StatusJadwal.AKTIF -> PIL_HIJAU
    StatusJadwal.PENUH -> PIL_KUNING
    StatusJadwal.DIBATALKAN -> pilMerah()
    else -> pilAbu()
}

// # TAMBAHAN (UI): label status berbentuk pil (Card bersudut bulat penuh) dengan warna sesuai status
@Composable
fun PilStatus(
    teks: String,
    latar: Color,
    isi: Color,
    modifier: Modifier = Modifier,
    ikon: ImageVector? = null
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        colors = CardDefaults.cardColors(containerColor = latar, contentColor = isi)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_small)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            ikon?.let {
                Icon(imageVector = it, contentDescription = null, modifier = Modifier.size(dimensionResource(R.dimen.ikon_pil)))
            }
            Text(text = teks, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

// # TAMBAHAN (UI): baris detail berikon merah, label kecil di atas dan nilai tebal di bawah
@Composable
fun BarisDetailIkon(
    ikon: ImageVector,
    label: String,
    nilai: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Icon(imageVector = ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = nilai, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }
}

// # TAMBAHAN (UI): tetes darah merah berisi huruf golongan, dipakai di Beranda dan halaman daftar
@Composable
fun TetesGolongan(golongan: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(
                width = dimensionResource(R.dimen.tetes_lebar),
                height = dimensionResource(R.dimen.tetes_tinggi)
            )
            .background(color = MaterialTheme.colorScheme.primary, shape = BentukTetes()),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = golongan,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_medium))
        )
    }
}

// # TAMBAHAN (UI): bentuk tetes darah (ujung lancip di atas, bulat di bawah)
class BentukTetes : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w / 2f, 0f)
            cubicTo(w * 0.6f, h * 0.2f, w, h * 0.42f, w, h * 0.66f)
            cubicTo(w, h * 0.88f, w * 0.78f, h, w / 2f, h)
            cubicTo(w * 0.22f, h, 0f, h * 0.88f, 0f, h * 0.66f)
            cubicTo(0f, h * 0.42f, w * 0.4f, h * 0.2f, w / 2f, 0f)
            close()
        }
        return Outline.Generic(path)
    }
}
