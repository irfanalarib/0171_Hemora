package com.example.hemora.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiLogin
import com.example.hemora.util.BatasInput
import com.example.hemora.util.isValidEmail
import com.example.hemora.util.tanpaSpasi
import com.example.hemora.viewmodel.LoginViewModel
import com.example.hemora.viewmodel.PenyediaViewModel

// # Halaman Login (UC-02)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState = viewModel.uiStateLogin
    // # true = kata sandi ditampilkan, false = disamarkan
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    // # Email dianggap salah jika sudah diisi tetapi formatnya tidak benar
    val emailSalah = uiState.detailLogin.email.isNotEmpty() && !uiState.detailLogin.email.isValidEmail()

    Scaffold(
        topBar = {
            HemoraTopAppBar(
                title = stringResource(DestinasiLogin.titleRes),
                canNavigateBack = false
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
            // # Logo Hemora (sudah memuat tulisan HEMORA)
            Image(
                painter = painterResource(R.drawable.logo_hemora),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(dimensionResource(R.dimen.logo_size))
            )
            // # Tagline aplikasi
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyMedium
            )

            // # Input Email: spasi tidak bisa diketik, format dicek
            OutlinedTextField(
                value = uiState.detailLogin.email,
                onValueChange = {
                    viewModel.updateUiState(uiState.detailLogin.copy(email = it.tanpaSpasi(BatasInput.EMAIL_MAX)))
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

            // # Input Kata Sandi (disamarkan, bisa ditampilkan lewat ikon mata), maks. 72 karakter
            OutlinedTextField(
                value = uiState.detailLogin.kataSandi,
                onValueChange = {
                    viewModel.updateUiState(uiState.detailLogin.copy(kataSandi = it.tanpaSpasi(BatasInput.SANDI_MAX)))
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
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // # Pesan error: "Email atau kata sandi salah" (REQ-10) atau gagal koneksi
            uiState.pesanError?.let {
                Text(
                    text = stringResource(it),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // # Tombol Masuk, aktif jika email valid dan sandi terisi; berganti loading saat proses
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { viewModel.login(onSuccess = onLoginSuccess) },
                    enabled = uiState.isEntryValid,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.btn_login))
                }
            }

            // # Pindah ke halaman Register
            TextButton(onClick = navigateToRegister) {
                Text(stringResource(R.string.belum_punya_akun))
            }
        }
    }
}