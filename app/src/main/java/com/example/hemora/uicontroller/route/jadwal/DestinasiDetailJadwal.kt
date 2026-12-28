package com.example.hemora.uicontroller.route.jadwal

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi detail jadwal Pendonor dengan argumen id
object DestinasiDetailJadwal : DestinasiNavigasi {
    override val route = "detail_jadwal"
    override val titleRes = R.string.title_detail_jadwal
    const val itemIdArg = "idJadwal"
    val routeWithArgs = "$route/{$itemIdArg}"
}
