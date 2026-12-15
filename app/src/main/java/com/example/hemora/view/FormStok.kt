package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import com.example.hemora.viewmodel.DetailStok
import com.example.hemora.viewmodel.MAKS_DIGIT_STOK
import com.example.hemora.viewmodel.UIStateStok

// # Body form tambah dan ubah stok; TAMBAHAN (REQ-29, NFR): menampilkan pesanError
@Composable
fun EntryStokBody(
    uiStateStok: UIStateStok,
    onStokValueChange: (DetailStok) -> Unit,
    onSaveClick: () -> Unit,
    golonganBisaDiubah: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        FormStok(
            detailStok = uiStateStok.detailStok,
            onValueChange = onStokValueChange,
            golonganBisaDiubah = golonganBisaDiubah,
            modifier = Modifier.fillMaxWidth()
        )
        uiStateStok.pesanError?.let { idPesan ->
            Text(
                text = stringResource(idPesan),
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            onClick = onSaveClick,
            enabled = uiStateStok.isEntryValid,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_submit))
        }
    }
}

// # Form input stok; TAMBAHAN (REQ-29, REQ-34): golongan dikunci saat ubah, input hanya angka
@Composable
fun FormStok(
    detailStok: DetailStok,
    onValueChange: (DetailStok) -> Unit,
    golonganBisaDiubah: Boolean,
    modifier: Modifier = Modifier
) {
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
                        selected = detailStok.golonganDarah == pilihan,
                        enabled = golonganBisaDiubah,
                        onClick = { onValueChange(detailStok.copy(golonganDarah = pilihan)) }
                    )
                ) {
                    RadioButton(
                        selected = detailStok.golonganDarah == pilihan,
                        enabled = golonganBisaDiubah,
                        onClick = { onValueChange(detailStok.copy(golonganDarah = pilihan)) }
                    )
                    Text(text = pilihan)
                }
            }
        }
        if (!golonganBisaDiubah) {
            Text(
                text = stringResource(R.string.info_golongan_tetap),
                style = MaterialTheme.typography.bodySmall
            )
        }
        OutlinedTextField(
            value = detailStok.jumlahKantong,
            onValueChange = {
                onValueChange(detailStok.copy(jumlahKantong = it.filter(Char::isDigit).take(MAKS_DIGIT_STOK)))
            },
            label = { Text(stringResource(R.string.jumlah_kantong)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailStok.batasMinimum,
            onValueChange = {
                onValueChange(detailStok.copy(batasMinimum = it.filter(Char::isDigit).take(MAKS_DIGIT_STOK)))
            },
            label = { Text(stringResource(R.string.batas_minimum)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(text = stringResource(R.string.required_field))
    }
}