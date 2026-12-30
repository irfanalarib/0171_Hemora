package com.example.hemora.view.jadwal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.hemora.R
import com.example.hemora.util.hanyaAngka
import com.example.hemora.view.komponen.DropdownPilihan
import com.example.hemora.view.komponen.KolomTanggal
import com.example.hemora.view.komponen.KolomWaktu
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.view.komponen.bentukField
import com.example.hemora.viewmodel.jadwal.ALAMAT_JADWAL_MAX
import com.example.hemora.viewmodel.jadwal.DetailJadwal
import com.example.hemora.viewmodel.jadwal.LOKASI_JADWAL_MAX
import com.example.hemora.viewmodel.jadwal.MAKS_DIGIT_KUOTA
import com.example.hemora.viewmodel.jadwal.StatusJadwal
import com.example.hemora.viewmodel.jadwal.UIStateJadwal
import com.example.hemora.viewmodel.jadwal.errorTanggalJadwal
import com.example.hemora.viewmodel.jadwal.errorWaktuJadwal
import java.time.LocalDate

// # Body form tambah dan ubah jadwal; TAMBAHAN (NFR Safety): pesan server dan indikator loading; TAMBAHAN (UI): kartu form dan tombol membulat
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
        // # TAMBAHAN (UI): form di dalam kartu putih membulat
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            FormJadwal(
                detailJadwal = uiStateJadwal.detailJadwal,
                pribadi = pribadi,
                cekTanggalLewat = cekTanggalLewat,
                onValueChange = onJadwalValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium))
            )
        }
        val pesan = uiStateJadwal.pesanServer ?: uiStateJadwal.pesanError?.let { stringResource(it) }
        pesan?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
        if (uiStateJadwal.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            TombolAuth(
                teks = stringResource(R.string.btn_simpan),
                onClick = onSaveClick,
                enabled = uiStateJadwal.isEntryValid
            )
        }
    }
}

// # Form jadwal: lokasi, alamat, tanggal (DatePicker), waktu (TimePicker); kuota dan status hanya untuk kegiatan; TAMBAHAN (UI): field membulat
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
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailJadwal.alamatLokasi,
            onValueChange = { onValueChange(detailJadwal.copy(alamatLokasi = it.take(ALAMAT_JADWAL_MAX))) },
            label = { Text(stringResource(R.string.alamat_lokasi)) },
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth()
        )
        // # Tanggal sebelum hari ini tidak dapat dipilih (validasi tetap di ViewModel dan API)
        KolomTanggal(
            label = stringResource(R.string.label_tanggal),
            tanggal = detailJadwal.tanggalJadwal,
            onTanggalChange = { onValueChange(detailJadwal.copy(tanggalJadwal = it)) },
            bolehDipilih = { !it.isBefore(LocalDate.now()) },
            errorRes = errorTanggal,
            modifier = Modifier.fillMaxWidth()
        )
        KolomWaktu(
            label = stringResource(R.string.label_waktu),
            waktu = detailJadwal.waktuJadwal,
            onWaktuChange = { onValueChange(detailJadwal.copy(waktuJadwal = it)) },
            errorRes = errorWaktu,
            modifier = Modifier.fillMaxWidth()
        )
        if (!pribadi) {
            OutlinedTextField(
                value = detailJadwal.kuota,
                onValueChange = { onValueChange(detailJadwal.copy(kuota = it.hanyaAngka(MAKS_DIGIT_KUOTA))) },
                label = { Text(stringResource(R.string.kuota)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = bentukField(),
                modifier = Modifier.fillMaxWidth()
            )
            DropdownPilihan(
                label = stringResource(R.string.status_jadwal),
                pilihan = StatusJadwal.daftar,
                terpilih = StatusJadwal.daftar.find { it.first == detailJadwal.statusJadwal },
                teksPilihan = { stringResource(it.second) },
                onPilih = { onValueChange(detailJadwal.copy(statusJadwal = it.first)) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        Text(text = stringResource(R.string.required_field))
    }
}