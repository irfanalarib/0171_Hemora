package com.example.hemora.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.hemora.R
import com.example.hemora.util.formatTanggal
import com.example.hemora.util.keTanggal
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

// # Mengubah milidetik UTC dari DatePicker menjadi LocalDate tanpa bergeser zona waktu
private fun Long.keLocalDateUtc(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

// # Mengubah LocalDate menjadi milidetik UTC untuk DatePicker
private fun LocalDate.keMilidetikUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

// # TAMBAHAN (UI): dropdown pilihan agar form tidak memanjang ke bawah; kotak membulat seragam
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> DropdownPilihan(
    label: String,
    pilihan: List<T>,
    terpilih: T?,
    teksPilihan: @Composable (T) -> String,
    onPilih: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var terbuka by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = terbuka,
        onExpandedChange = { if (enabled) terbuka = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = terpilih?.let { teksPilihan(it) } ?: "",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            singleLine = true,
            shape = bentukField(),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false }
        ) {
            pilihan.forEach { item ->
                DropdownMenuItem(
                    text = { Text(teksPilihan(item)) },
                    onClick = {
                        onPilih(item)
                        terbuka = false
                    }
                )
            }
        }
    }
}

// # TAMBAHAN (UI): kolom tanggal dengan DatePicker; nilai tetap disimpan sebagai YYYY-MM-DD
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KolomTanggal(
    label: String,
    tanggal: String,
    onTanggalChange: (String) -> Unit,
    bolehDipilih: (LocalDate) -> Boolean,
    @StringRes errorRes: Int?,
    modifier: Modifier = Modifier
) {
    var tampilPicker by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = if (tanggal.keTanggal() != null) formatTanggal(tanggal) else tanggal,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null) },
            isError = errorRes != null,
            supportingText = { errorRes?.let { Text(stringResource(it)) } },
            singleLine = true,
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { tampilPicker = true }
        )
    }

    if (tampilPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = tanggal.keTanggal()?.keMilidetikUtc(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    bolehDipilih(utcTimeMillis.keLocalDateUtc())
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampilPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onTanggalChange(it.keLocalDateUtc().toString()) }
                    tampilPicker = false
                }) {
                    Text(stringResource(R.string.btn_pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilPicker = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

// # TAMBAHAN (UI): kolom waktu dengan TimePicker 24 jam; hasil selalu berformat HH:MM
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KolomWaktu(
    label: String,
    waktu: String,
    onWaktuChange: (String) -> Unit,
    @StringRes errorRes: Int?,
    modifier: Modifier = Modifier
) {
    var tampilPicker by rememberSaveable { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = waktu,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(imageVector = Icons.Default.Schedule, contentDescription = null) },
            isError = errorRes != null,
            supportingText = { errorRes?.let { Text(stringResource(it)) } },
            singleLine = true,
            shape = bentukField(),
            modifier = Modifier.fillMaxWidth()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { tampilPicker = true }
        )
    }

    if (tampilPicker) {
        val bagian = waktu.split(":")
        val state = rememberTimePickerState(
            initialHour = bagian.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 8,
            initialMinute = bagian.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { tampilPicker = false },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    onWaktuChange(String.format(Locale.ROOT, "%02d:%02d", state.hour, state.minute))
                    tampilPicker = false
                }) {
                    Text(stringResource(R.string.btn_pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilPicker = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}
