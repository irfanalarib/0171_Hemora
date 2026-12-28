package com.example.hemora.uicontroller.route.riwayat

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi detail riwayat dengan argumen id
object DestinasiDetailRiwayat : DestinasiNavigasi {
    override val route = "detail_riwayat"
    override val titleRes = R.string.title_detail_riwayat
    const val itemIdArg = "idRiwayat"
    val routeWithArgs = "$route/{$itemIdArg}"
}
