package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah
import com.example.hemora.util.hanyaAngka
import com.example.hemora.viewmodel.DetailPermintaan
import com.example.hemora.viewmodel.LOKASI_MAX
import com.example.hemora.viewmodel.MAKS_DIGIT_STOK
import com.example.hemora.viewmodel.UIStatePermintaan

// # Body form buat dan ubah permintaan; TAMBAHAN (NFR): pesanError dan indikator loading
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
        FormPermintaan(
            detailPermintaan = uiStatePermintaan.detailPermintaan,
            onValueChange = onPermintaanValueChange,
            onPilihSurat = onPilihSurat,
            modifier = Modifier.fillMaxWidth()
        )
        uiStatePermintaan.pesanError?.let { idPesan ->
            Text(
                text = stringResource(idPesan),
                color = MaterialTheme.colorScheme.error
            )
        }
        if (uiStatePermintaan.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Button(
                onClick = onSaveClick,
                enabled = uiStatePermintaan.isEntryValid,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_kirim))
            }
        }
    }
}

// # Form permintaan: golongan, jumlah, lokasi, dan foto surat (REQ-39, REQ-40)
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
        Row(modifier = Modifier.fillMaxWidth()) {
            DataGolonganDarah.daftarGolongan.forEach { idTeks ->
                val pilihan = stringResource(idTeks)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.selectable(
                        selected = detailPermintaan.golonganDarah == pilihan,
                        onClick = { onValueChange(detailPermintaan.copy(golonganDarah = pilihan)) }
                    )
                ) {
                    RadioButton(
                        selected = detailPermintaan.golonganDarah == pilihan,
                        onClick = { onValueChange(detailPermintaan.copy(golonganDarah = pilihan)) }
                    )
                    Text(text = pilihan)
                }
            }
        }
        OutlinedTextField(
            value = detailPermintaan.jumlahKantong,
            onValueChange = {
                onValueChange(detailPermintaan.copy(jumlahKantong = it.hanyaAngka(MAKS_DIGIT_STOK)))
            },
            label = { Text(stringResource(R.string.jumlah_diminta)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailPermintaan.lokasi,
            onValueChange = { onValueChange(detailPermintaan.copy(lokasi = it.take(LOKASI_MAX))) },
            label = { Text(stringResource(R.string.lokasi_rs)) },
            singleLine = true,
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
            shape = MaterialTheme.shapes.small,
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
