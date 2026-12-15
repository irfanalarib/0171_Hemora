package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi detail pendonor dengan argumen id
object DestinasiDetailPendonor : DestinasiNavigasi {
    override val route = "detail_pendonor"
    override val titleRes = R.string.title_detail_pendonor
    const val itemIdArg = "idPendonor"
    val routeWithArgs = "$route/{$itemIdArg}"
}