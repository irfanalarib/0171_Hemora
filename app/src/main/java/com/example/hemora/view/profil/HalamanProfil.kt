package com.example.hemora.view.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.repositori.SessionManager
import com.example.hemora.uicontroller.route.profil.DestinasiProfil
import com.example.hemora.util.BatasInput
import com.example.hemora.util.hanyaAngka
import com.example.hemora.util.isValidNama
import com.example.hemora.util.isValidTelepon
import com.example.hemora.view.komponen.ErrorScreen
import com.example.hemora.view.komponen.HemoraTopAppBar
import com.example.hemora.view.komponen.LoadingScreen
import com.example.hemora.view.komponen.PilihanGolongan
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.view.komponen.bentukField
import com.example.hemora.viewmodel.profil.DetailProfil
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.profil.ProfilViewModel
import com.example.hemora.viewmodel.profil.StatusUiProfil
import com.example.hemora.viewmodel.profil.UIStateProfil

// # Halaman Profil Pendonor/Pemohon (UC-04); TAMBAHAN (UI): kepala profil dan form bergaya seragam
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    navigateBack: () -> Unit,
    onSesiHabis: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusUi = viewModel.statusUiProfil

    // # Sesi habis (refresh token tidak berlaku) → otomatis ke Login (REQ-12)
    LaunchedEffect(statusUi) {
        if (statusUi is StatusUiProfil.Unauthorized) onSesiHabis()
    }

    Scaffold(
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiProfil.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack,
                kontenBawah = {
                    // # TAMBAHAN (UI): avatar, nama, dan peran di dalam header merah
                    if (statusUi is StatusUiProfil.Success) {
                        KepalaProfil(
                            nama = viewModel.uiStateProfil.detailProfil.namaLengkap,
                            peran = viewModel.peran
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_medium))
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
        ) {
            when (statusUi) {
                is StatusUiProfil.Loading, is StatusUiProfil.Unauthorized -> LoadingScreen()
                is StatusUiProfil.Error -> ErrorScreen(retryAction = viewModel::loadProfil)
                is StatusUiProfil.Success -> {
                    // # TAMBAHAN (UI): form di dalam kartu putih membulat
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
                    ) {
                        FormProfil(
                            uiState = viewModel.uiStateProfil,
                            peran = viewModel.peran,
                            onValueChange = viewModel::updateUiState,
                            onSimpan = { viewModel.simpanProfil(onSuccess = navigateBack) },
                            modifier = Modifier.padding(dimensionResource(R.dimen.padding_medium))
                        )
                    }
                }
            }
        }
    }
}

// # TAMBAHAN (UI): kepala profil di header merah: lingkaran putih berikon orang, nama, dan peran
@Composable
private fun KepalaProfil(nama: String, peran: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.avatar_profil))
                .background(color = MaterialTheme.colorScheme.onPrimary, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(dimensionResource(R.dimen.ikon_avatar))
            )
        }
        Text(
            text = nama,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = stringResource(
                if (peran == SessionManager.PERAN_PEMOHON) R.string.peran_pemohon else R.string.peran_pendonor
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

// # Form isian profil: email (tidak bisa diubah), nama, telepon, dan golongan darah; TAMBAHAN (UI): chip golongan dan field membulat
@Composable
fun FormProfil(
    uiState: UIStateProfil,
    peran: String,
    onValueChange: (DetailProfil) -> Unit,
    onSimpan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = uiState.detailProfil
    val namaSalah = detail.namaLengkap.isNotEmpty() && !detail.namaLengkap.isValidNama()
    val teleponSalah = detail.noTelepon.isNotEmpty() && !detail.noTelepon.isValidTelepon()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // # Email hanya ditampilkan (enabled = false)
        OutlinedTextField(
            value = detail.email,
            onValueChange = {},
            label = { Text(stringResource(R.string.email)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
            supportingText = { Text(stringResource(R.string.email_tidak_dapat_diubah)) },
            enabled = false,
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // # Input Nama Lengkap: tanpa angka/simbol
        OutlinedTextField(
            value = detail.namaLengkap,
            onValueChange = { onValueChange(detail.copy(namaLengkap = it.take(BatasInput.NAMA_MAX))) },
            label = { Text(stringResource(R.string.nama_lengkap)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
            isError = namaSalah,
            supportingText = if (namaSalah) {
                { Text(stringResource(R.string.error_nama)) }
            } else null,
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // # Input Nomor Telepon: hanya angka
        OutlinedTextField(
            value = detail.noTelepon,
            onValueChange = { onValueChange(detail.copy(noTelepon = it.hanyaAngka(BatasInput.TELEPON_MAX))) },
            label = { Text(stringResource(R.string.no_telepon)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null) },
            isError = teleponSalah,
            supportingText = if (teleponSalah) {
                { Text(stringResource(R.string.error_telepon)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // # Golongan darah: wajib Pendonor (REQ-24), opsional Pemohon (REQ-25)
        Text(
            text = stringResource(
                if (peran == SessionManager.PERAN_PEMOHON) R.string.golongan_darah_opsional
                else R.string.golongan_darah
            ),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        PilihanGolongan(
            terpilih = detail.golonganDarah,
            onPilih = { onValueChange(detail.copy(golonganDarah = it)) }
        )
        // # Pemohon boleh mengosongkan kembali golongan darah (REQ-25)
        if (peran == SessionManager.PERAN_PEMOHON && detail.golonganDarah.isNotBlank()) {
            TextButton(onClick = { onValueChange(detail.copy(golonganDarah = "")) }) {
                Text(stringResource(R.string.kosongkan_golongan))
            }
        }

        // # Pesan error saat gagal menyimpan
        uiState.pesanError?.let {
            Text(
                text = stringResource(it),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // # Tombol Simpan, aktif jika semua isian valid
        if (uiState.isLoading) {
            CircularProgressIndicator()
        } else {
            TombolAuth(
                teks = stringResource(R.string.btn_submit),
                onClick = onSimpan,
                enabled = uiState.isEntryValid
            )
        }
    }
}