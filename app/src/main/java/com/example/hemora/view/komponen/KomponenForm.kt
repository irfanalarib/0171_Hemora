package com.example.hemora.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.hemora.R
import com.example.hemora.modeldata.DataGolonganDarah

// # TAMBAHAN (UI): bentuk sudut membulat untuk kotak isian form
@Composable
fun bentukField(): Shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_field))

// # TAMBAHAN (UI): pilihan golongan darah berupa chip A/B/AB/O, menggantikan RadioButton (pola DataJK Prak6)
@Composable
fun PilihanGolongan(
    terpilih: String,
    onPilih: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
    ) {
        DataGolonganDarah.daftarGolongan.forEach { idTeks ->
            val golongan = stringResource(idTeks)
            ChipPilihan(
                teks = golongan,
                terpilih = terpilih == golongan,
                onClick = { onPilih(golongan) },
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
