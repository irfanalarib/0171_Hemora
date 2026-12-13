package com.example.hemora.util

import android.util.Patterns

// # Mengecek format email memakai pola bawaan Android (REQ-3)
fun String.isValidEmail(): Boolean =
    Patterns.EMAIL_ADDRESS.matcher(this.trim()).matches()