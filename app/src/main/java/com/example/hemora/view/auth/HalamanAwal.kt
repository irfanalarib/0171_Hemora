package com.example.hemora.view.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.hemora.R
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.view.komponen.TombolGarisTepi

// # TAMBAHAN (UI): layar awal merah penuh untuk pengguna yang belum login, berisi logo, tombol Masuk, dan tombol Daftar
@Composable
fun AwalScreen(
    navigateToLogin: () -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val putih = MaterialTheme.colorScheme.onPrimary
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
            .systemBarsPadding()
            .padding(dimensionResource(R.dimen.padding_extra_large)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        // # Logo putih, nama aplikasi, dan slogan; TAMBAHAN (UI): dua lingkaran garis tipis di belakang logo
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.lingkaran_awal_besar))
                    .border(dimensionResource(R.dimen.garis_tipis), putih.copy(alpha = 0.18f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.lingkaran_awal_kecil))
                    .border(dimensionResource(R.dimen.garis_tipis), putih.copy(alpha = 0.24f), CircleShape)
            )
            Image(
                painter = painterResource(R.drawable.logo_hemora_putih),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(dimensionResource(R.dimen.logo_awal))
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = stringResource(R.string.nama_header),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.ExtraBold,
            color = putih
        )
        Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = putih
        )
        Spacer(modifier = Modifier.weight(1f))
        // # Masuk: tombol putih berteks merah; Daftar: tombol bergaris tepi putih
        TombolAuth(
            teks = stringResource(R.string.btn_login),
            onClick = navigateToLogin,
            warnaLatar = putih,
            warnaTeks = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.padding_medium)))
        TombolGarisTepi(
            teks = stringResource(R.string.btn_register),
            onClick = navigateToRegister
        )
    }
}