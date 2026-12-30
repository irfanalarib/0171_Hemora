package com.example.hemora.view.komponen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R
import com.example.hemora.ui.theme.AbuGelap

// # TAMBAHAN (UI): header merah bersudut bawah membulat untuk Login dan Register: tombol kembali, logo, judul, subjudul;
// # ruang bawah disisakan agar kartu form bisa menumpang di atasnya
@Composable
fun HeaderAuth(
    judul: String,
    subjudul: String,
    modifier: Modifier = Modifier,
    navigateUp: (() -> Unit)? = null
) {
    val sudut = dimensionResource(R.dimen.sudut_header_besar)
    val putih = MaterialTheme.colorScheme.onPrimary
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(bottomStart = sudut, bottomEnd = sudut)
            )
            .statusBarsPadding()
            .padding(
                start = dimensionResource(R.dimen.padding_large),
                end = dimensionResource(R.dimen.padding_large),
                top = dimensionResource(R.dimen.padding_small),
                bottom = dimensionResource(R.dimen.tumpang_header) + dimensionResource(R.dimen.padding_large)
            ),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        navigateUp?.let {
            IconButton(
                onClick = it,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = putih.copy(alpha = 0.18f),
                    contentColor = putih
                )
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Image(
                painter = painterResource(R.drawable.logo_hemora_putih),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(dimensionResource(R.dimen.logo_beranda))
            )
            Column {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = putih
                )
                Text(text = subjudul, style = MaterialTheme.typography.bodyMedium, color = putih)
            }
        }
    }
}

// # Tombol lebar untuk halaman awal, Login, Register, dan form; TAMBAHAN (UI): berbentuk pil
@Composable
fun TombolAuth(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    warnaLatar: Color = MaterialTheme.colorScheme.primary,
    warnaTeks: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = warnaLatar, contentColor = warnaTeks),
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.tinggi_tombol))
    ) {
        Text(text = teks, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

// # TAMBAHAN (UI): tombol bergaris tepi putih untuk dipakai di atas latar merah
@Composable
fun TombolGarisTepi(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val putih = MaterialTheme.colorScheme.onPrimary
    OutlinedButton(
        onClick = onClick,
        shape = CircleShape,
        border = BorderStroke(dimensionResource(R.dimen.garis_pilih), putih),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = putih),
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.tinggi_tombol))
    ) {
        Text(text = teks, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

// # TAMBAHAN (UI): kartu pilihan peran berikon; kartu terpilih diberi garis dan tanda centang
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KartuPeran(
    label: String,
    ikon: ImageVector,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.height(dimensionResource(R.dimen.tinggi_kartu_peran)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        color = if (terpilih) warna.primaryContainer else warna.surfaceVariant,
        contentColor = if (terpilih) warna.primary else warna.onSurfaceVariant,
        border = if (terpilih) BorderStroke(dimensionResource(R.dimen.garis_pilih), warna.primary) else null
    ) {
        Box {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.ikon_peran))
                )
                Text(text = label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            if (terpilih) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = warna.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(dimensionResource(R.dimen.padding_small))
                )
            }
        }
    }
}

// # TAMBAHAN (UI): chip pilihan satu nilai, misalnya golongan darah; terpilih berwarna abu gelap; enabled false untuk pilihan yang dikunci
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChipPilihan(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val warna = MaterialTheme.colorScheme
    val latar = if (terpilih) AbuGelap else warna.surfaceVariant
    val isi = if (terpilih) warna.onPrimary else warna.onSurfaceVariant
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(dimensionResource(R.dimen.tinggi_chip)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field)),
        color = if (enabled) latar else latar.copy(alpha = 0.38f),
        contentColor = if (enabled) isi else isi.copy(alpha = 0.6f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = teks, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

// # TAMBAHAN (UI): tombol pil di bawah layar (bottomBar Scaffold) dengan ikon dalam lingkaran putih, pengganti FAB
@Composable
fun TombolPilBawah(
    teks: String,
    ikon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_small)
            )
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_small)),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_tombol_pil))
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(dimensionResource(R.dimen.ikon_tombol_pil))
                        .background(color = MaterialTheme.colorScheme.onPrimary, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = ikon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = teks,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}