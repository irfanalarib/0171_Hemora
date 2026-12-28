package com.example.hemora.uicontroller.route.pendonor

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi detail pendonor dengan argumen id
object DestinasiDetailPendonor : DestinasiNavigasi {
    override val route = "detail_pendonor"
    override val titleRes = R.string.title_detail_pendonor
    const val itemIdArg = "idPendonor"
    val routeWithArgs = "$route/{$itemIdArg}"
}