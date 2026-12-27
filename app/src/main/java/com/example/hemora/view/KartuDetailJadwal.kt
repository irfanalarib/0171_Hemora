package com.example.hemora.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.util.formatTanggal
import com.example.hemora.viewmodel.JenisJadwal

// # Baris label dan nilai pada kartu detail jadwal
@Composable
private fun BarisDetailJadwal(
    @StringRes labelResID: Int,
    itemDetail: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(text = stringResource(labelResID), modifier = Modifier.weight(1f))
        Text(
            text = itemDetail,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

// # Kartu rincian jadwal; kuota untuk kegiatan, nama pendonor untuk pribadi (Admin)
@Composable
fun DetailDataJadwal(
    jadwal: JadwalData,
    tampilkanPendonor: Boolean,
    modifier: Modifier = Modifier
) {
    val pribadi = jadwal.jenis == JenisJadwal.PRIBADI
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Text(
                text = stringResource(labelJenisJadwal(jadwal.jenis)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (pribadi && tampilkanPendonor) {
                BarisDetailJadwal(R.string.pendonor, jadwal.namaPendonor.orEmpty())
            }
            BarisDetailJadwal(R.string.nama_lokasi, jadwal.namaLokasi)
            BarisDetailJadwal(R.string.alamat_lokasi, jadwal.alamatLokasi)
            BarisDetailJadwal(R.string.label_tanggal, formatTanggal(jadwal.tanggalJadwal))
            BarisDetailJadwal(R.string.label_waktu, jadwal.waktuJadwal)
            if (!pribadi) {
                BarisDetailJadwal(R.string.kuota, jadwal.kuota.toString())
            }
            BarisDetailJadwal(R.string.status_jadwal, stringResource(labelStatusJadwal(jadwal.statusJadwal)))
        }
    }
}
