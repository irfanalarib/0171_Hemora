package com.example.hemora.view.riwayat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.hemora.modeldata.PendonorData
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.util.formatTanggal
import com.example.hemora.view.komponen.DropdownPilihan
import com.example.hemora.view.komponen.KolomTanggal
import com.example.hemora.view.komponen.PengaturJumlah
import com.example.hemora.view.komponen.PilihanGolongan
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.view.komponen.labelJenisJadwal
import com.example.hemora.viewmodel.riwayat.DetailRiwayat
import com.example.hemora.viewmodel.riwayat.StatusHasil
import com.example.hemora.viewmodel.riwayat.UIStateRiwayat
import com.example.hemora.viewmodel.riwayat.errorTanggalDonor
import com.example.hemora.viewmodel.riwayat.jumlahKantongValid
import com.example.hemora.viewmodel.riwayat.opsiJadwalRiwayat
import com.example.hemora.viewmodel.riwayat.opsiPermintaanRiwayat
import java.time.LocalDate

// # Jumlah kantong terkecil untuk hasil Berhasil (sama dengan jumlahKantongValid)
private const val MIN_KANTONG_BERHASIL = 1

// # Body form tambah dan ubah riwayat; TAMBAHAN (NFR Safety): pesan server dan indikator loading; TAMBAHAN (UI): kartu form dan tombol membulat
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
        // # TAMBAHAN (UI): form di dalam kartu putih membulat
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            FormRiwayat(
                detailRiwayat = uiStateRiwayat.detailRiwayat,
                daftarPendonor = daftarPendonor,
                daftarJadwal = daftarJadwal,
                daftarPermintaan = daftarPermintaan,
                pendonorBisaDipilih = pendonorBisaDipilih,
                onValueChange = onRiwayatValueChange,
                onPilihPendonor = onPilihPendonor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium))
            )
        }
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

// # Form riwayat: pendonor, status hasil, jadwal, dan permintaan memakai dropdown; tanggal memakai DatePicker (UC-17); TAMBAHAN (UI): chip golongan dan tombol − / + jumlah kantong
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

        // # TAMBAHAN (UI): jumlah kantong dengan tombol − dan +; aktif hanya untuk hasil Berhasil (minimal 1),
        // # selain Berhasil tetap 0 dan tidak dapat diubah
        PengaturJumlah(
            nilai = detailRiwayat.jumlahKantong,
            onNilaiBerubah = { onValueChange(detailRiwayat.copy(jumlahKantong = it)) },
            label = stringResource(R.string.jumlah_kantong),
            keterangan = stringResource(
                if (berhasil) R.string.keterangan_kantong_berhasil else R.string.keterangan_kantong_tidak_berhasil
            ),
            enabled = berhasil,
            minimal = if (berhasil) MIN_KANTONG_BERHASIL else 0
        )
        if (errorJumlah) {
            Text(
                text = stringResource(R.string.error_kantong_berhasil),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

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