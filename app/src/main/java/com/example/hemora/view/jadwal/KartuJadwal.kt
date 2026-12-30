package com.example.hemora.view.jadwal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.util.keTanggal
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.labelJenisJadwal
import com.example.hemora.view.komponen.labelStatusJadwal
import com.example.hemora.view.komponen.warnaPilJadwal
import com.example.hemora.viewmodel.jadwal.JenisJadwal
import com.example.hemora.viewmodel.jadwal.StatusJadwal
import java.time.format.DateTimeFormatter
import java.util.Locale

// # Format nama bulan singkat bahasa Indonesia untuk blok tanggal
private val FORMAT_BULAN: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag("id-ID"))

// # Warna teks status jadwal
@Composable
fun warnaStatusJadwal(status: String): Color = when (status) {
    StatusJadwal.AKTIF -> MaterialTheme.colorScheme.primary
    StatusJadwal.PENUH -> MaterialTheme.colorScheme.tertiary
    StatusJadwal.DIBATALKAN -> MaterialTheme.colorScheme.error
    else -> MaterialTheme.colorScheme.onSurfaceVariant
}

// # TAMBAHAN (UI): blok tanggal bergaya kalender (bulan, tanggal, tahun)
@Composable
fun BlokTanggal(tanggal: String, modifier: Modifier = Modifier) {
    val tgl = tanggal.keTanggal()
    Column(
        modifier = modifier
            .width(dimensionResource(R.dimen.lebar_blok_tanggal))
            .clip(RoundedCornerShape(dimensionResource(R.dimen.sudut_field)))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_strip_tanggal))
                .background(MaterialTheme.colorScheme.primary)
        )
        if (tgl != null) {
            Text(
                text = tgl.format(FORMAT_BULAN).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_small))
            )
            Text(
                text = tgl.dayOfMonth.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = tgl.year.toString(),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_small))
            )
        } else {
            Text(
                text = tanggal,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_small))
            )
        }
    }
}

// # TAMBAHAN (UI): baris info kecil berikon pada kartu jadwal
@Composable
private fun BarisIkonJadwal(ikon: ImageVector, teks: String, modifier: Modifier = Modifier) {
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

// # Kartu satu jadwal; kuota untuk kegiatan, nama pendonor untuk pribadi (Admin); TAMBAHAN (UI): blok tanggal dan pil status
@Composable
fun ItemJadwal(
    jadwal: JadwalData,
    tampilkanPendonor: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pribadi = jadwal.jenis == JenisJadwal.PRIBADI
    val warna = warnaPilJadwal(jadwal.statusJadwal)
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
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
            BlokTanggal(tanggal = jadwal.tanggalJadwal)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = jadwal.namaLokasi,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    PilStatus(
                        teks = stringResource(labelStatusJadwal(jadwal.statusJadwal)),
                        latar = warna.latar,
                        isi = warna.isi
                    )
                }
                Text(
                    text = stringResource(labelJenisJadwal(jadwal.jenis)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                if (pribadi && tampilkanPendonor) {
                    BarisIkonJadwal(ikon = Icons.Filled.Person, teks = jadwal.namaPendonor.orEmpty())
                }
                BarisIkonJadwal(ikon = Icons.Filled.LocationOn, teks = jadwal.alamatLokasi)
                BarisIkonJadwal(ikon = Icons.Filled.Schedule, teks = jadwal.waktuJadwal)
                if (!pribadi) {
                    BarisIkonJadwal(
                        ikon = Icons.Filled.Groups,
                        teks = stringResource(R.string.info_kuota, jadwal.kuota.toString())
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// # TAMBAHAN (UI): judul kelompok jadwal di atas kartu
@Composable
private fun JudulKelompokJadwal(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(
            top = dimensionResource(R.dimen.padding_small),
            bottom = dimensionResource(R.dimen.padding_extra_small)
        )
    )
}

// # Daftar kartu jadwal; TAMBAHAN (UI): dikelompokkan menjadi jadwal kegiatan dan jadwal pribadi (urutan asli tetap)
@Composable
fun DaftarJadwal(
    itemJadwal: List<JadwalData>,
    tampilkanPendonor: Boolean,
    onJadwalClick: (JadwalData) -> Unit,
    modifier: Modifier = Modifier
) {
    val (pribadi, kegiatan) = itemJadwal.partition { it.jenis == JenisJadwal.PRIBADI }
    val judulPribadi = if (tampilkanPendonor) R.string.kelompok_jadwal_pribadi_pendonor else R.string.kelompok_jadwal_pribadi
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        if (kegiatan.isNotEmpty()) {
            item(key = KUNCI_KEGIATAN) { JudulKelompokJadwal(teks = stringResource(R.string.kelompok_jadwal_kegiatan)) }
            items(items = kegiatan, key = { it.id }) { jadwal ->
                ItemJadwal(
                    jadwal = jadwal,
                    tampilkanPendonor = tampilkanPendonor,
                    onClick = { onJadwalClick(jadwal) }
                )
            }
        }
        if (pribadi.isNotEmpty()) {
            item(key = KUNCI_PRIBADI) { JudulKelompokJadwal(teks = stringResource(judulPribadi)) }
            items(items = pribadi, key = { it.id }) { jadwal ->
                ItemJadwal(
                    jadwal = jadwal,
                    tampilkanPendonor = tampilkanPendonor,
                    onClick = { onJadwalClick(jadwal) }
                )
            }
        }
    }
}

// # Kunci item judul kelompok; berupa teks agar tidak bentrok dengan id jadwal (angka)
private const val KUNCI_KEGIATAN = "judul_kegiatan"
private const val KUNCI_PRIBADI = "judul_pribadi"