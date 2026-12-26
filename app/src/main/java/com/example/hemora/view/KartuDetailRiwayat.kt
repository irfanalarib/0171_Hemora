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
import com.example.hemora.modeldata.RiwayatData
import com.example.hemora.util.formatTanggal

// # Baris label dan nilai pada kartu detail riwayat
@Composable
private fun BarisDetailRiwayat(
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

// # Kartu rincian riwayat donor; id terkait tampil jika diisi
@Composable
fun DetailDataRiwayat(
    riwayat: RiwayatData,
    modifier: Modifier = Modifier
) {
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
            BarisDetailRiwayat(R.string.pendonor, riwayat.namaPendonor)
            BarisDetailRiwayat(R.string.golongan_darah, riwayat.golonganDarah)
            BarisDetailRiwayat(R.string.status_hasil, stringResource(labelStatusHasil(riwayat.statusHasil)))
            BarisDetailRiwayat(
                R.string.jumlah_kantong,
                stringResource(R.string.satuan_kantong, riwayat.jumlahKantong)
            )
            BarisDetailRiwayat(R.string.tanggal_donor, formatTanggal(riwayat.tanggalDonor))
            riwayat.idJadwal?.let { BarisDetailRiwayat(R.string.jadwal_terkait, it.toString()) }
            riwayat.idPermintaan?.let { BarisDetailRiwayat(R.string.permintaan_terkait, it.toString()) }
        }
    }
}
