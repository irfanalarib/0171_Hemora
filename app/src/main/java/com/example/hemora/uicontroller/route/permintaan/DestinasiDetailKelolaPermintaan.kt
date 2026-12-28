package com.example.hemora.uicontroller.route.permintaan

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi detail permintaan Admin; nama argumen sama dengan DestinasiDetailPermintaan
object DestinasiDetailKelolaPermintaan : DestinasiNavigasi {
    override val route = "detail_kelola_permintaan"
    override val titleRes = R.string.title_detail_permintaan
    const val itemIdArg = DestinasiDetailPermintaan.itemIdArg
    val routeWithArgs = "$route/{$itemIdArg}"
}
