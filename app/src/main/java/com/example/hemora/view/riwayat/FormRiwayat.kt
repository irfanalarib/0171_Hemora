package com.example.hemora.view.riwayat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.hemora.R
import com.example.hemora.modeldata.JadwalData
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.util.formatTanggal
import com.example.hemora.util.hanyaAngka
import com.example.hemora.view.komponen.DropdownPilihan
import com.example.hemora.view.komponen.KolomTanggal
import com.example.hemora.view.komponen.PilihanGolongan
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.view.komponen.bentukField
import com.example.hemora.view.komponen.labelJenisJadwal
import com.example.hemora.viewmodel.riwayat.DetailRiwayat
import com.example.hemora.viewmodel.stok.MAKS_DIGIT_STOK
import com.example.hemora.viewmodel.riwayat.StatusHasil
import com.example.hemora.viewmodel.riwayat.UIStateRiwayat
import com.example.hemora.viewmodel.riwayat.errorTanggalDonor
import com.example.hemora.viewmodel.riwayat.jumlahKantongValid
import com.example.hemora.viewmodel.riwayat.opsiJadwalRiwayat
import com.example.hemora.viewmodel.riwayat.opsiPermintaanRiwayat
import java.time.LocalDate

// # Body form tambah dan ubah riwayat; TAMBAHAN (NFR Safety): pesan server dan indikator loading; TAMBAHAN (UI): tombol membulat
@Composable
fun EntryRiwayatBody(
    uiStateRiwayat: UIStateRiwayat,
    daftarPendonor: List<PendonorData>?,
    daftarJadwal: List<JadwalData>,
    daftarPermintaan: List<PermintaanData>,
    pendonorBisaDipilih: Boolean,
    onRiwayatValueChange: (DetailRiwayat) -> Unit,
    onPilihPendonor: (PendonorData) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        FormRiwayat(
            detailRiwayat = uiStateRiwayat.detailRiwayat,
            daftarPendonor = daftarPendonor,
            daftarJadwal = daftarJadwal,
            daftarPermintaan = daftarPermintaan,
            pendonorBisaDipilih = pendonorBisaDipilih,
            onValueChange = onRiwayatValueChange,
            onPilihPendonor = onPilihPendonor,
            modifier = Modifier.fillMaxWidth()
        )
        val pesan = uiStateRiwayat.pesanServer ?: uiStateRiwayat.pesanError?.let { stringResource(it) }
        pesan?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
        if (uiStateRiwayat.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            TombolAuth(
                teks = stringResource(R.string.btn_simpan),
                onClick = onSaveClick,
                enabled = uiStateRiwayat.isEntryValid
            )
        }
    }
}

