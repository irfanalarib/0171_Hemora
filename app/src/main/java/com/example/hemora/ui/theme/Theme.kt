package com.example.hemora.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// # Skema warna tema gelap
private val DarkColorScheme = darkColorScheme(
    primary = MerahTerang,
    onPrimary = MerahTuaGelap,
    primaryContainer = MerahKontainerGelap,
    onPrimaryContainer = MerahMuda,
    secondary = CoklatTerang
)

// # Skema warna tema terang; latar dan surface putih mengikuti referensi desain
private val LightColorScheme = lightColorScheme(
    primary = MerahHemora,
    onPrimary = Putih,
    primaryContainer = MerahMuda,
    onPrimaryContainer = MerahGelap,
    secondary = CoklatKemerahan,
    secondaryContainer = KrimMuda,
    background = Putih,
    surface = Putih
)

// # Tema aplikasi Hemora, membungkus seluruh tampilan di MainActivity
@Composable
fun HemoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // # false: warna dinamis Android 12+ dimatikan agar warna merah Hemora selalu dipakai
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
