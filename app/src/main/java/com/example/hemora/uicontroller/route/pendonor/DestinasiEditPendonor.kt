package com.example.hemora.uicontroller.route.pendonor

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi form ubah pendonor dengan argumen id
object DestinasiEditPendonor : DestinasiNavigasi {
    override val route = "edit_pendonor"
    override val titleRes = R.string.title_edit_pendonor
    const val itemIdArg = "idPendonor"
    val routeWithArgs = "$route/{$itemIdArg}"
}