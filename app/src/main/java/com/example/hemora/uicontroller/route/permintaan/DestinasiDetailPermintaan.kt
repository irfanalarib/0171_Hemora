package com.example.hemora.uicontroller.route.permintaan

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi detail permintaan dengan argumen id
object DestinasiDetailPermintaan : DestinasiNavigasi {
    override val route = "detail_permintaan"
    override val titleRes = R.string.title_detail_permintaan
    const val itemIdArg = "idPermintaan"
    val routeWithArgs = "$route/{$itemIdArg}"
}