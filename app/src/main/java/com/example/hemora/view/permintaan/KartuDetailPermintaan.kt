package com.example.hemora.view.permintaan

import android.graphics.BitmapFactory
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.hemora.R
import com.example.hemora.modeldata.PermintaanData
import com.example.hemora.util.formatWaktu
import com.example.hemora.view.komponen.BarisDetailIkon
import com.example.hemora.view.komponen.PilStatus
import com.example.hemora.view.komponen.labelStatusPermintaan
import com.example.hemora.view.komponen.warnaPilPermintaan
import com.example.hemora.viewmodel.permintaan.StatusPermintaan
import java.io.File

// # TAMBAHAN (UI): keterangan singkat status permintaan untuk Pemohon
@StringRes
private fun infoStatusPermintaan(status: String?): Int = when (status) {
    StatusPermintaan.MENUNGGU -> R.string.info_status_menunggu
    StatusPermintaan.DISETUJUI -> R.string.info_status_disetujui
    StatusPermintaan.DITOLAK -> R.string.info_status_ditolak
    StatusPermintaan.TERPENUHI -> R.string.info_status_terpenuhi
    else -> R.string.strip
}

// # Rincian permintaan; data Pemohon dan stok tampil untuk Admin (REQ-47, REQ-52); TAMBAHAN (UI): kotak status dan baris berikon
@Composable
fun DetailDataPermintaan(
    permintaan: PermintaanData,
    tampilkanDataAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    val warna = warnaPilPermintaan(permintaan.statusPermintaan)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        // # Kotak status: pil berwarna, keterangan hanya untuk Pemohon
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                PilStatus(
                    teks = stringResource(labelStatusPermintaan(permintaan.statusPermintaan)),
                    latar = warna.latar,
                    isi = warna.isi
                )
                if (!tampilkanDataAdmin) {
                    Text(
                        text = stringResource(infoStatusPermintaan(permintaan.statusPermintaan)),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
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
                if (tampilkanDataAdmin) {
                    BarisDetailIkon(
                        Icons.Filled.Person,
                        stringResource(R.string.nama_pemohon),
                        permintaan.namaPemohon
                    )
                    BarisDetailIkon(
                        Icons.Filled.Phone,
                        stringResource(R.string.telepon_pemohon),
                        permintaan.teleponPemohon
                    )
                }
                BarisDetailIkon(
                    Icons.Filled.Bloodtype,
                    stringResource(R.string.golongan_darah),
                    permintaan.golonganDarah
                )
                BarisDetailIkon(
                    Icons.Filled.Inventory2,
                    stringResource(R.string.jumlah_diminta),
                    stringResource(R.string.satuan_kantong, permintaan.jumlahKantong)
                )
                permintaan.jumlahDisalurkan?.let { disalurkan ->
                    BarisDetailIkon(
                        Icons.Filled.CheckCircle,
                        stringResource(R.string.jumlah_disalurkan),
                        stringResource(R.string.satuan_kantong, disalurkan)
                    )
                    if (disalurkan < permintaan.jumlahKantong) {
                        Text(
                            text = stringResource(R.string.keterangan_sesuai_stok),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                BarisDetailIkon(
                    Icons.Filled.LocalHospital,
                    stringResource(R.string.lokasi_rs),
                    permintaan.lokasi
                )
                BarisDetailIkon(
                    Icons.Filled.Event,
                    stringResource(R.string.tanggal_dibuat),
                    formatWaktu(permintaan.tanggalDibuat)
                )
                if (tampilkanDataAdmin) {
                    BarisDetailIkon(
                        Icons.Filled.Storage,
                        stringResource(R.string.stok_tersedia),
                        stringResource(R.string.satuan_kantong, permintaan.stokTersedia)
                    )
                }
            }
        }
    }
}

// # Membaca gambar dengan ukuran diperkecil agar tidak kehabisan memori
private fun muatGambar(file: File, sisiMaks: Int = 1280): ImageBitmap? {
    if (!file.exists()) return null
    val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, batas)
    var skala = 1
    while (batas.outWidth / skala > sisiMaks || batas.outHeight / skala > sisiMaks) {
        skala *= 2
    }
    val opsi = BitmapFactory.Options().apply { inSampleSize = skala }
    return BitmapFactory.decodeFile(file.absolutePath, opsi)?.asImageBitmap()
}

// # TAMBAHAN (REQ-93, REQ-96): menampilkan foto surat dari salinan lokal
@Composable
fun DialogSurat(
    file: File,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gambar = remember(file) { muatGambar(file) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.surat_pengantar)) },
        text = {
            if (gambar != null) {
                Image(
                    bitmap = gambar,
                    contentDescription = stringResource(R.string.surat_pengantar),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(stringResource(R.string.file_tidak_ditemukan))
            }
        },
        modifier = modifier,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.back))
            }
        }
    )
}

// # Dialog konfirmasi aksi permintaan (hapus, tolak, setujui, terpenuhi)
@Composable
fun DialogKonfirmasiPermintaan(
    pesan: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(pesan) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.yes))
            }
        }
    )
}
