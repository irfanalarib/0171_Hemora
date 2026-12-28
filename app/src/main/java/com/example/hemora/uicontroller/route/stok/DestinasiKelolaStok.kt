package com.example.hemora.uicontroller.route.stok

import com.example.hemora.R
import com.example.hemora.uicontroller.route.DestinasiNavigasi

// # Destinasi daftar stok untuk Admin: bisa tambah, lihat detail, ubah, hapus (REQ-38)
object DestinasiKelolaStok : DestinasiNavigasi {
    override val route = "kelola_stok"
    override val titleRes = R.string.title_kelola_stok
}