// # Form riwayat: pendonor, status hasil, jadwal, dan permintaan memakai dropdown; tanggal memakai DatePicker (UC-17); TAMBAHAN (UI): chip golongan
@Composable
fun FormRiwayat(
    detailRiwayat: DetailRiwayat,
    daftarPendonor: List<PendonorData>?,
    daftarJadwal: List<JadwalData>,
    daftarPermintaan: List<PermintaanData>,
    pendonorBisaDipilih: Boolean,
    onValueChange: (DetailRiwayat) -> Unit,
    onPilihPendonor: (PendonorData) -> Unit,
    modifier: Modifier = Modifier
) {
    val berhasil = detailRiwayat.statusHasil == StatusHasil.BERHASIL
    val errorJumlah = berhasil && detailRiwayat.jumlahKantong.isNotEmpty() && !jumlahKantongValid(detailRiwayat)
    val errorTanggal = errorTanggalDonor(detailRiwayat.tanggalDonor)
    val tidakAda = stringResource(R.string.pilihan_tidak_ada)

    // # Pasangan id (teks) dan label; id kosong berarti "Tidak ada"
    val opsiJadwal = listOf("" to tidakAda) +
            opsiJadwalRiwayat(daftarJadwal, detailRiwayat.idPendonor, detailRiwayat.idJadwal).map { jadwal ->
                jadwal.id.toString() to
                        "${jadwal.namaLokasi} · ${formatTanggal(jadwal.tanggalJadwal)} · ${stringResource(
                            labelJenisJadwal(jadwal.jenis)
                        )}"
            }
    val opsiPermintaan = listOf("" to tidakAda) +
            opsiPermintaanRiwayat(daftarPermintaan, detailRiwayat.idPermintaan).map { permintaan ->
                permintaan.id.toString() to
                        "${permintaan.golonganDarah} · ${permintaan.lokasi} · ${permintaan.namaPemohon}"
            }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        if (pendonorBisaDipilih) {
            when {
                daftarPendonor == null -> CircularProgressIndicator()
                daftarPendonor.isEmpty() -> Text(
                    text = stringResource(R.string.pendonor_terverifikasi_kosong),
                    color = MaterialTheme.colorScheme.error
                )
                else -> DropdownPilihan(
                    label = stringResource(R.string.pendonor),
                    pilihan = daftarPendonor,
                    terpilih = daftarPendonor.find { it.id == detailRiwayat.idPendonor },
                    teksPilihan = { "${it.namaLengkap} (${it.golonganDarah})" },
                    onPilih = onPilihPendonor,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Text(text = stringResource(R.string.pendonor), style = MaterialTheme.typography.titleSmall)
            Text(
                text = detailRiwayat.namaPendonor,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.info_pendonor_tetap),
                style = MaterialTheme.typography.bodySmall
            )
        }

        Text(text = stringResource(R.string.golongan_darah), style = MaterialTheme.typography.titleSmall)
        PilihanGolongan(
            terpilih = detailRiwayat.golonganDarah,
            onPilih = { onValueChange(detailRiwayat.copy(golonganDarah = it)) }
        )

        DropdownPilihan(
            label = stringResource(R.string.status_hasil),
            pilihan = StatusHasil.daftar,
            terpilih = StatusHasil.daftar.find { it.first == detailRiwayat.statusHasil },
            teksPilihan = { stringResource(it.second) },
            onPilih = { (nilai, _) ->
                val jumlah = if (nilai == StatusHasil.BERHASIL) {
                    detailRiwayat.jumlahKantong.takeIf { it != "0" } ?: ""
                } else {
                    "0"
                }
                onValueChange(detailRiwayat.copy(statusHasil = nilai, jumlahKantong = jumlah))
            },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailRiwayat.jumlahKantong,
            onValueChange = {
                onValueChange(detailRiwayat.copy(jumlahKantong = it.hanyaAngka(MAKS_DIGIT_STOK)))
            },
            label = { Text(stringResource(R.string.jumlah_kantong)) },
            enabled = berhasil,
            isError = errorJumlah,
            supportingText = {
                if (errorJumlah) Text(stringResource(R.string.error_kantong_berhasil))
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth()
        )

        // # Tanggal sesudah hari ini tidak dapat dipilih (validasi tetap di ViewModel dan API)
        KolomTanggal(
            label = stringResource(R.string.label_tanggal_donor),
            tanggal = detailRiwayat.tanggalDonor,
            onTanggalChange = { onValueChange(detailRiwayat.copy(tanggalDonor = it)) },
            bolehDipilih = { !it.isAfter(LocalDate.now()) },
            errorRes = errorTanggal,
            modifier = Modifier.fillMaxWidth()
        )

        DropdownPilihan(
            label = stringResource(R.string.jadwal_terkait),
            pilihan = opsiJadwal,
            terpilih = opsiJadwal.find { it.first == detailRiwayat.idJadwal } ?: opsiJadwal.first(),
            teksPilihan = { it.second },
            onPilih = { onValueChange(detailRiwayat.copy(idJadwal = it.first)) },
            modifier = Modifier.fillMaxWidth()
        )

        DropdownPilihan(
            label = stringResource(R.string.permintaan_terkait),
            pilihan = opsiPermintaan,
            terpilih = opsiPermintaan.find { it.first == detailRiwayat.idPermintaan }
                ?: opsiPermintaan.first(),
            teksPilihan = { it.second },
            onPilih = { onValueChange(detailRiwayat.copy(idPermintaan = it.first)) },
            modifier = Modifier.fillMaxWidth()
        )

        Text(text = stringResource(R.string.required_field))
    }
}
