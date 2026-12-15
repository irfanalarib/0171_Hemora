package com.example.hemora.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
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
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah
import com.example.hemora.util.BatasInput
import com.example.hemora.util.hanyaAngka
import com.example.hemora.util.isValidEmail
import com.example.hemora.util.isValidKataSandi
import com.example.hemora.util.isValidNama
import com.example.hemora.util.isValidTelepon
import com.example.hemora.util.tanpaSpasi
import com.example.hemora.viewmodel.DetailPendonor
import com.example.hemora.viewmodel.UIStatePendonor

// # Body form tambah dan ubah pendonor; TAMBAHAN (NFR): menampilkan pesanError
@Composable
fun EntryPendonorBody(
    uiStatePendonor: UIStatePendonor,
    onPendonorValueChange: (DetailPendonor) -> Unit,
    onSaveClick: () -> Unit,
    tampilkanSandi: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_medium))
    ) {
        FormPendonor(
            detailPendonor = uiStatePendonor.detailPendonor,
            onValueChange = onPendonorValueChange,
            tampilkanSandi = tampilkanSandi,
            modifier = Modifier.fillMaxWidth()
        )
        uiStatePendonor.pesanError?.let { idPesan ->
            Text(
                text = stringResource(idPesan),
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            onClick = onSaveClick,
            enabled = uiStatePendonor.isEntryValid,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.btn_submit))
        }
    }
}

// # Form input pendonor; kata sandi awal hanya tampil saat tambah (REQ-16)
@Composable
fun FormPendonor(
    detailPendonor: DetailPendonor,
    onValueChange: (DetailPendonor) -> Unit,
    tampilkanSandi: Boolean,
    modifier: Modifier = Modifier
) {
    var sandiTerlihat by rememberSaveable { mutableStateOf(false) }
    val namaSalah = detailPendonor.namaLengkap.isNotEmpty() && !detailPendonor.namaLengkap.isValidNama()
    val emailSalah = detailPendonor.email.isNotEmpty() && !detailPendonor.email.isValidEmail()
    val teleponSalah = detailPendonor.noTelepon.isNotEmpty() && !detailPendonor.noTelepon.isValidTelepon()
    val sandiSalah = detailPendonor.kataSandi.isNotEmpty() && !detailPendonor.kataSandi.isValidKataSandi()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        OutlinedTextField(
            value = detailPendonor.namaLengkap,
            onValueChange = { onValueChange(detailPendonor.copy(namaLengkap = it.take(BatasInput.NAMA_MAX))) },
            label = { Text(stringResource(R.string.nama_lengkap)) },
            isError = namaSalah,
            supportingText = { if (namaSalah) Text(stringResource(R.string.error_nama)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = detailPendonor.email,
            onValueChange = { onValueChange(detailPendonor.copy(email = it.tanpaSpasi(BatasInput.EMAIL_MAX))) },
            label = { Text(stringResource(R.string.email)) },
            isError = emailSalah,
            supportingText = { if (emailSalah) Text(stringResource(R.string.error_email)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (tampilkanSandi) {
            OutlinedTextField(
                value = detailPendonor.kataSandi,
                onValueChange = { onValueChange(detailPendonor.copy(kataSandi = it.tanpaSpasi(BatasInput.SANDI_MAX))) },
                label = { Text(stringResource(R.string.kata_sandi_awal)) },
                isError = sandiSalah,
                supportingText = { if (sandiSalah) Text(stringResource(R.string.error_sandi)) },
                visualTransformation = if (sandiTerlihat) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { sandiTerlihat = !sandiTerlihat }) {
                        Icon(
                            imageVector = if (sandiTerlihat) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = stringResource(R.string.tampilkan_sandi)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        OutlinedTextField(
            value = detailPendonor.noTelepon,
            onValueChange = { onValueChange(detailPendonor.copy(noTelepon = it.hanyaAngka(BatasInput.TELEPON_MAX))) },
            label = { Text(stringResource(R.string.no_telepon)) },
            isError = teleponSalah,
            supportingText = { if (teleponSalah) Text(stringResource(R.string.error_telepon)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.golongan_darah),
            style = MaterialTheme.typography.titleSmall
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            DataGolonganDarah.daftarGolongan.forEach { idTeks ->
                val pilihan = stringResource(idTeks)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.selectable(
                        selected = detailPendonor.golonganDarah == pilihan,
                        onClick = { onValueChange(detailPendonor.copy(golonganDarah = pilihan)) }
                    )
                ) {
                    RadioButton(
                        selected = detailPendonor.golonganDarah == pilihan,
                        onClick = { onValueChange(detailPendonor.copy(golonganDarah = pilihan)) }
                    )
                    Text(text = pilihan)
                }
            }
        }
        Text(text = stringResource(R.string.required_field))
    }
}