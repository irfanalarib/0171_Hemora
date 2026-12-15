package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi form ubah stok dengan argumen id (pola DestinasiEdit Praktikum 9)
object DestinasiEditStok : DestinasiNavigasi {
    override val route = "edit_stok"
    override val titleRes = R.string.title_edit_stok
    const val itemIdArg = "idStok"
    val routeWithArgs = "$route/{$itemIdArg}"
}