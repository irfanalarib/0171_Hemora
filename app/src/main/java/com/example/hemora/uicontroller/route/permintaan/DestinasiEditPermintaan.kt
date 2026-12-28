package com.example.hemora.uicontroller.route.permintaan

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi form ubah permintaan dengan argumen id
object DestinasiEditPermintaan : DestinasiNavigasi {
    override val route = "edit_permintaan"
    override val titleRes = R.string.title_edit_permintaan
    const val itemIdArg = "idPermintaan"
    val routeWithArgs = "$route/{$itemIdArg}"
}