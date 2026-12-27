package com.example.hemora.uicontroller.route

import com.example.hemora.R

// # Destinasi detail jadwal Admin; nama argumen sama dengan DestinasiDetailJadwal
object DestinasiDetailKelolaJadwal : DestinasiNavigasi {
    override val route = "detail_kelola_jadwal"
    override val titleRes = R.string.title_detail_jadwal
    const val itemIdArg = DestinasiDetailJadwal.itemIdArg
    val routeWithArgs = "$route/{$itemIdArg}"
}
