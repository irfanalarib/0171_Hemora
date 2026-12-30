package com.example.hemora.view.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah
import com.example.hemora.modeldata.DataPeran
import com.example.hemora.repositori.SessionManager
import com.example.hemora.uicontroller.route.auth.DestinasiRegister
import com.example.hemora.util.BatasInput
import com.example.hemora.util.hanyaAngka
import com.example.hemora.util.isValidEmail
import com.example.hemora.util.isValidKataSandi
import com.example.hemora.util.isValidNama
import com.example.hemora.util.isValidTelepon
import com.example.hemora.util.tanpaSpasi
import com.example.hemora.view.komponen.ChipPilihan
import com.example.hemora.view.komponen.HeaderAuth
import com.example.hemora.view.komponen.KartuPeran
import com.example.hemora.view.komponen.TombolAuth
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.auth.RegisterViewModel

// # Halaman Register akun Pendonor/Pemohon (UC-01); TAMBAHAN (UI): header membulat, kartu form, kartu peran, dan chip golongan darah
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    navigateBack: () -> Unit,
    navigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiStateRegister
    val detail = uiState.detailRegister
    // # true = kata sandi ditampilkan, false = disamarkan
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val bentukField = RoundedCornerShape(dimensionResource(R.dimen.sudut_field))

    // # Status salah tiap kolom: pesan baru muncul setelah kolom mulai diisi
    val namaSalah = detail.namaLengkap.isNotEmpty() && !detail.namaLengkap.isValidNama()
    val emailSalah = detail.email.isNotEmpty() && !detail.email.isValidEmail()
    val sandiSalah = detail.kataSandi.isNotEmpty() && !detail.kataSandi.isValidKataSandi()
    val teleponSalah = detail.noTelepon.isNotEmpty() && !detail.noTelepon.isValidTelepon()

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // # Header merah membulat: tombol kembali, logo putih, judul, dan subjudul
        HeaderAuth(
            judul = stringResource(DestinasiRegister.titleRes),
            subjudul = stringResource(R.string.subjudul_daftar),
            navigateUp = navigateBack
        )

        // # TAMBAHAN (UI): kartu putih berisi form, menumpang di atas header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
                .offset(y = -dimensionResource(R.dimen.tumpang_header)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_header)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_medium)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // # Pilihan jenis akun: Pendonor atau Pemohon dalam bentuk kartu
                Text(
                    text = stringResource(R.string.pilih_peran),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
                ) {
                    DataPeran.daftarPeran.forEach { (nilai, labelRes) ->
                        KartuPeran(
                            label = stringResource(labelRes),
                            ikon = if (nilai == SessionManager.PERAN_PENDONOR) Icons.Filled.WaterDrop else Icons.Filled.Groups,
                            terpilih = detail.peran == nilai,
                            onClick = { viewModel.updateUiState(detail.copy(peran = nilai)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // # Input Nama Lengkap: tanpa angka/simbol, maks. 120 karakter
                OutlinedTextField(
                    value = detail.namaLengkap,
                    onValueChange = {
                        viewModel.updateUiState(detail.copy(namaLengkap = it.take(BatasInput.NAMA_MAX)))
                    },
                    label = { Text(stringResource(R.string.nama_lengkap)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
                    isError = namaSalah,
                    supportingText = if (namaSalah) {
                        { Text(stringResource(R.string.error_nama)) }
                    } else null,
                    shape = bentukField,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // # Input Email: spasi tidak bisa diketik, format dicek (pola Tugas4)
                OutlinedTextField(
                    value = detail.email,
                    onValueChange = {
                        viewModel.updateUiState(detail.copy(email = it.tanpaSpasi(BatasInput.EMAIL_MAX)))
                    },
                    label = { Text(stringResource(R.string.email)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = null) },
                    isError = emailSalah,
                    supportingText = if (emailSalah) {
                        { Text(stringResource(R.string.error_email)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = bentukField,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // # Input Kata Sandi: 8-72 karakter tanpa spasi (REQ-3)
                OutlinedTextField(
                    value = detail.kataSandi,
                    onValueChange = {
                        viewModel.updateUiState(detail.copy(kataSandi = it.tanpaSpasi(BatasInput.SANDI_MAX)))
                    },
                    label = { Text(stringResource(R.string.kata_sandi)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = stringResource(R.string.tampilkan_sandi)
                            )
                        }
                    },
                    isError = sandiSalah,
                    supportingText = if (sandiSalah) {
                        { Text(stringResource(R.string.error_sandi)) }
                    } else null,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = bentukField,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // # Input Nomor Telepon: hanya angka yang bisa diketik, diawali 08, 10-13 angka
                OutlinedTextField(
                    value = detail.noTelepon,
                    onValueChange = {
                        viewModel.updateUiState(detail.copy(noTelepon = it.hanyaAngka(BatasInput.TELEPON_MAX)))
                    },
                    label = { Text(stringResource(R.string.no_telepon)) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null) },
                    isError = teleponSalah,
                    supportingText = if (teleponSalah) {
                        { Text(stringResource(R.string.error_telepon)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = bentukField,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // # Pilihan golongan darah: wajib untuk Pendonor, opsional untuk Pemohon (REQ-1, REQ-2)
                Text(
                    text = stringResource(
                        if (detail.peran == SessionManager.PERAN_PEMOHON) R.string.golongan_darah_opsional
                        else R.string.golongan_darah
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    DataGolonganDarah.daftarGolongan.forEach { idGolongan ->
                        val golongan = stringResource(idGolongan)
                        ChipPilihan(
                            teks = golongan,
                            terpilih = detail.golonganDarah == golongan,
                            onClick = { viewModel.updateUiState(detail.copy(golonganDarah = golongan)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // # Keterangan isian wajib
                Text(
                    text = stringResource(R.string.required_field),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )

                // # Pesan error dari server (email terdaftar, gagal koneksi, dll)
                uiState.pesanError?.let {
                    Text(
                        text = stringResource(it),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // # Tombol Daftar, aktif hanya jika semua isian valid
                if (uiState.isLoading) {
                    CircularProgressIndicator()
                } else {
                    TombolAuth(
                        teks = stringResource(R.string.btn_register),
                        onClick = { viewModel.register(onSuccess = onRegisterSuccess) },
                        enabled = uiState.isEntryValid
                    )
                }
            }
        }

        // # Pindah ke halaman Login
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.offset(y = -dimensionResource(R.dimen.tumpang_header))
        ) {
            Text(
                text = stringResource(R.string.tanya_sudah_punya),
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = navigateToLogin) {
                Text(text = stringResource(R.string.btn_login), fontWeight = FontWeight.Bold)
            }
        }
    }
}