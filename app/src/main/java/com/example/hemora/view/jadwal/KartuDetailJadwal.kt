package com.example.hemora.view.jadwal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.util.formatTanggal
import com.example.hemora.view.komponen.BarisDetailIkon
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.labelJenisJadwal
import com.example.hemora.view.komponen.labelStatusJadwal
import com.example.hemora.view.komponen.warnaPilJadwal
import com.example.hemora.viewmodel.jadwal.JenisJadwal

// # Rincian jadwal; kuota untuk kegiatan, nama pendonor untuk pribadi (Admin); TAMBAHAN (UI): kepala blok tanggal dan baris berikon
@Composable
fun DetailDataJadwal(
    jadwal: JadwalData,
    tampilkanPendonor: Boolean,
    modifier: Modifier = Modifier
) {
    val pribadi = jadwal.jenis == JenisJadwal.PRIBADI
    val warna = warnaPilJadwal(jadwal.statusJadwal)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        // # Kepala: blok tanggal, lokasi, jenis, dan status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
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
                    Text(
                        text = jadwal.namaLokasi,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(labelJenisJadwal(jadwal.jenis)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    PilStatus(
                        teks = stringResource(labelStatusJadwal(jadwal.statusJadwal)),
                        latar = warna.latar,
                        isi = warna.isi
                    )
                }
            }
        }

        // # Rincian berikon
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                if (pribadi && tampilkanPendonor) {
                    BarisDetailIkon(
                        Icons.Filled.Person,
                        stringResource(R.string.pendonor),
                        jadwal.namaPendonor.orEmpty()
                    )
                }
                BarisDetailIkon(
                    Icons.Filled.LocationOn,
                    stringResource(R.string.alamat_lokasi),
                    jadwal.alamatLokasi
                )
                BarisDetailIkon(
                    Icons.Filled.Event,
                    stringResource(R.string.label_tanggal),
                    formatTanggal(jadwal.tanggalJadwal)
                )
                BarisDetailIkon(
                    Icons.Filled.Schedule,
                    stringResource(R.string.label_waktu),
                    jadwal.waktuJadwal
                )
                if (!pribadi) {
                    BarisDetailIkon(
                        Icons.Filled.Groups,
                        stringResource(R.string.kuota),
                        jadwal.kuota.toString()
                    )
                }
            }
        }
    }
}
