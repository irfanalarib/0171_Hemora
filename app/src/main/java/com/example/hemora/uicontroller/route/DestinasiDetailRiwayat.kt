package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi detail riwayat dengan argumen id
object DestinasiDetailRiwayat : DestinasiNavigasi {
    override val route = "detail_riwayat"
    override val titleRes = R.string.title_detail_riwayat
    const val itemIdArg = "idRiwayat"
    val routeWithArgs = "$route/{$itemIdArg}"
}
