package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah
import com.example.hemora.modeldata.DataPeran
import com.example.hemora.repositori.SessionManager
import com.example.hemora.uicontroller.route.DestinasiRegister
import com.example.hemora.util.BatasInput
import com.example.hemora.util.hanyaAngka
import com.example.hemora.util.isValidEmail
import com.example.hemora.util.isValidKataSandi
import com.example.hemora.util.isValidNama
import com.example.hemora.util.isValidTelepon
import com.example.hemora.util.tanpaSpasi
import com.example.hemora.viewmodel.PenyediaViewModel
import com.example.hemora.viewmodel.RegisterViewModel

// # Halaman Register akun Pendonor/Pemohon (UC-01)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiStateRegister
    val detail = uiState.detailRegister
    // # true = kata sandi ditampilkan, false = disamarkan
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    // # Status salah tiap kolom: pesan baru muncul setelah kolom mulai diisi
    val namaSalah = detail.namaLengkap.isNotEmpty() && !detail.namaLengkap.isValidNama()
    val emailSalah = detail.email.isNotEmpty() && !detail.email.isValidEmail()
    val sandiSalah = detail.kataSandi.isNotEmpty() && !detail.kataSandi.isValidKataSandi()
    val teleponSalah = detail.noTelepon.isNotEmpty() && !detail.noTelepon.isValidTelepon()

    Scaffold(
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiRegister.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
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
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // # Pilihan jenis akun: Pendonor atau Pemohon (RadioButton, pola Praktikum 6)
            Text(
                text = stringResource(R.string.pilih_peran),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                DataPeran.daftarPeran.forEach { (nilai, labelRes) ->
                    Row(
                        modifier = Modifier.selectable(
                            selected = detail.peran == nilai,
                            onClick = { viewModel.updateUiState(detail.copy(peran = nilai)) }
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = detail.peran == nilai,
                            onClick = { viewModel.updateUiState(detail.copy(peran = nilai)) }
                        )
                        Text(stringResource(labelRes))
                    }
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
            Row(modifier = Modifier.fillMaxWidth()) {
                DataGolonganDarah.daftarGolongan.forEach { idGolongan ->
                    val golongan = stringResource(idGolongan)
                    Row(
                        modifier = Modifier.selectable(
                            selected = detail.golonganDarah == golongan,
                            onClick = { viewModel.updateUiState(detail.copy(golonganDarah = golongan)) }
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = detail.golonganDarah == golongan,
                            onClick = { viewModel.updateUiState(detail.copy(golonganDarah = golongan)) }
                        )
                        Text(golongan)
                    }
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
                Button(
                    onClick = { viewModel.register(onSuccess = onRegisterSuccess) },
                    enabled = uiState.isEntryValid,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_register))
                }
            }

            // # Kembali ke halaman Login
            TextButton(onClick = navigateBack) {
                Text(stringResource(R.string.sudah_punya_akun))
            }
        }
    }
}