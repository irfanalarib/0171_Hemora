package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi detail jadwal Pendonor dengan argumen id
object DestinasiDetailJadwal : DestinasiNavigasi {
    override val route = "detail_jadwal"
    override val titleRes = R.string.title_detail_jadwal
    const val itemIdArg = "idJadwal"
    val routeWithArgs = "$route/{$itemIdArg}"
}
