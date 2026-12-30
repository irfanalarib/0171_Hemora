package com.example.hemora.view.permintaan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.hemora.R
import com.example.hemora.view.komponen.PengaturJumlah
import com.example.hemora.view.komponen.PilihanGolongan
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.view.komponen.bentukField
import com.example.hemora.viewmodel.permintaan.DetailPermintaan
import com.example.hemora.viewmodel.permintaan.LOKASI_MAX
import com.example.hemora.viewmodel.permintaan.UIStatePermintaan

// # Jumlah kantong terkecil yang boleh diminta (REQ-39)
private const val MIN_KANTONG_PERMINTAAN = 1

// # Body form buat dan ubah permintaan; TAMBAHAN (NFR): pesanError dan indikator loading; TAMBAHAN (UI): tombol membulat
@Composable
fun EntryPermintaanBody(
    uiStatePermintaan: UIStatePermintaan,
    onPermintaanValueChange: (DetailPermintaan) -> Unit,
    onPilihSurat: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        // # TAMBAHAN (UI): form di dalam kartu putih membulat
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            FormPermintaan(
                detailPermintaan = uiStatePermintaan.detailPermintaan,
                onValueChange = onPermintaanValueChange,
                onPilihSurat = onPilihSurat,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium))
            )
        }
        uiStatePermintaan.pesanError?.let { idPesan ->
            Text(
                text = stringResource(idPesan),
                color = MaterialTheme.colorScheme.error
            )
        }
        if (uiStatePermintaan.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            TombolAuth(
                teks = stringResource(R.string.btn_kirim),
                onClick = onSaveClick,
                enabled = uiStatePermintaan.isEntryValid
            )
        }
    }
}

// # Form permintaan: golongan, jumlah, lokasi, dan foto surat (REQ-39, REQ-40); TAMBAHAN (UI): chip golongan, field membulat, tombol − / + jumlah
@Composable
fun FormPermintaan(
    detailPermintaan: DetailPermintaan,
    onValueChange: (DetailPermintaan) -> Unit,
    onPilihSurat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val namaSurat = detailPermintaan.fileSuratBaru?.name
        ?: detailPermintaan.pathSuratServer.substringAfterLast('/').ifBlank { null }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Text(
            text = stringResource(R.string.golongan_darah),
            style = MaterialTheme.typography.titleSmall
        )
        PilihanGolongan(
            terpilih = detailPermintaan.golonganDarah,
            onPilih = { onValueChange(detailPermintaan.copy(golonganDarah = it)) }
        )
        // # TAMBAHAN (UI): jumlah kantong diatur dengan tombol − dan +, minimal 1 sesuai validasi REQ-39
        PengaturJumlah(
            nilai = detailPermintaan.jumlahKantong,
            onNilaiBerubah = { onValueChange(detailPermintaan.copy(jumlahKantong = it)) },
            label = stringResource(R.string.jumlah_diminta),
            keterangan = stringResource(R.string.keterangan_minimal_kantong),
            minimal = MIN_KANTONG_PERMINTAAN
        )
        OutlinedTextField(
            value = detailPermintaan.lokasi,
            onValueChange = { onValueChange(detailPermintaan.copy(lokasi = it.take(LOKASI_MAX))) },
            label = { Text(stringResource(R.string.lokasi_rs)) },
            singleLine = true,
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.surat_pengantar),
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            text = namaSurat ?: stringResource(R.string.surat_belum_dipilih),
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedButton(
            onClick = onPilihSurat,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = Icons.Default.Image, contentDescription = null)
            Text(
                text = stringResource(if (namaSurat == null) R.string.pilih_surat else R.string.ganti_surat),
                modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_small))
            )
        }
        Text(text = stringResource(R.string.required_field))
    }
}