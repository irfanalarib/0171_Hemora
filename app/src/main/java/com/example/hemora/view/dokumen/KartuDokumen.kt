package com.example.hemora.view.dokumen

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.hemora.R
import com.example.hemora.repositori.PenyimpananDokumen
import com.example.hemora.view.komponen.LingkaranIkon
import java.io.File

// # Membaca gambar dengan ukuran diperkecil agar tidak kehabisan memori
private fun muatGambarDokumen(file: File, sisiMaks: Int = 1280): ImageBitmap? {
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

// # Merender halaman pertama PDF memakai PdfRenderer bawaan Android
private fun muatHalamanPdf(file: File, lebar: Int = 1080): ImageBitmap? {
    if (!file.exists()) return null
    return try {
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                if (renderer.pageCount == 0) return null
                renderer.openPage(0).use { halaman ->
                    val tinggi = (halaman.height * lebar.toFloat() / halaman.width).toInt()
                    val bitmap = Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    halaman.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap.asImageBitmap()
                }
            }
        }
    } catch (e: Exception) {
        null
    }
}

// # Kartu satu dokumen: ketuk untuk membuka, ikon hapus untuk menghapus; TAMBAHAN (UI): kartu putih dan ikon lingkaran
@Composable
fun ItemDokumen(
    file: File,
    onBuka: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onBuka,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensionResource(R.dimen.padding_medium),
                    top = dimensionResource(R.dimen.padding_small),
                    bottom = dimensionResource(R.dimen.padding_small)
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            LingkaranIkon(
                ikon = if (PenyimpananDokumen.isPdf(file)) Icons.Default.PictureAsPdf else Icons.Default.Image
            )
            Text(
                text = PenyimpananDokumen.namaTampil(file),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onHapus) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// # Menampilkan dokumen gambar atau halaman pertama PDF di dalam aplikasi
@Composable
fun DialogDokumen(
    file: File,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gambar = remember(file) {
        if (PenyimpananDokumen.isPdf(file)) muatHalamanPdf(file) else muatGambarDokumen(file)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = PenyimpananDokumen.namaTampil(file),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            if (gambar != null) {
                Image(
                    bitmap = gambar,
                    contentDescription = PenyimpananDokumen.namaTampil(file),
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
