package com.example.hemora.uicontroller.route.riwayat

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi form ubah riwayat dengan argumen id
object DestinasiEditRiwayat : DestinasiNavigasi {
    override val route = "edit_riwayat"
    override val titleRes = R.string.title_edit_riwayat
    const val itemIdArg = "idRiwayat"
    val routeWithArgs = "$route/{$itemIdArg}"
}
