package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.hemora.util.hanyaAngka
import com.example.hemora.viewmodel.ALAMAT_JADWAL_MAX
import com.example.hemora.viewmodel.DetailJadwal
import com.example.hemora.viewmodel.LOKASI_JADWAL_MAX
import com.example.hemora.viewmodel.MAKS_DIGIT_KUOTA
import com.example.hemora.viewmodel.StatusJadwal
import com.example.hemora.viewmodel.UIStateJadwal
import com.example.hemora.viewmodel.errorTanggalJadwal
import com.example.hemora.viewmodel.errorWaktuJadwal

// # Panjang teks waktu HH:MM
private const val PANJANG_WAKTU = 5

// # Body form tambah dan ubah jadwal; TAMBAHAN (NFR Safety): pesan server dan indikator loading
@Composable
fun EntryJadwalBody(
    uiStateJadwal: UIStateJadwal,
    pribadi: Boolean,
    cekTanggalLewat: Boolean,
    onJadwalValueChange: (DetailJadwal) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        FormJadwal(
            detailJadwal = uiStateJadwal.detailJadwal,
            pribadi = pribadi,
            cekTanggalLewat = cekTanggalLewat,
            onValueChange = onJadwalValueChange,
            modifier = Modifier.fillMaxWidth()
        )
        val pesan = uiStateJadwal.pesanServer ?: uiStateJadwal.pesanError?.let { stringResource(it) }
        pesan?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
        if (uiStateJadwal.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Button(
                onClick = onSaveClick,
                enabled = uiStateJadwal.isEntryValid,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.btn_simpan))
            }
        }
    }
}

// # Baris RadioButton status jadwal (pola DataJK Prak6)
@Composable
private fun PilihanStatusJadwal(
    teks: String,
    terpilih: Boolean,
    onPilih: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.selectable(selected = terpilih, onClick = onPilih)
    ) {
        RadioButton(selected = terpilih, onClick = onPilih)
        Text(text = teks)
    }
}

// # Form jadwal: lokasi, alamat, tanggal, waktu; kuota dan status hanya untuk jadwal kegiatan
@Composable
fun FormJadwal(
    detailJadwal: DetailJadwal,
    pribadi: Boolean,
    cekTanggalLewat: Boolean,
    onValueChange: (DetailJadwal) -> Unit,
    modifier: Modifier = Modifier
) {
    val errorTanggal = errorTanggalJadwal(detailJadwal.tanggalJadwal, cekTanggalLewat)
    val errorWaktu = if (detailJadwal.waktuJadwal.isEmpty()) null else errorWaktuJadwal(detailJadwal.waktuJadwal)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        OutlinedTextField(
            value = detailJadwal.namaLokasi,
            onValueChange = { onValueChange(detailJadwal.copy(namaLokasi = it.take(LOKASI_JADWAL_MAX))) },
            label = { Text(stringResource(R.string.nama_lokasi)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailJadwal.alamatLokasi,
            onValueChange = { onValueChange(detailJadwal.copy(alamatLokasi = it.take(ALAMAT_JADWAL_MAX))) },
            label = { Text(stringResource(R.string.alamat_lokasi)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailJadwal.tanggalJadwal,
            onValueChange = { onValueChange(detailJadwal.copy(tanggalJadwal = it.take(10))) },
            label = { Text(stringResource(R.string.tanggal_jadwal)) },
            isError = errorTanggal != null,
            supportingText = {
                errorTanggal?.let { Text(stringResource(it)) }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailJadwal.waktuJadwal,
            onValueChange = { onValueChange(detailJadwal.copy(waktuJadwal = it.take(PANJANG_WAKTU))) },
            label = { Text(stringResource(R.string.waktu_jadwal)) },
            isError = errorWaktu != null,
            supportingText = {
                errorWaktu?.let { Text(stringResource(it)) }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (!pribadi) {
            OutlinedTextField(
                value = detailJadwal.kuota,
                onValueChange = { onValueChange(detailJadwal.copy(kuota = it.hanyaAngka(MAKS_DIGIT_KUOTA))) },
                label = { Text(stringResource(R.string.kuota)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = stringResource(R.string.status_jadwal), style = MaterialTheme.typography.titleSmall)
            StatusJadwal.daftar.forEach { (nilai, idTeks) ->
                PilihanStatusJadwal(
                    teks = stringResource(idTeks),
                    terpilih = detailJadwal.statusJadwal == nilai,
                    onPilih = { onValueChange(detailJadwal.copy(statusJadwal = nilai)) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Text(text = stringResource(R.string.required_field))
    }
}
