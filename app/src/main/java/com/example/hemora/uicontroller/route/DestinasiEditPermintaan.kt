package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi form ubah permintaan dengan argumen id
object DestinasiEditPermintaan : DestinasiNavigasi {
    override val route = "edit_permintaan"
    override val titleRes = R.string.title_edit_permintaan
    const val itemIdArg = "idPermintaan"
    val routeWithArgs = "$route/{$itemIdArg}"
}