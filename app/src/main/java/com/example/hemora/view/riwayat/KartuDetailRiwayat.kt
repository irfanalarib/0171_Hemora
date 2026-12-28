package com.example.hemora.view.riwayat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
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
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.util.formatTanggal
import com.example.hemora.view.komponen.BarisDetailIkon
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.TetesGolongan
import com.example.hemora.view.komponen.labelStatusHasil
import com.example.hemora.view.komponen.warnaPilHasil

// # Rincian riwayat donor; id terkait tampil jika diisi; TAMBAHAN (UI): kepala bertetes dan baris berikon
@Composable
fun DetailDataRiwayat(
    riwayat: RiwayatData,
    modifier: Modifier = Modifier
) {
    val warna = warnaPilHasil(riwayat.statusHasil)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        // # Kepala: tetes golongan dan status hasil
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
                TetesGolongan(golongan = riwayat.golonganDarah)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.golongan_darah),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = riwayat.golonganDarah,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                PilStatus(
                    teks = stringResource(labelStatusHasil(riwayat.statusHasil)),
                    latar = warna.latar,
                    isi = warna.isi
                )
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
                BarisDetailIkon(
                    Icons.Filled.Person,
                    stringResource(R.string.pendonor),
                    riwayat.namaPendonor
                )
                BarisDetailIkon(
                    Icons.Filled.Inventory2,
                    stringResource(R.string.jumlah_kantong),
                    stringResource(R.string.satuan_kantong, riwayat.jumlahKantong)
                )
                BarisDetailIkon(
                    Icons.Filled.Event,
                    stringResource(R.string.label_tanggal_donor),
                    formatTanggal(riwayat.tanggalDonor)
                )
                riwayat.idJadwal?.let {
                    BarisDetailIkon(
                        Icons.Filled.EventNote,
                        stringResource(R.string.jadwal_terkait),
                        it.toString()
                    )
                }
                riwayat.idPermintaan?.let {
                    BarisDetailIkon(
                        Icons.Filled.Description,
                        stringResource(R.string.permintaan_terkait),
                        it.toString()
                    )
                }
            }
        }
    }
}
