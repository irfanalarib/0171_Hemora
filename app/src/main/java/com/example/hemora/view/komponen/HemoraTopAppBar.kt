package com.example.hemora.view.komponen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.hemora.R

// # TopAppBar yang dipakai semua halaman: judul, tombol kembali, tombol aksi;
// # TAMBAHAN (UI): header merah bersudut bawah membulat, kontenBawah untuk kotak pencarian di dalam header
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HemoraTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigateUp: () -> Unit = {},
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
        titleContentColor = MaterialTheme.colorScheme.onPrimary,
        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
    ),
    actions: @Composable RowScope.() -> Unit = {},
    kontenBawah: (@Composable ColumnScope.() -> Unit)? = null
) {
    val sudut = dimensionResource(R.dimen.sudut_header)
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(bottomStart = sudut, bottomEnd = sudut)
    ) {
        Column(modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_medium))) {
            CenterAlignedTopAppBar(
                title = { Text(text = title, fontWeight = FontWeight.Bold) },
                colors = colors,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    // # Panah kembali hanya muncul jika halaman bisa kembali
                    if (canNavigateBack) {
                        IconButton(onClick = navigateUp) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                },
                actions = actions
            )
            // # Isi tambahan di bawah judul, misalnya kotak pencarian
            kontenBawah?.let { isi ->
                Column(
                    modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium)),
                    content = isi
                )
            }
        }
    }
}