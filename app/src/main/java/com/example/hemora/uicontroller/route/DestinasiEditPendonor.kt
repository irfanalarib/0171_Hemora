package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi form ubah pendonor dengan argumen id
object DestinasiEditPendonor : DestinasiNavigasi {
    override val route = "edit_pendonor"
    override val titleRes = R.string.title_edit_pendonor
    const val itemIdArg = "idPendonor"
    val routeWithArgs = "$route/{$itemIdArg}"
}