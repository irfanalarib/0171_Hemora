package com.example.hemora.uicontroller.route.jadwal

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi detail jadwal Admin; nama argumen sama dengan DestinasiDetailJadwal
object DestinasiDetailKelolaJadwal : DestinasiNavigasi {
    override val route = "detail_kelola_jadwal"
    override val titleRes = R.string.title_detail_jadwal
    const val itemIdArg = DestinasiDetailJadwal.itemIdArg
    val routeWithArgs = "$route/{$itemIdArg}"
}
