package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi detail permintaan Admin; nama argumen sama dengan DestinasiDetailPermintaan
object DestinasiDetailKelolaPermintaan : DestinasiNavigasi {
    override val route = "detail_kelola_permintaan"
    override val titleRes = R.string.title_detail_permintaan
    const val itemIdArg = DestinasiDetailPermintaan.itemIdArg
    val routeWithArgs = "$route/{$itemIdArg}"
}
