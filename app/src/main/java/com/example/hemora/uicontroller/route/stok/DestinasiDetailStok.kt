package com.example.hemora.uicontroller.route.stok

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi detail satu stok dengan argumen id (pola DestinasiDetail Praktikum 9)
object DestinasiDetailStok : DestinasiNavigasi {
    override val route = "detail_stok"
    override val titleRes = R.string.title_detail_stok
    const val itemIdArg = "idStok"
    val routeWithArgs = "$route/{$itemIdArg}"
}