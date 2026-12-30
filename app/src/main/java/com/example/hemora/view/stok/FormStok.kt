package com.example.hemora.view.stok

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.hemora.R
import com.example.hemora.view.komponen.PilihanGolongan
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.view.komponen.bentukField
import com.example.hemora.viewmodel.stok.DetailStok
import com.example.hemora.viewmodel.stok.MAKS_DIGIT_STOK
import com.example.hemora.viewmodel.stok.UIStateStok

// # Body form tambah dan ubah stok; TAMBAHAN (REQ-29, NFR): menampilkan pesanError; TAMBAHAN (UI): kartu form dan tombol membulat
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
        // # TAMBAHAN (UI): form di dalam kartu putih membulat
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            FormStok(
                detailStok = uiStateStok.detailStok,
                onValueChange = onStokValueChange,
                golonganBisaDiubah = golonganBisaDiubah,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium))
            )
        }
        uiStateStok.pesanError?.let { idPesan ->
            Text(
                text = stringResource(idPesan),
                color = MaterialTheme.colorScheme.error
            )
        }
        TombolAuth(
            teks = stringResource(R.string.btn_submit),
            onClick = onSaveClick,
            enabled = uiStateStok.isEntryValid
        )
    }
}

// # Form input stok; TAMBAHAN (REQ-29, REQ-34): golongan dikunci saat ubah, input hanya angka; TAMBAHAN (UI): chip golongan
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
        PilihanGolongan(
            terpilih = detailStok.golonganDarah,
            onPilih = { onValueChange(detailStok.copy(golonganDarah = it)) },
            enabled = golonganBisaDiubah
        )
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
            shape = bentukField(),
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
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth()
        )
        Text(text = stringResource(R.string.required_field))
    }
}