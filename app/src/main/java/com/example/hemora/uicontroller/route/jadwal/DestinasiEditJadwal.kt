package com.example.hemora.uicontroller.route.jadwal

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi form ubah jadwal dengan argumen id
object DestinasiEditJadwal : DestinasiNavigasi {
    override val route = "edit_jadwal"
    override val titleRes = R.string.title_edit_jadwal
    const val itemIdArg = "idJadwal"
    val routeWithArgs = "$route/{$itemIdArg}"
}
